package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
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
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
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
        IconButton(onClick = { expanded = true },
            modifier = Modifier.semantics { stateDescription = priority?.caption ?: "All priorities" }) {
            Icon(painterResource(R.drawable.ic_filter), "Filter priority",
                tint = if (priority == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary)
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
    PaneSwitch("Tasks", "Checklists", checklists, choose)
}

@Composable
internal fun PaneSwitch(first: String, second: String, showSecond: Boolean, choose: (Boolean) -> Unit) {
    PaneSwitch(listOf(first, second), if (showSecond) 1 else 0) { choose(it == 1) }
}

@Composable
internal fun PaneSwitch(labels: List<String>, selected: Int, choose: (Int) -> Unit) {
    PrimaryTabRow(selectedTabIndex = selected,
        containerColor = MaterialTheme.colorScheme.background) {
        labels.forEachIndexed { index, title ->
            androidx.compose.material3.Tab(
                selected = selected == index, onClick = { choose(index) },
                modifier = Modifier.heightIn(min = Space.touch).testTag("pane-$title"),
            ) {
                Text(title, Modifier.padding(vertical = Space.small), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun ViewChip(option: TaskView, selected: Boolean, choose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.testTag("filter-${option.caption}")
        .selectable(selected, role = Role.RadioButton, onClick = choose)
        .sizeIn(minWidth = Space.touch, minHeight = Space.touch), contentAlignment = Alignment.Center) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = if (selected) colors.secondaryContainer else colors.surfaceVariant,
            contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        ) {
            Text(option.caption, Modifier.padding(horizontal = Space.medium, vertical = Space.tiny),
                style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
internal fun TasksScreen(
    model: TaskViewModel, tree: StudyTree?, today: LocalDate, snack: SnackbarHostState,
    initialView: TaskView, open: (Long) -> Unit,
) {
    val book by model.book.collectAsStateWithLifecycle()
    var checklists by rememberSaveable { mutableStateOf(false) }
    var view by rememberSaveable { mutableStateOf(initialView) }
    var priority by rememberSaveable { mutableStateOf<Priority?>(null) }
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    val topics = remember(tree) { tree?.topicNames().orEmpty() }
    val hidden by model.hidden.collectAsStateWithLifecycle()
    // A restored horizontal offset can hide All when returning to this pane.
    val scroll = remember(checklists) { ScrollState(0) }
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
    Column(Modifier.fillMaxSize()) {
        val summary = if (view == TaskView.DONE) "${entries.size} done" else "$count open"
        Column(Modifier.padding(horizontal = Space.page)) {
            ScreenBar("Tasks · $summary") { PriorityMenu(priority) { priority = it } }
            TaskPanes(false) { checklists = it }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = Space.small).testTag("task-filters")
            .horizontalScroll(scroll).padding(horizontal = Space.page),
            horizontalArrangement = Arrangement.spacedBy(Space.small)) {
            views.forEach { option ->
                ViewChip(option, view == option) { view = option }
            }
        }
        key(view, priority) {
            FloatingActionList("tasks-list", snack, actions = {
                Button(onClick = { editing = 0 }) { Text("+ Task") }
            }) {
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
