package com.example.presentation.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.presentation.ApexHabitsViewModel
import com.example.presentation.ApexUiState
import com.example.presentation.components.ApexCard
import com.example.presentation.components.ApexTopBar
import com.example.presentation.components.SectionHeader
import com.example.ui.theme.AccentOption
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    state: ApexUiState,
    viewModel: ApexHabitsViewModel,
    onBack: () -> Unit,
    onOpenBackup: () -> Unit
) {
    val prefs = state.prefs
    var showPinDialog by remember { mutableStateOf(false) }
    var showCatDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var newCatName by remember { mutableStateOf("") }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.testNotification()
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(title = "Settings", subtitle = "Customize Apex Habits", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Appearance
            item { SectionHeader("Appearance") }
            item {
                ApexCard {
                    Text("Theme Mode", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ThemeMode.entries) { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode.key,
                                onClick = { viewModel.setThemeMode(mode.key) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Accent Color", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccentOption.entries.forEach { acc ->
                            val sel = prefs.accentColor == acc.key
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(acc.primary)
                                    .clickable { viewModel.setAccent(acc.key) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Text Scale: ${String.format("%.2fx", prefs.fontScale)}", style = MaterialTheme.typography.labelMedium)
                    Slider(value = prefs.fontScale, onValueChange = { viewModel.setFontScale(it) }, valueRange = 0.85f..1.25f)
                    ToggleRow("Reduced Motion", "Disable celebration bursts & heavy transitions", prefs.reducedMotion) { viewModel.setReducedMotion(it) }
                    ToggleRow("Haptic Feedback", "Subtle tactile confirmation on taps", prefs.hapticsEnabled) { viewModel.setHaptics(it) }
                    ToggleRow("Celebrations", "Confetti burst on completing all habits", prefs.celebrationEnabled) { viewModel.setCelebration(it) }
                }
            }

            // Language & Calendar Rules
            item { SectionHeader("Language & Scheduling") }
            item {
                ApexCard {
                    Text("App Language", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = prefs.languageCode == "en", onClick = { viewModel.setLanguage("en") }, label = { Text("English") })
                        FilterChip(selected = prefs.languageCode == "hi", onClick = { viewModel.setLanguage("hi") }, label = { Text("हिन्दी (Hindi)") })
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("First Day of Week", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = prefs.firstDayOfWeek == 1, onClick = { viewModel.setFirstDayOfWeek(1) }, label = { Text("Monday") })
                        FilterChip(selected = prefs.firstDayOfWeek == 7, onClick = { viewModel.setFirstDayOfWeek(7) }, label = { Text("Sunday") })
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Day Rollover Hour: ${prefs.dayRolloverHour}:00 AM", style = MaterialTheme.typography.labelMedium)
                    Slider(value = prefs.dayRolloverHour.toFloat(), onValueChange = { viewModel.setRolloverHour(it.toInt()) }, valueRange = 0f..5f, steps = 4)
                    ToggleRow("24-Hour Time Format", "Display times as 14:30 instead of 2:30 PM", prefs.use24HourTime) { viewModel.setUse24Hour(it) }
                    ToggleRow("Gamification & XP", "Earn XP, levels, and achievement badges", prefs.gamificationEnabled) { viewModel.setGamification(it) }
                }
            }

            // Reminders & Quiet Hours
            item { SectionHeader("Reminders & Notifications") }
            item {
                ApexCard {
                    ToggleRow("Morning Summary", "Overview at ${prefs.morningSummaryTime}", prefs.morningSummaryEnabled) { viewModel.setMorningSummary(it) }
                    ToggleRow("Evening Summary", "Progress check at ${prefs.eveningSummaryTime}", prefs.eveningSummaryEnabled) { viewModel.setEveningSummary(it) }
                    ToggleRow("Quiet Hours", "Silence reminders ${prefs.quietHoursStart}:00 – ${prefs.quietHoursEnd}:00", prefs.quietHoursEnabled) { viewModel.setQuietHours(it) }
                    ToggleRow("Sound", "Play reminder chime", prefs.soundEnabled) { viewModel.setSoundEnabled(it) }
                    ToggleRow("Vibration", "Vibrate on habit alerts", prefs.vibrationEnabled) { viewModel.setVibrationEnabled(it) }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.testNotification()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Send Test Notification") }
                }
            }

            // Privacy & Security
            item { SectionHeader("Privacy & Security") }
            item {
                ApexCard {
                    ToggleRow("PIN App Lock", "Hashed via PBKDF2-HMAC-SHA256 (never plain text)", prefs.appLockEnabled) { enable ->
                        if (enable) showPinDialog = true else viewModel.configurePinLock(false)
                    }
                    ToggleRow("Screenshot Protection", "Block screenshots & recent-app previews", prefs.screenshotProtection) { viewModel.setScreenshotProtection(it) }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { showCatDialog = true }) { Text("Manage Custom Categories") }
                    TextButton(onClick = onOpenBackup) { Text("Backup, Restore & Export Data") }
                }
            }

            // About & Danger Zone
            item { SectionHeader("About & Reset") }
            item {
                ApexCard {
                    Text("Apex Habits v1.0.0", style = MaterialTheme.typography.titleSmall)
                    Text("100% offline, zero trackers, zero cloud accounts. All data lives privately in your device's encrypted SQLite database.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Reset Entire Application") }
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set App Lock PIN") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text("4–6 digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (pinInput.length >= 4) {
                        viewModel.configurePinLock(true, pinInput)
                        pinInput = ""
                        showPinDialog = false
                    }
                }) { Text("Enable Lock") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCatDialog) {
        AlertDialog(
            onDismissRequest = { showCatDialog = false },
            title = { Text("Categories") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = newCatName, onValueChange = { newCatName = it }, label = { Text("New category") }, singleLine = true, modifier = Modifier.weight(1f))
                        FilledIconButton(onClick = {
                            if (newCatName.isNotBlank()) {
                                viewModel.saveCategory(newCatName, "star", "#2563EB")
                                newCatName = ""
                            }
                        }) { Icon(Icons.Rounded.Add, null) }
                    }
                    state.categories.filter { it.isCustom }.forEach { c ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(c.name, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.deleteCategory(c) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete category")
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCatDialog = false }) { Text("Done") } }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Apex Habits?") },
            text = { Text("This deletes all local habits, history, journals, goals, and preferences permanently.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { showResetDialog = false; viewModel.resetEntireApp() }
                ) { Text("Reset All") }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
