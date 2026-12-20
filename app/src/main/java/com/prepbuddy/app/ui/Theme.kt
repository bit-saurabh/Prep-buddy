package com.prepbuddy.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prepbuddy.app.domain.Priority

internal object Space {
    val tiny = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val page = 16.dp
    val large = 20.dp
    val section = 24.dp
    val bottom = 32.dp
    val touch = 48.dp
}

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)
internal val readingStyle = Typography().bodyLarge.copy(lineHeight = 26.sp)
internal val codeStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 21.sp)
private val typeScale = Typography().let {
    it.copy(
        titleLarge = it.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = it.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = it.labelMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
    )
}

internal val lightPalette = lightColorScheme(
    primary = Color(0xFF105E4C), onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F2E5), onPrimaryContainer = Color(0xFF104A3D),
    inversePrimary = Color(0xFF94E4CA),
    secondary = Color(0xFF265E50), onSecondary = Color.White,
    secondaryContainer = Color(0xFFB9EBD6), onSecondaryContainer = Color(0xFF093D31),
    tertiary = Color(0xFF475E70), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCEAF4), onTertiaryContainer = Color(0xFF243D50),
    error = Color(0xFF9F3533), onError = Color.White,
    errorContainer = Color(0xFFFFE2DD), onErrorContainer = Color(0xFF782623),
    background = Color(0xFFF6F8F3), onBackground = Color(0xFF172F29),
    surface = Color.White, onSurface = Color(0xFF172F29),
    surfaceVariant = Color(0xFFE3ECE6), onSurfaceVariant = Color(0xFF40574E),
    surfaceTint = Color(0xFF105E4C),
    inverseSurface = Color(0xFF19362F), inverseOnSurface = Color(0xFFF0FBF5),
    outline = Color(0xFF6C8278), outlineVariant = Color(0xFFC5D5CD), scrim = Color.Black,
    surfaceBright = Color.White, surfaceDim = Color(0xFFD5DFD8),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF4F8F5),
    surfaceContainer = Color(0xFFEEF4EF), surfaceContainerHigh = Color(0xFFEAF1EB),
    surfaceContainerHighest = Color(0xFFE0EBE4),
    primaryFixed = Color(0xFFD9F2E5), primaryFixedDim = Color(0xFF92E3C8),
    onPrimaryFixed = Color(0xFF063B30), onPrimaryFixedVariant = Color(0xFF104A3D),
    secondaryFixed = Color(0xFFD2F2E4), secondaryFixedDim = Color(0xFFACDFC9),
    onSecondaryFixed = Color(0xFF072D23), onSecondaryFixedVariant = Color(0xFF163D30),
    tertiaryFixed = Color(0xFFDCEAF4), tertiaryFixedDim = Color(0xFFBAD4E9),
    onTertiaryFixed = Color(0xFF142938), onTertiaryFixedVariant = Color(0xFF243D50),
)

internal val darkPalette = darkColorScheme(
    primary = Color(0xFF92E3C8), onPrimary = Color(0xFF063B30),
    primaryContainer = Color(0xFF164D40), onPrimaryContainer = Color(0xFFD1F7E7),
    inversePrimary = Color(0xFF105E4C),
    secondary = Color(0xFFB3EBD7), onSecondary = Color(0xFF123B2E),
    secondaryContainer = Color(0xFFACDFC9), onSecondaryContainer = Color(0xFF093D31),
    tertiary = Color(0xFFBAD4E9), onTertiary = Color(0xFF143449),
    tertiaryContainer = Color(0xFF324B5B), onTertiaryContainer = Color(0xFFD5EBFB),
    error = Color(0xFFFFB5AC), onError = Color(0xFF5A1919),
    errorContainer = Color(0xFF602A29), onErrorContainer = Color(0xFFFFDAD5),
    background = Color(0xFF0E1915), onBackground = Color(0xFFE5F2EB),
    surface = Color(0xFF182620), onSurface = Color(0xFFE5F2EB),
    surfaceVariant = Color(0xFF2D4038), onSurfaceVariant = Color(0xFFBDCEC4),
    surfaceTint = Color(0xFF92E3C8),
    inverseSurface = Color(0xFFE0EFE7), inverseOnSurface = Color(0xFF142D24),
    outline = Color(0xFF92A99C), outlineVariant = Color(0xFF445D52), scrim = Color.Black,
    surfaceBright = Color(0xFF33473E), surfaceDim = Color(0xFF101D17),
    surfaceContainerLowest = Color(0xFF09120F), surfaceContainerLow = Color(0xFF14221C),
    surfaceContainer = Color(0xFF1D2D26), surfaceContainerHigh = Color(0xFF23352D),
    surfaceContainerHighest = Color(0xFF2A3C34),
    primaryFixed = Color(0xFFD9F2E5), primaryFixedDim = Color(0xFF92E3C8),
    onPrimaryFixed = Color(0xFF063B30), onPrimaryFixedVariant = Color(0xFF104A3D),
    secondaryFixed = Color(0xFFD2F2E4), secondaryFixedDim = Color(0xFFACDFC9),
    onSecondaryFixed = Color(0xFF072D23), onSecondaryFixedVariant = Color(0xFF163D30),
    tertiaryFixed = Color(0xFFDCEAF4), tertiaryFixedDim = Color(0xFFBAD4E9),
    onTertiaryFixed = Color(0xFF142938), onTertiaryFixedVariant = Color(0xFF243D50),
)

internal fun ColorScheme.priorityInk(priority: Priority) = when (priority) {
    Priority.HIGH -> error
    Priority.MEDIUM -> if (this == darkPalette) Color(0xFFFFCB78) else Color(0xFF804C00)
    Priority.LOW -> tertiary
}

@Composable
fun PrepBuddyTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Space.touch) {
        MaterialTheme(
            colorScheme = if (dark) darkPalette else lightPalette,
            typography = typeScale, shapes = shapes, content = content,
        )
    }
}
