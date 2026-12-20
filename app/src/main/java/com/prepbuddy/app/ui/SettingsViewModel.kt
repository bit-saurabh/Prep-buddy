package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.data.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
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
