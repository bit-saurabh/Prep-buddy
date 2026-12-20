package com.prepbuddy.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prepbuddy.app.data.TaskChange
import com.prepbuddy.app.data.TaskRepository
import com.prepbuddy.app.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal class TaskViewModel(private val repo: TaskRepository) : ViewModel() {
    val book = repo.book.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    val lists = repo.lists.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())
    private val _notice = MutableStateFlow<Notice?>(null)
    val notice = _notice.asStateFlow()

    private fun write(block: suspend () -> TaskChange?) {
        _notice.value = null
        viewModelScope.launch {
            try {
                block()?.let { _notice.value = Notice(it.message, it.undo) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _notice.value = Notice("Couldn’t save. Check your tasks and try again.")
            }
        }
    }

    fun dismiss(notice: Notice, undo: Boolean) {
        if (_notice.compareAndSet(notice, null) && undo) write { notice.undo?.invoke(); null }
    }

    fun save(task: Task, delete: Boolean = false) = write { repo.save(task, delete) }
    fun tick(entry: TaskEntry, checked: Boolean) = write { repo.tick(entry, checked); null }
    fun create(name: String) = write { repo.create(name); null }
    fun editList(id: Long, name: String?) = write { repo.editList(id, name) }
    fun editItem(id: Long, itemId: Long?, title: String?) = write { repo.editItem(id, itemId, title) }
    fun tickItem(id: Long, itemId: Long, checked: Boolean) = write { repo.tickItem(id, itemId, checked); null }
    fun reset(id: Long) = write { repo.reset(id) }
    fun copyToToday(id: Long) = write { repo.copyToToday(id) }
}
