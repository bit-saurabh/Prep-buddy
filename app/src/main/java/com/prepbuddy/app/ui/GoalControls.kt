package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.domain.goals

@Composable
internal fun GoalControls(model: SettingsViewModel, home: Boolean) {
    val data by model.overview.collectAsStateWithLifecycle()
    val days = data ?: return
    val targets = days.targets
    var edit by remember { mutableStateOf("") }
    if (home) OutlinedCard(onClick = { edit = "Goals" }, modifier = Modifier.fillMaxWidth()) {
        val goals = goals(days.summary.byDate, days.today, targets)
        Column(Modifier.padding(Space.page), verticalArrangement = Arrangement.spacedBy(Space.small)) {
            goals.forEachIndexed { index, goal ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.page)) {
                    CircularProgressIndicator(progress = { goal.fraction }, modifier = Modifier.size(48.dp),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant)
                    Column {
                        Text((if (index == 0) "Today" else "This week") + if (goal.reached) " · Goal reached" else "",
                            style = MaterialTheme.typography.titleMedium)
                        Text("${goal.minutes} / ${goal.target} min")
                    }
                }
            }
        }
    } else OutlinedButton(onClick = { edit = "Goals" }) { Text("Study goals") }
    when (edit) {
        "Goals" -> AlertDialog(onDismissRequest = { edit = "" }, title = { Text("Study goals") },
            text = {
                Column {
                    OutlinedButton(onClick = { edit = "Daily" }) { Text("Daily · ${targets.daily} min") }
                    OutlinedButton(onClick = { edit = "Weekly" }) {
                        Text("Weekly · " + (targets.weekly?.let { "$it min" } ?: "Off"))
                    }
                    if (targets.weekly != null) TextButton(onClick = { model.targets(targets.copy(weekly = null)) }) {
                        Text("Turn off weekly goal")
                    }
                }
            }, confirmButton = { TextButton(onClick = { edit = "" }) { Text("Done") } })
        "Daily", "Weekly" -> {
            val daily = edit == "Daily"
            MinutesDialog("$edit goal", if (daily) targets.daily else targets.weekly ?: 1680, { edit = "Goals" }) {
                model.targets(if (daily) targets.copy(daily = it) else targets.copy(weekly = it))
                edit = ""
            }
        }
    }
}
