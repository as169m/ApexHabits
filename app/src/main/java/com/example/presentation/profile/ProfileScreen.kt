package com.example.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.EntryStatus
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexMonoStyle
import com.example.ui.theme.ApexTheme

@Composable
fun ProfileScreen(
    state: ApexUiState,
    onUpdateProfile: (String, String, String, String, String) -> Unit,
    onOpenGoals: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenMotivation: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var showEdit by remember { mutableStateOf(false) }
    val p = state.profile
    val lv = state.levelInfo
    val totalCompletions = state.allEntries.count { it.status == EntryStatus.COMPLETED.name }
    val unlockedBadges = state.userAchievements.count { it.unlockedAt != null }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(
            title = "Profile",
            subtitle = "100% Offline · Member since ${p?.memberSince ?: state.todayIso}",
            actions = {
                IconButton(onClick = { showEdit = true }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit profile") }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("profile_settings_button")) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Identity card
            item {
                ApexCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(p?.avatarEmoji ?: "🚀", fontSize = 30.sp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p?.name ?: "Champion", style = MaterialTheme.typography.headlineMedium)
                            Text(p?.bio ?: "Building consistency daily.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PillTag("Lv ${lv.level} · ${lv.title}", MaterialTheme.colorScheme.primary)
                                PillTag("${state.totalXp} XP", MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }

            // Personal Records
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RecordTile("Completed", "$totalCompletions", ApexTheme.extended.success, Modifier.weight(1f))
                    RecordTile("Best Streak", "${state.bestEverStreak}d", ApexTheme.extended.warning, Modifier.weight(1f))
                    RecordTile("Badges", "$unlockedBadges/${state.achievements.size}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
            }

            // Hub Links
            item { SectionHeader("Growth & Tools") }
            item {
                ApexCard {
                    HubRow(Icons.Rounded.Flag, "Personal Goals", "${state.goals.size} active goals", Color(0xFF2563EB), onOpenGoals)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    HubRow(Icons.Rounded.EmojiEvents, "Challenges", "${state.challenges.count { it.isJoined && !it.isCompleted }} joined · 10+ available", Color(0xFF7C3AED), onOpenChallenges)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    HubRow(Icons.Rounded.MilitaryTech, "Achievements", "$unlockedBadges badges unlocked", Color(0xFFF59E0B), onOpenAchievements)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    HubRow(Icons.Rounded.MenuBook, "Daily Journal & Mood", "${state.journals.size} private reflections", Color(0xFF06B6D4), onOpenJournal)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    HubRow(Icons.Rounded.FormatQuote, "Motivation & Affirmations", "${state.quotes.size} quotes · Custom affirmations", Color(0xFFEC4899), onOpenMotivation)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    HubRow(Icons.Rounded.Timer, "Focus Timer", "Countdown, Stopwatch & Pomodoro", Color(0xFF22C55E), onOpenTimer)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    HubRow(Icons.Rounded.CalendarMonth, "Full Calendar", "Monthly grid & yearly heatmap", Color(0xFF6366F1), onOpenCalendar)
                }
            }

            item { SectionHeader("Data & Preferences") }
            item {
                ApexCard {
                    HubRow(Icons.Rounded.Backup, "Backup, Restore & Export", "Encrypted JSON, CSV & PDF reports", Color(0xFF14B8A6), onOpenBackup)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    HubRow(Icons.Rounded.Settings, "Settings & Privacy", "Theme, language, reminders & PIN lock", Color(0xFF94A3B8), onOpenSettings)
                }
            }
        }
    }

    if (showEdit) {
        var name by remember { mutableStateOf(p?.name ?: "Champion") }
        var bio by remember { mutableStateOf(p?.bio ?: "") }
        var emoji by remember { mutableStateOf(p?.avatarEmoji ?: "🚀") }
        var wake by remember { mutableStateOf(p?.wakeUpTime ?: "06:30") }
        var bed by remember { mutableStateOf(p?.bedtime ?: "22:30") }

        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display name") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("🚀", "🔥", "🎯", "🧠", "💪", "🌟").forEach { e ->
                            FilterChip(selected = emoji == e, onClick = { emoji = e }, label = { Text(e) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = wake, onValueChange = { wake = it }, label = { Text("Wake") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = bed, onValueChange = { bed = it }, label = { Text("Bed") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onUpdateProfile(name, bio, emoji, wake, bed); showEdit = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEdit = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun RecordTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    ApexCard(modifier = modifier) {
        Text(value, style = ApexMonoStyle.copy(fontSize = 20.sp), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HubRow(icon: ImageVector, title: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
