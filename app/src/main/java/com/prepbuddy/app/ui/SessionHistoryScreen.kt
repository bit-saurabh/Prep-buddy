package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.domain.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun TimerTab(timer: TimerViewModel, sessions: SessionViewModel, tree: StudyTree?,
    settings: SettingsViewModel, smart: () -> Unit) {
    val index by sessions.timerPane.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.padding(horizontal = Space.page)) {
            PaneSwitch(listOf("Timer", "Alarms", "History"), index) { sessions.timerPane.value = it }
        }
        when (index) {
            1 -> AlarmsPane(settings, tree, smart)
            2 -> SessionHistoryScreen(sessions, tree)
            else -> TimerScreen(timer, tree)
        }
    }
}

internal fun focusDuration(ms: Long): String {
    val hours = ms / MINUTE_MS / 60
    val minutes = ms / MINUTE_MS % 60
    val seconds = ms / 1000 % 60
    return buildList {
        if (hours > 0) add("$hours h")
        if (minutes > 0) add("$minutes min")
        if (seconds > 0) add("$seconds s")
        if (isEmpty()) add(if (ms > 0) "<1 s" else "0 min")
    }.joinToString(" ")
}

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
private val detailFormat = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm:ss", Locale.ENGLISH)

internal fun sessionRange(start: Long, end: Long, zone: ZoneId, detailed: Boolean = false): String {
    val from = Instant.ofEpochMilli(start).atZone(zone)
    val to = Instant.ofEpochMilli(end).atZone(zone)
    val first = from.format(if (detailed) detailFormat else timeFormat)
    val last = when {
        detailed -> to.format(detailFormat)
        from.toLocalDate() != to.toLocalDate() -> "${to.format(timeFormat)} (+1 day)"
        else -> to.format(timeFormat)
    }
    return "$first – $last"
}

internal fun SessionGroup.assignment(paths: Map<Long, String>) =
    first.nodeId?.let { paths[it] ?: "Unavailable topic" } ?: "Unassigned"

@Composable
internal fun SessionHistoryScreen(model: SessionViewModel, tree: StudyTree?) {
    val page by model.page.collectAsStateWithLifecycle()
    val current = page
    if (current == null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }
    val history = current.history
    if (history == null) {
        EmptyAction("Couldn’t load sessions", "Retry", model::retry)
        return
    }
    val snack = remember { SnackbarHostState() }
    val busy by model.busy.collectAsStateWithLifecycle()
    val form by model.form.collectAsStateWithLifecycle()
    val notice by model.notice.collectAsStateWithLifecycle()
    LaunchedEffect(notice) {
        val event = notice ?: return@LaunchedEffect
        val result = snack.showSnackbar(event.text, actionLabel = if (event.undo != null) "Undo" else null,
            withDismissAction = true, duration = SnackbarDuration.Long)
        model.dismiss(event, result == SnackbarResult.ActionPerformed)
    }
    val summary = history.summary
    val filter = current.filter
    val subjects = tree?.subjects.orEmpty()
    var picking by rememberSaveable { mutableStateOf(false) }
    var details by rememberSaveable { mutableStateOf<String?>(null) }
    key(filter) {
        FloatingActionList("history-list", snack, Space.medium, actions = {
            Button(onClick = { model.edit(null) }, enabled = !busy) { Text("+ Session") }
        }) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                    val label = when {
                        filter == null -> "Filter by subject"
                        filter.id == null -> "Unassigned"
                        else -> subjects.find { it.node.id == filter.id }?.node?.displayTitle ?: "Unavailable subject"
                    }
                    OutlinedButton(onClick = { picking = true }, modifier = Modifier.heightIn(min = Space.touch)) {
                        Text(label)
                    }
                    if (filter != null && summary.days.isNotEmpty()) {
                        TextButton(onClick = { model.filter(null) }) { Text("Clear filter") }
                    }
                }
            }
            if (summary.days.isEmpty()) item {
                when {
                    filter != null -> EmptyAction("No sessions match this filter", "Clear filter") { model.filter(null) }
                    history.hasEarlier -> Text("No sessions in these dates")
                    else -> Text("No sessions yet", style = MaterialTheme.typography.titleMedium)
                }
            }
            summary.days.forEach { day ->
                item(key = "day-${day.date}") {
                    val date = day.date.friendly(current.window.through)
                    Text("$date · ${focusDuration(day.activeMs)}", Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleMedium)
                }
                items(day.entries, key = { "${day.date}-${it.group.id}" }) { item ->
                    SessionCard(item, summary.paths, current.window.zone) { details = item.group.id }
                }
            }
            if (history.hasEarlier) item {
                OutlinedButton(onClick = model::loadEarlier, modifier = Modifier.fillMaxWidth()) {
                    Text("Load earlier")
                }
            }
        }
    }
    if (picking) {
        TopicPicker(subjects, filter?.id, close = { picking = false }, subjectsOnly = true,
            unassignedSelected = filter != null && filter.id == null) {
            model.filter(SubjectFilter(it))
            picking = false
        }
    }
    details?.let { id ->
        val group = summary.days.firstNotNullOfOrNull { day ->
            day.entries.find { it.group.id == id }?.group
        }
        if (group != null) SessionDetails(group, summary.paths, current.window.zone, busy,
            edit = { details = null; model.edit(group) },
            delete = { details = null; model.delete(group) },
            close = { details = null })
    }
    form?.let { SessionEditor(it, tree, busy, model::cancel, model::save) }
}

@Composable
private fun SessionCard(item: SessionDayEntry, paths: Map<Long, String>, zone: ZoneId, open: () -> Unit) {
    val group = item.group
    Surface(
        onClick = open, modifier = Modifier.fillMaxWidth().heightIn(min = Space.touch)
            .testTag("session-${group.id}-${item.startAt}"),
        color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(Space.page), verticalArrangement = Arrangement.spacedBy(Space.tiny)) {
            Text(group.assignment(paths), style = MaterialTheme.typography.titleMedium)
            Text(sessionRange(item.startAt, item.endAt, zone))
            Text("${focusDuration(item.activeMs)} · ${group.first.source.caption}",
                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SessionDetails(
    group: SessionGroup, paths: Map<Long, String>, zone: ZoneId, busy: Boolean,
    edit: () -> Unit, delete: () -> Unit, close: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = close, title = { Text("Session details") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Space.medium)) {
                item { Text(group.assignment(paths), style = MaterialTheme.typography.titleMedium) }
                item { Text("${group.first.source.caption} · ${focusDuration(group.activeMs)} active") }
                group.first.note?.let { note -> item { Text(note) } }
                item { Text("Focus intervals", style = MaterialTheme.typography.titleSmall) }
                items(group.intervals) { row ->
                    Text(sessionRange(row.startAt, row.endAt, zone, detailed = true))
                }
            }
        },
        confirmButton = { Button(onClick = edit, enabled = !busy) { Text("Edit") } },
        dismissButton = {
            FlowRow {
                TextButton(onClick = delete, enabled = !busy) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = close) { Text("Close") }
            }
        },
    )
}
