package com.example.presentation.timer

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.TimerMode
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexMonoStyle
import com.example.ui.theme.ApexTheme
import com.example.utils.DateUtils

@Composable
fun FocusTimerScreen(
    state: ApexUiState,
    initialHabitId: Long = 0L,
    initialHabitName: String = "Deep Focus",
    initialTargetSec: Long = 1500L,
    onBack: () -> Unit,
    onConfigure: (TimerMode, Long, Long, String) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onStopAndSave: () -> Unit
) {
    val prefs = state.prefs
    val activeMode = runCatching { TimerMode.valueOf(prefs.timerMode) }.getOrDefault(TimerMode.COUNTDOWN)
    var selectedHabitId by remember { mutableStateOf(if (initialHabitId > 0L) initialHabitId else prefs.timerHabitId) }
    var selectedHabitName by remember { mutableStateOf(if (initialHabitId > 0L) initialHabitName else prefs.timerHabitName) }

    LaunchedEffect(initialHabitId) {
        if (initialHabitId > 0L && !prefs.timerRunning) {
            onConfigure(TimerMode.COUNTDOWN, initialTargetSec, initialHabitId, initialHabitName)
        }
    }

    val ringProgress = remember(state.timerDisplaySeconds, prefs.timerTargetSeconds, activeMode) {
        when (activeMode) {
            TimerMode.STOPWATCH -> ((state.timerDisplaySeconds % 60L) / 60f).coerceIn(0f, 1f)
            else -> {
                val total = prefs.timerTargetSeconds.coerceAtLeast(1L).toFloat()
                (1f - state.timerDisplaySeconds / total).coerceIn(0f, 1f)
            }
        }
    }

    val todayFocusSec = remember(state.focusSessions, state.todayIso) {
        state.focusSessions.filter { it.sessionDate == state.todayIso }.sumOf { it.durationSeconds }
    }
    val weekStart = DateUtils.addDays(state.todayIso, -6)
    val weekFocusSec = remember(state.focusSessions, weekStart) {
        state.focusSessions.filter { it.sessionDate >= weekStart }.sumOf { it.durationSeconds }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ApexTopBar(
            title = "Focus Timer",
            subtitle = "Background-persistent · Auto-logs habit minutes",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimerMode.entries.forEach { m ->
                        FilterChip(
                            selected = activeMode == m,
                            onClick = {
                                val sec = if (m == TimerMode.POMODORO) 25 * 60L else prefs.timerTargetSeconds
                                onConfigure(m, sec, selectedHabitId, selectedHabitName)
                            },
                            label = { Text(m.label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Linked Habit Selector
            if (state.activeHabits.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedHabitId == 0L,
                                onClick = {
                                    selectedHabitId = 0L; selectedHabitName = "Deep Focus"
                                    onConfigure(activeMode, prefs.timerTargetSeconds, 0L, "Deep Focus")
                                },
                                label = { Text("Deep Focus") }
                            )
                        }
                        items(state.activeHabits) { h ->
                            FilterChip(
                                selected = selectedHabitId == h.id,
                                onClick = {
                                    selectedHabitId = h.id; selectedHabitName = h.name
                                    val target = if (h.habitType == "DURATION") (h.targetValue * 60).toLong() else prefs.timerTargetSeconds
                                    onConfigure(activeMode, target, h.id, h.name)
                                },
                                label = { Text(h.name) }
                            )
                        }
                    }
                }
            }

            // Timer Ring Card
            item {
                ApexCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PillTag(
                            text = if (prefs.timerRunning && !prefs.timerPaused) "RUNNING · $selectedHabitName"
                            else if (prefs.timerPaused) "PAUSED · $selectedHabitName"
                            else "READY · $selectedHabitName",
                            color = if (prefs.timerRunning && !prefs.timerPaused) ApexTheme.extended.success else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(18.dp))
                        AnimatedProgressRing(
                            progress = ringProgress,
                            size = 220.dp,
                            strokeWidth = 14.dp,
                            startColor = MaterialTheme.colorScheme.primary,
                            endColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = DateUtils.formatDurationSeconds(state.timerDisplaySeconds),
                                    style = ApexMonoStyle.copy(fontSize = 38.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.testTag("timer_display")
                                )
                                Text(
                                    text = state.timerPhaseLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))

                        // Duration presets
                        if (activeMode != TimerMode.STOPWATCH && !prefs.timerRunning) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(5, 15, 25, 45, 60).forEach { mins ->
                                    AssistChip(
                                        onClick = { onConfigure(activeMode, mins * 60L, selectedHabitId, selectedHabitName) },
                                        label = { Text("${mins}m") }
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        // Primary Controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (prefs.timerRunning && !prefs.timerPaused) {
                                Button(
                                    onClick = onPause,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.height(52.dp).testTag("timer_pause_button")
                                ) {
                                    Icon(Icons.Rounded.Pause, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Pause")
                                }
                            } else {
                                Button(
                                    onClick = onStartOrResume,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.height(52.dp).testTag("timer_start_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (prefs.timerPaused) "Resume" else "Start Focus")
                                }
                            }
                            if (prefs.timerRunning) {
                                OutlinedButton(
                                    onClick = onStopAndSave,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.height(52.dp).testTag("timer_stop_button")
                                ) {
                                    Icon(Icons.Rounded.Stop, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save & Stop")
                                }
                            }
                        }
                    }
                }
            }

            // Daily & Weekly Stats
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ApexCard(Modifier.weight(1f)) {
                        Text(DateUtils.formatDurationSeconds(todayFocusSec), style = ApexMonoStyle.copy(fontSize = 18.sp), color = ApexTheme.extended.success)
                        Text("Focused Today", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ApexCard(Modifier.weight(1f)) {
                        Text(DateUtils.formatDurationSeconds(weekFocusSec), style = ApexMonoStyle.copy(fontSize = 18.sp), color = MaterialTheme.colorScheme.primary)
                        Text("Last 7 Days", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Session history
            item { SectionHeader("Session History", trailingText = "${state.focusSessions.size}") }
            if (state.focusSessions.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Timer,
                        title = "No sessions yet",
                        subtitle = "Complete a focus block to track deep work hours and auto-update duration habits."
                    )
                }
            } else {
                items(state.focusSessions.take(20), key = { it.id }) { s ->
                    ApexCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.habitName, style = MaterialTheme.typography.titleSmall)
                                Text("${s.sessionDate} · ${s.mode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(DateUtils.formatDurationSeconds(s.durationSeconds), style = ApexMonoStyle, color = ApexTheme.extended.success)
                        }
                    }
                }
            }
        }
    }
}
