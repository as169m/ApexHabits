package com.example.presentation.goals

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.local.entities.GoalEntity
import com.example.data.local.entities.GoalMilestoneEntity
import com.example.domain.model.GoalType
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.parseHexColor
import com.example.utils.DateUtils
import kotlin.math.roundToInt

@Composable
fun GoalsScreen(
    state: ApexUiState,
    onBack: () -> Unit,
    onSaveGoal: (GoalEntity, List<Long>) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onAddMilestone: (Long, String) -> Unit,
    onToggleMilestone: (GoalMilestoneEntity) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var addMilestoneForGoal by remember { mutableStateOf<Long?>(null) }
    var milestoneTitle by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(
            title = "Personal Goals",
            subtitle = "Connect daily habits to long-term outcomes",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showCreate = true }) { Icon(Icons.Rounded.Add, contentDescription = "Add goal") }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.goals.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Flag,
                        title = "No goals yet",
                        subtitle = "Link your habits to quarterly or yearly goals and track milestones automatically.",
                        actionLabel = "Create First Goal",
                        onAction = { showCreate = true }
                    )
                }
            } else {
                items(state.goals, key = { it.id }) { g ->
                    val linkedIds = state.goalRefs.filter { it.goalId == g.id }.map { it.habitId }
                    val milestones = state.goalMilestones.filter { it.goalId == g.id }
                    val habitProgress = if (linkedIds.isNotEmpty()) {
                        linkedIds.mapNotNull { state.statsMap[it]?.monthlyConsistency }.average().toFloat().takeIf { !it.isNaN() } ?: 0f
                    } else 0f
                    val msProgress = if (milestones.isNotEmpty()) {
                        milestones.count { it.isCompleted }.toFloat() / milestones.size.toFloat()
                    } else 0f
                    val combined = when {
                        linkedIds.isNotEmpty() && milestones.isNotEmpty() -> (habitProgress + msProgress) / 2f
                        linkedIds.isNotEmpty() -> habitProgress
                        milestones.isNotEmpty() -> msProgress
                        else -> g.manualProgress
                    }
                    val color = parseHexColor(g.color)
                    val daysLeft = DateUtils.daysBetween(state.todayIso, g.targetDate)

                    ApexCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = color)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(g.title, style = MaterialTheme.typography.titleMedium)
                                Text("${g.goalType} · ${if (daysLeft >= 0) "$daysLeft days left" else "Past target"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteGoal(g) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (g.description.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(g.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(10.dp))
                        ComparisonProgressRow("Overall Progress", combined, color, "${(combined * 100).roundToInt()}%")
                        if (linkedIds.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(linkedIds) { hid ->
                                    state.allHabits.firstOrNull { it.id == hid }?.let { h ->
                                        PillTag(h.name, parseHexColor(h.color))
                                    }
                                }
                            }
                        }
                        if (milestones.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            milestones.forEach { m ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(checked = m.isCompleted, onCheckedChange = { onToggleMilestone(m) })
                                    Text(m.title, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        TextButton(onClick = { addMilestoneForGoal = g.id; milestoneTitle = "" }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Milestone")
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(GoalType.QUARTERLY) }
        var targetDate by remember { mutableStateOf(DateUtils.addDays(state.todayIso, 90)) }
        val pickedHabits = remember { mutableStateListOf<Long>() }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create Personal Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = targetDate, onValueChange = { targetDate = it }, label = { Text("Target date (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GoalType.entries) { gt ->
                            FilterChip(selected = type == gt, onClick = { type = gt }, label = { Text(gt.label) })
                        }
                    }
                    if (state.activeHabits.isNotEmpty()) {
                        Text("Link habits:", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.activeHabits) { h ->
                                val sel = pickedHabits.contains(h.id)
                                FilterChip(
                                    selected = sel,
                                    onClick = { if (sel) pickedHabits.remove(h.id) else pickedHabits.add(h.id) },
                                    label = { Text(h.name) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveGoal(
                            GoalEntity(title = title.trim(), description = desc.trim(), goalType = type.name, startDate = state.todayIso, targetDate = targetDate),
                            pickedHabits.toList()
                        )
                        showCreate = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }

    addMilestoneForGoal?.let { gid ->
        AlertDialog(
            onDismissRequest = { addMilestoneForGoal = null },
            title = { Text("New Milestone") },
            text = {
                OutlinedTextField(value = milestoneTitle, onValueChange = { milestoneTitle = it }, label = { Text("Milestone title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = {
                    if (milestoneTitle.isNotBlank()) onAddMilestone(gid, milestoneTitle)
                    addMilestoneForGoal = null
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { addMilestoneForGoal = null }) { Text("Cancel") } }
        )
    }
}
