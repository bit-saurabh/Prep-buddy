package com.prepbuddy.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.PrepBuddyApplication
import com.prepbuddy.app.domain.*
import java.time.*
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RevisionDatabaseTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-31T20:00:00Z"), ZoneId.of("Asia/Kolkata"))
    private val today = LocalDate.of(2027, 1, 1)
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun upgradeBackfillIsDurableAndDoesNotChangeProgress() = runBlocking {
        val file = "revision-${UUID.randomUUID()}.db"
        suspend fun open(block: suspend (PrepDatabase, RevisionRepository) -> Unit) {
            val db = Room.databaseBuilder(context, PrepDatabase::class.java, file).build()
            try { block(db, RevisionRepository(db, clock)) } finally { db.close() }
        }
        try {
            var id = 0L
            open { db, _ ->
                SeedRepository(db, context.assets, clock).sync()
                id = db.study().snapshot().single { it.node.title == "Arrays" }.node.id
                db.study().saveLeaves(listOf(LeafRow(id, StudyStatus.DONE, 77, 66)))
                assertNull(db.revisions().marker())
            }
            open { db, repo ->
                val before = db.study().snapshot()
                val seed = db.study().seedState()
                repo.backfill()
                repo.backfill()
                assertEquals(before, db.study().snapshot())
                assertEquals(seed, db.study().seedState())
                assertEquals(clock.millis(), db.revisions().marker()!!.importedAt)
                assertEquals(1, db.revisions().logs().size)
                val arrays = repo.items.first().getValue(id)
                assertEquals(Revision(id, today), arrays)
                repo.review(arrays)
                repo.review(arrays, Rating.EASY)
                assertEquals(today.plusDays(3), repo.items.first().getValue(id).due)
                val log = repo.history.first().single()
                assertEquals(Rating.MEDIUM, log.rating)
                assertEquals(0, log.before)
                assertEquals(1, log.after)
                assertEquals(today, log.date)
                repo.setEnrolled(id, false)
            }
            open { db, repo ->
                SeedRepository(db, context.assets, clock).sync()
                repo.backfill()
                assertNotNull(db.revisions().marker())
                assertTrue(repo.items.first().isEmpty())
                val study = StudyRepository(db, clock)
                study.edit(StudyEdit.SetStatus(id, StudyStatus.IN_PROGRESS))
                study.edit(StudyEdit.SetStatus(id, StudyStatus.DONE))
                assertTrue(repo.items.first().isEmpty())
                assertEquals(1, repo.history.first().size)
            }
        } finally { context.deleteDatabase(file) }
    }

    @Test fun emptyMarkerPreventsLaterBackfillAndManualOptOutBeforeFirstDoneSticks() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        try {
            val repo = RevisionRepository(db, clock)
            repo.backfill()
            assertNotNull(db.revisions().marker())
            val id = db.study().insert(NodeRow(title = "A", position = 0))
            db.study().saveLeaves(listOf(LeafRow(id, StudyStatus.DONE, 1, 1)))
            repo.backfill()
            assertTrue(repo.items.first().isEmpty())
            val new = db.study().insert(NodeRow(title = "B", position = 1))
            repo.setEnrolled(new, true)
            assertEquals(enrol(new, today), repo.items.first()[new])
            repo.setEnrolled(new, false)
            StudyRepository(db, clock).edit(StudyEdit.SetStatus(new, StudyStatus.DONE))
            assertTrue(repo.items.first().isEmpty())
        } finally { db.close() }
    }

    @Test fun autoEnrolPreferenceAffectsFirstDoneOnly() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        val settings = (context as PrepBuddyApplication).container.settings
        val original = settings.autoEnrol.first()
        try {
            settings.setAutoEnrol(false)
            val repo = RevisionRepository(db, clock) { settings.autoEnrol.first() }
            val study = StudyRepository(db, clock, repo)
            val a = db.study().insert(NodeRow(title = "A", position = 0))
            val b = db.study().insert(NodeRow(title = "B", position = 1))
            study.edit(StudyEdit.SetStatus(a, StudyStatus.DONE))
            assertTrue(repo.items.first().isEmpty())
            repo.setEnrolled(a, true)
            assertEquals(enrol(a, today), repo.items.first()[a])
            settings.setAutoEnrol(true)
            study.edit(StudyEdit.SetStatus(b, StudyStatus.DONE))
            assertEquals(enrol(b, today), repo.items.first()[b])
            settings.setAutoEnrol(false)
            assertEquals(2, repo.items.first().size)
        } finally {
            settings.setAutoEnrol(original)
            db.close()
        }
    }

    @Test fun bulkUndoRemovesOnlyItsOwnSchedulesAndLogSegments() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        try {
            val repo = RevisionRepository(db, clock)
            val study = StudyRepository(db, clock)
            SeedRepository(db, context.assets, clock).sync()
            repo.backfill()
            val subject = study.tree.first().subjects.first()
            val (a, b, c, d) = subject.leaves()
            study.edit(StudyEdit.SetStatus(a, StudyStatus.DONE))
            repo.setEnrolled(b, true)
            repo.setEnrolled(c, true)
            repo.setEnrolled(c, false)
            val before = repo.items.first()
            val logs = db.revisions().logs()
            val progress = db.study().snapshot()
            val undo = study.edit(StudyEdit.SetStatus(subject.node.id, StudyStatus.DONE, true))!!
            assertEquals(25, undo.additions.size)
            assertEquals(27, repo.items.first().size)
            assertEquals(enrol(d, today), repo.items.first()[d])
            val tomorrow = RevisionRepository(db, Clock.offset(clock, Duration.ofDays(1)))
            tomorrow.review(repo.items.first().getValue(d), Rating.HARD)
            assertEquals(1, repo.history.first().size)
            study.undo(undo)
            assertEquals(before, repo.items.first())
            assertEquals(logs, db.revisions().logs())
            assertEquals(progress, db.study().snapshot())

            val again = study.edit(StudyEdit.SetStatus(subject.node.id, StudyStatus.DONE, true))!!
            repo.setEnrolled(d, false)
            repo.setEnrolled(d, true)
            study.undo(again)
            assertEquals(before + (d to enrol(d, today)), repo.items.first())
            assertEquals(logs.size + 1, db.revisions().logs().size)
            study.edit(StudyEdit.Add(d, "Child"))
            assertNull(db.revisions().get(d))
        } finally { db.close() }
    }
}
