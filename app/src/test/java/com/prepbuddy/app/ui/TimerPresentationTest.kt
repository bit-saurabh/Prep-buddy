package com.prepbuddy.app.ui

import kotlin.test.*

class TimerPresentationTest {
    @Test fun stopwatchTruncatesAndCountdownRoundsUpUntilTheBoundary() {
        assertEquals("00:00", timerDigits(0))
        assertEquals("00:00", timerDigits(999))
        assertEquals("00:01", timerDigits(1, roundUp = true))
        assertEquals("25:00", timerDigits(25 * 60_000 - 233, roundUp = true))
        assertEquals("00:00", timerDigits(0, roundUp = true))
        assertEquals("01:01:01", timerDigits(3_661_000))
        assertEquals("123:00:00", timerDigits(123L * 3_600_000))
    }
}
