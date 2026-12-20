package com.example.presentation.statistics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.DateRangeFilter
import com.example.domain.model.EntryStatus
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.*
import com.example.utils.DateUtils
import kotlin.math.roundToInt

@Composable
fun StatisticsScreen(
    state: ApexUiState,
    onOpenCalendar: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenAchievements: () -> Unit,
    onExportPdf: (Boolean) -> Unit
) {
    var filter by remember { mutableStateOf(DateRangeFilter.LAST_30) }

    val (startIso, endIso) = remember(filter, state.todayIso) {
        val t = state.todayIso
        when (filter) {
            DateRangeFilter.TODAY -> t to t
            DateRangeFilter.LAST_7 -> DateUtils.addDays(t, -6) to t
            DateRangeFilter.LAST_30 -> DateUtils.addDays(t, -29) to t
            DateRangeFilter.THIS_WEEK -> DateUtils.startOfWeek(t, state.prefs.firstDayOfWeek) to t
            DateRangeFilter.THIS_MONTH -> DateUtils.startOfMonth(t) to t
            DateRangeFilter.PREV_MONTH -> {
                val pm = DateUtils.addMonths(DateUtils.startOfMonth(t), -1)
                DateUtils.startOfMonth(pm) to DateUtils.endOfMonth(pm)
            }
            DateRangeFilter.LAST_90 -> DateUtils.addDays(t, -89) to t
            DateRangeFilter.THIS_YEAR -> "${DateUtils.yearOf(t)}-01-01" to t
            DateRangeFilter.ALL_TIME -> "2000-01-01" to t
        }
    }

    val rangeEntries = remember(state.allEntries, startIso, endIso) {
        state.allEntries.filter { it.entryDate in startIso..endIso }
    }
    val completedCount = rangeEntries.count { it.status == EntryStatus.COMPLETED.name }
    val missedCount = rangeEntries.count { it.status == EntryStatus.MISSED.name }
    val overallRate = remember(state.statsMap) {
        if (state.statsMap.isEmpty()) 0f else state.statsMap.values.map { it.completionRate }.average().toFloat()
    }
    val totalFocusMinutes = remember(state.focusSessions, startIso, endIso) {
        state.focusSessions.filter { it.sessionDate in startIso..endIso }.sumOf { it.durationSeconds } / 60L
    }
    val perfectDays = remember(state.allEntries, state.activeHabits, startIso, endIso) {
        if (state.activeHabits.isEmpty()) 0 else {
            rangeEntries.filter { it.status == EntryStatus.COMPLETED.name }
                .groupBy { it.entryDate }
                .count { (_, list) -> list.size >= state.activeHabits.size }
        }
    }

    val dailyLine = remember(rangeEntries, state.activeHabits, state.todayIso) {
        val denom = state.activeHabits.size.coerceAtLeast(1).toFloat()
        (13 downTo 0).map { off ->
            val d = DateUtils.addDays(state.todayIso, -off)
            val c = state.allEntries.count { it.entryDate == d && it.status == EntryStatus.COMPLETED.name }
            (c / denom).coerceIn(0f, 1f)
        }
    }

    val dowStats = remember(rangeEntries) {
        val arr = FloatArray(7)
        rangeEntries.filter { it.status == EntryStatus.COMPLETED.name }.forEach {
            arr[DateUtils.dayOfWeekIso(it.entryDate) - 1] += 1f
        }
        arr.toList()
    }

    val categorySlices = remember(state.activeHabits, state.categories, rangeEntries) {
        val catMap = state.categories.associateBy { it.id }
        state.activeHabits.groupBy { it.categoryId?.let { id -> catMap[id] } }
            .mapNotNull { (cat, list) ->
                val ids = list.map { it.id }.toSet()
                val c = rangeEntries.count { it.habitId in ids && it.status == EntryStatus.COMPLETED.name }.toFloat()
                if (c <= 0f) null else DonutSlice(cat?.name ?: "Other", c, parseHexColor(cat?.color ?: "#2563EB"))
            }.sortedByDescending { it.value }
    }

    val heatmapLevels = remember(state.allEntries, state.activeHabits, state.todayIso) {
        val denom = state.activeHabits.size.coerceAtLeast(1).toFloat()
        (125 downTo 0).map { off ->
            val d = DateUtils.addDays(state.todayIso, -off)
            val ratio = state.allEntries.count { it.entryDate == d && it.status == EntryStatus.COMPLETED.name } / denom
            when {
                ratio <= 0f -> 0
                ratio < 0.34f -> 1
                ratio < 0.67f -> 2
                ratio < 1f -> 3
                else -> 4
            }
        }
    }

    val mostConsistent = remember(state.activeHabits, state.statsMap) {
        state.activeHabits.maxByOrNull { state.statsMap[it.id]?.completionRate ?: 0f }
    }
    val leastConsistent = remember(state.activeHabits, state.statsMap) {
        state.activeHabits.minByOrNull { state.statsMap[it.id]?.completionRate ?: 0f }
    }

    val morningAvg = remember(state.activeHabits, state.statsMap) {
        val ids = state.activeHabits.filter { it.timeOfDay in listOf("EARLY_MORNING", "MORNING") }.map { it.id }
        if (ids.isEmpty()) 0f else ids.map { state.statsMap[it]?.monthlyConsistency ?: 0f }.average().toFloat()
    }
    val eveningAvg = remember(state.activeHabits, state.statsMap) {
        val ids = state.activeHabits.filter { it.timeOfDay in listOf("EVENING", "NIGHT") }.map { it.id }
        if (ids.isEmpty()) 0f else ids.map { state.statsMap[it]?.monthlyConsistency ?: 0f }.average().toFloat()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ApexTopBar(
            title = "Statistics",
            subtitle = "Real-time on-device analytics",
            actions = {
                IconButton(onClick = onOpenCalendar) { Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar view") }
                IconButton(onClick = onOpenTimer) { Icon(Icons.Rounded.Timer, contentDescription = "Focus timer") }
                IconButton(onClick = { onExportPdf(false) }) { Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF report") }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(DateRangeFilter.entries) { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Primary Summary KPIs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatKpiCard("Overall Rate", "${(overallRate * 100).roundToInt()}%", ApexTheme.extended.success, Modifier.weight(1f))
                    StatKpiCard("Active Habits", "${state.activeHabits.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    StatKpiCard("Best Streak", "${state.bestEverStreak}d", ApexTheme.extended.warning, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatKpiCard("Completed", "$completedCount", ApexTheme.extended.success, Modifier.weight(1f))
                    StatKpiCard("Perfect Days", "$perfectDays", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    StatKpiCard("Focused", "${totalFocusMinutes / 60}h ${totalFocusMinutes % 60}m", ApexCyan, Modifier.weight(1f))
                }
            }

            // Personalized local insights
            if (state.insights.isNotEmpty()) {
                item {
                    SectionHeader("Smart Local Insights")
                }
                items(state.insights) { ins ->
                    val col = parseHexColor(ins.accentHex)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = col.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, col.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = col)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(ins.title, style = MaterialTheme.typography.titleSmall, color = col)
                                Text(ins.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }
                }
            }

            // Daily Trend Line Graph
            item {
                ApexCard {
                    SectionHeader("Daily Completion Trend", trailingText = "Last 14 days")
                    Spacer(Modifier.height(6.dp))
                    LineChartCanvas(values = dailyLine, lineColor = MaterialTheme.colorScheme.primary)
                }
            }

            // Day of Week Bar Chart
            item {
                ApexCard {
                    SectionHeader("Day-of-Week Performance")
                    Spacer(Modifier.height(6.dp))
                    BarChartCanvas(
                        values = dowStats,
                        labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                        barColor = MaterialTheme.colorScheme.primary,
                        secondaryColor = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Category Donut Chart
            item {
                ApexCard {
                    SectionHeader("Category Breakdown")
                    Spacer(Modifier.height(6.dp))
                    if (categorySlices.isEmpty()) {
                        Text("Complete a few habits to unlock category analytics.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        DonutChartCanvas(slices = categorySlices)
                    }
                }
            }

            // Activity Heatmap
            item {
                ApexCard {
                    SectionHeader("Yearly Activity Heatmap", trailingText = "18 weeks")
                    Spacer(Modifier.height(6.dp))
                    ContributionHeatmap(levels = heatmapLevels, accentColor = ApexTheme.extended.success)
                }
            }

            // Morning vs Evening
            item {
                ApexCard {
                    Text("Morning vs Evening Consistency", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    ComparisonProgressRow("Morning Routine", morningAvg, ApexTheme.extended.warning, "${(morningAvg * 100).roundToInt()}%")
                    ComparisonProgressRow("Evening Routine", eveningAvg, MaterialTheme.colorScheme.secondary, "${(eveningAvg * 100).roundToInt()}%")
                }
            }

            // Most & Least Consistent + Habit comparison
            if (state.activeHabits.isNotEmpty()) {
                item {
                    ApexCard {
                        Text("Habit Comparison", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        mostConsistent?.let {
                            val r = state.statsMap[it.id]?.completionRate ?: 0f
                            Text("🏆 Strongest: ${it.name} (${(r * 100).roundToInt()}%)", style = MaterialTheme.typography.bodySmall, color = ApexTheme.extended.success)
                        }
                        leastConsistent?.takeIf { it.id != mostConsistent?.id }?.let {
                            val r = state.statsMap[it.id]?.completionRate ?: 0f
                            Text("🎯 Needs focus: ${it.name} (${(r * 100).roundToInt()}%)", style = MaterialTheme.typography.bodySmall, color = ApexTheme.extended.warning)
                        }
                        Spacer(Modifier.height(10.dp))
                        state.activeHabits.take(8).forEach { h ->
                            val r = state.statsMap[h.id]?.completionRate ?: 0f
                            ComparisonProgressRow(h.name, r, parseHexColor(h.color), "${(r * 100).roundToInt()}%")
                        }
                    }
                }
            }

            // Achievements quick link
            item {
                ApexCard(onClick = onOpenAchievements) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ApexTheme.extended.warning, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Level ${state.levelInfo.level} · ${state.levelInfo.title}", style = MaterialTheme.typography.titleSmall)
                            Text("${state.totalXp} XP · ${state.userAchievements.count { it.unlockedAt != null }} / ${state.achievements.size} badges unlocked", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatKpiCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    ApexCard(modifier = modifier) {
        Text(value, style = ApexMonoStyle.copy(fontSize = 19.sp), color = color, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
