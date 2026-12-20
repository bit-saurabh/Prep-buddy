package com.prepbuddy.app.domain

import java.time.*
import kotlin.test.*

class SessionEditsTest {
    private val minute = MINUTE_MS
    private val now = 2000 * minute
    private val first = SessionInterval("a", 100 * minute, 110 * minute)
    private val second = first.copy(startAt = 120 * minute, endAt = 130 * minute)
    private val rows = listOf(first, second)
    private fun problem(start: Int, end: Int) =
        validateSession(SessionDraft(start * minute, end * minute), now, rows)

    @Test fun touchingAndPausedGapsAllowedButEveryFormOfOverlapNamesTheClash() {
        assertNull(problem(90, 100))
        assertNull(problem(110, 120))
        assertNull(problem(130, 140))
        for ((start, end) in listOf(99 to 101, 100 to 110, 105 to 106, 109 to 123, 97 to 140)) {
            assertEquals(SessionIssue.Overlap(first), problem(start, end))
        }
        assertEquals(SessionIssue.Overlap(second), problem(119, 121))
    }

    @Test fun positivePastAndAtMostSixteenHours() {
        assertEquals(SessionIssue.EndBeforeStart, problem(10, 10))
        assertEquals(SessionIssue.EndBeforeStart, problem(10, 9))
        assertEquals(SessionIssue.Future, problem(1999, 2001))
        assertEquals(SessionIssue.Future, problem(2002, 2010))
        assertNull(problem(1040, 2000))
        assertEquals(SessionIssue.TooLong, problem(1039, 2000))
    }

    @Test fun changingAnIntervalIgnoresItselfButCannotOverwriteAnotherGroup() {
        val old = SessionGroup(listOf(first))
        val draft = SessionDraft(104 * minute, 111 * minute)
        assertNull(validateSession(draft, now, rows, old))
        val other = second.copy(groupId = "b")
        assertEquals(SessionIssue.Overlap(other),
            validateSession(draft.copy(endAt = 121 * minute), now, rows + other, old))
    }

    @Test fun metadataOnlyEditsPreserveTimerPauses() {
        val group = SessionGroup(rows)
        val draft = SessionDraft(group.startAt, group.endAt, nodeId = 42, note = "New")
        assertNull(validateSession(draft, now, rows, group))
        assertEquals(SessionIssue.FixedIntervals, validateSession(draft.copy(endAt = group.endAt - 1), now, rows, group))
    }

    @Test fun overnightEditKeepsTheEndOnTodayAndRedistributesMinutes() {
        val zone = ZoneId.of("Asia/Kolkata")
        val day = LocalDate.of(2026, 12, 20)
        val times = SessionTimes(day, LocalTime.of(23, 50), LocalTime.of(0, 10))
        val draft = requireNotNull(times.draft(zone, 1, null, null))
        assertEquals(20 * minute, draft.endAt - draft.startAt)
        val today = day.plusDays(1)
        val edit = times.changeStart(LocalTime.of(0, 5), today)
        val changed = requireNotNull(edit.draft(zone, 1, null, null))
        assertEquals(draft.endAt, changed.endAt)
        assertEquals(mapOf(today to 5 * minute), splitByDay(changed.startAt, changed.endAt, zone))
    }

    @Test fun rejectSkippedLocalTimesAndPreserveTheLaterRepeatedHour() {
        val zone = ZoneId.of("America/New_York")
        val gap = SessionTimes(LocalDate.of(2026, 3, 8), LocalTime.of(2, 5), LocalTime.of(3, 30))
        assertNull(gap.draft(zone, null, null, null))
        val start = Instant.parse("2026-11-01T06:00:00Z").toEpochMilli()
        val original = SessionGroup(listOf(SessionInterval("x", start, start + 30 * minute)))
        val times = SessionTimes(LocalDate.of(2026, 11, 1), LocalTime.of(1, 0), LocalTime.of(1, 30))
        assertEquals(start, times.draft(zone, null, null, original)?.startAt)
    }
}
