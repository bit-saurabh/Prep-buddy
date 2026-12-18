package com.prepbuddy.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = lightColorScheme(
    primary = Color(0xFF126350),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F2E5),
    onPrimaryContainer = Color(0xFF104A3D),
    secondaryContainer = Color(0xFFB9EBD6),
    onSecondaryContainer = Color(0xFF093D31),
    background = Color(0xFFF6F8F3),
    onBackground = Color(0xFF172F29),
    surface = Color(0xFFFEFFFB),
    onSurface = Color(0xFF172F29),
    onSurfaceVariant = Color(0xFF4B625A),
)

@Composable
fun PrepBuddyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
