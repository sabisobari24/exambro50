package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ExamDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = NavyBg,
    primaryContainer = CyanDeep,
    onPrimaryContainer = SlateTextPrimary,
    secondary = IndigoAccent,
    onSecondary = NavyBg,
    secondaryContainer = IndigoDeep,
    onSecondaryContainer = SlateTextPrimary,
    tertiary = EmeraldSecure,
    onTertiary = NavyBg,
    tertiaryContainer = EmeraldDeep,
    onTertiaryContainer = Color(0xFFECFDF5),
    background = NavyBg,
    onBackground = SlateTextPrimary,
    surface = NavySurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavyCard,
    surfaceContainerHigh = NavyCardElevated,
    outline = NavyOutline,
    outlineVariant = Color(0xFF1E2D44),
    error = RoseDanger,
    onError = NavyBg,
    errorContainer = CrimsonDeep,
    onErrorContainer = Color(0xFFFECDD3)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ExamDarkColorScheme,
        typography = Typography,
        content = content
    )
}
