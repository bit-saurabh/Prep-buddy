package com.prepbuddy.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.domain.StudyStatus
import com.prepbuddy.app.domain.StudyEdit
import com.prepbuddy.app.domain.NoteBlock
import org.junit.Assert.assertTrue
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeedDatabaseTest {
    @Test fun everyShippedTopicHasItsOwnNotesWithoutWritingToRoom() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        try {
            val seed = SeedRepository(db, context.assets, Clock.systemUTC())
            seed.sync(firstLaunch = true)
            val before = db.study().snapshot()
            val keys = before.map { it.node }.filter { it.parentId != null }.map { it.seedKey }
            val notes = keys.map { seed.notesFor(it) }
            assertEquals(133, notes.size)
            assertEquals(133, notes.distinct().size)
            assertTrue(notes.all { it.first() is NoteBlock.Paragraph })
            val tables = notes.flatten().filterIsInstance<NoteBlock.Table>()
            // Additional traces and examples must leave the original recall and practice tables intact.
            val recall = tables.filter { it.headers.first() == "Interview question" }
            val practice = tables.filter { it.headers.first() == "Practice" }
            assertEquals(133, recall.count { it.headers.size == 2 })
            assertEquals(28, practice.count { it.headers.size == 3 })
            assertTrue((recall + practice).all { it.rows.size == 5 })
            assertTrue(tables.all { t -> t.headers.size in 1..4 && t.rows.all { it.size == t.headers.size } })
            val snippets = notes.flatten().filterIsInstance<NoteBlock.Code>()
            assertTrue(snippets.count { it.language == "python" } >= 121)
            assertTrue(snippets.count { it.language == "javascript" } >= 7)
            assertTrue(notes.flatten().filterIsInstance<NoteBlock.Quote>().size >= 5)
            val arrays = seed.notesFor("dsa-patterns/arrays")
            assertTrue(arrays.filterIsInstance<NoteBlock.Code>().any { it.text.startsWith("def best_sum(a):") })
            assertEquals("First Missing Positive", (arrays.last() as NoteBlock.Table).rows.last().first())
            assertTrue(seed.notesFor(null).isEmpty())
            assertTrue(seed.notesFor("removed/key").isEmpty())
            assertEquals(before, db.study().snapshot())
        } finally {
            db.close()
        }
    }

    @Test fun editsAndBulkUndoRestoreExactRows() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        try {
            val repo = StudyRepository(db, Clock.systemUTC())
            SeedRepository(db, context.assets, Clock.systemUTC()).sync()
            val subject = repo.tree.first().subjects.first()
            val arrays = subject.children.single { it.node.title == "Arrays" }.node.id
            repo.edit(StudyEdit.SetStatus(arrays, StudyStatus.IN_PROGRESS))
            val before = db.study().snapshot()
            val undo = repo.edit(StudyEdit.SetStatus(subject.node.id, StudyStatus.DONE, true))
            assertEquals(28, repo.tree.first().overall.done)
            repo.undo(requireNotNull(undo))
            assertEquals(before, db.study().snapshot())
            val deletion = repo.edit(StudyEdit.Delete(subject.node.id))
            assertEquals(105, repo.tree.first().overall.total)
            repo.undo(requireNotNull(deletion))
            assertEquals(before, db.study().snapshot())
        } finally {
            db.close()
        }
    }

    @Test fun realAssetsAreIdempotentAndSurviveDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = "seed-test-${UUID.randomUUID()}.db"
        fun open() = Room.databaseBuilder(context, PrepDatabase::class.java, file).build()
        fun importer(db: PrepDatabase) = SeedRepository(db, context.assets, Clock.systemUTC())
        suspend fun withDatabase(block: suspend (PrepDatabase) -> Unit) {
            val db = open()
            try {
                block(db)
            } finally {
                db.close()
            }
        }
        try {
            withDatabase { db ->
                val seed = importer(db)
                seed.sync(firstLaunch = true)
                val dao = db.study()
                assertNotNull(dao.seedState())
                val initial = dao.snapshot()
                val subjects = initial.filter { it.node.parentId == null }
                assertEquals(8, subjects.size)
                assertEquals(141, initial.size)
                assertEquals(listOf(28,13,14,13,16,17,17,15), subjects.map { subject ->
                    initial.count { it.node.parentId == subject.node.id }
                })
                assertEquals("DSA patterns", subjects.first().node.title)
                assertEquals("Aptitude and communication", subjects.last().node.title)
                seed.sync()
                assertEquals(initial, dao.snapshot())
                val arrays = initial.single { it.node.seedKey == "dsa-patterns/arrays" }.node
                dao.saveLeaves(listOf(LeafRow(arrays.id, StudyStatus.DONE, 88, 77)))
                dao.update(listOf(arrays.copy(titleOverride = "Edited", position = 99)))
                dao.insert(NodeRow(title = "Mine", position = 100))
            }
            withDatabase { db ->
                importer(db).sync(firstLaunch = true)
                importer(db).sync()
                val rows = db.study().snapshot()
                assertEquals(142, rows.size)
                assertEquals(1, rows.count { it.node.title == "Mine" })
                val arrays = rows.single { it.node.titleOverride == "Edited" }
                assertEquals(99, arrays.node.position)
                val notes = importer(db).notesFor(arrays.node.seedKey)
                assertEquals("First Missing Positive", (notes.last() as NoteBlock.Table).rows.last().first())
                assertEquals(LeafRow(arrays.node.id, StudyStatus.DONE, 88, 77), arrays.leaf)
            }
        } finally {
            context.deleteDatabase(file)
        }
    }
}
