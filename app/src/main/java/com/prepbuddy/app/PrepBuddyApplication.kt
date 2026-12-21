package com.prepbuddy.app

import android.app.Application
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.prepbuddy.app.data.EventRepository
import com.prepbuddy.app.data.TimerPreferences
import com.prepbuddy.app.data.TimerRepository
import com.prepbuddy.app.data.SessionRepository
import com.prepbuddy.app.data.SettingsRepository
import com.prepbuddy.app.data.PrepDatabase
import com.prepbuddy.app.data.StudyRepository
import com.prepbuddy.app.data.TaskRepository
import com.prepbuddy.app.data.RevisionRepository
import com.prepbuddy.app.platform.localDays
import java.time.ZoneId
import com.prepbuddy.app.data.SeedRepository
import java.time.Clock
import kotlinx.coroutines.flow.first

class PrepBuddyApplication : Application() {
    internal val container by lazy { AppContainer(this) }
}

internal class AppContainer(application: Application) {
    private val clock = Clock.systemUTC()
    private val database = Room.databaseBuilder(
        application, PrepDatabase::class.java, "prep-buddy.db",
    ).build()

    val seed = SeedRepository(database, application.assets, clock)
    // Keep the singleton scoped to this Application, including isolated test applications.
    private val Application.preferences by preferencesDataStore(name = "settings")
    val settings = SettingsRepository(application.preferences)
    val revision = RevisionRepository(database, clock, ZoneId::systemDefault) { settings.autoEnrol.first() }
    val study = StudyRepository(database, clock, revision)
    val tasks = TaskRepository(database, clock, ZoneId::systemDefault)
    val days = localDays(application, clock)
    val events = EventRepository(database.events(), clock)
    val timerPreferences = TimerPreferences(application.preferences)
    val timer = TimerRepository(database, clock, events, ZoneId::systemDefault) {
        timerPreferences.defaults.first().minimumMinutes
    }
    val sessions = SessionRepository(database, clock, ZoneId::systemDefault, events, timer)
    val clockChanges = localDays(application, distinct = false, clock = clock)
    val overview = com.prepbuddy.app.data.DayRepository(database, application.preferences, clock, sessions, clockChanges)
}
