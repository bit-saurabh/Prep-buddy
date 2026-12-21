package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.TimerCommand
import com.prepbuddy.app.data.TimerPreferences
import com.prepbuddy.app.data.TimerRepository
import com.prepbuddy.app.domain.*
import java.time.LocalDate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

internal data class Assignment(val id: Long?)

internal class TimerViewModel(
    private val repository: TimerRepository,
    private val preferences: TimerPreferences,
    private val clockChanges: Flow<LocalDate>,
) : ViewModel() {
    val snapshot = repository.snapshot
    val defaults = preferences.defaults.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val selection = MutableStateFlow<Assignment?>(null)
    val assignment = selection.asStateFlow()
    private val short = MutableStateFlow(false)
    val confirmShort = short.asStateFlow()
    private val error = MutableStateFlow<String?>(null)
    val failure = error.asStateFlow()
    private var foreground: Job? = null
    private var deadline: Job? = null

    fun now() = repository.now()
    fun assign(id: Long?) { selection.value = Assignment(id) }
    fun openAlarm(id: Long?) {
        assign(id)
        viewModelScope.launch {
            val last = snapshot.filterNotNull().first()
            // Leave active and unsaved sessions intact. A saved finish can return to setup.
            if (last.saved && last.state.status == TimerStatus.FINISHED) {
                command(TimerCommand.ACKNOWLEDGE, last.state.generation)
            }
        }
    }
    fun resetSelection() { selection.value = null; short.value = false }
    fun useLastSubject() {
        selection.value = null
        val latest = snapshot.value ?: return
        if (latest.saved && latest.state.status == TimerStatus.FINISHED) {
            command(TimerCommand.ACKNOWLEDGE, latest.state.generation)
        }
    }
    fun cancelDiscard() { short.value = false }

    fun foreground() {
        background()
        // This flow emits immediately, then again on date, time or zone changes.
        foreground = viewModelScope.launch {
            launch { snapshot.filterNotNull().collect { schedule(it.state) } }
            clockChanges.collect { refresh() }
        }
    }

    fun background() {
        foreground?.cancel()
        foreground = null
        deadline?.cancel()
    }

    fun refresh() = command(TimerCommand.RECONCILE)

    private fun schedule(state: TimerState) {
        deadline?.cancel()
        val end = state.plannedEnd ?: return
        if (foreground == null || state.status != TimerStatus.RUNNING) return
        // One foreground wake-up per boundary. Always derive the result from the persisted timestamps.
        deadline = viewModelScope.launch {
            delay((end - now()).coerceAtLeast(0))
            refresh()
        }
    }

    fun command(command: TimerCommand, generation: Long? = null, setup: TimerSetup? = null) {
        viewModelScope.launch {
            try {
                val result = repository.apply(command, generation, setup)
                schedule(result.state)
                error.value = null
                if (command == TimerCommand.STOP) {
                    short.value = result.state.status in listOf(TimerStatus.PAUSED, TimerStatus.WAITING_FOR_NEXT)
                } else if (command != TimerCommand.RECONCILE) short.value = false
                if (command == TimerCommand.START && result.state.generation == generation?.plus(1) &&
                    result.state.status == TimerStatus.RUNNING) {
                    selection.value = null
                    val started = result.state.setup
                    save {
                        preferences.remember(started.nodeId,
                            started.countdownSeconds.takeIf { started.mode == TimerMode.COUNTDOWN })
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "Couldn’t update the timer. Try again."
            }
        }
    }

    fun configure(setup: TimerSetup) = save { preferences.configure(setup) }
    fun keepScreenOn(enabled: Boolean) = save { preferences.setScreen(enabled) }
    fun minimum(minutes: Int) = save { preferences.setMinimum(minutes) }

    private fun save(write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
                error.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "Couldn’t remember your timer preferences."
            }
        }
    }
}
