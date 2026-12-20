package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class ApexExtendedColors(
    val cardBorder: Color,
    val success: Color,
    val warning: Color,
    val isDark: Boolean,
    val isAmoled: Boolean,
    val reducedMotion: Boolean,
    val secondaryAccent: Color
)

val LocalApexColors = staticCompositionLocalOf {
    ApexExtendedColors(
        cardBorder = ApexCardBorderDark,
        success = ApexSuccessGreen,
        warning = ApexWarningAmber,
        isDark = true,
        isAmoled = false,
        reducedMotion = false,
        secondaryAccent = ApexAccentPurple
    )
}

private fun buildDarkColorScheme(accent: AccentOption, amoled: Boolean): ColorScheme =
    darkColorScheme(
        primary = accent.primary,
        onPrimary = Color.White,
        primaryContainer = accent.primary.copy(alpha = 0.2f),
        onPrimaryContainer = Color(0xFFE0ECFF),
        secondary = accent.secondary,
        onSecondary = Color.White,
        secondaryContainer = accent.secondary.copy(alpha = 0.2f),
        onSecondaryContainer = Color(0xFFEDE9FE),
        tertiary = ApexSuccessGreen,
        onTertiary = Color(0xFF052E16),
        tertiaryContainer = ApexSuccessGreen.copy(alpha = 0.16f),
        onTertiaryContainer = Color(0xFFDCFCE7),
        error = ApexErrorRed,
        onError = Color.White,
        errorContainer = ApexErrorRed.copy(alpha = 0.18f),
        onErrorContainer = Color(0xFFFEE2E2),
        background = if (amoled) ApexBgAmoled else ApexBgDark,
        onBackground = ApexTextPrimaryDark,
        surface = if (amoled) ApexSurfaceAmoled else ApexSurfaceDark,
        onSurface = ApexTextPrimaryDark,
        surfaceVariant = if (amoled) ApexCardAmoled else ApexCardDark,
        onSurfaceVariant = ApexTextSecondaryDark,
        surfaceContainerLowest = if (amoled) Color.Black else Color(0xFF080D19),
        surfaceContainerLow = if (amoled) Color(0xFF060A12) else ApexSurfaceDark,
        surfaceContainer = if (amoled) Color(0xFF0C1220) else Color(0xFF162032),
        surfaceContainerHigh = if (amoled) ApexCardAmoled else ApexCardDark,
        surfaceContainerHighest = if (amoled) Color(0xFF1A2332) else ApexCardElevatedDark,
        outline = if (amoled) ApexCardBorderAmoled else ApexCardBorderDark,
        outlineVariant = if (amoled) Color(0xFF172030) else Color(0xFF1F2B3F)
    )

private fun buildLightColorScheme(accent: AccentOption): ColorScheme =
    lightColorScheme(
        primary = accent.primary,
        onPrimary = Color.White,
        primaryContainer = accent.primary.copy(alpha = 0.12f),
        onPrimaryContainer = accent.primary,
        secondary = accent.secondary,
        onSecondary = Color.White,
        secondaryContainer = accent.secondary.copy(alpha = 0.12f),
        onSecondaryContainer = accent.secondary,
        tertiary = ApexSuccessGreen,
        onTertiary = Color.White,
        tertiaryContainer = ApexSuccessGreen.copy(alpha = 0.14f),
        onTertiaryContainer = Color(0xFF166534),
        error = ApexErrorRed,
        onError = Color.White,
        errorContainer = ApexErrorRed.copy(alpha = 0.12f),
        onErrorContainer = Color(0xFFB91C1C),
        background = ApexBgLight,
        onBackground = ApexTextPrimaryLight,
        surface = ApexSurfaceLight,
        onSurface = ApexTextPrimaryLight,
        surfaceVariant = ApexCardLight,
        onSurfaceVariant = ApexTextSecondaryLight,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF8FAFC),
        surfaceContainer = Color(0xFFF1F5F9),
        surfaceContainerHigh = Color(0xFFE9EFF6),
        surfaceContainerHighest = Color(0xFFE2E8F0),
        outline = ApexCardBorderLight,
        outlineVariant = Color(0xFFEFF3F8)
    )

val ApexShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ApexHabitsTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentOption: AccentOption = AccentOption.BLUE,
    fontScale: Float = 1.0f,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    val isAmoled = themeMode == ThemeMode.AMOLED
    val colorScheme = if (isDark) buildDarkColorScheme(accentOption, isAmoled) else buildLightColorScheme(accentOption)
    val extendedColors = ApexExtendedColors(
        cardBorder = when {
            isAmoled -> ApexCardBorderAmoled
            isDark -> ApexCardBorderDark
            else -> ApexCardBorderLight
        },
        success = ApexSuccessGreen,
        warning = ApexWarningAmber,
        isDark = isDark,
        isAmoled = isAmoled,
        reducedMotion = reducedMotion,
        secondaryAccent = accentOption.secondary
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalApexColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildApexTypography(fontScale),
            shapes = ApexShapes,
            content = content
        )
    }
}

object ApexTheme {
    val extended: ApexExtendedColors
        @Composable get() = LocalApexColors.current
}
