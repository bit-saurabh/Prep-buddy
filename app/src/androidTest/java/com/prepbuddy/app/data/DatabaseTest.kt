package com.prepbuddy.app.data

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.domain.StudyStatus
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private lateinit var db: PrepDatabase
    private val clock = Clock.fixed(Instant.ofEpochMilli(12345), ZoneOffset.UTC)

    @Before fun open() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
    }

    @After fun close() = db.close()

    @Test fun treeJoinAndConstraints() = runBlocking {
        val dao = db.study()
        val root = dao.insert(NodeRow(title = "Subject", seedKey = "subject", position = 0))
        val child = dao.insert(NodeRow(parentId = root, title = "Leaf", position = 1))
        dao.saveLeaves(listOf(LeafRow(child, StudyStatus.DONE, 15, 10)))
        val records = StudyRepository(db, clock).records.first()
        assertEquals(2, records.size)
        assertNull(records.first().state)
        assertEquals(root, records.last().node.parentId)
        assertEquals(15L, records.last().state?.completedAt)
        assertTrue(runCatching {
            dao.insert(NodeRow(title = "Duplicate", seedKey = "subject", position = 2))
        }.isFailure)
        assertTrue(runCatching {
            dao.insert(NodeRow(title = "Orphan", parentId = -1, position = 2))
        }.isFailure)
        assertEquals(2, dao.snapshot().size)
    }

    @Test fun automaticReadingIsGuardedAndUndoLeavesNoRevision() = runBlocking {
        val repo = StudyRepository(db, clock)
        val parent = db.study().insert(NodeRow(title = "Subject", position = 0))
        val child = db.study().insert(NodeRow(parentId = parent, title = "Custom", position = 0))
        val before = db.study().snapshot()
        assertNull(repo.markReading(parent))
        val undo = requireNotNull(repo.markReading(child))
        assertEquals(StudyStatus.IN_PROGRESS, repo.tree.first().overall.status)
        assertNull(repo.markReading(child))
        assertNull(db.revisions().get(child))
        repo.undo(undo)
        assertEquals(before, db.study().snapshot())
        db.study().saveLeaves(listOf(LeafRow(child, StudyStatus.DONE, 2, 1)))
        assertNull(repo.markReading(child))
        assertTrue(db.revisions().logs().isEmpty())
    }

    @Test fun failureRollsBackMarkerAndRows() = runBlocking {
        val dao = db.study()
        val result = runCatching {
            db.withTransaction {
                dao.setSeedState(SeedState(assetVersion = "bad", importedAt = 1))
                dao.insert(NodeRow(title = "Partial", position = 0))
                error("simulated failure")
            }
        }
        assertTrue(result.isFailure)
        assertNull(dao.seedState())
        assertTrue(dao.snapshot().isEmpty())
    }

    @Test fun newestTwoHundredByInsertionEvenAcrossClockRollback() = runBlocking {
        val repository = EventRepository(db.events(), clock)
        db.withTransaction {
            repeat(200) { repository.record("test", detail = it.toString()) }
            db.events().append(EventRow(occurredAt = 1, eventType = "earlier"))
        }
        assertEquals((201L downTo 2L).toList(), db.events().observe().first().map { it.id })
        val events = repository.events.first()
        assertEquals((201L downTo 2L).toList(), events.map { it.id })
        assertEquals(1L, events.first().occurredAt)
        assertEquals(12345L, events.last().occurredAt)
    }
}
