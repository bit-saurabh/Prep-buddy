package com.prepbuddy.app.data

import androidx.room.*
import com.prepbuddy.app.domain.*
import kotlinx.coroutines.flow.*

@Dao
internal interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY id") fun observe(): Flow<List<ReminderRow>>
    @Upsert suspend fun put(row: ReminderRow)
    @Query("DELETE FROM reminders WHERE id = :id") suspend fun delete(id: Long)
}

internal class ReminderRepository(private val dao: ReminderDao) {
    val reminders = dao.observe().map { rows -> rows.map {
        Reminder(Kind.valueOf(it.kind), it.id, it.enabled, it.label, it.minuteOfDay!!, it.weekdayMask ?: 127,
            it.nodeId, it.soundKind, it.soundUri, it.vibrate, it.channelVersion)
    } }
    suspend fun save(r: Reminder) {
        require(r.minute in 0..1439 && (r.once || r.weekdays in 1..127))
        dao.put(ReminderRow(r.id, r.kind.name, r.enabled, r.label.trim(), r.node, r.minute, r.weekdays,
            r.sound, r.uri, r.vibrate, "DEFAULT", r.version))
    }
    suspend fun delete(id: Long) = dao.delete(id)
}
