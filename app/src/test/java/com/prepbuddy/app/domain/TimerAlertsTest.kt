package com.prepbuddy.app.domain
import kotlin.test.*

class TimerAlertsTest {
    @Test fun shortStandardCopy() {
        val start = TimerState().start(TimerSetup(TimerMode.POMODORO,
            pomodoro = Pomodoro(autoStart = true, targetCycles = 4)), "x", 0)
        fun TimerState.show() = copyForDisplay(display(0)!!, "Arrays")
        assertEquals(TimerCopy("Focus - Arrays", "Cycle 1 of 4"), start.show())
        val pause = start.pause(60_000).state
        assertEquals("Paused · 24:00", pause.show().text)
        val rest = reconcile(start, 25 * MINUTE_MS).state
        assertEquals("Break", rest.show().title)
        assertEquals("Break started", rest.completionCopy().title)
        assertEquals("Start break", rest.copy(status = TimerStatus.WAITING_FOR_NEXT).completionCopy().text)
        assertEquals("Timer finished", start.finish(1000).state.completionCopy().title)
        val watch = TimerState().start(TimerSetup(), "w", 0)
        assertEquals(TimerCopy("Stopwatch", "Running"), watch.copyForDisplay(watch.display(0)!!, null))
    }

    @Test fun deadlinesAndStaticPause() {
        val start = TimerState().start(TimerSetup(TimerMode.COUNTDOWN, 120), "x", 0)
        assertEquals(120000L, start.alarm()?.due)
        assertTrue(start.display(0)!!.countdown)
        val paused = start.pause(30000).state
        assertNull(paused.alarm())
        assertEquals(RunningDisplay(null,true,90), paused.display(50000))
        val resumed = paused.resume(60000)
        assertEquals(150000L, resumed.alarm()?.due)
        assertNotEquals(start.alarm(), resumed.alarm())
        assertNull(resumed.finish(70000).state.display(80000))
        assertNull(resumed.reset().alarm())
    }
    @Test fun autoAndStopwatch() {
        val start = TimerState().start(TimerSetup(TimerMode.POMODORO, pomodoro = Pomodoro(autoStart = true)), "x", 0)
        val next = reconcile(start, 25*MINUTE_MS).state
        assertEquals(30*MINUTE_MS, next.alarm()?.due)
        val watch = TimerState().start(TimerSetup(),"x",100).pause(200).state.resume(400)
        assertEquals(300L, watch.display(500)?.base)
        assertNull(watch.alarm())
    }
}
