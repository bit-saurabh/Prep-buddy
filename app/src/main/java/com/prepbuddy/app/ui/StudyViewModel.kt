package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.SeedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class ImportState { LOADING, READY, SYNCING, SYNCED, FAILED }

internal class StudyViewModel(private val seed: SeedRepository) : ViewModel() {
    private val _import = MutableStateFlow(ImportState.LOADING)
    val importState = _import.asStateFlow()

    init {
        sync(firstLaunch = true)
    }

    fun sync(firstLaunch: Boolean = false) {
        if (_import.value == ImportState.SYNCING) return
        _import.value = if (firstLaunch) ImportState.LOADING else ImportState.SYNCING
        viewModelScope.launch {
            try {
                seed.sync(firstLaunch)
                _import.value = if (firstLaunch) ImportState.READY else ImportState.SYNCED
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _import.value = ImportState.FAILED
            }
        }
    }
}
