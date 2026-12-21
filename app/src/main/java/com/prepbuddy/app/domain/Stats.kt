package com.prepbuddy.app.domain

import java.time.*
import java.time.temporal.TemporalAdjusters.previousOrSame

internal enum class PeriodSize { Day, Week, Month }

internal data class StatsRange(val size: PeriodSize, val anchor: LocalDate) {
    val first = when (size) {
        PeriodSize.Day -> anchor
        PeriodSize.Week -> anchor.with(previousOrSame(DayOfWeek.MONDAY))
        PeriodSize.Month -> anchor.withDayOfMonth(1)
    }
    val last = when (size) {
        PeriodSize.Day -> first
        PeriodSize.Week -> first.plusDays(6)
        PeriodSize.Month -> first.plusMonths(1).minusDays(1)
    }
    fun shift(by: Long) = copy(anchor = when (size) {
        PeriodSize.Day -> first.plusDays(by)
        PeriodSize.Week -> first.plusWeeks(by)
        PeriodSize.Month -> first.plusMonths(by)
    })
}

internal data class Stats(
    val range: StatsRange, val dates: List<LocalDate>, val summary: SessionSummary,
    val time: List<Long>, val tasks: List<Long>, val topics: List<Long>, val revisions: List<Long>,
) {
    val dailyAverageMs = summary.totalMs / dates.size
}

internal fun StatsRange.aggregateStats(
    zone: ZoneId, summary: SessionSummary, taskTimes: List<Long> = emptyList(),
    recurring: List<LocalDate> = emptyList(), leafTimes: List<Long> = emptyList(),
    revisionDates: List<LocalDate> = emptyList(),
): Stats {
    val dates = generateSequence(first) { it.plusDays(1) }.takeWhile { it <= last }.toList()
    fun date(time: Long) = Instant.ofEpochMilli(time).atZone(zone).toLocalDate()
    fun counts(days: List<LocalDate>): List<Long> {
        val counts = days.groupingBy { it }.eachCount()
        return dates.map { counts[it]?.toLong() ?: 0L }
    }
    val time = if (size == PeriodSize.Day) {
        val window = SessionWindow(first, last, zone)
        val hours = MutableList(24) { 0L }
        // Walk real hours, combining both occurrences of a repeated local hour.
        val intervals = summary.days.flatMap { it.entries }.flatMap { it.group.intervals }
        var cursor = first.atStartOfDay(zone)
        while (cursor.toInstant().toEpochMilli() < window.end) {
            val next = cursor.plusHours(1).withMinute(0)
            val start = cursor.toInstant().toEpochMilli()
            val end = next.toInstant().toEpochMilli()
            hours[cursor.hour] += intervals.sumOf {
                window.activeMs(maxOf(it.startAt, start), minOf(it.endAt, end))
            }
            cursor = next
        }
        hours
    } else dates.map { summary.byDate[it] ?: 0L }
    return Stats(this, dates, summary, time, counts(taskTimes.map(::date) + recurring),
        counts(leafTimes.map(::date)), counts(revisionDates))
}
