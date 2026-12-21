package com.prepbuddy.app.domain
import kotlin.test.*

class TimerAlertsTest {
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
