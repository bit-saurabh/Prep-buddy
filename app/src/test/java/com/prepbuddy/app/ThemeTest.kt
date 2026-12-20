package com.prepbuddy.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.prepbuddy.app.domain.Priority
import com.prepbuddy.app.ui.*
import kotlin.test.Test
import kotlin.test.assertTrue

class ThemeTest {
    private fun contrast(ink: Color, paper: Color) {
        val a = ink.luminance()
        val b = paper.luminance()
        val ratio = (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
        assertTrue(ratio >= 4.5, "$ink on $paper has contrast $ratio")
    }

    @Test fun bothSchemesHaveReadableLabels() {
        for (scheme in listOf(lightPalette, darkPalette)) with(scheme) {
            for (paper in listOf(surface, background, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest)) {
                for (ink in listOf(onSurface, onSurfaceVariant, primary, secondary, error)) contrast(ink, paper)
            }
            contrast(onBackground, background)
            contrast(onPrimary, primary)
            contrast(onPrimaryContainer, primaryContainer)
            contrast(primary, primaryContainer)
            contrast(onSecondaryContainer, secondaryContainer)
            contrast(onErrorContainer, errorContainer)
            contrast(inverseOnSurface, inverseSurface)
            contrast(inversePrimary, inverseSurface)
            for (priority in Priority.entries) contrast(priorityInk(priority), surface)
        }
    }
}
