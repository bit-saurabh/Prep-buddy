package com.prepbuddy.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.domain.*
import java.time.*
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDatabaseTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-31T20:00:00Z"), ZoneId.of("Asia/Kolkata"))
    private val today = LocalDate.of(2027, 1, 1)

    @Test fun taskEditsAndDatedTicksSurviveReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = "tasks-${UUID.randomUUID()}.db"
        suspend fun open(block: suspend (TaskRepository) -> Unit) {
            val db = Room.databaseBuilder(context, PrepDatabase::class.java, file).build()
            try { block(TaskRepository(db, clock)) } finally { db.close() }
        }
        val task = Task("Read", notes = "First", time = LocalTime.NOON, priority = Priority.HIGH,
            recurrence = Recurrence(Repeat.WEEKLY, today, today.plusDays(7), setOf(DayOfWeek.FRIDAY)))
        try {
            open { repo ->
                repo.save(task)
                val saved = repo.book.first().tasks.single()
                assertEquals(task.copy(id = saved.id), saved)
                val entry = TaskEntry(saved, today, false, false)
                repo.tick(entry, true)
                repo.tick(entry, true)
                repo.save(saved.copy(title = "Edit"))!!.undo()
                repo.save(saved, delete = true)!!.also {
                    assertTrue(repo.book.first().tasks.isEmpty())
                    it.undo()
                }
            }
            open { repo ->
                val book = repo.book.first()
                val entry = taskList(book.tasks, book.ticks, today, TaskView.TODAY).single()
                assertEquals("Read", entry.task.title)
                assertTrue(entry.done)
                assertFalse(taskList(book.tasks, book.ticks, today.plusDays(7), TaskView.TODAY).single().done)
                repo.tick(entry, false)
                assertTrue(repo.book.first().ticks.values.single().isEmpty())
            }
        } finally { context.deleteDatabase(file) }
    }

    @Test fun resetRecordsOneRunAndCopiesAreIndependent() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        try {
            val repo = TaskRepository(db, clock)
            val id = repo.create("Prep")
            repo.editItem(id, null, "Pen")
            repo.editItem(id, null, "Paper")
            val first = repo.lists.first().single().items.first().id
            repo.tickItem(id, first, true)
            repo.reset(id).undo()
            assertTrue(repo.lists.first().single().items.first().checked)
            repo.reset(id)
            assertEquals(clock.millis(), db.tasks().runs(id).single().completedAt)
            assertTrue(repo.lists.first().single().items.none { it.checked })
            repo.copyToToday(id)
            repo.editItem(id, first, "Changed")
            repo.editItem(id, first, null)!!.undo()
            repo.editList(id, null).undo()
            assertEquals("Changed", repo.lists.first().single().items.first().title)
            val copies = repo.book.first().tasks
            assertEquals(listOf("Pen", "Paper"), copies.map { it.title })
            assertTrue(copies.all { it.due == today && it.checklistId == id && it.recurrence == null })
            val entry = taskList(copies, emptyMap(), today, TaskView.TODAY).first()
            repo.tick(entry, true)
            assertEquals(clock.millis(), repo.book.first().tasks.first().completedAt)
            repo.tick(entry, false)
            assertNull(repo.book.first().tasks.first().completedAt)
        } finally { db.close() }
    }
}
