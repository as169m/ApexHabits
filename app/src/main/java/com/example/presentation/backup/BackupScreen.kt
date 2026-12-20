package com.example.presentation.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.presentation.ApexHabitsViewModel
import com.example.presentation.ApexUiState
import com.example.presentation.components.ApexCard
import com.example.presentation.components.ApexTopBar
import com.example.presentation.components.SectionHeader
import com.example.utils.DateUtils

@Composable
fun BackupScreen(
    state: ApexUiState,
    viewModel: ApexHabitsViewModel,
    onBack: () -> Unit
) {
    var backupPassword by remember { mutableStateOf("") }
    var replaceMode by remember { mutableStateOf(false) }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportJsonToUri(uri, backupPassword.takeIf { it.isNotBlank() })
        }
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreFromUri(uri, backupPassword.takeIf { it.isNotBlank() }, replaceMode)
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(title = "Backup & Export", subtitle = "Offline SAF · AES-256-GCM encryption", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ApexCard {
                    Text("Optional Encryption Password", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text("Used to encrypt JSON backups with AES-256-GCM or unlock an encrypted file during restore.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = backupPassword,
                        onValueChange = { backupPassword = it },
                        label = { Text("Password (optional)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { saveJsonLauncher.launch("apex_habits_backup_${state.todayIso}.json") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Save, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (backupPassword.isBlank()) "Create JSON Backup" else "Create Encrypted Backup")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = replaceMode, onCheckedChange = { replaceMode = it })
                        Text("Replace existing data on restore (unchecked = merge)", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = { openJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Restore, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Restore From Backup File")
                    }
                    if (state.prefs.lastBackupTimestamp > 0L) {
                        Spacer(Modifier.height(8.dp))
                        Text("Last backup: ${DateUtils.formatTimestamp(state.prefs.lastBackupTimestamp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                ApexCard {
                    Text("Reports & Data Export", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    FilledTonalButton(onClick = { viewModel.shareCsvExport() }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.TableChart, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Export Habit History (CSV)")
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { viewModel.sharePdfReport(false) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.PictureAsPdf, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Share Monthly Progress PDF")
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { viewModel.sharePdfReport(true) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Assessment, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Share Yearly Progress PDF")
                    }
                }
            }

            if (state.backupHistory.isNotEmpty()) {
                item { SectionHeader("Export History") }
                items(state.backupHistory, key = { it.id }) { h ->
                    ApexCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${h.format} · ${h.destinationLabel}", style = MaterialTheme.typography.titleSmall)
                                Text(DateUtils.formatTimestamp(h.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${h.itemCount} items", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
