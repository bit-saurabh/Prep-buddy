package com.prepbuddy.app.data

import android.content.res.AssetManager
import androidx.room.withTransaction
import com.prepbuddy.app.domain.StudyRecord
import com.prepbuddy.app.domain.mergeSeed
import com.prepbuddy.app.domain.parseSeed
import java.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class SeedRepository(
    private val db: PrepDatabase,
    private val assets: AssetManager,
    private val clock: Clock,
) {
    suspend fun sync(firstLaunch: Boolean = false) = withContext(Dispatchers.IO) {
        val dao = db.study()
        if (firstLaunch && dao.seedState() != null) return@withContext
        val names = assets.list("study").orEmpty().sorted()
        require(names.map { it.substringBefore('-') } == (1..8).map { "0$it" }) {
            "Missing or unexpected study files"
        }
        val entries = parseSeed(names.map { name ->
            assets.open("study/$name").bufferedReader().use { it.readText() }
        })
        db.withTransaction {
            if (firstLaunch && dao.seedState() != null) return@withTransaction
            val before = dao.snapshot().map { it.toRecord() }
            dao.writeChanges(before, mergeSeed(before, entries))
            dao.setSeedState(SeedState(assetVersion = "1", importedAt = clock.millis()))
        }
    }
}

// Always called within the same transaction as the snapshot, including ID allocation.
internal suspend fun StudyDao.writeChanges(before: List<StudyRecord>, after: List<StudyRecord>) {
    val previous = before.associateBy { it.node.id }
    val updates = mutableListOf<NodeRow>()
    val clear = mutableListOf<Long>()
    val save = mutableListOf<LeafRow>()
    for ((node, state) in after) {
        val old = previous[node.id]
        if (old == null) insert(node.toRow())
        else if (old.node != node) updates += node.toRow()
        if (old?.state != state) {
            if (state == null) clear += node.id
            else save += LeafRow(node.id, state.status, state.completedAt, state.firstDoneAt)
        }
    }
    if (updates.isNotEmpty()) update(updates)
    clear.chunked(900).forEach { clearLeaves(it) }
    if (save.isNotEmpty()) saveLeaves(save)
}
