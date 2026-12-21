package com.prepbuddy.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.R
import com.prepbuddy.app.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val fullDate = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)

@Composable
internal fun HomeScreen(
    tree: StudyTree?, sync: ImportState, today: LocalDate?, revisions: Map<Long, Revision>?,
    tasks: TaskViewModel, lastTopic: Long?, settings: () -> Unit, subjects: () -> Unit,
    revise: () -> Unit, showTasks: (TaskView) -> Unit, notes: (Long) -> Unit,
    highlights: @Composable () -> Unit,
) {
    val book by tasks.book.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Space.page),
        verticalArrangement = Arrangement.spacedBy(Space.medium)) {
        Column {
            ScreenBar(stringResource(R.string.app_name)) {
                IconButton(onClick = settings) { Icon(painterResource(R.drawable.ic_settings), "Settings") }
            }
            if (today != null) Text(today.format(fullDate), color = colors.onSurfaceVariant)
        }
        if (sync == ImportState.FAILED) Text("Import failed. Open Settings to retry.", color = colors.error)
        val data = book
        if (tree == null || today == null || revisions == null || data == null || sync == ImportState.LOADING) {
            if (sync != ImportState.FAILED) Text("Loading…")
            return@Column
        }
        val home = remember(tree, revisions, data, today) {
            dashboard(tree, revisions.values, data.tasks, data.ticks, today)
        }
        val topics = remember(tree) { tree.topicNames() }
        highlights()
        OverallCard(home, tree.countLabel(), subjects)
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Space.medium)) {
            CountCard("Tasks today", home.tasksToday, Modifier.weight(1f), false) { showTasks(TaskView.TODAY) }
            CountCard("Revisions due", home.revisionsDue, Modifier.weight(1f), true, revise)
        }
        val resume = lastTopic?.takeIf { it in topics }
        OutlinedCard(onClick = { if (resume == null) subjects() else notes(resume) }) {
            Row(Modifier.fillMaxWidth().padding(Space.page), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.tiny)) {
                    Text("Continue studying", style = type.labelLarge, color = colors.onSurfaceVariant)
                    Text(topics[resume] ?: "Pick a topic to start", style = type.titleMedium)
                }
                Icon(painterResource(R.drawable.ic_next), null)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Upcoming tasks", Modifier.weight(1f), style = type.titleMedium)
            TextButton(onClick = { showTasks(TaskView.ALL) }) { Text("View all") }
        }
        if (home.upcoming.isEmpty()) {
            Text("You're all caught up", color = colors.onSurfaceVariant)
        } else Surface(shape = MaterialTheme.shapes.medium) {
            Column {
                home.upcoming.forEachIndexed { index, entry ->
                    if (index > 0) HorizontalDivider(Modifier.padding(horizontal = Space.page))
                    Row(Modifier.fillMaxWidth().clickable(onClickLabel = "Edit task") { editing = entry.task.id }
                        .heightIn(min = Space.touch).padding(Space.medium),
                        horizontalArrangement = Arrangement.spacedBy(Space.small),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.task.title, Modifier.weight(1f))
                        Column(Modifier.weight(0.8f), horizontalAlignment = Alignment.End) {
                            Text(requireNotNull(entry.date).friendly(today, overdue = true), style = type.labelLarge,
                                color = if (entry.overdue) colors.error else colors.primary)
                            entry.task.time?.let { Text(it.display(), style = type.bodySmall) }
                        }
                    }
                }
            }
        }
        Button(onClick = { editing = 0 }, modifier = Modifier.fillMaxWidth()) { Text("+ Add task") }
        Spacer(Modifier.height(Space.small))
        editing?.let { id ->
            val old = data.tasks.find { it.id == id }
            if (id == 0L || old != null) TaskEditor(tree.subjects, old, today, topics, data.ticks[id].orEmpty(),
                close = { editing = null }, save = { task, delete ->
                    tasks.save(task, delete)
                    editing = null
                })
        }
    }
}

@Composable
private fun OverallCard(home: Dashboard, caption: String, subjects: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Surface(onClick = subjects, color = colors.primary, shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.fillMaxWidth().padding(Space.page), verticalArrangement = Arrangement.spacedBy(Space.small)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Overall progress", Modifier.weight(1f), style = type.titleMedium)
                Icon(painterResource(R.drawable.ic_next), null)
            }
            Text(caption, style = type.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${home.progress.done} / ${home.progress.total} done", Modifier.weight(1f), style = type.titleLarge)
                Text("${home.percent}%", style = type.titleLarge)
            }
            LinearProgressIndicator(progress = { home.progress.fraction },
                modifier = Modifier.fillMaxWidth().height(Space.small).testTag("summary-progress"),
                color = colors.onPrimary, trackColor = colors.onPrimary.copy(alpha = 0.2f), drawStopIndicator = {})
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.page)) {
                Text("Done · ${home.progress.done}", style = type.labelMedium)
                Text("In progress · ${home.inProgress}", style = type.labelMedium)
                Text("Not started · ${home.notStarted}", style = type.labelMedium)
            }
        }
    }
}

@Composable
private fun CountCard(label: String, count: Int, modifier: Modifier, revision: Boolean, open: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = open, modifier = modifier.fillMaxHeight(), shape = MaterialTheme.shapes.medium,
        color = if (revision) colors.tertiaryContainer else colors.primaryContainer) {
        Column(Modifier.padding(Space.medium)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(count.toString(), Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                Icon(painterResource(R.drawable.ic_next), null)
            }
        }
    }
}
