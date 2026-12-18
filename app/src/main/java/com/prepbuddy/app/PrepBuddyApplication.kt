package com.prepbuddy.app

import android.app.Application
import androidx.room.Room
import com.prepbuddy.app.data.EventRepository
import com.prepbuddy.app.data.PrepDatabase
import com.prepbuddy.app.data.StudyRepository
import com.prepbuddy.app.data.SeedRepository
import java.time.Clock

class PrepBuddyApplication : Application() {
    internal val container by lazy { AppContainer(this) }
}

internal class AppContainer(application: Application) {
    private val clock = Clock.systemUTC()
    private val database = Room.databaseBuilder(
        application, PrepDatabase::class.java, "prep-buddy.db",
    ).build()

    val seed = SeedRepository(database, application.assets, clock)
    val study = StudyRepository(database, clock)
    val events = EventRepository(database.events(), clock)
}
