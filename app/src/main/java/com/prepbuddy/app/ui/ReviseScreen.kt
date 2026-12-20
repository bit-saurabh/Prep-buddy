package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.prepbuddy.app.domain.*
import java.time.LocalDate

@Composable
internal fun ReviseScreen(
    tree: StudyTree?,
    itemsById: Map<Long, Revision>?,
    history: List<ReviewRecord>,
    today: LocalDate,
    review: (Revision, Rating) -> Unit,
    subjects: () -> Unit,
    open: (Long) -> Unit,
) {
    var past by rememberSaveable { mutableStateOf(false) }
    val names = remember(tree) { tree?.topicNames().orEmpty() }
    val queue = remember(tree, itemsById, today) {
        if (tree != null && itemsById != null) tree.revisionQueue(itemsById.values, today) else null
    }
    val due = queue?.due.orEmpty()
    key(past) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(Space.page),
            verticalArrangement = Arrangement.spacedBy(Space.medium)) {
            item {
                ScreenBar("Revise")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                    FilterChip(!past, { past = false }, label = { Text("Due · ${due.size}") })
                    FilterChip(past, { past = true }, label = { Text("History") })
                }
            }
            when {
                queue == null -> item { Text("Loading revisions…") }
                past -> {
                    if (history.isEmpty()) item { EmptyAction("Your completed reviews will appear here.", "View due") { past = false } }
                    items(history, key = { it.id }) { record ->
                        Column {
                            Text(names[record.nodeId] ?: record.title, style = MaterialTheme.typography.titleMedium)
                            Text("${record.date.friendly(today)} · ${record.rating.caption} · Step ${record.before + 1} → ${record.after + 1}")
                        }
                    }
                }
                due.isEmpty() -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(Space.small)) {
                        Text("Nothing due today", style = MaterialTheme.typography.titleLarge)
                        val next = queue.next
                        if (next == null) {
                            Text("No topics in revision yet. With Auto-enrol on, topics are added the first time you mark them Done. You can also enrol a topic from its notes.")
                            OutlinedButton(onClick = subjects) { Text("Browse subjects") }
                        } else {
                            val date = next.due.friendly(today, relativeTomorrow = false)
                            Text("Next: ${names.getValue(next.nodeId)} on $date", style = MaterialTheme.typography.titleMedium)
                            val label = if (queue.enrolled == 1) "topic" else "topics"
                            Text("${queue.enrolled} $label in revision", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                else -> {
                    item { Text("Tap a topic for notes. Done rates it Medium.") }
                    items(due, key = { it.item.nodeId }) { (item, days) ->
                        Card(modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.fillMaxWidth().clickable(onClickLabel = "Open notes") {
                                open(item.nodeId)
                            }.padding(Space.page), verticalArrangement = Arrangement.spacedBy(Space.small)) {
                                Text(names.getValue(item.nodeId), style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                Text(when (days) {
                                    0L -> "Due today"
                                    1L -> "1 day overdue"
                                    else -> "$days days overdue"
                                }, color = if (days > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                Text("Last rating · ${item.lastRating?.caption ?: "None"}")
                            }
                            FlowRow(Modifier.padding(start = Space.page, end = Space.page, bottom = Space.medium),
                                horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                                Button(onClick = { review(item, Rating.MEDIUM) }) { Text("Done") }
                                OutlinedButton(onClick = { review(item, Rating.EASY) }) { Text("Easy") }
                                OutlinedButton(onClick = { review(item, Rating.HARD) }) { Text("Hard") }
                            }
                        }
                    }
                }
            }
            if (!past && queue != null && queue.enrolled > 0) {
                item {
                    Text("Upcoming", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                }
                if (queue.upcoming.isEmpty()) item { Text("No later reviews scheduled.") }
                items(queue.upcoming, key = { "upcoming-${it.nodeId}" }) { item ->
                    OutlinedCard(onClick = { open(item.nodeId) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(Space.page), verticalArrangement = Arrangement.spacedBy(Space.tiny)) {
                            Text(names.getValue(item.nodeId), style = MaterialTheme.typography.titleMedium)
                            Text(item.due.friendly(today), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RevisionControl(today: LocalDate, item: Revision?, enabled: Boolean, change: (Boolean) -> Unit) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.fillMaxWidth().padding(Space.medium)) {
            when {
                !enabled -> Text("Loading revision…")
                item == null -> Text("Not in revision")
                else -> {
                    Text("In revision · Next due ${item.due.friendly(today, overdue = true)}", fontWeight = FontWeight.SemiBold)
                    item.lastRating?.let { Text("Last rating · ${it.caption}") }
                }
            }
            if (enabled) OutlinedButton(onClick = { change(item == null) }) {
                Text(if (item == null) "Enrol" else "Un-enrol")
            }
        }
    }
}
