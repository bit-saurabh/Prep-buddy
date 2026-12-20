package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.SessionHistory
import com.prepbuddy.app.data.SessionRepository
import com.prepbuddy.app.domain.SessionWindow
import com.prepbuddy.app.domain.SubjectFilter
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

internal data class HistoryPage(
    val window: SessionWindow,
    val filter: SubjectFilter?,
    val history: SessionHistory?,
)

@OptIn(ExperimentalCoroutinesApi::class)
internal class SessionViewModel(
    private val repository: SessionRepository, clockChanges: Flow<LocalDate>,
) : ViewModel() {
    private val showing = MutableStateFlow(false)
    val inHistory = showing.asStateFlow()
    fun showHistory(value: Boolean) { showing.value = value }

    private val days = MutableStateFlow(30)
    private val subject = MutableStateFlow<SubjectFilter?>(null)
    private val retry = MutableStateFlow(0)
    fun loadEarlier() { days.update { it + 30 } }
    fun filter(value: SubjectFilter?) { subject.value = value }
    fun retry() { retry.value++ }

    val page = combine(days, subject, clockChanges, retry) { count, filter, _, _ ->
        repository.window(count) to filter
    }.flatMapLatest { (window, filter) ->
        repository.history(window, filter)
            .map { HistoryPage(window, filter, it) }
            .catch { emit(HistoryPage(window, filter, null)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), null)
}
