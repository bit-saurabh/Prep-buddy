package com.prepbuddy.app.domain

import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.*

class TimerTest {
    private var now = 0L
    private fun start(mode: TimerMode, options: Pomodoro = Pomodoro()) =
        TimerState().start(TimerSetup(mode, countdownSeconds = 120, pomodoro = options), "group", now)

    @Test fun stopwatchClosesOnlyActiveSlicesAndClampsRollback() {
        val timer = start(TimerMode.STOPWATCH)
        now = 23_000
        val pause = timer.pause(now)
        assertEquals(listOf(FocusInterval(0, now, null, null)), pause.closed)
        now += 30_000
        assertEquals(23_000, pause.state.elapsed(now))
        val resumed = pause.state.resume(now)
        assertEquals(23_000, resumed.elapsed(now - 20_000))
        assertNull(resumed.openFocus(now - 1))
        now += 42_000
        val stop = resumed.finish(now)
        assertEquals(65_000, stop.state.elapsed(now + 500))
        assertEquals(FocusInterval(53_000, now, null, null), stop.closed.single())
        assertEquals(TimerStatus.IDLE, stop.state.reset().status)
    }

    @Test fun pausedCountdownExpiresAtAdjustedPlanExactlyOnce() {
        val timer = start(TimerMode.COUNTDOWN)
        assertEquals(0, timer.elapsed(-1))
        now += 15_000
        val paused = timer.pause(now).state
        now += 200_000
        assertEquals(TimerChange(paused), reconcile(paused, now))
        val resumed = paused.resume(now)
        val planned = now + 105_000
        assertEquals(planned, resumed.plannedEnd)
        now += 500_000
        val missed = reconcile(resumed, now)
        assertEquals(reconcile(resumed, planned), missed)
        assertEquals(planned, missed.closed.single().end)
        assertEquals(TimerStatus.FINISHED, missed.state.status)
        assertEquals(120_000, missed.state.elapsed(now))
        assertEquals(TimerChange(missed.state), reconcile(missed.state, now))
    }

    @Test fun manualTransitionsWaitForUserAtBothBoundaries() {
        val timer = start(TimerMode.POMODORO)
        now += 90 * MINUTE_MS
        val waiting = reconcile(timer, now)
        assertEquals(25 * MINUTE_MS, waiting.closed.single().end)
        assertEquals(TimerStatus.WAITING_FOR_NEXT, waiting.state.status)
        assertEquals(TimerPhase.SHORT_BREAK, waiting.state.phase)
        assertEquals(TimerChange(waiting.state), reconcile(waiting.state, now))
        val rest = waiting.state.resume(now)
        now += 5 * MINUTE_MS
        val next = reconcile(rest, now)
        assertTrue(next.closed.isEmpty())
        assertEquals(TimerPhase.FOCUS, next.state.phase)
        assertEquals(2, next.state.cycle)
        assertNull(next.state.plannedEnd)
        assertEquals(0, next.state.resume(now).elapsed(now))
    }

    @Test fun manyMissedBoundariesPreservePlannedStartsAndLongBreak() {
        val timer = start(TimerMode.POMODORO, Pomodoro(autoStart = true))
        now = 120 * MINUTE_MS
        val result = reconcile(timer, now)
        assertEquals(TimerPhase.LONG_BREAK, result.state.phase)
        assertEquals(130 * MINUTE_MS, result.state.plannedEnd)
        assertEquals(5 * MINUTE_MS, result.state.elapsed(now))
        assertEquals((1..4).toList(), result.closed.map { it.cycle })
        assertEquals(100 * MINUTE_MS, result.closed.sumOf { it.end - it.start })
        assertEquals(TimerChange(result.state), reconcile(result.state, now))
        assertNull(result.state.openFocus(now))
    }

    @Test fun customTargetFinishesAfterFocusWithoutOneMoreBreak() {
        val timer = start(TimerMode.POMODORO, Pomodoro(1, 2, 3, 2, true, 3))
        now = 100 * MINUTE_MS
        val change = reconcile(timer, now)
        assertEquals(TimerStatus.FINISHED, change.state.status)
        assertEquals(listOf(0L, 3L, 7L), change.closed.map { it.start / MINUTE_MS })
        assertEquals(8 * MINUTE_MS, change.state.plannedEnd)
        assertEquals(TimerChange(change.state), reconcile(change.state, now))
    }

    @Test fun midnightIsExclusiveAndLocalDaysCanHave23Or25Hours() {
        val zone = ZoneId.of("America/New_York")
        fun at(day: LocalDate) = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val spring = LocalDate.parse("2026-03-08")
        val fall = LocalDate.parse("2026-11-01")
        val hour = 60 * MINUTE_MS
        assertEquals(mapOf(spring.minusDays(1) to hour, spring to 23 * hour, spring.plusDays(1) to 2 * hour),
            splitByDay(at(spring) - hour, at(spring.plusDays(1)) + 2 * hour, zone))
        assertEquals(mapOf(fall to 25 * hour), splitByDay(at(fall), at(fall.plusDays(1)), zone))
        assertTrue(splitByDay(at(fall), at(fall), zone).isEmpty())
        assertEquals(mapOf(spring.minusDays(1) to 10 * MINUTE_MS),
            splitByDay(at(spring) - 10 * MINUTE_MS, at(spring), zone))
    }
}
