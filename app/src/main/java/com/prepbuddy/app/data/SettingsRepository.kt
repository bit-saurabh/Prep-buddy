package com.prepbuddy.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal enum class ThemeChoice { SYSTEM, LIGHT, DARK }

private val Context.preferences by preferencesDataStore(name = "settings")

internal class SettingsRepository(context: Context) {
    private val store = context.applicationContext.preferences
    private val key = stringPreferencesKey("theme")
    private val topicKey = longPreferencesKey("last_topic_id")
    private val preferences = store.data.catch {
        if (it is IOException) emit(emptyPreferences()) else throw it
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
