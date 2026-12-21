package com.prepbuddy.app.domain
import java.time.*
import kotlin.test.*

class AlarmTest {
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
    @Test fun deniedOrBlocked() {
        assertEquals("PERMISSION_DENIED", suppression(true,false,false))
        assertEquals("CHANNEL_BLOCKED", suppression(true,true,true))
        assertEquals("DISABLED", suppression(false,true,false))
        assertNull(suppression(true,true,false))
        val r = Reminder(Kind.NUDGE)
        assertNotEquals(r.channel, r.copy(vibrate=false).channel)
    }
}
