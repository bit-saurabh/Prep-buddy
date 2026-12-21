package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.EventRepository
import com.prepbuddy.app.domain.SystemStatus
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.data.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class SettingsViewModel(
    private val repository: SettingsRepository, events: EventRepository,
    private val days: com.prepbuddy.app.data.DayRepository,
    private val scheduler: com.prepbuddy.app.platform.ReminderScheduler,
    val backup: com.prepbuddy.app.data.BackupRepository, private val readStatus: () -> SystemStatus,
) : ViewModel() {
    val overview = days.overview.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val restError = MutableStateFlow<String?>(null)
    val destination = MutableStateFlow<Pair<String, Long?>?>(null)
    val reminders = scheduler.reminders.reminders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    val saving = MutableStateFlow(false)
    fun now() = scheduler.now()
    fun update(r: com.prepbuddy.app.domain.Reminder, delete: Boolean = false, onSaved: () -> Unit = {}) {
        if (!saving.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                scheduler.update(r, delete)
                onSaved()
                _failed.value = false
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                _failed.value = true
            } finally {
                saving.value = false
            }
        }
    }
    fun rest(day: java.time.LocalDate) = save { restError.value = days.toggle(day) }
    fun targets(t: com.prepbuddy.app.domain.Targets) = save { days.save(t) }
    val events = events.events.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    private val _status = MutableStateFlow(SystemStatus())
    val status = kotlinx.coroutines.flow.combine(_status, scheduler.scheduled) { status, schedule ->
        status.copy(scheduled = schedule.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), SystemStatus())
    val degraded = scheduler.degraded.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)
    val testResult = MutableStateFlow<String?>(null)
    fun test(later: Boolean) {
        viewModelScope.launch {
            testResult.value = try {
                if (!scheduler.test(later)) "Test unavailable. Check permissions and Diagnostics."
                else if (later) "Alarm scheduled. Lock the phone for one minute."
                else "Notification posted."
            } catch (_: Exception) {
                "Test failed. Check Diagnostics."
            }
            refreshStatus()
        }
    }
    fun refreshStatus() { _status.value = readStatus() }

    val autoEnrol = repository.autoEnrol.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    fun setAutoEnrol(enabled: Boolean) = save { repository.setAutoEnrol(enabled) }

    val choice = repository.choice.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeChoice.SYSTEM)
    private val _failed = MutableStateFlow(false)
    val failed = _failed.asStateFlow()

    val lastTopic = repository.lastTopic.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun rememberTopic(id: Long) = save { repository.rememberTopic(id) }
    fun select(choice: ThemeChoice) = save { repository.set(choice) }

    private fun save(write: suspend () -> Unit) {
        viewModelScope.launch {
            _failed.value = try {
                write()
                false
            } catch (_: IOException) {
                true
            }
        }
    }
}
