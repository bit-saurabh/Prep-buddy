package com.prepbuddy.app.data

import androidx.room.withTransaction
import com.prepbuddy.app.domain.LeafState
import com.prepbuddy.app.domain.Enrolment
import com.prepbuddy.app.domain.StudyEdit
import com.prepbuddy.app.domain.StudyStatus
import com.prepbuddy.app.domain.activeLeaves
import com.prepbuddy.app.domain.StudyNode
import com.prepbuddy.app.domain.StudyRecord
import com.prepbuddy.app.domain.StudyTree
import com.prepbuddy.app.domain.editStudy
import java.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal fun NodeRow.toNode() = StudyNode(
    id, parentId, title, position, seedKey, titleOverride, archived, deletedAt,
)

internal fun StudyNode.toRow() = NodeRow(
    id, parentId, title, titleOverride, position, seedKey, archived, deletedAt,
)

internal fun NodeWithState.toRecord() = StudyRecord(
    node.toNode(),
    leaf?.let { LeafState(it.status, it.completedAt, it.firstDoneAt) },
)

internal class StudyRepository(
    private val db: PrepDatabase,
    private val clock: Clock,
    private val revision: RevisionRepository = RevisionRepository(db, clock),
) {
    private val dao = db.study()

    val records: Flow<List<StudyRecord>> = dao.observe().map { rows -> rows.map { it.toRecord() } }
    val tree = records.map { StudyTree.from(it) }.flowOn(Dispatchers.Default)

    class Undo internal constructor(
        internal val original: List<StudyRecord>,
        internal val expected: Map<Long, StudyRecord>,
        internal val additions: List<Enrolment>,
    )

    // Recheck inside the write transaction in case another edit won the race with the timer.
    suspend fun markReading(id: Long): Undo? = db.withTransaction {
        val rows = dao.snapshot().map { it.toRecord() }
        val leaf = activeLeaves(rows).find { it.node.id == id } ?: return@withTransaction null
        val state = leaf.state ?: LeafState()
        if (state.status != StudyStatus.NOT_STARTED) return@withTransaction null
        val marked = leaf.copy(state = state.copy(status = StudyStatus.IN_PROGRESS))
        dao.writeChanges(listOf(leaf), listOf(marked))
        Undo(listOf(leaf), mapOf(id to marked), emptyList())
    }

    suspend fun edit(edit: StudyEdit): Undo? = db.withTransaction {
        val before = dao.snapshot().map { it.toRecord() }
        val now = clock.millis()
        val after = editStudy(before, edit, now)
        dao.writeChanges(before, after)
        if (edit is StudyEdit.Add && edit.parentId != null) db.revisions().remove(edit.parentId)
        val additions = if (edit is StudyEdit.SetStatus) revision.onStatus(before, after, now) else emptyList()
        if (edit is StudyEdit.Delete || edit is StudyEdit.SetStatus && edit.bulk) {
            val current = after.associateBy { it.node.id }
            val changed = before.filter { current[it.node.id] != it }
            Undo(changed, changed.associate { it.node.id to current.getValue(it.node.id) }, additions)
        } else null
    }

    suspend fun undo(change: Undo) = db.withTransaction {
        val current = dao.snapshot().map { it.toRecord() }.associateBy { it.node.id }
        check(change.expected.all { (id, row) -> current[id] == row })
        dao.writeChanges(change.expected.values.toList(), change.original)
        revision.undo(change.additions)
    }
}
