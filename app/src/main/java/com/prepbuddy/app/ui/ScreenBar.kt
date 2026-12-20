package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.prepbuddy.app.R

@Composable
internal fun ScreenBar(
    title: String, back: (() -> Unit)? = null, action: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Space.touch).padding(vertical = Space.tiny),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (back != null) IconButton(onClick = back) {
            Icon(painterResource(R.drawable.ic_next), "Back", Modifier.rotate(180f))
        }
        Text(title, Modifier.weight(1f).semantics { heading() },
            style = if (LocalDensity.current.fontScale > 1.3f) MaterialTheme.typography.titleMedium
                else MaterialTheme.typography.titleLarge)
        action()
    }
}

@Composable
internal fun EmptyAction(text: String, label: String, action: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = Space.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.medium),
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = action) { Text(label) }
    }
}
