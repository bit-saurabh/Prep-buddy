package com.prepbuddy.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.domain.*
import java.time.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionDatabaseTest {
    private lateinit var db: PrepDatabase
    private val clock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC)
    private val day = LocalDate.now(clock)
    private val midnight = day.atStartOfDay(clock.zone).toInstant().toEpochMilli()
    private lateinit var repo: SessionRepository
    private lateinit var timer: TimerRepository

    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),
            PrepDatabase::class.java).build()
        timer = TimerRepository(db, clock, EventRepository(db.events(), clock))
        repo = SessionRepository(db, clock, timer = timer)
    }

    @After fun close() = db.close()

    private suspend fun groups() = repo.history(repo.window(30)).first().summary.days
        .flatMap { day -> day.entries.map { it.group } }.distinctBy { it.id }

    private suspend fun rejected(block: suspend () -> Unit) =
        (runCatching { block() }.exceptionOrNull() as SessionRejected).issue

    @Test fun overnightManualEditUndoAndEventsKeepTodayAndFiltersCurrent() = runBlocking {
        val node = db.study().insert(NodeRow(title = "Private subject", position = 0))
        val draft = SessionDraft(midnight - 10 * MINUTE_MS, midnight + 10 * MINUTE_MS, node, "Private note")
        repo.save(draft)
        val month = repo.window(30)
        val summary = repo.history(month, SubjectFilter(node)).first().summary
        assertEquals(mapOf(day.minusDays(1) to 10 * MINUTE_MS, day to 10 * MINUTE_MS), summary.byDate)
        assertEquals(10 * MINUTE_MS, timer.snapshot.value!!.todayMs(clock.millis()))
        val original = groups().single()
        assertEquals(SessionSource.MANUAL, original.first.source)
        repo.save(draft.copy(startAt = midnight + 5 * MINUTE_MS, nodeId = null, note = "Changed"), original)
        assertTrue(repo.history(month, SubjectFilter(node)).first().summary.days.isEmpty())
        val edited = repo.history(month, SubjectFilter(null)).first().summary
        assertEquals(mapOf(day to 5 * MINUTE_MS), edited.byDate)
        assertEquals(5 * MINUTE_MS, timer.snapshot.value!!.closedTodayMs)
        val group = groups().single()
        assertEquals("Changed", group.first.note)
        assertEquals(SessionIssue.Stale, rejected { repo.delete(original) })
        val deleted = repo.delete(group)
        assertEquals(0L, timer.snapshot.value!!.closedTodayMs)
        assertTrue(groups().isEmpty())
        repo.undo(deleted)
        assertEquals(group, groups().single())
        assertEquals(5 * MINUTE_MS, timer.snapshot.value!!.closedTodayMs)
        repo.delete(group)
        val events = db.events().observe().first().reversed()
        assertEquals(listOf("SESSION_ADDED", "SESSION_EDITED", "SESSION_DELETED", "SESSION_ADDED", "SESSION_DELETED"),
            events.map { it.eventType })
        assertTrue(events.all { it.reason == null && it.detail == null && it.alarmKind == null })
        val report = diagnosticReport("0.5.1", 10, SystemStatus(), EventRepository(db.events(), clock).events.first())
        assertTrue("SESSION_EDITED" in report && "Private" !in report && "Changed" !in report)
    }

    @Test fun multiIntervalTimerEditAndDeletePreserveIdsAndPauseGaps() = runBlocking {
        val subject = db.study().insert(NodeRow(title = "OS", position = 0))
        val row = SessionRow(groupId = "group", startAt = midnight, endAt = midnight + MINUTE_MS,
            activeMs = MINUTE_MS, mode = "POMODORO", source = "TIMER", saved = true, phase = "FOCUS", cycle = 1)
        val later = row.copy(startAt = midnight + 2 * MINUTE_MS, endAt = midnight + 3 * MINUTE_MS, cycle = 2)
        db.timer().insert(listOf(row, later))
        val old = groups().single()
        val draft = SessionDraft(old.startAt, old.endAt, subject, "Exam")
        assertEquals(SessionIssue.FixedIntervals, rejected { repo.save(draft.copy(startAt = midnight + 1), old) })
        repo.save(draft, old)
        val group = groups().single()
        val saved = db.timer().group(group.id)
        assertTrue(saved.all { it.nodeId == subject && it.note == "Exam" })
        assertEquals(listOf(1, 2), saved.map { it.cycle })
        repo.save(SessionDraft(row.endAt, later.startAt))
        val undo = repo.delete(group)
        assertEquals(MINUTE_MS, groups().single().activeMs)
        repo.undo(undo)
        assertEquals(saved, db.timer().group(group.id))
        assertEquals(3 * MINUTE_MS, timer.snapshot.value!!.closedTodayMs)
    }

    @Test fun singleTimerEditUpdatesFinishedAndDeletionCannotLeaveABrokenCard() = runBlocking {
        val start = midnight + MINUTE_MS
        val timerState = TimerState().start(TimerSetup(TimerMode.COUNTDOWN, 120), "timer", start)
        db.timer().put(timerState.row())
        timer.apply(TimerCommand.RECONCILE)
        val original = groups().single()
        repo.save(SessionDraft(start, start + MINUTE_MS, note = "Shorter"), original)
        val updated = groups().single()
        assertEquals(SessionSource.TIMER, updated.first.source)
        assertEquals(MINUTE_MS, timer.snapshot.value!!.groupMs)
        val deleted = repo.delete(updated)
        assertEquals(TimerStatus.IDLE, timer.snapshot.value!!.state.status)
        repo.save(SessionDraft(start, start + MINUTE_MS))
        assertTrue(rejected { repo.undo(deleted) } is SessionIssue.Overlap)
        assertEquals(1, groups().size)
    }

    @Test fun clashesIncludeClosedDraftsAndOpenFocusButAllowAnAdjacentSession() = runBlocking {
        val first = midnight + 20 * MINUTE_MS
        val state = TimerState().start(TimerSetup(), "running", first)
        db.timer().put(state.row())
        val draft = SessionDraft(first, first + MINUTE_MS)
        assertTrue(rejected { repo.save(draft) } is SessionIssue.Overlap)
        timer.apply(TimerCommand.PAUSE, state.generation)
        assertTrue(rejected { repo.save(draft) } is SessionIssue.Overlap)
        repo.save(SessionDraft(midnight, first))
        val issue = rejected { repo.save(SessionDraft(midnight, midnight + MINUTE_MS)) }
        assertEquals(groups().single().first, (issue as SessionIssue.Overlap).clash)
        assertEquals(1, groups().size)
    }

    @Test fun savedGroupKeepsEarlierIntervalsWhileTotalsStayInsideWindow() = runBlocking {
        val root = db.study().insert(NodeRow(title = "DSA", position = 0))
        val topic = db.study().insert(NodeRow(title = "Arrays", position = 0, parentId = root))
        val month = repo.window(30)
        assertEquals(day.minusDays(29), month.from)
        assertTrue(repo.history(month).first().summary.days.isEmpty())
        val row = SessionRow(groupId = "a", startAt = midnight - MINUTE_MS, endAt = midnight + MINUTE_MS,
            activeMs = 2 * MINUTE_MS, mode = "STOPWATCH", source = "TIMER", nodeId = topic, saved = true)
        db.timer().insert(listOf(row, row.copy(startAt = month.start - 2 * MINUTE_MS, endAt = month.start),
            row.copy(groupId = "draft", saved = false)))
        val first = repo.history(month, SubjectFilter(root)).first()
        assertTrue(first.hasEarlier)
        assertEquals(2 * MINUTE_MS, first.summary.totalMs)
        assertEquals(4 * MINUTE_MS, first.summary.days.first().entries.single().group.activeMs)
        assertEquals("DSA › Arrays", first.summary.paths[topic])
        val earlier = repo.history(repo.window(60)).first()
        assertFalse(earlier.hasEarlier)
        assertEquals(4 * MINUTE_MS, earlier.summary.totalMs)
        val timer = TimerRepository(db, clock, EventRepository(db.events(), clock))
        assertEquals(first.summary.byDate[day], timer.apply(TimerCommand.RECONCILE).todayMs(clock.millis()))
    }
}
