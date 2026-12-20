package com.example.presentation.habitdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.EntryStatus
import com.example.presentation.ApexHabitsViewModel
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.*
import com.example.utils.DateUtils
import kotlin.math.roundToInt

@Composable
fun HabitDetailScreen(
    habitId: Long,
    state: ApexUiState,
    viewModel: ApexHabitsViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenTimer: (Long, String, Long) -> Unit
) {
    val habit = state.allHabits.firstOrNull { it.id == habitId }
    val notes by viewModel.observeHabitNotes(habitId).collectAsStateWithLifecycle(emptyList())
    val reminders by viewModel.observeHabitReminders(habitId).collectAsStateWithLifecycle(emptyList())
    val entries by viewModel.observeHabitEntries(habitId).collectAsStateWithLifecycle(emptyList())
    val stats = state.statsMap[habitId]

    var menuOpen by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var resumeDateInput by remember { mutableStateOf(DateUtils.addDays(state.todayIso, 7)) }
    var noteInput by remember { mutableStateOf("") }
    var editEntryDate by remember { mutableStateOf<String?>(null) }

    if (habit == null) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            ApexTopBar("Habit Not Found", onBack = onBack)
            EmptyStatePanel(Icons.Rounded.SearchOff, "Habit removed", "This habit no longer exists.")
        }
        return
    }

    val accent = parseHexColor(habit.color)
    val isPaused = state.pausesMap[habitId].orEmpty().any { p ->
        state.todayIso >= p.startDate && (p.endDate == null || state.todayIso <= p.endDate)
    }

    val heatmapLevels = remember(entries, state.todayIso) {
        val byDate = entries.associateBy { it.entryDate }
        (125 downTo 0).map { offset ->
            val d = DateUtils.addDays(state.todayIso, -offset)
            val e = byDate[d]
            when (e?.status) {
                EntryStatus.COMPLETED.name -> 4
                EntryStatus.PARTIAL.name -> 2
                EntryStatus.SKIPPED.name -> 1
                else -> 0
            }
        }
    }

    val weeklyBars = remember(entries, state.todayIso) {
        (6 downTo 0).map { off ->
            val d = DateUtils.addDays(state.todayIso, -off)
            val e = entries.firstOrNull { it.entryDate == d }
            val v = if (e?.status == EntryStatus.COMPLETED.name) 1f else ((e?.currentValue ?: 0.0) / habit.targetValue.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
            DateUtils.formatDayShort(d).take(2) to v
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ApexTopBar(
            title = habit.name,
            subtitle = "Started ${habit.startDate}",
            onBack = onBack,
            actions = {
                IconButton(onClick = { onEdit(habitId) }, modifier = Modifier.testTag("detail_edit_button")) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit habit")
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More actions")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menuOpen = false; viewModel.duplicateHabit(habitId) }, leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) })
                        if (isPaused) {
                            DropdownMenuItem(text = { Text("Resume") }, onClick = { menuOpen = false; viewModel.resumeHabit(habitId) }, leadingIcon = { Icon(Icons.Rounded.PlayArrow, null) })
                        } else {
                            DropdownMenuItem(text = { Text("Pause") }, onClick = { menuOpen = false; showPauseDialog = true }, leadingIcon = { Icon(Icons.Rounded.Pause, null) })
                        }
                        DropdownMenuItem(text = { Text(if (habit.isArchived) "Unarchive" else "Archive") }, onClick = { menuOpen = false; viewModel.archiveHabit(habitId, !habit.isArchived) }, leadingIcon = { Icon(Icons.Rounded.Archive, null) })
                        DropdownMenuItem(text = { Text("Export CSV") }, onClick = { menuOpen = false; viewModel.shareCsvExport() }, leadingIcon = { Icon(Icons.Rounded.FileDownload, null) })
                        DropdownMenuItem(text = { Text("Reset Progress") }, onClick = { menuOpen = false; showResetConfirm = true }, leadingIcon = { Icon(Icons.Rounded.RestartAlt, null) })
                        DropdownMenuItem(text = { Text("Delete Habit", color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; showDeleteConfirm = true }, leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.error) })
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Header Card
            item {
                ApexCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitBadgeIcon(habit.icon, habit.emoji, habit.color, size = 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.description.ifBlank { "Keep building consistency every single day." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PillTag(if (isPaused) "Paused" else "Active", if (isPaused) ApexTheme.extended.warning else ApexTheme.extended.success)
                                reminders.firstOrNull()?.let { r ->
                                    PillTag("🔔 ${DateUtils.formatTime(r.hour, r.minute, state.prefs.use24HourTime)}", MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    if (habit.habitType == "DURATION") {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onOpenTimer(habit.id, habit.name, (habit.targetValue * 60).toLong()) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Start Focus Session")
                        }
                    }
                }
            }

            // Key KPI Grid
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailKpi("Current Streak", "${stats?.currentStreak ?: 0}d", ApexTheme.extended.warning, Modifier.weight(1f))
                    DetailKpi("Longest Streak", "${stats?.longestStreak ?: 0}d", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    DetailKpi("Success Rate", "${((stats?.completionRate ?: 0f) * 100).roundToInt()}%", ApexTheme.extended.success, Modifier.weight(1f))
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailKpi("Completed", "${stats?.totalCompleted ?: 0}", ApexTheme.extended.success, Modifier.weight(1f))
                    DetailKpi("Missed", "${stats?.totalMissed ?: 0}", MaterialTheme.colorScheme.error, Modifier.weight(1f))
                    DetailKpi("Skipped", "${stats?.totalSkipped ?: 0}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
            }

            // Weekly & Monthly Consistency
            item {
                ApexCard {
                    Text("Consistency Breakdown", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    ComparisonProgressRow("Last 7 Days", stats?.weeklyConsistency ?: 0f, MaterialTheme.colorScheme.primary, "${((stats?.weeklyConsistency ?: 0f) * 100).roundToInt()}%")
                    ComparisonProgressRow("Last 30 Days", stats?.monthlyConsistency ?: 0f, accent, "${((stats?.monthlyConsistency ?: 0f) * 100).roundToInt()}%")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Total accumulated: ${String.format("%.1f", stats?.totalAccumulatedProgress ?: 0.0)} ${habit.targetUnit} · Avg/day: ${String.format("%.2f", stats?.averageDailyProgress ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Contribution Heatmap
            item {
                ApexCard {
                    SectionHeader("Activity Heatmap", trailingText = "18 weeks")
                    ContributionHeatmap(levels = heatmapLevels, accentColor = accent)
                }
            }

            // Weekly Bar Chart
            item {
                ApexCard {
                    Text("Last 7 Days Performance", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    BarChartCanvas(
                        values = weeklyBars.map { it.second },
                        labels = weeklyBars.map { it.first },
                        barColor = accent,
                        secondaryColor = ApexTheme.extended.success
                    )
                }
            }

            // Personal Motivation
            if (habit.motivation.isNotBlank() || habit.reward.isNotBlank()) {
                item {
                    ApexCard {
                        Text("Motivation & Reward", style = MaterialTheme.typography.titleSmall)
                        if (habit.motivation.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Why: ${habit.motivation}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (habit.reward.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Reward: ${habit.reward}", style = MaterialTheme.typography.bodySmall, color = ApexTheme.extended.warning)
                        }
                    }
                }
            }

            // Quick Historical Entry Editor
            item {
                ApexCard {
                    Text("Log or Edit Past Entry", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (0..4).forEach { off ->
                            val d = DateUtils.addDays(state.todayIso, -off)
                            FilterChip(
                                selected = false,
                                onClick = { editEntryDate = d },
                                label = { Text(if (off == 0) "Today" else DateUtils.formatDisplay(d, "MMM d")) }
                            )
                        }
                    }
                }
            }

            // Notes History
            item {
                ApexCard {
                    Text("Notes History", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            placeholder = { Text("Add a reflection note...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FilledIconButton(onClick = {
                            if (noteInput.isNotBlank()) {
                                viewModel.addHabitNote(habitId, state.todayIso, noteInput)
                                noteInput = ""
                            }
                        }) {
                            Icon(Icons.Rounded.Send, contentDescription = "Save note")
                        }
                    }
                    if (notes.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        notes.take(10).forEach { n ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(n.noteDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(n.content, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(36.dp)) }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Habit?") },
            text = { Text("This permanently deletes \"${habit.name}\" and all its history.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { showDeleteConfirm = false; viewModel.deleteHabit(habitId); onBack() }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Progress?") },
            text = { Text("Clears all logged entries for \"${habit.name}\".") },
            confirmButton = {
                Button(onClick = { showResetConfirm = false; viewModel.resetHabitProgress(habitId) }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = { showPauseDialog = false },
            title = { Text("Pause Habit") },
            text = {
                OutlinedTextField(
                    value = resumeDateInput,
                    onValueChange = { resumeDateInput = it },
                    label = { Text("Pause until (yyyy-MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    showPauseDialog = false
                    viewModel.pauseHabit(habitId, resumeDateInput.takeIf { it.length == 10 }, "Temporary break")
                }) { Text("Pause") }
            },
            dismissButton = { TextButton(onClick = { showPauseDialog = false }) { Text("Cancel") } }
        )
    }

    editEntryDate?.let { d ->
        AlertDialog(
            onDismissRequest = { editEntryDate = null },
            title = { Text("Edit Entry · $d") },
            text = { Text("Update status for this date. Streaks recalculate automatically.") },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        viewModel.setEntryManual(habitId, d, EntryStatus.SKIPPED, 0.0, "")
                        editEntryDate = null
                    }) { Text("Skip") }
                    TextButton(onClick = {
                        viewModel.setEntryManual(habitId, d, EntryStatus.MISSED, 0.0, "")
                        editEntryDate = null
                    }) { Text("Missed", color = MaterialTheme.colorScheme.error) }
                    Button(onClick = {
                        viewModel.setEntryManual(habitId, d, EntryStatus.COMPLETED, habit.targetValue, "")
                        editEntryDate = null
                    }) { Text("Done") }
                }
            },
            dismissButton = {}
        )
    }
}

@Composable
private fun DetailKpi(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    ApexCard(modifier = modifier) {
        Text(value, style = ApexMonoStyle.copy(fontSize = 20.sp), color = color)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
