package com.example.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

object IconRegistry {
    val habitIcons: Map<String, ImageVector> = mapOf(
        "water" to Icons.Rounded.WaterDrop,
        "fitness" to Icons.Rounded.FitnessCenter,
        "run" to Icons.Rounded.DirectionsRun,
        "walk" to Icons.Rounded.DirectionsWalk,
        "read" to Icons.Rounded.MenuBook,
        "book" to Icons.Rounded.AutoStories,
        "meditate" to Icons.Rounded.SelfImprovement,
        "sleep" to Icons.Rounded.Bedtime,
        "wake" to Icons.Rounded.WbSunny,
        "code" to Icons.Rounded.Code,
        "laptop" to Icons.Rounded.LaptopMac,
        "money" to Icons.Rounded.Savings,
        "wallet" to Icons.Rounded.AccountBalanceWallet,
        "heart" to Icons.Rounded.Favorite,
        "food" to Icons.Rounded.Restaurant,
        "fruit" to Icons.Rounded.Eco,
        "journal" to Icons.Rounded.EditNote,
        "check" to Icons.Rounded.CheckCircle,
        "target" to Icons.Rounded.TrackChanges,
        "phone_off" to Icons.Rounded.PhonelinkErase,
        "brain" to Icons.Rounded.Psychology,
        "music" to Icons.Rounded.MusicNote,
        "brush" to Icons.Rounded.Brush,
        "study" to Icons.Rounded.School,
        "work" to Icons.Rounded.Work,
        "business" to Icons.Rounded.BusinessCenter,
        "family" to Icons.Rounded.FamilyRestroom,
        "people" to Icons.Rounded.Groups,
        "sparkle" to Icons.Rounded.AutoAwesome,
        "coffee" to Icons.Rounded.LocalCafe,
        "no_smoking" to Icons.Rounded.SmokeFree,
        "bike" to Icons.Rounded.PedalBike,
        "clean" to Icons.Rounded.CleaningServices,
        "calendar" to Icons.Rounded.CalendarMonth,
        "timer" to Icons.Rounded.Timer,
        "bolt" to Icons.Rounded.Bolt,
        "star" to Icons.Rounded.Star,
        "trophy" to Icons.Rounded.EmojiEvents,
        "shield" to Icons.Rounded.Shield,
        "leaf" to Icons.Rounded.Spa,
        "language" to Icons.Rounded.Translate,
        "pill" to Icons.Rounded.Medication,
        "stretch" to Icons.Rounded.AccessibilityNew,
        "smile" to Icons.Rounded.SentimentVerySatisfied,
        "flame" to Icons.Rounded.LocalFireDepartment
    )

    val habitColors: List<String> = listOf(
        "#2563EB", "#7C3AED", "#22C55E", "#F59E0B", "#EF4444",
        "#06B6D4", "#EC4899", "#6366F1", "#14B8A6", "#F97316",
        "#84CC16", "#A855F7", "#0EA5E9", "#E11D48", "#10B981"
    )

    val habitEmojis: List<String> = listOf(
        "💧", "🏃", "📚", "🧘", "💪", "☀️", "🌙", "💻",
        "💰", "🥗", "✍️", "🎯", "📵", "🧠", "🎨", "🎵",
        "☕", "🚭", "🚴", "🧹", "❤️", "🙏", "🌱", "🔥",
        "⏰", "📝", "🎓", "💼", "👨‍👩‍👧", "⭐", "🏆", "🥤"
    )

    fun iconFor(key: String): ImageVector = habitIcons[key] ?: Icons.Rounded.CheckCircle
}
