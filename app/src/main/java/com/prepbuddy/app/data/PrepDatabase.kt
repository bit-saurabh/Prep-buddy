package com.prepbuddy.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        NodeRow::class,
        LeafRow::class,
        SeedState::class,
        ChecklistRow::class,
        ChecklistItemRow::class,
        ChecklistRunRow::class,
        TaskRow::class,
        TaskCompletionRow::class,
        RevisionItemRow::class,
        RevisionLogRow::class,
        TimerStateRow::class,
        SessionRow::class,
        ReminderRow::class,
        RestDayRow::class,
        EventRow::class,
    ],
    version = 1,
    exportSchema = true,
)
internal abstract class PrepDatabase : RoomDatabase() {
    abstract fun study(): StudyDao
    abstract fun tasks(): TaskDao
    abstract fun revisions(): RevisionDao
    abstract fun events(): EventDao
    abstract fun timer(): TimerDao
    abstract fun sessions(): SessionDao
    abstract fun rest(): RestDao
    abstract fun reminders(): ReminderDao
}
