package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.SeedRepository
import com.prepbuddy.app.data.StudyRepository
import com.prepbuddy.app.data.RevisionRepository
import com.prepbuddy.app.domain.Rating
import com.prepbuddy.app.domain.Revision
import com.prepbuddy.app.domain.StudyEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal enum class ImportState { LOADING, READY, SYNCING, SYNCED, FAILED }
internal class Notice(val message: String, val undo: (suspend () -> Unit)? = null)

internal class StudyViewModel(
    private val seed: SeedRepository,
    private val study: StudyRepository,
    days: Flow<LocalDate>,
    private val revision: RevisionRepository,
) : ViewModel() {
    val schedules = revision.items.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    val history = revision.history.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())
    val today = days.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    private val _import = MutableStateFlow(ImportState.LOADING)
    val importState = _import.asStateFlow()
    private val _notice = MutableStateFlow<Notice?>(null)
    val notice = _notice.asStateFlow()
    val tree = study.tree
        .catch { _import.value = ImportState.FAILED }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        sync(firstLaunch = true)
    }

    suspend fun notesFor(seedKey: String?) = seed.notesFor(seedKey)

    fun sync(firstLaunch: Boolean = false) {
        if (_import.value == ImportState.SYNCING) return
        _import.value = if (firstLaunch) ImportState.LOADING else ImportState.SYNCING
        viewModelScope.launch {
            try {
                seed.sync(firstLaunch)
                revision.backfill()
                _import.value = if (firstLaunch) ImportState.READY else ImportState.SYNCED
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _import.value = ImportState.FAILED
            }
        }
    }

    fun enrol(id: Long, enabled: Boolean) = revisionWrite {
        revision.setEnrolled(id, enabled)
    }

    fun review(item: Revision, rating: Rating) = revisionWrite {
        revision.review(item, rating)
    }

    private fun revisionWrite(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _notice.value = Notice("Couldn’t update revision. Please try again.")
            }
        }
    }

    private var pendingReading: kotlinx.coroutines.Job? = null

    fun markReading(id: Long) {
        pendingReading = viewModelScope.launch {
            try {
                val undo = study.markReading(id) ?: return@launch
                _notice.value = Notice("Marked In progress") { study.undo(undo) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _notice.value = Notice("Couldn’t update progress. Please try again.")
            }
        }
    }

    fun edit(change: StudyEdit) {
        pendingReading?.cancel()
        _notice.value = null
        viewModelScope.launch {
            try {
                val undo = study.edit(change) ?: return@launch
                val message = if (change is StudyEdit.Delete) "Item removed" else "Marked all done"
                _notice.value = Notice(message) { study.undo(undo) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _notice.value = Notice("Couldn’t save changes. Please try again.")
            }
        }
    }

    fun dismiss(message: Notice, undo: Boolean) {
        if (!_notice.compareAndSet(message, null) || !undo) return
        val change = message.undo ?: return
        viewModelScope.launch {
            try {
                change()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _notice.value = Notice("Couldn’t undo. Check your latest changes.")
            }
        }
    }
}
