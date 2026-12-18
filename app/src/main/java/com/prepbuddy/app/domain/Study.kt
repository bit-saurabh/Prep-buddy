package com.prepbuddy.app.domain

enum class StudyStatus { NOT_STARTED, IN_PROGRESS, DONE }

data class StudyNode(
    val id: Long,
    val parentId: Long?,
    val title: String,
    val position: Int,
    val seedKey: String? = null,
    val titleOverride: String? = null,
    val archived: Boolean = false,
    val deletedAt: Long? = null,
) {
    val displayTitle: String get() = titleOverride ?: title
}

data class LeafState(
    val status: StudyStatus = StudyStatus.NOT_STARTED,
    val completedAt: Long? = null,
    val firstDoneAt: Long? = null,
)

data class StudyRecord(val node: StudyNode, val state: LeafState?)
