package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.DeletedSession
import com.prepbuddy.app.data.SessionHistory
import com.prepbuddy.app.data.SessionRejected
import com.prepbuddy.app.data.SessionRepository
import com.prepbuddy.app.domain.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal data class SessionForm(val group: SessionGroup?, val now: Long, val zone: ZoneId, val error: String? = null)
internal class SessionNotice(val text: String, val undo: DeletedSession? = null)

internal data class HistoryPage(
    val window: SessionWindow,
    val filter: SubjectFilter?,
    val history: SessionHistory?,
)

@OptIn(ExperimentalCoroutinesApi::class)
internal class SessionViewModel(
    private val repository: SessionRepository, clockChanges: Flow<LocalDate>,
) : ViewModel() {
    val timerPane = MutableStateFlow(0)

    private val period = MutableStateFlow(PeriodSize.Week)
    private val anchor = MutableStateFlow<LocalDate?>(null)
    val stats = combine(period, anchor, clockChanges) { size, selection, today ->
        StatsRange(size, selection ?: today)
    }.flatMapLatest { range -> repository.stats(range) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun period(size: PeriodSize) { period.value = size }
    fun shift(by: Long) {
        val range = stats.value?.range ?: return
        anchor.value = range.shift(by).first
    }
    fun today() { anchor.value = null }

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

    private val editing = MutableStateFlow<SessionForm?>(null)
    val form = editing.asStateFlow()
    private val message = MutableStateFlow<SessionNotice?>(null)
    val notice = message.asStateFlow()
    private val writing = MutableStateFlow(false)
    val busy = writing.asStateFlow()

    fun edit(group: SessionGroup?) {
        if (!writing.value) editing.value = SessionForm(group, repository.now(), repository.window(1).zone)
    }

    fun cancel() {
        if (!writing.value) editing.value = null
    }

    fun save(draft: SessionDraft) {
        val form = editing.value ?: return
        write {
            repository.save(draft, form.group)
            editing.value = null
            if (form.group == null || form.group.first.nodeId != draft.nodeId) filter(null)
            val start = Instant.ofEpochMilli(draft.startAt).atZone(form.zone).toLocalDate()
            val count = ChronoUnit.DAYS.between(start, repository.window(1).through) + 1
            if (count > days.value) days.value = count.toInt()
            message.value = SessionNotice(if (form.group == null) "Session added" else "Session updated")
        }
    }

    fun delete(group: SessionGroup) = write {
        message.value = SessionNotice("Session deleted", repository.delete(group))
    }

    fun dismiss(notice: SessionNotice, undo: Boolean) {
        if (!message.compareAndSet(notice, null)) return
        if (undo && notice.undo != null) write {
            repository.undo(notice.undo)
            message.value = SessionNotice("Session restored")
        }
    }

    private fun write(block: suspend () -> Unit) {
        if (!writing.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: SessionRejected) {
                fail(when (val issue = e.issue) {
                    SessionIssue.EndBeforeStart -> "End must be after start."
                    SessionIssue.Future -> "The session can’t be in the future."
                    SessionIssue.TooLong -> "A session can last at most 16 hours."
                    SessionIssue.FixedIntervals -> "Only the topic and note can change for this group."
                    SessionIssue.Stale -> "This session changed. Close and reopen it."
                    is SessionIssue.Overlap -> {
                        val clash = issue.clash
                        val zone = editing.value?.zone ?: repository.window(1).zone
                        val name = page.value?.history?.summary?.paths?.get(clash.nodeId)
                        val label = listOfNotNull(clash.source.caption, name).joinToString(" · ")
                        "Overlaps $label · ${sessionRange(clash.startAt, clash.endAt, zone, detailed = true)}."
                    }
                })
            } catch (_: Exception) {
                fail("Couldn’t update sessions. Please try again.")
            } finally {
                writing.value = false
            }
        }
    }

    private fun fail(text: String) {
        val current = editing.value
        if (current != null) editing.value = current.copy(error = text)
        else message.value = SessionNotice(text)
    }
}
