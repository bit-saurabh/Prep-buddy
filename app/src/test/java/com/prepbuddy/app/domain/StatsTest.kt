package com.prepbuddy.app.domain

import java.time.*
import kotlin.test.*

class StatsTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val day = LocalDate.of(2027, 1, 1)
    private val start = day.atStartOfDay(zone).toInstant().toEpochMilli()
    private val nodes = listOf(StudyNode(1, null, "Subject", 0), StudyNode(2, 1, "Leaf", 0))
    private val intervals = listOf(
        SessionInterval("a", start - 30 * MINUTE_MS, start + 75 * MINUTE_MS, 2),
        SessionInterval("b", start + 90 * MINUTE_MS, start + 105 * MINUTE_MS),
    )
    private fun StatsRange.summary() = SessionWindow(first, last, zone).aggregate(intervals, nodes)

    @Test fun calendarAndEmptyPeriods() {
        val week = StatsRange(PeriodSize.Week, day)
        assertEquals(LocalDate.of(2026, 12, 28), week.first)
        assertEquals(day.plusDays(2), week.last)
        assertEquals(day.plusDays(3), week.shift(1).first)
        val month = StatsRange(PeriodSize.Month, day)
        assertEquals(day.minusDays(1), month.shift(-1).last)
        assertEquals(31, month.last.dayOfMonth)
        assertEquals(28, month.shift(1).last.dayOfMonth)
        assertEquals(29, month.shift(13).last.dayOfMonth)
        assertEquals(30, month.shift(3).last.dayOfMonth)
        val empty = month.shift(1)
        val data = empty.aggregateStats(zone, empty.summary())
        assertEquals(List(28) { 0L }, data.time)
        assertEquals(0L, data.dailyAverageMs)
        assertTrue(data.summary.bySubject.isEmpty())
    }

    @Test fun crossingMidnightHourlyAndSubjectTotals() {
        val range = StatsRange(PeriodSize.Day, day)
        val stats = range.aggregateStats(zone, range.summary())
        assertEquals(listOf(60 * MINUTE_MS, 30 * MINUTE_MS), stats.time.take(2))
        assertEquals(24, stats.time.size)
        assertEquals(90 * MINUTE_MS, stats.time.sum())
        assertEquals(75 * MINUTE_MS, stats.summary.bySubject[1L])
        assertEquals(15 * MINUTE_MS, stats.summary.bySubject[null])
        assertEquals("Subject", stats.summary.paths[1L])
    }

    @Test fun localCompletionsAndFullWeekAverage() {
        val range = StatsRange(PeriodSize.Week, day)
        val data = range.aggregateStats(zone, range.summary(), listOf(start),
            listOf(day.minusDays(1), day), listOf(start - 1, start, start + 1),
            listOf(day, day, day.plusDays(7)))
        assertEquals(120 * MINUTE_MS / 7, data.dailyAverageMs)
        assertEquals(listOf(30 * MINUTE_MS, 90 * MINUTE_MS), data.time.slice(3..4))
        assertEquals(listOf(1L, 2L), data.tasks.slice(3..4))
        assertEquals(listOf(1L, 2L), data.topics.slice(3..4))
        assertEquals(2L, data.revisions[4])
        assertEquals(2L, data.revisions.sum())
    }
}
