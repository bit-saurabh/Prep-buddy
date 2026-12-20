package com.prepbuddy.app.domain

internal const val READING_DELAY_MS = 10_000L

// Retain the decision for this navigation entry, even if Undo restores NOT_STARTED.
internal enum class TopicVisit {
    WAITING, MANUAL, AUTO_MARKED;

    // null means this visit cannot auto-mark. Zero means the full delay has elapsed.
    fun remainingMillis(isLeaf: Boolean, status: StudyStatus, visibleMillis: Long = 0): Long? {
        if (this != WAITING || !isLeaf || status != StudyStatus.NOT_STARTED) return null
        return (READING_DELAY_MS - visibleMillis).coerceAtLeast(0)
    }
}
