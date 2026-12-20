package com.prepbuddy.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import java.time.Clock
import com.prepbuddy.app.domain.DiagnosticEvent
import com.prepbuddy.app.domain.EVENT_LIMIT
import com.prepbuddy.app.domain.recentEvents
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class EventDao {
    @Query("SELECT * FROM event_log ORDER BY id DESC")
    abstract fun observe(): Flow<List<EventRow>>

    @Insert
    protected abstract suspend fun insert(row: EventRow)

    // Insertion order survives time changes and multiple events in the same millisecond.
    @Query("DELETE FROM event_log WHERE id NOT IN (SELECT id FROM event_log ORDER BY id DESC LIMIT $EVENT_LIMIT)")
    protected abstract suspend fun prune()

    @Transaction
    open suspend fun append(row: EventRow) {
        insert(row)
        prune()
    }
}

internal class EventRepository(private val dao: EventDao, private val clock: Clock) {
    val events = dao.observe().map { rows ->
        recentEvents(rows.map { DiagnosticEvent(it.id, it.occurredAt, it.eventType, it.alarmKind, it.dueAt, it.reason) })
    }

    suspend fun record(
        type: String,
        alarmKind: String? = null,
        dueAt: Long? = null,
        reason: String? = null,
        detail: String? = null,
    ) {
        require(type.isNotBlank())
        dao.append(EventRow(0, clock.millis(), type, alarmKind, dueAt, reason, detail))
    }
}
