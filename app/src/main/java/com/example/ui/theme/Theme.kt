package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Sistem"),
    LIGHT("light", "Terang"),
    DARK("dark", "Gelap");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}

@Immutable
data class ExamExtendedColors(
    val isDark: Boolean,
    val cardContainer: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val heroGradientStart: Color,
    val heroGradientMid: Color,
    val heroGradientEnd: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val successContainer: Color,
    val successContent: Color,
    val warningContainer: Color,
    val warningContent: Color,
    val dangerContainer: Color,
    val dangerContent: Color,
    val codeText: Color,
    val subtleChipBg: Color
)

private val DarkExtendedColors = ExamExtendedColors(
    isDark = true,
    cardContainer = NavyCard,
    cardElevated = NavyCardElevated,
    cardBorder = NavyOutline,
    heroGradientStart = NavyCard,
    heroGradientMid = Color(0xFF1A2547),
    heroGradientEnd = Color(0xFF0E2A45),
    accentPrimary = CyanPrimary,
    accentSecondary = IndigoAccent,
    successContainer = EmeraldDeep.copy(alpha = 0.72f),
    successContent = Color(0xFF34D399),
    warningContainer = Color(0xFF451A03).copy(alpha = 0.7f),
    warningContent = Color(0xFFFBBF24),
    dangerContainer = CrimsonDeep.copy(alpha = 0.6f),
    dangerContent = RoseDanger,
    codeText = CyanPrimary,
    subtleChipBg = Color(0xFF1E293B)
)

private val LightExtendedColors = ExamExtendedColors(
    isDark = false,
    cardContainer = LightCard,
    cardElevated = LightCardElevated,
    cardBorder = LightOutline,
    heroGradientStart = Color(0xFFFFFFFF),
    heroGradientMid = Color(0xFFEEF4FF),
    heroGradientEnd = Color(0xFFE0F2FE),
    accentPrimary = CyanDeep,
    accentSecondary = IndigoDeep,
    successContainer = EmeraldTintLight,
    successContent = EmeraldLight,
    warningContainer = AmberTintLight,
    warningContent = Color(0xFFB45309),
    dangerContainer = CrimsonTintLight,
    dangerContent = CrimsonAlert,
    codeText = CyanDeep,
    subtleChipBg = Color(0xFFE2E8F0)
)

val LocalExamColors = staticCompositionLocalOf { DarkExtendedColors }

private val ExamDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = NavyBg,
    primaryContainer = CyanDeep,
    onPrimaryContainer = SlateTextPrimary,
    secondary = IndigoAccent,
    onSecondary = NavyBg,
    secondaryContainer = IndigoDeep,
    onSecondaryContainer = SlateTextPrimary,
    tertiary = Color(0xFF34D399),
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

private val ExamLightColorScheme = lightColorScheme(
    primary = CyanDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = IndigoDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF312E81),
    tertiary = EmeraldLight,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldTintLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = LightBg,
    onBackground = InkTextPrimary,
    surface = LightSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = LightCardElevated,
    onSurfaceVariant = InkTextSecondary,
    surfaceContainerLow = LightBg,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightCardElevated,
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E8F0),
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonTintLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

@Composable
fun MyApplicationTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) ExamDarkColorScheme else ExamLightColorScheme
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExamColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
