package com.example.presentation.createhabit

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.HabitEntity
import com.example.data.local.entities.HabitReminderEntity
import com.example.data.local.entities.HabitScheduleEntity
import com.example.domain.model.*
import com.example.presentation.ApexUiState
import com.example.presentation.components.ApexCard
import com.example.presentation.components.ApexTopBar
import com.example.presentation.components.HabitBadgeIcon
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.parseHexColor
import com.example.utils.DateUtils
import com.example.utils.IconRegistry

@Composable
fun CreateEditHabitScreen(
    state: ApexUiState,
    editHabitId: Long?,
    onBack: () -> Unit,
    onSave: (HabitEntity, HabitScheduleEntity, List<HabitReminderEntity>) -> Unit
) {
    val existing = remember(editHabitId, state.allHabits) {
        if (editHabitId != null && editHabitId > 0L) state.allHabits.firstOrNull { it.id == editHabitId } else null
    }
    val existingSchedule = remember(editHabitId, state.schedulesMap) {
        if (editHabitId != null) state.schedulesMap[editHabitId] else null
    }

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var description by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var selectedIcon by remember(existing) { mutableStateOf(existing?.icon ?: "check") }
    var selectedEmoji by remember(existing) { mutableStateOf(existing?.emoji ?: "") }
    var selectedColor by remember(existing) { mutableStateOf(existing?.color ?: "#2563EB") }
    var selectedCatId by remember(existing, state.categories) {
        mutableStateOf(existing?.categoryId ?: state.categories.firstOrNull()?.id)
    }
    var habitType by remember(existing) {
        mutableStateOf(runCatching { HabitType.valueOf(existing?.habitType ?: "YES_NO") }.getOrDefault(HabitType.YES_NO))
    }
    var targetValueStr by remember(existing) { mutableStateOf((existing?.targetValue ?: 1.0).let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }) }
    var targetUnit by remember(existing) { mutableStateOf(existing?.targetUnit ?: "times") }
    var stepValueStr by remember(existing) { mutableStateOf((existing?.stepValue ?: 1.0).let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }) }
    var costSavedStr by remember(existing) { mutableStateOf((existing?.costPerDaySaved ?: 0.0).let { if (it == 0.0) "" else it.toInt().toString() }) }
    var priority by remember(existing) {
        mutableStateOf(runCatching { Priority.valueOf(existing?.priority ?: "MEDIUM") }.getOrDefault(Priority.MEDIUM))
    }
    var timeOfDay by remember(existing) {
        mutableStateOf(runCatching { TimeOfDay.valueOf(existing?.timeOfDay ?: "MORNING") }.getOrDefault(TimeOfDay.MORNING))
    }
    var startDate by remember(existing) { mutableStateOf(existing?.startDate ?: state.todayIso) }
    var endDate by remember(existing) { mutableStateOf(existing?.endDate ?: "") }
    var motivation by remember(existing) { mutableStateOf(existing?.motivation ?: "") }
    var reward by remember(existing) { mutableStateOf(existing?.reward ?: "") }
    var sessionsPerDay by remember(existing) { mutableIntStateOf(existing?.sessionsPerDay ?: 1) }

    // Scheduling
    var recurrenceType by remember(existingSchedule) {
        mutableStateOf(runCatching { RecurrenceType.valueOf(existingSchedule?.recurrenceType ?: "DAILY") }.getOrDefault(RecurrenceType.DAILY))
    }
    val selectedWeekdays = remember(existingSchedule) {
        mutableStateListOf<Int>().apply {
            val csv = existingSchedule?.weekdaysCsv ?: "1,2,3,4,5,6,7"
            csv.split(",").mapNotNull { it.trim().toIntOrNull() }.forEach { add(it) }
        }
    }
    var intervalDays by remember(existingSchedule) { mutableStateOf((existingSchedule?.intervalDays ?: 2).toString()) }
    var targetPerPeriod by remember(existingSchedule) { mutableStateOf((existingSchedule?.targetPerPeriod ?: 3).toString()) }
    var monthDaysCsv by remember(existingSchedule) { mutableStateOf(existingSchedule?.monthDaysCsv ?: "1,15") }

    // Reminders
    var enableReminder by remember { mutableStateOf(false) }
    var remHour by remember { mutableStateOf("08") }
    var remMin by remember { mutableStateOf("00") }
    var remLabel by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ApexTopBar(
            title = if (existing == null) "Create Habit" else "Edit Habit",
            subtitle = "Offline · Full schedule history preserved",
            onBack = onBack,
            actions = {
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            nameError = true
                            return@Button
                        }
                        val target = targetValueStr.toDoubleOrNull()?.coerceAtLeast(1.0)
                            ?: if (habitType == HabitType.DURATION) 15.0 else 1.0
                        val step = stepValueStr.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 1.0
                        val habit = HabitEntity(
                            id = existing?.id ?: 0L,
                            name = name.trim(),
                            description = description.trim(),
                            icon = selectedIcon,
                            emoji = selectedEmoji,
                            color = selectedColor,
                            categoryId = selectedCatId,
                            habitType = habitType.name,
                            targetValue = if (habitType == HabitType.YES_NO || habitType == HabitType.QUIT) 1.0 else target,
                            targetUnit = when (habitType) {
                                HabitType.DURATION -> "minutes"
                                HabitType.YES_NO -> "time"
                                HabitType.QUIT -> "day"
                                else -> targetUnit.ifBlank { "times" }
                            },
                            stepValue = step,
                            priority = priority.name,
                            startDate = startDate.ifBlank { state.todayIso },
                            endDate = endDate.takeIf { it.length == 10 },
                            timeOfDay = timeOfDay.name,
                            motivation = motivation.trim(),
                            reward = reward.trim(),
                            costPerDaySaved = costSavedStr.toDoubleOrNull() ?: 0.0,
                            sessionsPerDay = sessionsPerDay.coerceIn(1, 5),
                            sortOrder = existing?.sortOrder ?: state.allHabits.size,
                            isActive = existing?.isActive ?: true,
                            isArchived = existing?.isArchived ?: false
                        )
                        val schedule = HabitScheduleEntity(
                            habitId = habit.id,
                            recurrenceType = recurrenceType.name,
                            weekdaysCsv = if (selectedWeekdays.isEmpty()) "1,2,3,4,5,6,7" else selectedWeekdays.sorted().joinToString(","),
                            intervalDays = intervalDays.toIntOrNull()?.coerceAtLeast(1) ?: 2,
                            targetPerPeriod = targetPerPeriod.toIntOrNull()?.coerceIn(1, 31) ?: 3,
                            monthDaysCsv = monthDaysCsv
                        )
                        val reminders = if (enableReminder) {
                            listOf(
                                HabitReminderEntity(
                                    habitId = habit.id,
                                    hour = (remHour.toIntOrNull() ?: 8).coerceIn(0, 23),
                                    minute = (remMin.toIntOrNull() ?: 0).coerceIn(0, 59),
                                    label = remLabel.trim()
                                )
                            )
                        } else emptyList()
                        onSave(habit, schedule, reminders)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(end = 8.dp).testTag("save_habit_button")
                ) {
                    Text("Save")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Preview Card
            item {
                ApexCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitBadgeIcon(selectedIcon, selectedEmoji, selectedColor, size = 54.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name.ifBlank { "Your New Habit" },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${habitType.label} · ${timeOfDay.label} · ${recurrenceType.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Basic Info
            item {
                ApexCard {
                    Text("Basic Information", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; nameError = false },
                        label = { Text("Habit name *") },
                        isError = nameError,
                        supportingText = if (nameError) ({ Text("Please enter a habit name") }) else null,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("habit_name_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (optional)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Habit Type", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HabitType.entries) { ht ->
                            FilterChip(
                                selected = habitType == ht,
                                onClick = {
                                    habitType = ht
                                    when (ht) {
                                        HabitType.DURATION -> { targetValueStr = "30"; targetUnit = "minutes"; stepValueStr = "5" }
                                        HabitType.NUMERIC -> { targetValueStr = "8"; targetUnit = "glasses"; stepValueStr = "1" }
                                        HabitType.LIMIT -> { targetValueStr = "2"; targetUnit = "cups"; stepValueStr = "1" }
                                        else -> { targetValueStr = "1" }
                                    }
                                },
                                label = { Text(ht.label) },
                                modifier = Modifier.testTag("type_${ht.name}")
                            )
                        }
                    }

                    if (habitType == HabitType.NUMERIC || habitType == HabitType.DURATION || habitType == HabitType.LIMIT) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = targetValueStr,
                                onValueChange = { targetValueStr = it },
                                label = { Text(if (habitType == HabitType.LIMIT) "Max limit" else "Target") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = if (habitType == HabitType.DURATION) "minutes" else targetUnit,
                                onValueChange = { targetUnit = it },
                                enabled = habitType != HabitType.DURATION,
                                label = { Text("Unit") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = stepValueStr,
                                onValueChange = { stepValueStr = it },
                                label = { Text("Step") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                    }

                    if (habitType == HabitType.QUIT) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = costSavedStr,
                            onValueChange = { costSavedStr = it },
                            label = { Text("Estimated money saved per day (optional)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Appearance (Color, Icon, Emoji)
            item {
                ApexCard {
                    Text("Color, Icon & Emoji", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(IconRegistry.habitColors) { hex ->
                            val c = parseHexColor(hex)
                            val sel = selectedColor.equals(hex, true)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .clickable { selectedColor = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (sel) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Icon", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IconRegistry.habitIcons.keys.toList()) { key ->
                            val sel = selectedEmoji.isBlank() && selectedIcon == key
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (sel) MaterialTheme.colorScheme.primary else Color.Transparent),
                                modifier = Modifier.clickable { selectedIcon = key; selectedEmoji = "" }
                            ) {
                                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                    Icon(IconRegistry.iconFor(key), contentDescription = key, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Or choose Emoji", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IconRegistry.habitEmojis) { em ->
                            val sel = selectedEmoji == em
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (sel) MaterialTheme.colorScheme.primary else Color.Transparent),
                                modifier = Modifier.clickable { selectedEmoji = if (sel) "" else em }
                            ) {
                                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                    Text(em, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Category, Priority, Time of Day
            item {
                ApexCard {
                    Text("Category & Routine", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.categories) { cat ->
                            FilterChip(
                                selected = selectedCatId == cat.id,
                                onClick = { selectedCatId = cat.id },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Time of Day", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TimeOfDay.entries) { tod ->
                            FilterChip(
                                selected = timeOfDay == tod,
                                onClick = { timeOfDay = tod },
                                label = { Text(tod.label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Priority", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Priority.entries.forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.label) }
                            )
                        }
                    }
                }
            }

            // Flexible Scheduling
            item {
                ApexCard {
                    Text("Schedule & Recurrence", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RecurrenceType.entries) { rt ->
                            FilterChip(
                                selected = recurrenceType == rt,
                                onClick = { recurrenceType = rt },
                                label = { Text(rt.label) }
                            )
                        }
                    }
                    if (recurrenceType == RecurrenceType.SELECTED_WEEKDAYS) {
                        Spacer(Modifier.height(10.dp))
                        val days = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            days.forEach { (num, lbl) ->
                                val active = selectedWeekdays.contains(num)
                                Surface(
                                    shape = CircleShape,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(38.dp)
                                        .clickable { if (active) selectedWeekdays.remove(num) else selectedWeekdays.add(num) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(lbl, color = if (active) Color.White else MaterialTheme.colorScheme.onBackground)
                                    }
                                }
                            }
                        }
                    }
                    if (recurrenceType == RecurrenceType.EVERY_X_DAYS) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = intervalDays,
                            onValueChange = { intervalDays = it },
                            label = { Text("Repeat every X days") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (recurrenceType == RecurrenceType.TIMES_PER_WEEK || recurrenceType == RecurrenceType.TIMES_PER_MONTH) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = targetPerPeriod,
                            onValueChange = { targetPerPeriod = it },
                            label = { Text(if (recurrenceType == RecurrenceType.TIMES_PER_WEEK) "Times per week" else "Times per month") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (recurrenceType == RecurrenceType.MONTHLY_DATES) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = monthDaysCsv,
                            onValueChange = { monthDaysCsv = it },
                            label = { Text("Days of month (e.g., 1,10,20)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = startDate,
                            onValueChange = { startDate = it },
                            label = { Text("Start (yyyy-MM-dd)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endDate,
                            onValueChange = { endDate = it },
                            label = { Text("End (optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Reminders & Motivation
            item {
                ApexCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Reminder", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Switch(checked = enableReminder, onCheckedChange = { enableReminder = it })
                    }
                    if (enableReminder) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = remHour, onValueChange = { remHour = it }, label = { Text("Hour (0-23)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = remMin, onValueChange = { remMin = it }, label = { Text("Minute") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = remLabel, onValueChange = { remLabel = it }, label = { Text("Custom reminder message") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            item {
                ApexCard {
                    Text("Motivation & Reward", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = motivation, onValueChange = { motivation = it }, label = { Text("Why does this habit matter?") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = reward, onValueChange = { reward = it }, label = { Text("Personal reward for hitting milestones") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }

            item { Spacer(Modifier.height(48.dp)) }
        }
    }
}
