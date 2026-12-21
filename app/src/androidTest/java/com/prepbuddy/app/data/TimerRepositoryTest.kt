package com.prepbuddy.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.data.TimerCommand.*
import com.prepbuddy.app.domain.*
import java.time.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.async
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TimerRepositoryTest {
    private lateinit var db: PrepDatabase
    private var time = Instant.parse("2026-12-19T23:59:30Z").toEpochMilli()
    private val clock = object : Clock() {
        override fun instant(): Instant = Instant.ofEpochMilli(time)
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = fixed(instant(), zone)
    }
    private var minimum = 1
    private fun open() = TimerRepository(db, clock, EventRepository(db.events(), clock)) { minimum }
    private lateinit var repo: TimerRepository
    private suspend fun act(command: TimerCommand, setup: TimerSetup? = null) =
        repo.apply(command, repo.snapshot.value?.state?.generation, setup)

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),
            PrepDatabase::class.java).build()
        repo = open()
        runBlocking { act(RECONCILE) }
    }

    @After fun close() = db.close()

    @Test fun duplicateWidgetStartsAndStopsSaveOneSessionAndRespectTheMinimum() = runBlocking {
        val id = db.study().insert(NodeRow(title = "Subject", position = 1))
        val setup = TimerSetup(nodeId = id)
        val first = repo.apply(START_WATCH, 0, setup)
        assertEquals(first, repo.apply(START_WATCH, 0, setup))
        time += 61000
        val end = repo.apply(STOP, first.state.generation)
        assertTrue(end.saved)
        assertEquals(end, repo.apply(STOP, first.state.generation))
        assertEquals(1, db.timer().group(requireNotNull(end.state.groupId)).size)
        val next = repo.apply(START_WATCH, end.state.generation, setup)
        assertEquals(id, next.state.setup.nodeId)
        assertEquals(TimerStatus.RUNNING, next.state.status)
        assertEquals(next, repo.apply(STOP, first.state.generation))
        time += 1000
        val short = repo.apply(STOP, next.state.generation)
        assertFalse(short.saved)
        assertEquals(TimerStatus.PAUSED, short.state.status)
        assertEquals(short, repo.apply(START_WATCH, short.state.generation, setup))
    }

    @Test fun racingOpenAndReceiverClaimOneAlertAndIgnoreStaleActions() = runBlocking {
        val posted = mutableListOf<Occurrence>()
        repo.onTransition = { _, due -> if (due != null) posted += due }
        val start = act(START, TimerSetup(TimerMode.COUNTDOWN, 120))
        val paused = repo.apply(PAUSE, start.state.generation)
        val live = repo.apply(RESUME, paused.state.generation)
        assertEquals(live, repo.apply(STOP, paused.state.generation))
        time += 2 * MINUTE_MS
        val item = requireNotNull(live.state.alarm())
        val receiver = async { repo.apply(RECONCILE, expected = item) }
        val open = async { repo.apply(RECONCILE) }
        assertEquals(receiver.await(), open.await())
        repo.apply(RECONCILE, expected = item)
        assertEquals(listOf(item), posted)
        assertEquals(1, db.timer().group(requireNotNull(live.state.groupId)).size)
    }

    @Test fun pauseResumeAcrossMidnightSavesTwoRowsWithoutDoubleCounting() = runBlocking {
        val node = db.study().insert(NodeRow(title = "Private name", position = 1))
        val initial = act(START, TimerSetup(nodeId = node))
        val id = requireNotNull(initial.state.groupId)
        time += 30_000
        assertEquals(30_000L, initial.todayMs(time - 1) + 1)
        val paused = act(PAUSE)
        assertEquals(0L, paused.todayMs(time))
        assertFalse(db.timer().group(id).single().saved)
        time += 30_000
        repo = open()
        assertEquals(TimerStatus.PAUSED, act(RECONCILE).state.status)
        val running = act(RESUME)
        time += 30_000
        assertEquals(30_000L, running.todayMs(time))
        val finished = act(STOP)
        assertTrue(finished.saved)
        assertEquals(MINUTE_MS, finished.groupMs)
        assertEquals(30_000L, finished.todayMs(time))
        val rows = db.timer().group(id)
        assertEquals(2, rows.size)
        assertTrue(rows.all { it.saved && it.nodeId == node && it.activeMs == 30_000L && it.source == "TIMER" })
        assertEquals(30_000L, rows.last().startAt - rows.first().endAt)
        assertEquals(TimerStatus.IDLE, act(ACKNOWLEDGE).state.status)
        assertEquals(30_000L, act(RECONCILE).closedTodayMs)
        val log = db.events().observe().first()
        assertTrue(log.none { it.toString().contains("Private name") || it.toString().contains(id) })
        assertEquals(listOf("RECONCILE", "TIMER_STARTED", "TIMER_PAUSED", "RECONCILE", "TIMER_RESUMED",
            "TIMER_STOPPED", "RECONCILE"), log.reversed().map { it.eventType })
    }

    @Test fun shortStopLeavesResumableDraftAndDiscardRemovesOnlyDrafts() = runBlocking {
        val start = act(START, TimerSetup())
        val id = requireNotNull(start.state.groupId)
        time += 59_999
        assertEquals(TimerStatus.PAUSED, act(STOP).state.status)
        assertFalse(db.timer().group(id).single().saved)
        act(RESUME)
        time++
        assertTrue(act(STOP).saved)
        act(ACKNOWLEDGE)
        minimum = 2
        val next = requireNotNull(act(START, TimerSetup()).state.groupId)
        time += MINUTE_MS
        assertFalse(act(STOP).saved)
        assertEquals(TimerStatus.IDLE, act(DISCARD).state.status)
        assertTrue(db.timer().group(next).isEmpty())
        assertTrue(db.timer().group(id).all { it.saved })
        assertEquals("TIMER_DISCARDED", db.events().observe().first().first().eventType)
    }

    @Test fun reopenPastCountdownSavesPlannedEndOnceAndAcknowledgmentSurvivesRestart() = runBlocking {
        val start = act(START, TimerSetup(TimerMode.COUNTDOWN, 120))
        val id = requireNotNull(start.state.groupId)
        val expected = time + 2 * MINUTE_MS
        time += 60 * MINUTE_MS
        repo = open()
        val result = act(RECONCILE)
        assertEquals(TimerStatus.FINISHED, result.state.status)
        assertEquals(2 * MINUTE_MS, result.groupMs)
        assertEquals(90_000L, result.todayMs(time))
        assertTrue(result.saved)
        assertEquals("CORRECTED FINISHED", db.events().observe().first().first { it.eventType == "RECONCILE" }.reason)
        assertEquals(result, act(RECONCILE))
        assertEquals(result, repo.apply(DISCARD, start.state.generation))
        assertEquals(expected, db.timer().group(id).single().endAt)
        act(ACKNOWLEDGE)
        assertEquals(TimerStatus.IDLE, open().apply(RECONCILE).state.status)
    }

    @Test fun missedPomodoroBreaksNeverBecomeStudyTimeAndStaleTapCannotPauseNewPhase() = runBlocking {
        val setup = TimerSetup(TimerMode.POMODORO, pomodoro = Pomodoro(1, 1, 2, 4, true, 4))
        val timer = act(START, setup)
        val id = requireNotNull(timer.state.groupId)
        time += 5 * MINUTE_MS
        repo = open()
        val caught = repo.apply(PAUSE, timer.state.generation)
        assertEquals(setup, caught.state.setup)
        assertEquals(TimerStatus.RUNNING, caught.state.status)
        assertEquals(TimerPhase.SHORT_BREAK, caught.state.phase)
        assertEquals(3, caught.state.cycle)
        assertEquals(3 * MINUTE_MS, caught.groupMs)
        assertEquals(caught, act(RECONCILE))
        assertTrue(db.timer().group(id).none { it.saved })
        time += 10 * MINUTE_MS
        assertTrue(act(RECONCILE).saved)
        val rows = db.timer().group(id)
        assertEquals(listOf(1, 2, 3, 4), rows.map { it.cycle })
        assertTrue(rows.all { it.saved && it.phase == "FOCUS" && it.activeMs == MINUTE_MS })
    }

    @Test fun manualPhaseAndTooShortAutomaticFinishSurviveReopening() = runBlocking {
        act(START, TimerSetup(TimerMode.POMODORO))
        time += 100 * MINUTE_MS
        val ready = open().apply(RECONCILE)
        assertEquals(TimerStatus.WAITING_FOR_NEXT, ready.state.status)
        assertEquals(25 * MINUTE_MS, ready.groupMs)
        assertEquals(ready, act(RECONCILE))
        assertTrue(act(STOP).saved)
        act(ACKNOWLEDGE)
        minimum = 3
        act(START, TimerSetup(TimerMode.COUNTDOWN, 60))
        time += 2 * MINUTE_MS
        val short = act(RECONCILE)
        assertEquals(TimerStatus.FINISHED, short.state.status)
        assertFalse(short.saved)
        assertEquals(short, act(ACKNOWLEDGE))
        assertEquals(TimerStatus.IDLE, act(DISCARD).state.status)
    }
}
