package com.prepbuddy.app.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit.DAYS

const val AUTO_ENROL = true
private val intervals = listOf(1L, 3L, 7L, 14L, 30L)
enum class Rating(val delta: Int) { EASY(2), MEDIUM(1), HARD(-1) }

data class Revision(
    val nodeId: Long,
    val due: LocalDate,
    val step: Int = 0,
    val lastRating: Rating? = null,
    val lastRevisedAt: Long? = null,
) {
    fun reviewed(today: LocalDate, now: Long, rating: Rating = Rating.MEDIUM): Revision {
        require(today >= due)
        val next = (step + rating.delta).coerceIn(intervals.indices)
        return Revision(nodeId, today.plusDays(intervals[next]), next, rating, now)
    }
}

fun enrol(id: Long, today: LocalDate) = Revision(id, today.plusDays(intervals.first()))

data class DueRevision(val item: Revision, val overdueDays: Long)

fun dueRevisions(items: Collection<Revision>, today: LocalDate): List<DueRevision> =
    items.filter { it.due <= today }
        .sortedWith(compareBy({ it.due }, { it.nodeId }))
        .map { DueRevision(it, DAYS.between(it.due, today)) }

fun activeLeaves(records: List<StudyRecord>): List<StudyRecord> {
    val visible = visibleRecords(records)
    val parents = visible.mapNotNullTo(mutableSetOf()) { it.node.parentId }
    return visible.filter { it.node.id !in parents }
}

fun newlyDone(
    before: List<StudyRecord>, after: List<StudyRecord>, everEnrolled: Set<Long>, today: LocalDate,
    enabled: Boolean = AUTO_ENROL,
): List<Revision> {
    if (!enabled) return emptyList()
    val old = before.associateBy { it.node.id }
    return activeLeaves(after).mapNotNull { (node, state) ->
        val prior = old[node.id]?.state
        if (state?.status == StudyStatus.DONE && prior?.status != StudyStatus.DONE &&
            prior?.firstDoneAt == null && node.id !in everEnrolled
        ) enrol(node.id, today) else null
    }
}

/** A non-null empty list still needs a durable marker on a fresh installation. */
fun backfillPlan(
    hasRun: Boolean, records: List<StudyRecord>, everEnrolled: Set<Long>, today: LocalDate,
): List<Revision>? = if (hasRun) null else activeLeaves(records).mapNotNull { (node, state) ->
    if (state?.status == StudyStatus.DONE && node.id !in everEnrolled) Revision(node.id, today) else null
}

data class Enrolment(val nodeId: Long, val logId: Long)
data class UndoRange(val first: Long, val next: Long?) {
    val removesSchedule get() = next == null
}

// A later manual re-enrolment starts a new schedule. Undo only owns the earlier log segment.
fun Enrolment.undoRange(enrolmentIds: List<Long>): UndoRange {
    require(logId in enrolmentIds)
    return UndoRange(logId, enrolmentIds.filter { it > logId }.minOrNull())
}

data class ReviewRecord(
    val id: Long, val nodeId: Long, val title: String, val date: LocalDate,
    val rating: Rating, val before: Int, val after: Int,
)
