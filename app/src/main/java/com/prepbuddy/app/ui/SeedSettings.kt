package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
internal fun SeedSettings(state: ImportState, onSync: () -> Unit, onBack: () -> Unit,
    choice: ThemeChoice, failed: Boolean, select: (ThemeChoice) -> Unit,
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = Space.section, vertical = Space.medium),
        verticalArrangement = Arrangement.spacedBy(Space.page),
    ) {
        TextButton(onClick = onBack) { Text("Back to Home") }
        Text("Settings", style = MaterialTheme.typography.headlineLarge)
        Text("Theme", style = MaterialTheme.typography.titleLarge)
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
        if (failed) Text("Couldn’t save theme. Try again.", color = MaterialTheme.colorScheme.error)
        Text("Study material", style = MaterialTheme.typography.titleLarge)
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
    }
}
