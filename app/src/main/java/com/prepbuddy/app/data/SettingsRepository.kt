package com.prepbuddy.app.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.prepbuddy.app.domain.DEFAULT_AUTO_ENROL
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal enum class ThemeChoice { SYSTEM, LIGHT, DARK }

internal class SettingsRepository(private val store: DataStore<Preferences>) {
    private val autoKey = booleanPreferencesKey("revision_auto_enrol")
    private val key = stringPreferencesKey("theme")
    private val topicKey = longPreferencesKey("last_topic_id")
    private val preferences = store.data.catch {
        if (it is IOException) emit(emptyPreferences()) else throw it
    }
    val autoEnrol = preferences.map { it[autoKey] ?: DEFAULT_AUTO_ENROL }
    suspend fun setAutoEnrol(enabled: Boolean) {
        store.edit { it[autoKey] = enabled }
    }

    val lastTopic = preferences.map { it[topicKey] }
    suspend fun rememberTopic(id: Long) {
        store.edit { it[topicKey] = id }
    }

    val choice = preferences.map { prefs -> ThemeChoice.entries.find { it.name == prefs[key] } ?: ThemeChoice.SYSTEM }

    suspend fun set(choice: ThemeChoice) {
        store.edit { it[key] = choice.name }
    }
}
