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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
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
internal fun PageTitle(title: String) {
    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold)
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

@Composable
internal fun TasksScreen(model: TaskViewModel, tree: StudyTree?, today: LocalDate) {
    val book by model.book.collectAsStateWithLifecycle()
    var checklists by rememberSaveable { mutableStateOf(false) }
    var view by rememberSaveable { mutableStateOf(TaskView.TODAY) }
    var priority by rememberSaveable { mutableStateOf<Priority?>(null) }
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    val topics = remember(tree) { tree?.topicNames().orEmpty() }
    if (checklists) {
        ChecklistsScreen(model) { checklists = false }
        return
    }
    val entries = remember(book, today, view, priority) {
        book?.let { taskList(it.tasks, it.ticks, today, view, priority) }.orEmpty()
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        key(view, priority) {
            LazyColumn(Modifier.weight(1f).testTag("tasks-list"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    PageTitle("Tasks")
                    Text("$today  ·  ${entries.size} shown", style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TaskView.entries.forEach { option ->
                            FilterChip(view == option, { view = option }, label = { Text(option.caption) })
                        }
                    }
                    Choice(priority?.caption ?: "All priorities", listOf(null) + Priority.entries,
                        { it?.caption ?: "All priorities" }) { priority = it }
                }
                if (entries.isEmpty()) item {
                    Text(if (book == null) "Loading…" else "No matching tasks. Add a task or change the filters.",
                        Modifier.padding(vertical = 16.dp))
                }
                items(entries, key = { "${it.task.id}-${it.date}-${it.occurrence}" }) { entry ->
                    val task = entry.task
                    val recurring = task.recurrence != null
                    val label = listOfNotNull(
                        task.priority.caption, task.recurrence?.rule?.caption,
                        entry.date?.toString() ?: if (recurring) "Ended" else "No date",
                        task.time?.toString(),
                    ).joinToString(" · ")
                    Card(onClick = { editing = task.id }, modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(entry.done, { model.tick(entry, it) },
                                Modifier.semantics { contentDescription = "Complete ${task.title}" },
                                enabled = !entry.occurrence || entry.date == today || entry.done)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(task.title, style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (entry.done) TextDecoration.LineThrough else null)
                                if (entry.overdue) Text("Overdue", color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold)
                                Text(label, style = MaterialTheme.typography.labelMedium)
                                topics[task.nodeId]?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                if (task.notes.isNotBlank()) Text(task.notes, maxLines = 2)
                            }
                            Text("Edit", Modifier.padding(6.dp), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        FlowRow(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { checklists = true }) { Text("Checklists") }
            Button(onClick = { editing = 0 }) { Text("+ Task") }
        }
    }
    editing?.let { id ->
        val old = book?.tasks?.find { it.id == id }
        if (id == 0L || old != null) TaskEditor(old, today, topics, book?.ticks?.get(id).orEmpty(),
            close = { editing = null },
            save = { task, delete -> model.save(task, delete); editing = null })
    }
}
