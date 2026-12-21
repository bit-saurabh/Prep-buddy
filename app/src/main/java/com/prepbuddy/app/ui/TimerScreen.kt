package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.data.TimerCommand
import com.prepbuddy.app.data.TimerDefaults
import com.prepbuddy.app.data.TimerSnapshot
import com.prepbuddy.app.domain.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TimerMode.label get() = when (this) {
    TimerMode.STOPWATCH -> "Stopwatch"
    TimerMode.COUNTDOWN -> "Countdown"
    TimerMode.POMODORO -> "Pomodoro"
}

private val TimerPhase.label get() = when (this) {
    TimerPhase.FOCUS -> "Focus"
    TimerPhase.SHORT_BREAK -> "Short break"
    TimerPhase.LONG_BREAK -> "Long break"
}

internal fun timerDigits(millis: Long, roundUp: Boolean = false): String {
    val seconds = millis / 1000 + if (roundUp && millis % 1000 != 0L) 1 else 0
    fun Long.pair() = toString().padStart(2, '0')
    val hours = seconds / 3600
    val prefix = if (hours > 0) "${hours.pair()}:" else ""
    return "$prefix${(seconds / 60 % 60).pair()}:${(seconds % 60).pair()}"
}

@Composable
internal fun TimerScreen(model: TimerViewModel, tree: StudyTree?) {
    val latest by model.snapshot.collectAsStateWithLifecycle()
    val preferences by model.defaults.collectAsStateWithLifecycle()
    val pending by model.assignment.collectAsStateWithLifecycle()
    val failure by model.failure.collectAsStateWithLifecycle()
    val current = latest
    val defaults = preferences
    val names = remember(tree) { tree?.topicNames().orEmpty() }
    val view = LocalView.current
    LifecycleResumeEffect(view, defaults?.keepScreenOn) {
        val previous = view.keepScreenOn
        if (defaults?.keepScreenOn == true) view.keepScreenOn = true
        onPauseOrDispose { view.keepScreenOn = previous }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = Space.page, end = Space.page, bottom = Space.bottom),
        verticalArrangement = Arrangement.spacedBy(Space.medium),
    ) {
        failure?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = model::refresh) { Text("Retry") }
        }
        if (current == null || defaults == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            return@Column
        }
        val state = current.state
        val idle = state.status == TimerStatus.IDLE
        val selected = if (pending != null) pending?.id else defaults.setup.nodeId
        val setup = if (idle) defaults.setup.copy(nodeId = selected?.takeIf { it in names }) else state.setup
        if (idle) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                TimerMode.entries.forEach { mode ->
                    FilterChip(setup.mode == mode, { model.configure(setup.copy(mode = mode)) },
                        label = { Text(mode.label) })
                }
            }
        }
        TimerFace(model, current, setup, defaults, ready = tree != null || selected == null)
        if (idle) {
            SetupControls(model, setup, defaults, names, tree)
        } else {
            Text("Studying", style = MaterialTheme.typography.labelLarge)
            Text(names[setup.nodeId] ?: if (setup.nodeId == null) "Unassigned" else "Unavailable topic")
            pending?.id?.let { names[it] }?.let { Text("Next session · $it") }
        }
        HorizontalDivider()
        TimerSwitch("Keep screen on while this screen is open", defaults.keepScreenOn, model::keepScreenOn)
    }
}

@Composable
private fun TimerFace(
    model: TimerViewModel, snapshot: TimerSnapshot, setup: TimerSetup, defaults: TimerDefaults, ready: Boolean,
) {
    val state = snapshot.state
    val running = state.status == TimerStatus.RUNNING
    val finished = state.status == TimerStatus.FINISHED
    val idle = state.status == TimerStatus.IDLE
    val scope = rememberCoroutineScope()
    var now by remember(state.generation) { mutableLongStateOf(model.now()) }
    LifecycleResumeEffect(state.generation) {
        // Repaint only. Never increment an elapsed counter or use the display to advance a phase.
        val redraw = if (running) scope.launch {
            while (true) {
                now = model.now()
                delay(250)
            }
        } else null
        onPauseOrDispose { redraw?.cancel() }
    }
    val remaining = if (idle) when (setup.mode) {
        TimerMode.STOPWATCH -> null
        TimerMode.COUNTDOWN -> setup.countdown * MINUTE_MS
        TimerMode.POMODORO -> setup.pomodoro.focus * MINUTE_MS
    } else state.durationMs?.minus(state.elapsed(now))
    val digits = if (finished) timerDigits(snapshot.groupMs)
        else timerDigits(remaining ?: state.elapsed(now), roundUp = remaining != null)
    val status = when (state.status) {
        TimerStatus.IDLE -> "Ready to focus?"
        TimerStatus.RUNNING -> "Running"
        TimerStatus.PAUSED -> "Paused"
        TimerStatus.FINISHED -> "Finished"
        TimerStatus.WAITING_FOR_NEXT -> "Waiting for next phase"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            Modifier.padding(Space.page), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.small),
        ) {
            Text(status, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            if (!idle && !finished) {
                val target = setup.pomodoro.targetCycles?.let { " of $it" }.orEmpty()
                Text(state.phase?.let { "${it.label} · Cycle ${state.cycle}$target" } ?: setup.mode.label,
                    textAlign = TextAlign.Center)
            }
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // Keep the complete time on one line even when a long stopwatch gains an hours field.
                val fit = maxWidth.value / (digits.length * 0.66f * LocalDensity.current.fontScale)
                Text(digits, fontSize = minOf(58f, fit).sp, fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            if (finished) {
                Text(if (snapshot.saved) "Session saved · ${snapshot.groupMs / MINUTE_MS} min of focus"
                    else "Below the ${defaults.minimumMinutes} min minimum. This session hasn’t been saved.",
                    textAlign = TextAlign.Center)
            }
            TimerActions(model, snapshot, setup, defaults.minimumMinutes, ready)
            Text("Today: ${snapshot.todayMs(now) / MINUTE_MS} min", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun TimerActions(
    model: TimerViewModel, snapshot: TimerSnapshot, setup: TimerSetup, minimum: Int, ready: Boolean,
) {
    val state = snapshot.state
    var discard by rememberSaveable(state.groupId) { mutableStateOf(false) }
    val short by model.confirmShort.collectAsStateWithLifecycle()
    val explain = LocalExplainNotifications.current
    fun send(action: TimerCommand) {
        if (action == TimerCommand.START) explain()
        model.command(action, state.generation, setup)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.CenterHorizontally)) {
        when (state.status) {
            TimerStatus.IDLE -> Button(onClick = { send(TimerCommand.START) }, enabled = ready,
                modifier = Modifier.fillMaxWidth()) { Text("Start") }
            TimerStatus.RUNNING -> Button(onClick = { send(TimerCommand.PAUSE) }) { Text("Pause") }
            TimerStatus.PAUSED -> Button(onClick = { send(TimerCommand.RESUME) }) { Text("Resume") }
            TimerStatus.WAITING_FOR_NEXT -> Button(onClick = { send(TimerCommand.RESUME) }) {
                Text("Start ${state.phase?.label?.lowercase()}")
            }
            TimerStatus.FINISHED -> if (snapshot.saved) {
                Button(onClick = { send(TimerCommand.ACKNOWLEDGE) }) { Text("Done") }
            }
        }
        if (state.status != TimerStatus.IDLE && !snapshot.saved) {
            if (state.status != TimerStatus.FINISHED) {
                OutlinedButton(onClick = { send(TimerCommand.STOP) }) { Text("Stop") }
            }
            TextButton(onClick = { discard = true }) { Text("Discard") }
        }
    }
    if ((discard || short) && !snapshot.saved && state.groupId != null) {
        val close = { discard = false; model.cancelDiscard() }
        AlertDialog(
            onDismissRequest = close,
            title = { Text("Discard session?") },
            text = { Text(if (short) "This session has less than $minimum min of focus. Keep it to continue studying."
                else "This removes all focus time from this session.") },
            confirmButton = { Button(onClick = { close(); send(TimerCommand.DISCARD) }) { Text("Discard") } },
            dismissButton = { TextButton(onClick = close) { Text("Keep session") } },
        )
    }
}

@Composable
private fun SetupControls(
    model: TimerViewModel, setup: TimerSetup, defaults: TimerDefaults,
    names: Map<Long, String>, tree: StudyTree?,
) {
    var custom by rememberSaveable { mutableStateOf(false) }
    var options by rememberSaveable { mutableStateOf(false) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var minimum by rememberSaveable { mutableStateOf(false) }
    when (setup.mode) {
        TimerMode.COUNTDOWN -> {
            Text("Duration in minutes", style = MaterialTheme.typography.labelLarge)
            val presets = listOf(15, 25, 45, 60)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                presets.forEach { minutes ->
                    FilterChip(setup.countdown == minutes, { model.configure(setup.copy(countdown = minutes)) },
                        label = { Text("$minutes") })
                }
                FilterChip(setup.countdown !in presets, { custom = true }, label = { Text("Custom") })
            }
        }
        TimerMode.POMODORO -> {
            val p = setup.pomodoro
            Text("${p.focus} min focus · ${p.shortBreak} min break · ${p.longBreak} min long break")
            Text(if (p.autoStart) "Auto-start on" else "Manual start between phases",
                style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = { options = true }) { Text("Pomodoro options") }
        }
        TimerMode.STOPWATCH -> Unit
    }
    Text("Subject or topic", style = MaterialTheme.typography.labelLarge)
    OutlinedButton(onClick = { picking = true }, enabled = tree != null, modifier = Modifier.fillMaxWidth()) {
        Text(names[setup.nodeId] ?: "Unassigned")
    }
    TextButton(onClick = { minimum = true }) { Text("Minimum to save · ${defaults.minimumMinutes} min") }
    if (picking) {
        val recent = defaults.recent.mapNotNull { id -> names[id]?.let { id to it } }.toMap()
        TopicPicker(tree?.subjects.orEmpty(), setup.nodeId, { picking = false }, recent) {
            model.assign(it)
            picking = false
        }
    }
    if (custom) MinutesDialog("Custom countdown", setup.countdown, { custom = false }) {
        model.configure(setup.copy(countdown = it))
        custom = false
    }
    if (options) PomodoroSheet(setup.pomodoro, { options = false }) {
        model.configure(setup.copy(pomodoro = it))
        options = false
    }
    if (minimum) MinutesDialog("Minimum focus to save", defaults.minimumMinutes, { minimum = false }) {
        model.minimum(it)
        minimum = false
    }
}
