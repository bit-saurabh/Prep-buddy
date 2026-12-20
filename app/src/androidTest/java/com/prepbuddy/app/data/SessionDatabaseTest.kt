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

    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),
            PrepDatabase::class.java).build()
        repo = SessionRepository(db, clock)
    }

    @After fun close() = db.close()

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
