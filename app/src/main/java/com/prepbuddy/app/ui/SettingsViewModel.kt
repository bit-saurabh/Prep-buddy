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
    private val days: com.prepbuddy.app.data.DayRepository, private val readStatus: () -> SystemStatus,
) : ViewModel() {
    val overview = days.overview.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val restError = MutableStateFlow<String?>(null)
    fun rest(day: java.time.LocalDate) = save { restError.value = days.toggle(day) }
    fun targets(t: com.prepbuddy.app.domain.Targets) = save { days.save(t) }
    val events = events.events.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    private val _status = MutableStateFlow(SystemStatus())
    val status = _status.asStateFlow()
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
