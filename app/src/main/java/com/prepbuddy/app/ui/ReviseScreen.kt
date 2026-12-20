package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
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
    val due = remember(tree, itemsById, today) {
        val leaves = tree?.subjects.orEmpty().flatMap { it.leaves() }.toSet()
        dueRevisions(itemsById.orEmpty().values.filter { it.nodeId in leaves }, today)
    }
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
                tree == null || itemsById == null -> item { Text("Loading revisions…") }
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
                    Text("Nothing due today", style = MaterialTheme.typography.titleLarge)
                    OutlinedButton(onClick = subjects) { Text("Browse subjects") }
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
