package com.prepbuddy.app.data

import androidx.room.withTransaction
import com.prepbuddy.app.domain.*
import java.time.*
import kotlinx.coroutines.flow.map

internal data class TaskBook(val tasks: List<Task>, val ticks: Map<Long, Set<LocalDate>>)
internal class TaskChange(val message: String, val undo: suspend () -> Unit)

private fun TaskRow.model(): Task {
    val type = Repeat.valueOf(rule)
    return Task(
        title, id, notes, Priority.valueOf(priority), dueDate?.let(LocalDate::parse),
        dueMinute?.let { LocalTime.ofSecondOfDay(it * 60L) }, nodeId, checklistId,
        if (type == Repeat.NONE) null else Recurrence(
            type, LocalDate.parse(startDate), endDate?.let(LocalDate::parse),
            DayOfWeek.values().filter { (weekdayMask ?: 0) and (1 shl it.ordinal) != 0 }.toSet(),
            everyNDays ?: 1,
        ),
        completedAt,
    )
}

private fun Task.row() = TaskRow(
    id, title.trim(), notes, priority.name, due?.toString(), time?.toSecondOfDay()?.div(60),
    if (completedAt == null) "OPEN" else "DONE", completedAt, nodeId, checklistId,
    (recurrence?.rule ?: Repeat.NONE).name, recurrence?.start?.toString(), recurrence?.end?.toString(),
    recurrence?.takeIf { it.rule == Repeat.WEEKLY }?.weekdays?.sumOf { 1 shl it.ordinal },
    recurrence?.takeIf { it.rule == Repeat.EVERY_N_DAYS }?.period,
)

internal class TaskRepository(
    private val db: PrepDatabase,
    private val clock: Clock,
    private val zone: () -> ZoneId = { clock.zone },
) {
    private val dao = db.tasks()
    fun today(): LocalDate = clock.instant().atZone(zone()).toLocalDate()

    val book = dao.tasks().map { rows ->
        TaskBook(rows.map { it.task.model() }, rows.associate { row ->
            row.task.id to row.dates.mapTo(mutableSetOf()) { LocalDate.parse(it.localDate) }
        })
    }
    val lists = dao.lists().map { rows ->
        rows.map { row ->
            Checklist(row.list.id, row.list.name, row.items.sortedBy { it.position }.map {
                ChecklistItem(it.id, it.title, it.checked)
            })
        }
    }

    suspend fun save(task: Task, delete: Boolean = false): TaskChange? = db.withTransaction {
        if (task.id == 0L) {
            dao.insert(task.row())
            return@withTransaction null
        }
        val old = requireNotNull(dao.task(task.id))
        check(old.deletedAt == null)
        val updated = if (delete) old.copy(deletedAt = clock.millis()) else task.row()
        dao.update(updated)
        TaskChange(if (delete) "Task deleted" else "Task updated") {
            db.withTransaction {
                check(dao.task(old.id) == updated)
                dao.update(old)
            }
        }
    }

    suspend fun tick(entry: TaskEntry, checked: Boolean) = db.withTransaction {
        val row = requireNotNull(dao.task(entry.task.id))
        check(row.deletedAt == null)
        val now = clock.instant()
        if (!entry.occurrence) {
            check(row.rule == Repeat.NONE.name)
            if (checked != (row.completedAt != null)) dao.update(row.copy(
                status = if (checked) "DONE" else "OPEN",
                completedAt = if (checked) now.toEpochMilli() else null,
            ))
        } else {
            val date = requireNotNull(entry.date)
            if (checked) {
                check(date == now.atZone(zone()).toLocalDate() && row.model().recurrence?.fallsOn(date) == true)
                dao.complete(TaskCompletionRow(row.id, date.toString(), now.toEpochMilli()))
            } else dao.uncheck(row.id, date.toString())
        }
    }

    suspend fun create(name: String): Long {
        require(name.isNotBlank())
        return dao.insert(ChecklistRow(name = name.trim()))
    }

    suspend fun editList(id: Long, name: String?): TaskChange = db.withTransaction {
        val old = dao.checklist(id).list
        require(name == null || name.isNotBlank())
        val next = if (name == null) old.copy(deletedAt = clock.millis()) else old.copy(name = name.trim())
        dao.update(next)
        TaskChange(if (name == null) "Checklist deleted" else "Checklist renamed") {
            db.withTransaction {
                check(dao.checklist(id).list == next)
                dao.update(old)
            }
        }
    }

    suspend fun editItem(id: Long, itemId: Long?, title: String?): TaskChange? = db.withTransaction {
        val list = dao.checklist(id)
        check(list.list.deletedAt == null)
        require(title == null || title.isNotBlank())
        if (itemId == null) {
            val position = (list.items.maxOfOrNull { it.position } ?: -1) + 1
            dao.insert(ChecklistItemRow(0, id, position, requireNotNull(title).trim(), false))
            return@withTransaction null
        }
        val old = list.items.single { it.id == itemId }
        if (title == null) dao.delete(old) else dao.update(old.copy(title = title.trim()))
        TaskChange(if (title == null) "Item deleted" else "Item updated") {
            if (title == null) dao.insert(old) else dao.update(old)
        }
    }

    suspend fun tickItem(id: Long, itemId: Long, checked: Boolean) = db.withTransaction {
        dao.update(dao.checklist(id).items.single { it.id == itemId }.copy(checked = checked))
    }

    suspend fun reset(id: Long): TaskChange = db.withTransaction {
        val old = dao.checklist(id).items
        require(old.isNotEmpty())
        old.filter { it.checked }.forEach { dao.update(it.copy(checked = false)) }
        val run = dao.insert(ChecklistRunRow(0, id, clock.millis()))
        TaskChange("Run saved and ticks cleared") {
            db.withTransaction {
                dao.removeRun(run)
                old.forEach { dao.update(it) }
            }
        }
    }

    suspend fun copyToToday(id: Long): TaskChange = db.withTransaction {
        val list = dao.checklist(id)
        check(list.list.deletedAt == null && list.items.isNotEmpty())
        val day = today()
        val copies = list.items.sortedBy { it.position }.map {
            val row = Task(it.title, checklistId = id, due = day).row()
            row.copy(id = dao.insert(row))
        }
        TaskChange("Added ${copies.size} to today") {
            db.withTransaction {
                copies.forEach {
                    check(dao.task(it.id) == it)
                    dao.update(it.copy(deletedAt = clock.millis()))
                }
            }
        }
    }
}
