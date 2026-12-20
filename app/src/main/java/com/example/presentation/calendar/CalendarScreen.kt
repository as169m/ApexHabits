package com.example.presentation.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.EntryStatus
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.*
import com.example.utils.DateUtils

@Composable
fun CalendarScreen(
    state: ApexUiState,
    onBack: () -> Unit,
    onSetEntryStatus: (Long, String, EntryStatus, Double) -> Unit
) {
    var displayedYear by remember { mutableIntStateOf(DateUtils.yearOf(state.todayIso)) }
    var displayedMonth by remember { mutableIntStateOf(DateUtils.monthOf(state.todayIso)) }
    var selectedDate by remember { mutableStateOf(state.todayIso) }
    var filterHabitId by remember { mutableStateOf<Long?>(null) }
    var showYearlyHeatmap by remember { mutableStateOf(false) }

    val daysInMonth = remember(displayedYear, displayedMonth) { DateUtils.daysInMonth(displayedYear, displayedMonth) }
    val firstIso = remember(displayedYear, displayedMonth) { String.format("%04d-%02d-01", displayedYear, displayedMonth) }
    val leadingBlanks = remember(firstIso, state.prefs.firstDayOfWeek) {
        (DateUtils.dayOfWeekIso(firstIso) - state.prefs.firstDayOfWeek + 7) % 7
    }

    val filteredHabits = remember(state.activeHabits, filterHabitId) {
        if (filterHabitId == null) state.activeHabits else state.activeHabits.filter { it.id == filterHabitId }
    }

    val selectedDayEntries = remember(state.allEntries, selectedDate) {
        state.allEntries.filter { it.entryDate == selectedDate }.associateBy { it.habitId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ApexTopBar(
            title = "Calendar",
            subtitle = "Inspect & edit historical progress",
            onBack = onBack,
            actions = {
                TextButton(onClick = { showYearlyHeatmap = !showYearlyHeatmap }) {
                    Text(if (showYearlyHeatmap) "Month" else "Year")
                }
            }
        )

        // Habit filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(selected = filterHabitId == null, onClick = { filterHabitId = null }, label = { Text("All Habits") })
            }
            items(state.activeHabits) { h ->
                FilterChip(selected = filterHabitId == h.id, onClick = { filterHabitId = h.id }, label = { Text(h.name) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showYearlyHeatmap) {
                item {
                    val levels = (181 downTo 0).map { off ->
                        val d = DateUtils.addDays(state.todayIso, -off)
                        val denom = filteredHabits.size.coerceAtLeast(1).toFloat()
                        val ids = filteredHabits.map { it.id }.toSet()
                        val c = state.allEntries.count { it.entryDate == d && it.habitId in ids && it.status == EntryStatus.COMPLETED.name }
                        val ratio = c / denom
                        when {
                            ratio <= 0f -> 0
                            ratio < 0.34f -> 1
                            ratio < 0.67f -> 2
                            ratio < 1f -> 3
                            else -> 4
                        }
                    }
                    ApexCard {
                        SectionHeader("Yearly Activity Heatmap", trailingText = "26 weeks")
                        ContributionHeatmap(levels = levels, columns = 26, accentColor = ApexTheme.extended.success)
                    }
                }
            } else {
                item {
                    ApexCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (displayedMonth == 1) { displayedMonth = 12; displayedYear-- } else displayedMonth--
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                            }
                            Text(DateUtils.formatMonthYear(displayedYear, displayedMonth), style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = {
                                if (displayedMonth == 12) { displayedMonth = 1; displayedYear++ } else displayedMonth++
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val dowLabels = if (state.prefs.firstDayOfWeek == 7) listOf("S", "M", "T", "W", "T", "F", "S")
                        else listOf("M", "T", "W", "T", "F", "S", "S")
                        Row(Modifier.fillMaxWidth()) {
                            dowLabels.forEach { lbl ->
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(6.dp))

                        val totalCells = leadingBlanks + daysInMonth
                        val rows = (totalCells + 6) / 7
                        val ids = filteredHabits.map { it.id }.toSet()

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (r in 0 until rows) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (c in 0..6) {
                                        val idx = r * 7 + c
                                        val dayNum = idx - leadingBlanks + 1
                                        if (dayNum !in 1..daysInMonth) {
                                            Spacer(Modifier.weight(1f))
                                        } else {
                                            val iso = String.format("%04d-%02d-%02d", displayedYear, displayedMonth, dayNum)
                                            val dayEntries = state.allEntries.filter { it.entryDate == iso && it.habitId in ids }
                                            val done = dayEntries.count { it.status == EntryStatus.COMPLETED.name }
                                            val skip = dayEntries.count { it.status == EntryStatus.SKIPPED.name }
                                            val cellColor = when {
                                                iso == state.todayIso -> MaterialTheme.colorScheme.primary
                                                iso > state.todayIso -> Color.Transparent
                                                filteredHabits.isNotEmpty() && done >= filteredHabits.size -> ApexTheme.extended.success
                                                done > 0 -> ApexTheme.extended.warning
                                                skip > 0 -> MaterialTheme.colorScheme.secondary
                                                dayEntries.any { it.status == EntryStatus.MISSED.name } -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.surfaceContainer
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (iso == selectedDate) cellColor.copy(alpha = 0.9f) else cellColor.copy(alpha = if (cellColor == Color.Transparent) 0f else 0.25f),
                                                border = BorderStroke(
                                                    if (iso == selectedDate) 2.dp else 1.dp,
                                                    when {
                                                        iso == selectedDate -> MaterialTheme.colorScheme.primary
                                                        iso == state.todayIso -> MaterialTheme.colorScheme.primary
                                                        else -> Color.Transparent
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clickable { selectedDate = iso }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        "$dayNum",
                                                        style = ApexMonoStyle.copy(fontSize = 13.sp),
                                                        color = if (iso == selectedDate && cellColor != Color.Transparent) Color.White else MaterialTheme.colorScheme.onBackground
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        // Accessible Color Legend
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            LegendDot("Done", ApexTheme.extended.success)
                            LegendDot("Partial", ApexTheme.extended.warning)
                            LegendDot("Missed", MaterialTheme.colorScheme.error)
                            LegendDot("Skipped", MaterialTheme.colorScheme.secondary)
                            LegendDot("Today", MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Selected Date Entries Editor
            item {
                SectionHeader("Entries for ${DateUtils.formatDisplay(selectedDate, "EEE, MMM d, yyyy")}")
            }
            if (selectedDate > state.todayIso) {
                item {
                    ApexCard {
                        Text("Future date — entries cannot be marked completed early.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(filteredHabits, key = { it.id }) { h ->
                    val entry = selectedDayEntries[h.id]
                    val status = entry?.status ?: EntryStatus.PENDING.name
                    ApexCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HabitBadgeIcon(h.icon, h.emoji, h.color, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(h.name, style = MaterialTheme.typography.titleSmall)
                                Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onSetEntryStatus(h.id, selectedDate, EntryStatus.SKIPPED, 0.0) }) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Mark skipped", tint = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { onSetEntryStatus(h.id, selectedDate, EntryStatus.MISSED, 0.0) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Mark missed", tint = MaterialTheme.colorScheme.error)
                            }
                            IconButton(onClick = { onSetEntryStatus(h.id, selectedDate, EntryStatus.COMPLETED, h.targetValue) }) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Mark completed", tint = ApexTheme.extended.success)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
