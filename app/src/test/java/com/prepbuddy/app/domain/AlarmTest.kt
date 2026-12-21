package com.prepbuddy.app.domain
import java.time.*
import kotlin.test.*

class AlarmTest {
    @Test fun springGapMovesToFirstValidMinuteAndAutumnOverlapFiresOnce() {
        val ny = ZoneId.of("America/New_York")
        fun next(instant: String, minute: Int) = Instant.ofEpochMilli(
            nextOccurrence(Reminder(Kind.NUDGE, enabled = true, minute = minute),
                Instant.parse(instant).toEpochMilli(), ny)!!.due)
        assertEquals(Instant.parse("2026-03-08T07:00:00Z"), next("2026-03-08T05:00:00Z", 150))
        assertEquals(Instant.parse("2026-11-01T05:30:00Z"), next("2026-11-01T04:00:00Z", 90))
        assertEquals(Instant.parse("2026-11-02T06:30:00Z"), next("2026-11-01T05:30:00Z", 90))
    }
    private val zone = ZoneId.of("Asia/Kolkata")
    private fun at(value: String) = LocalDateTime.parse(value).atZone(zone).toInstant().toEpochMilli()
    @Test fun weekdaysAndRepeat() {
        val r = Reminder(Kind.STUDY, enabled = true, minute = 480, weekdays = 1)
        val now = at("2026-12-21T08:00")
        val next = nextOccurrence(r, now, zone)!!
        assertEquals(at("2026-12-28T08:00"), next.due)
        assertEquals(next, nextOccurrence(r, now, zone))
        assertNull(nextOccurrence(r.copy(enabled = false), now, zone))
        assertEquals(Precision.CLOCK, precision(next, 30, false))
        assertEquals(Precision.INEXACT, precision(next, 31, false))
        assertEquals(Precision.EXACT_IDLE, precision(next.copy(kind=Kind.NUDGE), 37, true))
    }
    @Test fun onceDailyWeekdaysAndChosenDaysAcrossBoundaries() {
        val r = Reminder(Kind.STUDY, 5, true, "  Maths  ", 360, 0)
        val today = at("2026-12-31T05:59")
        val passed = at("2026-12-31T06:00")
        assertEquals(passed, nextOccurrence(r, today, zone)?.due)
        assertEquals(at("2027-01-01T06:00"), nextOccurrence(r, passed, zone)?.due)
        assertEquals("Tomorrow 6:00 AM", r.nextLabel(passed, zone))
        assertEquals("Off", r.copy(enabled = false).nextLabel(today, zone))
        val fri = at("2027-01-01T07:00")
        assertEquals(at("2027-01-02T06:00"), nextOccurrence(r.copy(weekdays = 127), fri, zone)?.due)
        assertEquals(at("2027-01-04T06:00"), nextOccurrence(r.copy(weekdays = 31), fri, zone)?.due)
        assertEquals(at("2027-01-04T06:00"), nextOccurrence(r.copy(weekdays = 21), fri, zone)?.due)
        assertEquals(listOf("Every day", "Weekdays", "Mon, Wed, Fri", "Once"),
            listOf(127, 31, 21, 0).map { it.daysLabel() })
        assertEquals("Maths", r.displayName)
        assertEquals("Study alarm", r.copy(label = " ").displayName)
        assertEquals(listOf(7L, 4L, 5L), listOf(r, r.copy(id = 4), Reminder(Kind.NUDGE),
            r.copy(id = 7, minute = 1)).studyAlarms().map { it.id })
    }

    @Test fun deniedOrBlocked() {
        assertEquals("PERMISSION_DENIED", suppression(true,false,false))
        assertEquals("CHANNEL_BLOCKED", suppression(true,true,true))
        assertEquals("DISABLED", suppression(false,true,false))
        assertNull(suppression(true,true,false))
        val r = Reminder(Kind.NUDGE)
        assertNotEquals(r.channel, r.copy(vibrate=false).channel)
    }
}
