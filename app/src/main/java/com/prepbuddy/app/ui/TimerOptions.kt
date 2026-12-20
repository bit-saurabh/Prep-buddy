package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import com.prepbuddy.app.domain.Pomodoro

@Composable
internal fun TimerSwitch(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Space.touch)
            .toggleable(checked, role = Role.Switch, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f).padding(end = Space.medium))
        Switch(checked, onCheckedChange = null)
    }
}

private fun String.positive() = toIntOrNull()?.takeIf { it > 0 }

@Composable
private fun NumberField(
    label: String, value: String, optional: Boolean = false, change: (String) -> Unit,
) {
    val invalid = (!optional || value.isNotEmpty()) && value.positive() == null
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value, { if (it.all(Char::isDigit)) change(it) },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            singleLine = true, isError = invalid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            placeholder = { if (optional) Text("No target") },
        )
        if (invalid) Text("Enter a positive whole number.", color = MaterialTheme.colorScheme.error)
    }
}

@Composable
internal fun MinutesDialog(title: String, minutes: Int, close: () -> Unit, save: (Int) -> Unit) {
    var value by rememberSaveable { mutableStateOf(minutes.toString()) }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) {
            NumberField("Minutes", value) { value = it }
        } },
        confirmButton = {
            Button(onClick = { value.positive()?.let(save) }, enabled = value.positive() != null) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PomodoroSheet(options: Pomodoro, close: () -> Unit, save: (Pomodoro) -> Unit) {
    var focus by rememberSaveable { mutableStateOf(options.focus.toString()) }
    var short by rememberSaveable { mutableStateOf(options.shortBreak.toString()) }
    var long by rememberSaveable { mutableStateOf(options.longBreak.toString()) }
    var every by rememberSaveable { mutableStateOf(options.longEvery.toString()) }
    var auto by rememberSaveable { mutableStateOf(options.autoStart) }
    var target by rememberSaveable { mutableStateOf(options.targetCycles?.toString().orEmpty()) }
    val valid = listOf(focus, short, long, every).all { it.positive() != null } &&
        (target.isEmpty() || target.positive() != null)
    ModalBottomSheet(
        onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = Space.large, vertical = Space.medium),
            verticalArrangement = Arrangement.spacedBy(Space.medium),
        ) {
            ScreenBar("Pomodoro options", close)
            NumberField("Focus (min)", focus) { focus = it }
            NumberField("Short break (min)", short) { short = it }
            NumberField("Long break (min)", long) { long = it }
            NumberField("Focus cycles before a long break", every) { every = it }
            TimerSwitch("Auto-start next phase", auto) { auto = it }
            NumberField("Target cycles (optional)", target, optional = true) { target = it }
            Button(enabled = valid, modifier = Modifier.fillMaxWidth(), onClick = {
                save(Pomodoro(focus.toInt(), short.toInt(), long.toInt(), every.toInt(), auto, target.positive()))
            }) { Text("Apply") }
        }
    }
}
