package com.prepbuddy.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "checklists",
)
internal data class ChecklistRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val deletedAt: Long? = null,
)

@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = ChecklistRow::class,
            parentColumns = ["id"],
            childColumns = ["checklistId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["checklistId", "position"]),
    ],
)
internal data class ChecklistItemRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val checklistId: Long,
    val position: Int,
    val title: String,
    val checked: Boolean,
)

@Entity(
    tableName = "checklist_runs",
    foreignKeys = [
        ForeignKey(
            entity = ChecklistRow::class,
            parentColumns = ["id"],
            childColumns = ["checklistId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["checklistId", "completedAt"]),
    ],
)
internal data class ChecklistRunRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val checklistId: Long,
    val completedAt: Long,
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = ChecklistRow::class,
            parentColumns = ["id"],
            childColumns = ["checklistId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["nodeId"]),
        Index(value = ["checklistId"]),
        Index(value = ["status", "dueDate"]),
        Index(value = ["rule", "startDate"]),
        Index(value = ["completedAt"]),
    ],
)
internal data class TaskRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String,
    val priority: String,
    val dueDate: String? = null,
    val dueMinute: Int? = null,
    val status: String,
    val completedAt: Long? = null,
    val nodeId: Long? = null,
    val checklistId: Long? = null,
    val rule: String,
    val startDate: String? = null,
    val endDate: String? = null,
    val weekdayMask: Int? = null,
    val everyNDays: Int? = null,
    val deletedAt: Long? = null,
)

@Entity(
    tableName = "task_completions",
    primaryKeys = ["taskId", "localDate"],
    foreignKeys = [
        ForeignKey(
            entity = TaskRow::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["localDate"]),
        Index(value = ["completedAt"]),
    ],
)
internal data class TaskCompletionRow(
    val taskId: Long,
    val localDate: String,
    val completedAt: Long,
)

@Entity(
    tableName = "revision_items",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["nextDueDate"]),
    ],
)
internal data class RevisionItemRow(
    @PrimaryKey val nodeId: Long,
    val step: Int,
    val nextDueDate: String,
    val lastRevisedAt: Long? = null,
    val lastConfidence: String? = null,
)

@Entity(
    tableName = "revision_log",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["nodeId", "revisedAt"]),
        Index(value = ["localDate"]),
    ],
)
internal data class RevisionLogRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nodeId: Long,
    val localDate: String,
    val revisedAt: Long,
    val rating: String,
    val stepBefore: Int,
    val stepAfter: Int,
)

@Entity(
    tableName = "timer_state",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["nodeId"]),
    ],
)
internal data class TimerStateRow(
    @PrimaryKey val id: Long = 1,
    val mode: String,
    val status: String,
    val groupId: String? = null,
    val runningSince: Long? = null,
    val accumulatedMs: Long,
    val nodeId: Long? = null,
    val phase: String? = null,
    val cycle: Int,
    val plannedEnd: Long? = null,
    val durationMs: Long? = null,
    val focusMs: Long? = null,
    val shortBreakMs: Long? = null,
    val longBreakMs: Long? = null,
    val longEvery: Int? = null,
    val autoStart: Boolean,
    val targetCycles: Int? = null,
    val generation: Long,
)

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["nodeId", "startAt"]),
        Index(value = ["groupId", "startAt"]),
        Index(value = ["saved", "startAt", "endAt"]),
    ],
)
internal data class SessionRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: String,
    val startAt: Long,
    val endAt: Long,
    val activeMs: Long,
    val mode: String,
    val nodeId: Long? = null,
    val note: String? = null,
    val source: String,
    val phase: String? = null,
    val cycle: Int? = null,
    val saved: Boolean,
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["nodeId"]),
        Index(value = ["kind", "enabled"]),
    ],
)
internal data class ReminderRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val enabled: Boolean,
    val label: String,
    val nodeId: Long? = null,
    val minuteOfDay: Int? = null,
    val weekdayMask: Int? = null,
    val soundKind: String,
    val soundUri: String? = null,
    val vibrate: Boolean,
    val vibrationPattern: String,
    val channelVersion: Int,
)

@Entity(
    tableName = "rest_days",
)
internal data class RestDayRow(
    @PrimaryKey val localDate: String,
)
