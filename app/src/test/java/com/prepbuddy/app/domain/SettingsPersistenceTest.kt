package com.prepbuddy.app.domain

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.prepbuddy.app.data.SettingsRepository
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.data.TimerPreferences
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlin.test.*

class SettingsPersistenceTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun timerDefaultsPersistIndependentlyFromReadingHistory() = runBlocking {
        suspend fun open(name: String, check: suspend TimerPreferences.() -> Unit) {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            try {
                TimerPreferences(PreferenceDataStoreFactory.create(scope = scope) {
                    File(folder.root, "$name.preferences_pb")
                }).check()
            } finally {
                scope.coroutineContext.job.cancelAndJoin()
            }
        }
        val setup = TimerSetup(TimerMode.POMODORO, 42, Pomodoro(12, 3, 9, 2, true, 5))
        open("timer") {
            assertEquals(TimerSetup(), defaults.first().setup)
            assertFalse(defaults.first().keepScreenOn)
            assertEquals(1, defaults.first().minimumMinutes)
            configure(setup)
        }
        open("timer") { assertEquals(setup, defaults.first().setup) }
        open("node") { remember(42) }
        open("node") {
            assertEquals(42L, defaults.first().setup.nodeId)
            assertEquals(listOf(42L), defaults.first().recent)
        }
        open("duration") { remember(null, 87) }
        open("duration") { assertEquals(87, defaults.first().setup.countdownSeconds) }
        open("screen") { setScreen(true) }
        open("screen") { assertTrue(defaults.first().keepScreenOn) }
        open("minimum") { setMinimum(3) }
        open("minimum") { assertEquals(3, defaults.first().minimumMinutes) }
    }

    @Test fun preferencesSurviveClosingAndReopeningTheFile() = runBlocking {
        // Android's File.renameTo can replace an existing file. The plain Windows JVM
        // cannot, so use one initial write per file and exercise updates in AndroidJUnit4.
        suspend fun open(name: String, check: suspend SettingsRepository.() -> Unit) {
            val file = File(folder.root, "$name.preferences_pb")
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            try {
                SettingsRepository(PreferenceDataStoreFactory.create(scope = scope) { file }).check()
            } finally {
                scope.coroutineContext.job.cancelAndJoin()
            }
        }
        open("revision") {
            assertTrue(autoEnrol.first())
            setAutoEnrol(false)
        }
        open("revision") { assertFalse(autoEnrol.first()) }
        open("reader") {
            assertNull(lastTopic.first())
            rememberTopic(42)
        }
        open("reader") { assertEquals(42L, lastTopic.first()) }
        open("appearance") { set(ThemeChoice.DARK) }
        open("appearance") { assertEquals(ThemeChoice.DARK, choice.first()) }
    }
}
