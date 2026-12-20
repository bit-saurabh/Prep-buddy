package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.data.ThemeRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class ThemeViewModel(private val repository: ThemeRepository) : ViewModel() {
    val choice = repository.choice.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeChoice.SYSTEM)
    private val _failed = MutableStateFlow(false)
    val failed = _failed.asStateFlow()

    fun select(choice: ThemeChoice) {
        viewModelScope.launch {
            _failed.value = try {
                repository.set(choice)
                false
            } catch (_: IOException) {
                true
            }
        }
    }
}
