package com.example.presentation.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.JournalEntryEntity
import com.example.domain.model.EntryStatus
import com.example.domain.model.MoodType
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.parseHexColor
import kotlin.math.roundToInt

@Composable
fun JournalScreen(
    state: ApexUiState,
    onBack: () -> Unit,
    onSaveJournal: (JournalEntryEntity) -> Unit
) {
    val existingToday = remember(state.journals, state.todayIso) {
        state.journals.firstOrNull { it.entryDate == state.todayIso }
    }
    var mood by remember(existingToday) { mutableStateOf(runCatching { MoodType.valueOf(existingToday?.mood ?: "HAPPY") }.getOrDefault(MoodType.HAPPY)) }
    var energy by remember(existingToday) { mutableFloatStateOf((existingToday?.energyLevel ?: 3).toFloat()) }
    var stress by remember(existingToday) { mutableFloatStateOf((existingToday?.stressLevel ?: 2).toFloat()) }
    var sleep by remember(existingToday) { mutableFloatStateOf(existingToday?.sleepHours ?: 7.5f) }
    var achievements by remember(existingToday) { mutableStateOf(existingToday?.achievements ?: "") }
    var grateful by remember(existingToday) { mutableStateOf(existingToday?.gratefulFor ?: "") }
    var lessons by remember(existingToday) { mutableStateOf(existingToday?.lessonsLearned ?: "") }
    var improvements by remember(existingToday) { mutableStateOf(existingToday?.improvements ?: "") }
    var priorities by remember(existingToday) { mutableStateOf(existingToday?.tomorrowPriorities ?: "") }
    var notes by remember(existingToday) { mutableStateOf(existingToday?.personalNotes ?: "") }
    var search by remember { mutableStateOf("") }

    val filteredHistory = remember(state.journals, search) {
        if (search.isBlank()) state.journals else state.journals.filter {
            it.personalNotes.contains(search, true) || it.gratefulFor.contains(search, true) || it.achievements.contains(search, true)
        }
    }

    // Correlation: average habit completions on happy/excellent days vs other days
    val correlationText = remember(state.moods, state.allEntries) {
        if (state.moods.size < 2) null else {
            val highMoodDates = state.moods.filter { it.mood == "EXCELLENT" || it.mood == "HAPPY" }.map { it.entryDate }.toSet()
            val lowMoodDates = state.moods.filter { it.mood != "EXCELLENT" && it.mood != "HAPPY" }.map { it.entryDate }.toSet()
            val highAvg = if (highMoodDates.isEmpty()) 0.0 else highMoodDates.map { d -> state.allEntries.count { it.entryDate == d && it.status == EntryStatus.COMPLETED.name } }.average()
            val lowAvg = if (lowMoodDates.isEmpty()) 0.0 else lowMoodDates.map { d -> state.allEntries.count { it.entryDate == d && it.status == EntryStatus.COMPLETED.name } }.average()
            "On positive mood days you average ${String.format("%.1f", highAvg)} completed habits vs ${String.format("%.1f", lowAvg)} on tougher days."
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(
            title = "Daily Journal",
            subtitle = "100% private · Stored locally on device",
            onBack = onBack,
            actions = {
                Button(
                    onClick = {
                        onSaveJournal(
                            JournalEntryEntity(
                                id = existingToday?.id ?: 0L,
                                entryDate = state.todayIso,
                                mood = mood.name,
                                energyLevel = energy.roundToInt(),
                                stressLevel = stress.roundToInt(),
                                sleepHours = sleep,
                                achievements = achievements.trim(),
                                gratefulFor = grateful.trim(),
                                lessonsLearned = lessons.trim(),
                                improvements = improvements.trim(),
                                tomorrowPriorities = priorities.trim(),
                                personalNotes = notes.trim()
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) { Text("Save") }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ApexCard {
                    Text("How are you feeling today?", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MoodType.entries) { m ->
                            val sel = mood == m
                            val c = parseHexColor(m.colorHex)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (sel) c.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (sel) c else ApexTheme.extended.cardBorder),
                                modifier = Modifier.clickable { mood = m }
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(m.emoji, fontSize = 24.sp)
                                    Text(m.label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Energy Level: ${energy.roundToInt()}/5", style = MaterialTheme.typography.labelMedium)
                    Slider(value = energy, onValueChange = { energy = it }, valueRange = 1f..5f, steps = 3)
                    Text("Stress Level: ${stress.roundToInt()}/5", style = MaterialTheme.typography.labelMedium)
                    Slider(value = stress, onValueChange = { stress = it }, valueRange = 1f..5f, steps = 3)
                    Text("Sleep Duration: ${String.format("%.1f", sleep)} hrs", style = MaterialTheme.typography.labelMedium)
                    Slider(value = sleep, onValueChange = { sleep = it }, valueRange = 0f..12f)
                }
            }

            correlationText?.let { corr ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(corr, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                ApexCard {
                    Text("Today's Reflection", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = achievements, onValueChange = { achievements = it }, label = { Text("Today's achievements") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = grateful, onValueChange = { grateful = it }, label = { Text("Grateful for") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = lessons, onValueChange = { lessons = it }, label = { Text("Lessons learned") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = improvements, onValueChange = { improvements = it }, label = { Text("Areas for improvement") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = priorities, onValueChange = { priorities = it }, label = { Text("Tomorrow's priorities") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Personal notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            }

            item {
                SectionHeader("Mood & Journal History", trailingText = "${state.journals.size} entries")
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search reflections...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filteredHistory.take(20), key = { it.id }) { j ->
                val mt = runCatching { MoodType.valueOf(j.mood) }.getOrDefault(MoodType.NEUTRAL)
                ApexCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(mt.emoji, fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(j.entryDate, style = MaterialTheme.typography.titleSmall)
                            Text("Energy ${j.energyLevel}/5 · Stress ${j.stressLevel}/5 · Sleep ${String.format("%.1f", j.sleepHours)}h", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (j.gratefulFor.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Grateful: ${j.gratefulFor}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (j.personalNotes.isNotBlank()) {
                        Text(j.personalNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
