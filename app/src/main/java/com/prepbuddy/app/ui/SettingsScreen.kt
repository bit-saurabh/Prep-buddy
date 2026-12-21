package com.prepbuddy.app.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.selection.toggleable
import com.prepbuddy.app.BuildConfig
import com.prepbuddy.app.domain.revisionIntervals
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import com.prepbuddy.app.data.ThemeChoice

@Composable
internal fun SettingsScreen(state: ImportState, onSync: () -> Unit, onBack: () -> Unit,
    choice: ThemeChoice, failed: Boolean, select: (ThemeChoice) -> Unit,
    autoEnrol: Boolean?, setAutoEnrol: (Boolean) -> Unit, extras: @Composable () -> Unit, diagnostics: () -> Unit,
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = Space.section, vertical = Space.medium),
        verticalArrangement = Arrangement.spacedBy(Space.page),
    ) {
        ScreenBar("Settings", back = onBack)
        Text("Appearance", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge)
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        Column(Modifier.selectableGroup()) {
            ThemeChoice.entries.forEach { option ->
                val selected = option == choice
                Row(
                    Modifier.fillMaxWidth().heightIn(min = Space.touch)
                        .selectable(selected, role = Role.RadioButton) { select(option) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.medium),
                ) {
                    RadioButton(selected, onClick = null)
                    Text(option.caption)
                }
            }
        }
        if (failed) Text("Couldn’t save your preference. Try again.", color = MaterialTheme.colorScheme.error)
        Text("Study content", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge)
        Text("Refresh the eight study files bundled with this version. Your edits and progress on matching topics are kept.")
        Text("Renamed or moved headings with a new key start fresh. The previous topics are archived.")
        val busy = state == ImportState.LOADING || state == ImportState.SYNCING
        Button(onClick = onSync, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text("Re-sync study material")
        }
        when (state) {
            ImportState.LOADING, ImportState.SYNCING -> Text("Reading study files…")
            ImportState.SYNCED -> Text("Study material is up to date.", color = MaterialTheme.colorScheme.primary)
            ImportState.FAILED -> Text("Couldn’t import the files. Your saved data is unchanged. Try again.", color = MaterialTheme.colorScheme.error)
            ImportState.READY -> Unit
        }
        Text("Revision", Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth().heightIn(min = Space.touch)
            .toggleable(value = autoEnrol == true, enabled = autoEnrol != null,
                role = Role.Switch, onValueChange = setAutoEnrol),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.medium)) {
            Column(Modifier.weight(1f)) {
                Text("Auto-enrol", style = MaterialTheme.typography.titleMedium)
                Text("Add a topic to revision the first time you mark it Done.")
            }
            Switch(checked = autoEnrol == true, onCheckedChange = null, enabled = autoEnrol != null)
        }
        Text("Revision intervals · ${revisionIntervals.joinToString(" / ")} days")
        extras()
        OutlinedButton(onClick = diagnostics, modifier = Modifier.fillMaxWidth()) { Text("Diagnostics") }
        Text("About", Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge)
        Text("Prep Buddy ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})")
        Spacer(Modifier.height(Space.small))
    }
}
