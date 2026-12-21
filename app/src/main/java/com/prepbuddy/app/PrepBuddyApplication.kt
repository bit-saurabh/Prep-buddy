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
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.*
import com.prepbuddy.app.platform.Alerts
import com.prepbuddy.app.platform.ReminderScheduler
import com.prepbuddy.app.data.ReminderRepository

class PrepBuddyApplication : Application() {
    internal val container by lazy { AppContainer(this) }
}

internal class AppContainer(application: Application, private val clock: Clock = Clock.systemUTC()) {
    private val database = Room.databaseBuilder(
        application, PrepDatabase::class.java, "prep-buddy.db",
    ).build()

    val seed = SeedRepository(database, application.assets, clock)
    // Keep the singleton scoped to this Application, including isolated test applications.
    private val Application.preferences by preferencesDataStore(name = "settings")
    private val Application.ledger by preferencesDataStore(name = "alarm_ledger")
    private val preferences = com.prepbuddy.app.data.SettingsStore(application.preferences)
    val settings = SettingsRepository(preferences)
    val revision = RevisionRepository(database, clock, ZoneId::systemDefault) { settings.autoEnrol.first() }
    val study = StudyRepository(database, clock, revision)
    val tasks = TaskRepository(database, clock, ZoneId::systemDefault)
    val days = localDays(application, clock)
    val events = EventRepository(database.events(), clock)
    val timerPreferences = TimerPreferences(preferences)
    val timer = TimerRepository(database, clock, events, ZoneId::systemDefault) {
        timerPreferences.defaults.first().minimumMinutes
    }
    val sessions = SessionRepository(database, clock, ZoneId::systemDefault, events, timer)
    val clockChanges = localDays(application, distinct = false, clock = clock)
    val overview = com.prepbuddy.app.data.DayRepository(database, preferences, clock, sessions, clockChanges)
    val scheduler = ReminderScheduler(application, application.ledger, clock,
        ReminderRepository(database.reminders()), Alerts(application, events, timer::title),
        com.prepbuddy.app.data.ReminderConditions(database, overview, study, revision, clock), timer)
    val widget = com.prepbuddy.app.platform.WidgetUpdates(application, overview, settings, timerPreferences, timer, events, clock)
    val backup = com.prepbuddy.app.data.BackupRepository(database, preferences,
        com.prepbuddy.app.data.SafetyFiles(application.filesDir.resolve("safety")), events, clock,
        exclusive = { block -> timer.exclusive { scheduler.exclusive(block) } },
        refresh = {
            scheduler.rescheduleAll("IMPORT")
            timer.apply(com.prepbuddy.app.data.TimerCommand.RECONCILE)
            widget.refresh("IMPORT")
        })
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    init {
        timer.onTransition = scheduler::transition
        timer.onWidgetChange = widget::refresh
        sessions.onWidgetChange = widget::refresh
        overview.onRestChange = { widget.refresh("REST") }
        scheduler.onRestore = widget::refresh
        scope.launch {
            preferences.data.drop(1).collect { refresh("SETTINGS") }
        }
    }
    fun refresh(reason: String) {
        scope.launch {
            runCatching { scheduler.rescheduleAll(reason) }
            widget.refresh(reason)
        }
    }
}
