package com.prepbuddy.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.prepbuddy.app.domain.StudyStatus

@Entity(
    tableName = "nodes",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["seedKey"], unique = true),
        Index(value = ["parentId", "position"]),
    ],
)
internal data class NodeRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long? = null,
    val title: String,
    val titleOverride: String? = null,
    val position: Int,
    val seedKey: String? = null,
    val archived: Boolean = false,
    val deletedAt: Long? = null,
)

@Entity(
    tableName = "leaf_progress",
    foreignKeys = [
        ForeignKey(
            entity = NodeRow::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["completedAt"]),
    ],
)
internal data class LeafRow(
    @PrimaryKey val nodeId: Long,
    val status: StudyStatus,
    val completedAt: Long? = null,
    val firstDoneAt: Long? = null,
)

@Entity(
    tableName = "seed_state",
)
internal data class SeedState(
    @PrimaryKey val id: Long = 1,
    val assetVersion: String,
    val importedAt: Long,
)

@Entity(
    tableName = "event_log",
)
internal data class EventRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val occurredAt: Long,
    val eventType: String,
    val alarmKind: String? = null,
    val dueAt: Long? = null,
    val reason: String? = null,
    val detail: String? = null,
)
