package com.prepbuddy.app.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.prepbuddy.app.domain.*
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal data class TimerDefaults(
    val setup: TimerSetup = TimerSetup(),
    val minimumMinutes: Int = 1,
    val keepScreenOn: Boolean = false,
    val recent: List<Long> = emptyList(),
)

internal class TimerPreferences(private val store: DataStore<Preferences>) {
    private val mode = stringPreferencesKey("timer_mode")
    private val oldCountdown = intPreferencesKey("countdown_minutes")
    private val countdown = intPreferencesKey("countdown_seconds")
    private val focus = intPreferencesKey("focus_minutes")
    private val shortBreak = intPreferencesKey("short_break_minutes")
    private val longBreak = intPreferencesKey("long_break_minutes")
    private val longEvery = intPreferencesKey("long_break_every")
    private val auto = booleanPreferencesKey("auto_start_next")
    private val target = intPreferencesKey("target_cycles")
    private val node = longPreferencesKey("timer_node")
    private val recent = stringPreferencesKey("recent_timer_nodes")
    private val screen = booleanPreferencesKey("timer_screen_on")
    private val minimum = intPreferencesKey("minimum_save_minutes")

    val defaults = store.data.catch {
        if (it is IOException) emit(emptyPreferences()) else throw it
    }.map { p ->
        val standard = Pomodoro()
        val options = Pomodoro(
            p[focus] ?: standard.focus, p[shortBreak] ?: standard.shortBreak,
            p[longBreak] ?: standard.longBreak, p[longEvery] ?: standard.longEvery,
            p[auto] ?: standard.autoStart, p[target],
        )
        TimerDefaults(
            TimerSetup(TimerMode.entries.find { it.name == p[mode] } ?: TimerMode.STOPWATCH,
                Countdown.restore(p[countdown], p[oldCountdown]), options, p[node]),
            p[minimum] ?: 1, p[screen] ?: false, p[recent].ids(),
        )
    }

    private fun String?.ids() = orEmpty().split(',').mapNotNull(String::toLongOrNull)

    suspend fun configure(setup: TimerSetup) {
        store.edit { p ->
            p[mode] = setup.mode.name
            p[countdown] = setup.countdownSeconds
            p.remove(oldCountdown)
            val options = setup.pomodoro
            p[focus] = options.focus
            p[shortBreak] = options.shortBreak
            p[longBreak] = options.longBreak
            p[longEvery] = options.longEvery
            p[auto] = options.autoStart
            if (options.targetCycles == null) p.remove(target) else p[target] = options.targetCycles
        }
    }

    suspend fun remember(id: Long?, duration: Int? = null) {
        store.edit { p ->
            if (duration != null) {
                p[countdown] = duration
                p.remove(oldCountdown)
            }
            if (id == null) p.remove(node) else {
                p[node] = id
                p[recent] = (listOf(id) + p[recent].ids()).distinct().take(4).joinToString(",")
            }
        }
    }

    suspend fun setScreen(enabled: Boolean) {
        store.edit { it[screen] = enabled }
    }

    suspend fun setMinimum(minutes: Int) {
        require(minutes > 0)
        store.edit { it[minimum] = minutes }
    }
}
