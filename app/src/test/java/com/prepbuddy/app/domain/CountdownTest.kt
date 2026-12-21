package com.prepbuddy.app.domain

import kotlin.test.*

class CountdownTest {
    @Test fun wheelBoundsAndConversion() {
        for (total in 0..Countdown.MAX) assertEquals(total, Countdown.from(total).total)
        assertEquals(Countdown(23, 59, 59), Countdown.from(86_399))
        assertFalse(Countdown.from(0).canStart)
        assertTrue(Countdown.from(1).canStart)
        assertFails { Countdown(24, 0, 0) }
        assertFails { Countdown(1, 60, 0) }
        assertFails { Countdown(1, 0, -1) }
        assertFails { Countdown.from(86_400) }
        assertFails { TimerSetup(TimerMode.COUNTDOWN, 0) }
    }

    @Test fun restoreAndStart() {
        assertEquals(1500, Countdown.restore(null))
        assertEquals(1500, Countdown.restore(0))
        assertEquals(1500, Countdown.restore(86400))
        assertEquals(2700, Countdown.restore(null, 45))
        assertEquals(37, Countdown.restore(37, 45))
        assertEquals(37001L, TimerState().start(TimerSetup(TimerMode.COUNTDOWN, 37), "a", 1).plannedEnd)
    }
}
