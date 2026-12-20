package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.res.painterResource
import com.prepbuddy.app.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.domain.*
import java.time.LocalDate

internal val Enum<*>.caption: String get() = name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }

internal fun StudyTree.topicNames(): Map<Long, String> = buildMap {
    fun visit(topic: Topic, prefix: String) {
        val path = prefix + topic.node.displayTitle
        put(topic.node.id, path)
        topic.children.forEach { visit(it, "$path › ") }
    }
    subjects.forEach { visit(it, "") }
}

@Composable
internal fun <T> Choice(label: String, values: List<T>, caption: (T) -> String, choose: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("$label ▾") }
        DropdownMenu(expanded, { expanded = false }) {
            values.forEach { value ->
                DropdownMenuItem(text = { Text(caption(value)) }, onClick = { expanded = false; choose(value) })
            }
        }
    }
}


private val views = listOf(TaskView.ALL, TaskView.TODAY, TaskView.UPCOMING, TaskView.OVERDUE, TaskView.DONE)

@Composable
private fun PriorityMenu(priority: Priority?, choose: (Priority?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Icon(painterResource(R.drawable.ic_filter), "Filter priority")
            Spacer(Modifier.width(Space.small))
            Text(priority?.caption ?: "Filter")
        }
        DropdownMenu(expanded, { expanded = false }) {
            (listOf(null) + Priority.entries).forEach { option ->
                DropdownMenuItem(
                    text = { Text(option?.caption ?: "All priorities") },
                    trailingIcon = { if (priority == option) Text("✓") },
                    onClick = { expanded = false; choose(option) },
                )
            }
        }
    }
}

@Composable
internal fun TaskPanes(checklists: Boolean, choose: (Boolean) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        listOf("Tasks", "Checklists").forEachIndexed { index, title ->
            SegmentedButton(selected = checklists == (index == 1), onClick = { choose(index == 1) },
                shape = SegmentedButtonDefaults.itemShape(index, 2),
                modifier = Modifier.heightIn(min = Space.touch).testTag("pane-$title"),
                icon = {}) { Text(title) }
        }
    }
}

@Composable
internal fun TasksScreen(
    model: TaskViewModel, tree: StudyTree?, today: LocalDate, snack: SnackbarHostState, open: (Long) -> Unit,
) {
    val book by model.book.collectAsStateWithLifecycle()
    var checklists by rememberSaveable { mutableStateOf(false) }
    var view by rememberSaveable { mutableStateOf(TaskView.ALL) }
    var priority by rememberSaveable { mutableStateOf<Priority?>(null) }
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    val topics = remember(tree) { tree?.topicNames().orEmpty() }
    val hidden by model.hidden.collectAsStateWithLifecycle()
    val scroll = rememberScrollState()
    LaunchedEffect(hidden) {
        val event = hidden ?: return@LaunchedEffect
        if (snack.showSnackbar(event.message, "View", withDismissAction = true,
                duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed) {
            checklists = false
            priority = null
            view = event.target
            scroll.scrollTo(0)
        }
        model.dismissHidden()
    }
    if (checklists) {
        ChecklistsScreen(model, snack) { checklists = false }
        return
    }
    val entries = remember(book, today, view, priority) {
        book?.let { visibleTasks(it.tasks, it.ticks, today, view, priority) }.orEmpty()
    }
    val count = entries.count { !it.done }
    Column(Modifier.fillMaxSize().padding(horizontal = Space.page)) {
        ScreenBar("Tasks") { PriorityMenu(priority) { priority = it } }
        TaskPanes(false) { checklists = it }
        Row(Modifier.horizontalScroll(scroll).testTag("task-filters"),
            horizontalArrangement = Arrangement.spacedBy(Space.small)) {
            views.forEach { option ->
                FilterChip(view == option, { view = option }, label = { Text(option.caption) },
                    modifier = Modifier.sizeIn(minWidth = Space.touch, minHeight = Space.touch).testTag("filter-${option.caption}"))
            }
        }
        key(view, priority) {
            LazyColumn(Modifier.weight(1f).testTag("tasks-list"),
                verticalArrangement = Arrangement.spacedBy(Space.medium)) {
                item {
                    Text(if (view == TaskView.DONE) "${entries.size} done" else "$count open",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge)
                }
                if (count == 0 && view == TaskView.TODAY && priority == null && book != null) {
                    item { EmptyAction("You're all caught up", "View upcoming") { view = TaskView.UPCOMING } }
                } else if (entries.isEmpty()) item {
                    when {
                        book == null -> Text("Loading…")
                        priority != null || view != TaskView.ALL ->
                            EmptyAction("No matching tasks", "Clear filters") {
                                priority = null
                                view = TaskView.ALL
                            }
                        else -> EmptyAction("No open tasks", "Add task") { editing = 0 }
                    }
                }
                val sections: Map<out TaskSection?, List<TaskEntry>> = if (view == TaskView.ALL) entries.groupBy { it.section(today) }
                    else mapOf(null to entries)
                sections.forEach { (section, rows) ->
                    if (section != null) item {
                        Text(section.title, Modifier.semantics { heading() },
                            style = MaterialTheme.typography.titleMedium)
                    }
                    items(rows, key = { "${it.task.id}-${it.date}-${it.occurrence}" }) { entry ->
                        TaskCard(entry, today, topics, open,
                            edit = { editing = entry.task.id },
                            delete = { model.save(entry.task, delete = true) },
                            tick = { model.tick(entry, it) })
                    }
                }
            }
        }
        SnackbarHost(snack)
        Button(onClick = { editing = 0 }, modifier = Modifier.align(Alignment.End).padding(vertical = Space.small)) {
            Text("+ Task")
        }
    }
    editing?.let { id ->
        val old = book?.tasks?.find { it.id == id }
        val ticks = book?.ticks?.get(id).orEmpty()
        if (id == 0L || old != null) TaskEditor(tree?.subjects.orEmpty(), old, today, topics, ticks,
            close = { editing = null },
            save = { task, delete ->
                val hiddenTask = if (delete) null else hiddenAfterSave(task, ticks, today, view, priority)
                model.save(task, delete, hiddenTask)
                editing = null
            })
    }
}
