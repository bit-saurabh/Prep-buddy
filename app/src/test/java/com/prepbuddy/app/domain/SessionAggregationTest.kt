package com.prepbuddy.app.domain

import java.time.*
import kotlin.test.*

class SessionAggregationTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-20T14:00:00Z"), ZoneId.of("Asia/Kolkata"))
    private val today = LocalDate.now(clock)
    private val yesterday = today.minusDays(1)
    private val midnight = today.atStartOfDay(clock.zone).toInstant().toEpochMilli()
    private val window = SessionWindow(yesterday, today, clock.zone)
    private fun row(id: String, start: Int, end: Int, node: Long? = null) =
        SessionInterval(id, midnight + start * MINUTE_MS, midnight + end * MINUTE_MS, node)

    @Test fun midnightClipsExactlyAndAGroupHasOneEntryPerDay() {
        val rows = listOf(row("a", -10, 10), row("a", 15, 30), row("b", -60, 0))
        val summary = window.aggregate(rows.reversed())
        assertEquals(mapOf(yesterday to 70 * MINUTE_MS, today to 25 * MINUTE_MS), summary.byDate)
        assertEquals(listOf(today, yesterday), summary.days.map { it.date })
        val entry = summary.days.first().entries.single()
        assertEquals(midnight, entry.startAt)
        assertEquals(midnight + 30 * MINUTE_MS, entry.endAt)
        assertEquals(25 * MINUTE_MS, entry.activeMs)
        assertEquals(35 * MINUTE_MS, entry.group.activeMs)
        assertEquals(2, entry.group.intervals.size)
        assertSame(entry.group, summary.days.last().entries.first().group)
        assertEquals(95 * MINUTE_MS, summary.totalMs)
    }

    @Test fun inclusiveRangeClipsMultiDaySpanAndIgnoresEmptyIntersections() {
        val rows = listOf(row("a", -3000, 3000))
        assertEquals(48 * 60 * MINUTE_MS, window.aggregate(rows).totalMs)
        assertEquals(24 * 60 * MINUTE_MS, window.copy(from = today).aggregate(rows).totalMs)
        assertEquals(0, window.copy(from = today, through = yesterday).aggregate(rows).totalMs)
        assertTrue(window.aggregate(emptyList()).byDate.isEmpty())
        assertTrue(window.aggregate(listOf(row("b", -1460, -1440), row("c", 1440, 1460))).days.isEmpty())
    }

    @Test fun localMidnightsRespectBothDaylightTransitions() {
        for ((date, hours) in listOf("2026-03-08" to 23, "2026-11-01" to 25)) {
            val day = LocalDate.parse(date)
            val range = SessionWindow(day, day, ZoneId.of("America/New_York"))
            val result = range.aggregate(listOf(SessionInterval("x", range.start - 1, range.end + 1)))
            assertEquals(hours * 60 * MINUTE_MS, result.byDate[day])
            assertEquals(result.totalMs, range.activeMs(range.start, range.end))
        }
    }

    @Test fun subjectRollsUpDescendantsAndKeepsUnassignedSeparate() {
        val nodes = listOf(StudyNode(1, null, "DSA", 0), StudyNode(2, 1, "Arrays", 1),
            StudyNode(3, 2, "Prefix", 0, archived = true), StudyNode(4, null, "OS", 1))
        val rows = listOf(row("a", 0, 10, 3), row("b", -10, 0, 1),
            row("c", 10, 12, 4), row("d", 13, 16))
        val all = window.aggregate(rows, nodes)
        assertEquals(mapOf(1L to 20 * MINUTE_MS, 4L to 2 * MINUTE_MS, null to 3 * MINUTE_MS), all.bySubject)
        assertEquals("DSA › Arrays › Prefix", all.paths[3])
        assertEquals(20 * MINUTE_MS, window.aggregate(rows, nodes, SubjectFilter(1)).totalMs)
        assertEquals(3 * MINUTE_MS, window.aggregate(rows, nodes, SubjectFilter(null)).totalMs)
        assertTrue(window.aggregate(rows, nodes, SubjectFilter(999)).days.isEmpty())
    }

    @Test fun thousandsOfShortSessionsAreSummedBeforeRounding() {
        val rows = List(10_000) { i ->
            val start = midnight + i * 2000L
            SessionInterval("session-$i", start, start + 1234)
        }
        val result = window.aggregate(rows)
        assertEquals(12_340_000L, result.totalMs)
        assertEquals(10_000, result.days.single().entries.size)
    }
}
