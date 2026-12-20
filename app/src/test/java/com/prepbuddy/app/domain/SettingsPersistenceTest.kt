package com.prepbuddy.app.domain

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.prepbuddy.app.data.SettingsRepository
import com.prepbuddy.app.data.ThemeChoice
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlin.test.*

class SettingsPersistenceTest {
    @get:Rule val folder = TemporaryFolder()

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
