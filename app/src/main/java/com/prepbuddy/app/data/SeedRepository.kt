package com.prepbuddy.app.data

import android.content.res.AssetManager
import androidx.room.withTransaction
import com.prepbuddy.app.domain.StudyRecord
import com.prepbuddy.app.domain.mergeSeed
import com.prepbuddy.app.domain.visibleRecords
import com.prepbuddy.app.domain.NoteBlock
import com.prepbuddy.app.domain.SeedSection
import com.prepbuddy.app.domain.indexSections
import com.prepbuddy.app.domain.parseNotes
import java.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class SeedRepository(
    private val db: PrepDatabase,
    private val assets: AssetManager,
    private val clock: Clock,
) {
    private var bundled: Map<String, SeedSection>? = null

    // The APK's assets are immutable for this process. Explicit Re-sync still rereads them.
    @Synchronized
    private fun sections(refresh: Boolean = false): Map<String, SeedSection> {
        if (!refresh) bundled?.let { return it }
        val names = assets.list("study").orEmpty().sorted()
        require(names.map { it.substringBefore('-') } == (1..8).map { "0$it" }) {
            "Missing or unexpected study files"
        }
        return indexSections(names.map { name ->
            assets.open("study/$name").bufferedReader().use { it.readText() }
        }).associateBy { it.entry.key }.also { bundled = it }
    }

    suspend fun notesFor(seedKey: String?): List<NoteBlock> = withContext(Dispatchers.IO) {
        val body = seedKey?.let { sections()[it]?.body }.orEmpty()
        parseNotes(body)
    }

    suspend fun sync(firstLaunch: Boolean = false) = withContext(Dispatchers.IO) {
        val dao = db.study()
        if (firstLaunch && dao.seedState() != null) return@withContext
        val entries = sections(refresh = !firstLaunch).values.map { it.entry }
        db.withTransaction {
            if (firstLaunch && dao.seedState() != null) return@withTransaction
            val before = dao.snapshot().map { it.toRecord() }
            val after = mergeSeed(before, entries)
            dao.writeChanges(before, after)
            visibleRecords(after).mapNotNull { it.node.parentId }.distinct().forEach {
                db.revisions().remove(it)
            }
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
