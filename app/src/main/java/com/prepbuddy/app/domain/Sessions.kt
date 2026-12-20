package com.prepbuddy.app.domain

import java.time.LocalDate
import java.time.ZoneId

internal enum class SessionSource { TIMER, MANUAL }

// Each Part A row represents uninterrupted focus. Pauses are gaps between rows.
internal data class SessionInterval(
    val groupId: String,
    val startAt: Long,
    val endAt: Long,
    val nodeId: Long? = null,
    val note: String? = null,
    val source: SessionSource = SessionSource.TIMER,
    val mode: String = "STOPWATCH",
    val id: Long = 0,
) {
    val activeMs get() = endAt - startAt
}

internal data class SessionGroup(val intervals: List<SessionInterval>) {
    val first = intervals.first()
    val id = first.groupId
    val startAt = first.startAt
    val endAt = intervals.maxOf { it.endAt }
    val activeMs = intervals.sumOf { it.activeMs }
}

internal data class SessionDayEntry(
    val group: SessionGroup, val startAt: Long, val endAt: Long, val activeMs: Long,
)

internal data class SessionDay(val date: LocalDate, val entries: List<SessionDayEntry>) {
    val activeMs = entries.sumOf { it.activeMs }
}

// A null filter includes all subjects. SubjectFilter(null) selects only Unassigned.
internal data class SubjectFilter(val id: Long?)

internal data class SessionSummary(
    val days: List<SessionDay>,
    val bySubject: Map<Long?, Long>,
    val paths: Map<Long, String>,
) {
    val totalMs = days.sumOf { it.activeMs }
    val byDate = days.associate { it.date to it.activeMs }
}

internal data class SessionWindow(val from: LocalDate, val through: LocalDate, val zone: ZoneId) {
    val start = from.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = through.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

    private fun slices(startAt: Long, endAt: Long) =
        splitByDay(maxOf(start, startAt), minOf(end, endAt), zone)

    fun activeMs(startAt: Long, endAt: Long) = slices(startAt, endAt).values.sum()

    fun aggregate(
        intervals: List<SessionInterval>,
        nodes: List<StudyNode> = emptyList(),
        filter: SubjectFilter? = null,
    ): SessionSummary {
        val index = nodes.associateBy { it.id }
        val paths = mutableMapOf<Long, String>()
        val roots = mutableMapOf<Long, Long>()
        // Keep historical names even for nodes that are no longer in the active picker.
        fun root(id: Long): Long = roots.getOrPut(id) {
            val node = index[id]
            val parent = node?.parentId?.let(::root)
            val prefix = node?.parentId?.let { "${paths[it]} › " }.orEmpty()
            paths[id] = prefix + (node?.displayTitle ?: "Unavailable topic")
            parent ?: id
        }

        val totals = mutableMapOf<Long?, Long>()
        val entries = mutableMapOf<LocalDate, MutableList<SessionDayEntry>>()
        for (rows in intervals.groupBy { it.groupId }.values) {
            val group = SessionGroup(rows.sortedBy { it.startAt })
            val subject = group.first.nodeId?.let(::root)
            if (filter != null && subject != filter.id) continue
            val parts = mutableMapOf<LocalDate, SessionDayEntry>()
            for (row in group.intervals) {
                var cursor = maxOf(row.startAt, start)
                for ((day, duration) in slices(row.startAt, row.endAt)) {
                    val previous = parts[day]
                    val until = cursor + duration
                    parts[day] = SessionDayEntry(group, previous?.startAt ?: cursor,
                        maxOf(previous?.endAt ?: until, until), (previous?.activeMs ?: 0L) + duration)
                    totals[subject] = (totals[subject] ?: 0L) + duration
                    cursor = until
                }
            }
            parts.forEach { (date, part) -> entries.getOrPut(date) { mutableListOf() }.add(part) }
        }
        val days = entries.map { (date, items) ->
            SessionDay(date, items.sortedByDescending { it.startAt })
        }.sortedByDescending { it.date }
        return SessionSummary(days, totals, paths)
    }
}
