package com.prepbuddy.app.data

import com.prepbuddy.app.domain.LeafState
import com.prepbuddy.app.domain.StudyNode
import com.prepbuddy.app.domain.StudyRecord
import kotlinx.coroutines.flow.Flow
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

internal class StudyRepository(private val db: PrepDatabase) {
    private val dao = db.study()

    val records: Flow<List<StudyRecord>> = dao.observe().map { rows ->
        rows.map { it.toRecord() }
    }
}
