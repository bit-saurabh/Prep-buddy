package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.prepbuddy.app.R
import com.prepbuddy.app.domain.TaskEntry
import java.time.LocalDate

@Composable
internal fun TaskCard(
    entry: TaskEntry, today: LocalDate, topics: Map<Long, String>, open: (Long) -> Unit,
    edit: () -> Unit, delete: () -> Unit, tick: (Boolean) -> Unit,
) {
    val task = entry.task
    val colors = MaterialTheme.colorScheme
    val future = entry.occurrence && entry.date != today && !entry.done
    val date = entry.date?.friendly(today, entry.overdue) ?: "No date"
    var menu by remember { mutableStateOf(false) }
    Card(onClick = edit, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface)) {
        Row(Modifier.fillMaxWidth().padding(Space.tiny), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(entry.done, tick, enabled = !future,
                modifier = Modifier.semantics { contentDescription = "Complete ${task.title}" })
            Text(task.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, textDecoration = if (entry.done) TextDecoration.LineThrough else null)
            Box {
                IconButton(onClick = { menu = true }) {
                    Icon(painterResource(R.drawable.ic_more), "Options for ${task.title}")
                }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem(text = { Text("Edit") }, onClick = { menu = false; edit() })
                    DropdownMenuItem(text = { Text("Delete", color = colors.error) },
                        onClick = { menu = false; delete() })
                }
            }
        }
        Column(Modifier.padding(start = Space.page, end = Space.page, bottom = Space.medium),
            verticalArrangement = Arrangement.spacedBy(Space.small)) {
            val dayLabel = when {
                !future -> date
                date == "Tomorrow" -> "Due tomorrow"
                else -> "Due $date"
            }
            Text(listOfNotNull(dayLabel, task.time?.display()).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = if (entry.overdue) colors.error else colors.onSurface)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small),
                verticalArrangement = Arrangement.spacedBy(Space.tiny)) {
                val ink = colors.priorityInk(task.priority)
                Surface(color = ink.copy(alpha = 0.08f), shape = MaterialTheme.shapes.small) {
                    Text(task.priority.caption, Modifier.padding(horizontal = Space.small, vertical = Space.tiny),
                        color = ink, style = MaterialTheme.typography.labelMedium)
                }
                task.recurrence?.let {
                    Text("↻  ${it.rule.caption}", Modifier.padding(vertical = Space.tiny),
                        style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                }
            }
            task.nodeId?.let { id ->
                val name = topics[id]
                if (name != null) {
                    FilledTonalButton(onClick = { open(id) }, shape = MaterialTheme.shapes.medium) {
                        Icon(painterResource(R.drawable.ic_subjects), null)
                        Spacer(Modifier.width(Space.small))
                        Text(name)
                    }
                } else Text("Unavailable topic", color = colors.onSurfaceVariant)
            }
            if (task.notes.isNotBlank()) Text(task.notes, maxLines = 2, overflow = TextOverflow.Ellipsis,
                color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
