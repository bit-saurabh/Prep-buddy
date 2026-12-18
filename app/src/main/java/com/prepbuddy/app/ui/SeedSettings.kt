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
import androidx.compose.ui.unit.dp

@Composable
internal fun SeedSettings(state: ImportState, onSync: () -> Unit, onBack: () -> Unit) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) { Text("Back to Home") }
        Text("Settings", style = MaterialTheme.typography.headlineLarge)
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
