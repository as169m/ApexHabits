package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Apex Habits Signature Palette
val ApexBgDark = Color(0xFF0B1120)
val ApexSurfaceDark = Color(0xFF111827)
val ApexCardDark = Color(0xFF1E293B)
val ApexCardBorderDark = Color(0xFF293548)
val ApexCardElevatedDark = Color(0xFF243044)

val ApexBgAmoled = Color(0xFF000000)
val ApexSurfaceAmoled = Color(0xFF090D16)
val ApexCardAmoled = Color(0xFF111827)
val ApexCardBorderAmoled = Color(0xFF1F2937)

val ApexBgLight = Color(0xFFF8FAFC)
val ApexSurfaceLight = Color(0xFFFFFFFF)
val ApexCardLight = Color(0xFFF1F5F9)
val ApexCardBorderLight = Color(0xFFE2E8F0)

val ApexPrimaryBlue = Color(0xFF2563EB)
val ApexPrimaryBlueLight = Color(0xFF3B82F6)
val ApexPrimaryBlueDark = Color(0xFF1D4ED8)
val ApexAccentPurple = Color(0xFF7C3AED)
val ApexAccentPurpleLight = Color(0xFF8B5CF6)
val ApexSuccessGreen = Color(0xFF22C55E)
val ApexWarningAmber = Color(0xFFF59E0B)
val ApexErrorRed = Color(0xFFEF4444)
val ApexCyan = Color(0xFF06B6D4)
val ApexRose = Color(0xFFF43F5E)
val ApexIndigo = Color(0xFF6366F1)
val ApexTeal = Color(0xFF14B8A6)

val ApexTextPrimaryDark = Color(0xFFF8FAFC)
val ApexTextSecondaryDark = Color(0xFF94A3B8)
val ApexTextMutedDark = Color(0xFF64748B)

val ApexTextPrimaryLight = Color(0xFF0F172A)
val ApexTextSecondaryLight = Color(0xFF475569)
val ApexTextMutedLight = Color(0xFF94A3B8)

enum class AccentOption(val key: String, val label: String, val primary: Color, val secondary: Color) {
    BLUE("blue", "Sapphire Blue", ApexPrimaryBlue, ApexAccentPurple),
    PURPLE("purple", "Royal Violet", ApexAccentPurple, ApexPrimaryBlue),
    EMERALD("emerald", "Emerald", ApexSuccessGreen, ApexTeal),
    AMBER("amber", "Solar Amber", ApexWarningAmber, ApexRose),
    CYAN("cyan", "Electric Cyan", ApexCyan, ApexPrimaryBlue),
    ROSE("rose", "Crimson Rose", ApexRose, ApexAccentPurple);

    companion object {
        fun fromKey(key: String): AccentOption = entries.firstOrNull { it.key == key } ?: BLUE
    }
}

enum class ThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    AMOLED("amoled"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String): ThemeMode = entries.firstOrNull { it.key == key } ?: DARK
    }
}

fun parseHexColor(hex: String, fallback: Color = ApexPrimaryBlue): Color {
    return try {
        val clean = hex.trim().removePrefix("#")
        val value = when (clean.length) {
            6 -> 0xFF000000L or clean.toLong(16)
            8 -> clean.toLong(16)
            else -> return fallback
        }
        Color(value)
    } catch (_: Exception) {
        fallback
    }
}
