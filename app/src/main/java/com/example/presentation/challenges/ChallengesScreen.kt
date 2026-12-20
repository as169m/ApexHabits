package com.example.presentation.challenges

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entities.ChallengeEntity
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.parseHexColor
import com.example.utils.DateUtils
import com.example.utils.IconRegistry

@Composable
fun ChallengesScreen(
    state: ApexUiState,
    onBack: () -> Unit,
    onJoin: (ChallengeEntity) -> Unit,
    onComplete: (ChallengeEntity) -> Unit,
    onCreateCustom: (String, String, Int, String, String) -> Unit,
    onShare: (String) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(
            title = "Challenges",
            subtitle = "${state.challenges.count { it.isJoined && !it.isCompleted }} active · ${state.challenges.count { it.isCompleted }} completed",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showCreate = true }) { Icon(Icons.Rounded.Add, contentDescription = "Create custom challenge") }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.challenges, key = { it.id }) { ch ->
                val color = parseHexColor(ch.color)
                val elapsed = if (ch.startDate != null && ch.isJoined) {
                    (DateUtils.daysBetween(ch.startDate, state.todayIso) + 1).coerceIn(0, ch.durationDays)
                } else 0
                val remaining = (ch.durationDays - elapsed).coerceAtLeast(0)
                val pct = if (ch.isCompleted) 1f else if (ch.durationDays > 0) elapsed.toFloat() / ch.durationDays else 0f

                ApexCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitBadgeIcon(ch.icon, "", ch.color, size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ch.title, style = MaterialTheme.typography.titleMedium)
                            Text("${ch.durationDays}-day challenge · +${ch.xpReward} XP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        when {
                            ch.isCompleted -> PillTag("Done ✓", ApexTheme.extended.success)
                            ch.isJoined -> PillTag("Active", color)
                            else -> PillTag("${ch.durationDays}d", MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(ch.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (ch.dailyTargetText.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Daily target: ${ch.dailyTargetText}", style = MaterialTheme.typography.labelSmall, color = color)
                    }
                    if (ch.reward.isNotBlank()) {
                        Text("Reward: ${ch.reward}", style = MaterialTheme.typography.labelSmall, color = ApexTheme.extended.warning)
                    }

                    if (ch.isJoined || ch.isCompleted) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                            color = if (ch.isCompleted) ApexTheme.extended.success else color,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (ch.isCompleted) "Achievement Certificate Earned!"
                                else "Day $elapsed of ${ch.durationDays} · $remaining left",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (ch.isCompleted) {
                                TextButton(onClick = { onShare("I completed the ${ch.title} on Apex Habits! 🏆") }) {
                                    Text("Share Card")
                                }
                            } else {
                                TextButton(onClick = { onComplete(ch) }) {
                                    Text("Mark Complete")
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { onJoin(ch) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Join Challenge")
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var days by remember { mutableStateOf("21") }
        var target by remember { mutableStateOf("") }
        var reward by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create Custom Challenge") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Challenge name") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Duration (days)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Daily target") }, singleLine = true)
                    OutlinedTextField(value = reward, onValueChange = { reward = it }, label = { Text("Personal reward") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onCreateCustom(title, desc, days.toIntOrNull() ?: 21, target, reward)
                        showCreate = false
                    }
                }) { Text("Launch") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}
