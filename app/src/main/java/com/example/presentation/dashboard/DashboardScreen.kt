package com.example.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.EntryStatus
import com.example.domain.model.HabitType
import com.example.domain.model.TimeOfDay
import com.example.presentation.ApexUiState
import com.example.presentation.DashboardHabitItem
import com.example.presentation.components.*
import com.example.ui.theme.*
import com.example.utils.DateUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: ApexUiState,
    onSelectDate: (String) -> Unit,
    onToggleHabit: (Long) -> Unit,
    onIncrementHabit: (Long, Double) -> Unit,
    onConfirmLimit: (Long, Boolean) -> Unit,
    onRecordSetback: (Long) -> Unit,
    onSkipHabit: (Long) -> Unit,
    onCompleteAll: () -> Unit,
    onAddNote: (Long, String) -> Unit,
    onMoveHabit: (Int, Int) -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    onEditHabit: (Long) -> Unit,
    onOpenTimer: (Long, String, Long) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenMotivation: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAddHabit: () -> Unit,
    onOpenTemplates: () -> Unit,
    onPinWidget: (Long) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var showCompleteAllDialog by remember { mutableStateOf(false) }
    var noteDialogHabitId by remember { mutableStateOf<Long?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    val weekStart = remember(state.selectedDate, state.prefs.firstDayOfWeek) {
        DateUtils.startOfWeek(state.selectedDate, state.prefs.firstDayOfWeek)
    }
    val weekDays = remember(weekStart) { (0..6).map { DateUtils.addDays(weekStart, it) } }

    val greetingRes = when (DateUtils.currentHourOfDay()) {
        in 4..11 -> R.string.greeting_morning
        in 12..16 -> R.string.greeting_afternoon
        in 17..20 -> R.string.greeting_evening
        else -> R.string.greeting_night
    }
    val userName = state.profile?.name ?: "Champion"
    val isFuture = state.selectedDate > state.todayIso
    val grouped = remember(state.dashboardItems) {
        state.dashboardItems.groupBy {
            runCatching { TimeOfDay.valueOf(it.habit.timeOfDay) }.getOrDefault(TimeOfDay.ANYTIME)
        }.toSortedMap(compareBy { it.sortRank })
    }
    val binaryPending = state.dashboardItems.any {
        !it.isPaused && it.habit.habitType == HabitType.YES_NO.name && it.entry?.status != EntryStatus.COMPLETED.name
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(top = 8.dp, bottom = 108.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(greetingRes, userName),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = DateUtils.formatDisplay(state.selectedDate, "EEEE, MMMM d"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier.testTag("dashboard_calendar_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = stringResource(R.string.cd_calendar))
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clickable(onClick = onOpenProfile)
                            .testTag("dashboard_profile_avatar")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(state.profile?.avatarEmoji ?: "🚀", fontSize = 20.sp)
                        }
                    }
                }
            }

            // Daily quote strip
            state.dailyQuote?.let { quote ->
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, ApexTheme.extended.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenMotivation)
                            .testTag("dashboard_quote_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = quote.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Hero Daily Progress Card
            item {
                val pct = (state.completionRatioToday * 100).roundToInt()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            )
                        )
                        .padding(1.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(23.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AnimatedProgressRing(
                                    progress = state.completionRatioToday,
                                    size = 98.dp,
                                    strokeWidth = 10.dp
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$pct%",
                                            style = ApexMonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "done",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.width(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (state.selectedDate == state.todayIso) stringResource(R.string.today_progress)
                                        else DateUtils.formatDisplay(state.selectedDate, "MMM d Progress"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        MiniStat("Done", "${state.completedTodayCount}", ApexTheme.extended.success)
                                        MiniStat("Pending", "${state.pendingTodayCount}", MaterialTheme.colorScheme.primary)
                                        MiniStat("Skipped", "${state.skippedTodayCount}", MaterialTheme.colorScheme.secondary)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PillTag("🔥 ${state.bestCurrentStreak}d", ApexTheme.extended.warning)
                                        if (state.prefs.gamificationEnabled) {
                                            PillTag("⚡ ${state.totalXp} XP", MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                            }
                            if (binaryPending && !isFuture) {
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    FilledTonalButton(
                                        onClick = { showCompleteAllDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("complete_all_button")
                                    ) {
                                        Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.complete_all))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Celebration Card when 100% complete
            if (state.dashboardItems.isNotEmpty() && state.pendingTodayCount == 0 && state.completedTodayCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ApexTheme.extended.success.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ApexTheme.extended.success.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎉", fontSize = 26.sp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    stringResource(R.string.all_done_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ApexTheme.extended.success
                                )
                                Text(
                                    stringResource(R.string.all_done_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            // Horizontal 7-Day Calendar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onSelectDate(DateUtils.addDays(state.selectedDate, -7)) }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous week")
                        }
                        Text(
                            text = DateUtils.formatMonthYear(
                                DateUtils.yearOf(state.selectedDate),
                                DateUtils.monthOf(state.selectedDate)
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row {
                            if (state.selectedDate != state.todayIso) {
                                TextButton(onClick = { onSelectDate(state.todayIso) }) { Text("Today") }
                            }
                            IconButton(onClick = { onSelectDate(DateUtils.addDays(state.selectedDate, 7)) }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next week")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekDays.forEach { d ->
                            val selected = d == state.selectedDate
                            val isToday = d == state.todayIso
                            val doneCount = state.allEntries.count { it.entryDate == d && it.status == EntryStatus.COMPLETED.name }
                            val dotColor = when {
                                d > state.todayIso -> Color.Transparent
                                doneCount >= state.activeHabits.size && doneCount > 0 -> ApexTheme.extended.success
                                doneCount > 0 -> ApexTheme.extended.warning
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    selected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isToday && !selected) MaterialTheme.colorScheme.primary else Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectDate(d) }
                                    .testTag("day_chip_$d")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = DateUtils.formatDayShort(d).take(2).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${DateUtils.dayOfMonth(d)}",
                                        style = ApexMonoStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(if (selected && dotColor != Color.Transparent) Color.White else dotColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isFuture) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ApexTheme.extended.warning.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LockClock, contentDescription = null, tint = ApexTheme.extended.warning, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.future_date_locked),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Habit Sections or Empty State
            if (state.dashboardItems.isEmpty()) {
                item {
                    ApexCard {
                        EmptyStatePanel(
                            icon = Icons.Rounded.AutoAwesome,
                            title = stringResource(R.string.no_habits_today),
                            subtitle = stringResource(R.string.no_habits_hint),
                            actionLabel = "Create First Habit",
                            onAction = onOpenAddHabit
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(onClick = onOpenTemplates) {
                                Text("Or browse 105+ habit templates")
                            }
                        }
                    }
                }
            } else {
                grouped.forEach { (tod, items) ->
                    item(key = "header_${tod.name}") {
                        val done = items.count { it.entry?.status == EntryStatus.COMPLETED.name }
                        SectionHeader(
                            title = tod.label,
                            trailingText = "$done/${items.size}"
                        )
                    }
                    items(items, key = { it.habit.id }) { item ->
                        val globalIdx = state.activeHabits.indexOfFirst { it.id == item.habit.id }
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { valChanged ->
                                if (valChanged == SwipeToDismissBoxValue.EndToStart && !isFuture) {
                                    onSkipHabit(item.habit.id)
                                }
                                false
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Skip Today", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        ) {
                            DashboardHabitCard(
                                item = item,
                                isFuture = isFuture,
                                onToggle = {
                                    if (state.prefs.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleHabit(item.habit.id)
                                },
                                onIncrement = { delta ->
                                    if (state.prefs.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onIncrementHabit(item.habit.id, delta)
                                },
                                onConfirmLimit = { ok -> onConfirmLimit(item.habit.id, ok) },
                                onRecordSetback = { onRecordSetback(item.habit.id) },
                                onSkip = { onSkipHabit(item.habit.id) },
                                onOpenDetail = { onOpenHabitDetail(item.habit.id) },
                                onOpenEdit = { onEditHabit(item.habit.id) },
                                onOpenNote = {
                                    noteDraft = item.entry?.notes ?: ""
                                    noteDialogHabitId = item.habit.id
                                },
                                onOpenTimer = {
                                    onOpenTimer(item.habit.id, item.habit.name, (item.habit.targetValue * 60).toLong().coerceAtLeast(60L))
                                },
                                onMoveUp = if (globalIdx > 0) ({ onMoveHabit(globalIdx, globalIdx - 1) }) else null,
                                onMoveDown = if (globalIdx in 0 until state.activeHabits.lastIndex) ({ onMoveHabit(globalIdx, globalIdx + 1) }) else null,
                                onPinWidget = { onPinWidget(item.habit.id) }
                            )
                        }
                    }
                }
            }
        }

        // Celebration Burst
        CelebrationBurstOverlay(triggerNonce = state.celebrationNonce)
    }

    if (showCompleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showCompleteAllDialog = false },
            title = { Text(stringResource(R.string.complete_all_title)) },
            text = { Text(stringResource(R.string.complete_all_msg)) },
            confirmButton = {
                Button(onClick = {
                    showCompleteAllDialog = false
                    onCompleteAll()
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showCompleteAllDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    noteDialogHabitId?.let { hid ->
        AlertDialog(
            onDismissRequest = { noteDialogHabitId = null },
            title = { Text("Add Daily Note") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Reflection or detail") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAddNote(hid, noteDraft)
                    noteDialogHabitId = null
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogHabitId = null }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column {
        Text(
            text = value,
            style = ApexMonoStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DashboardHabitCard(
    item: DashboardHabitItem,
    isFuture: Boolean,
    onToggle: () -> Unit,
    onIncrement: (Double) -> Unit,
    onConfirmLimit: (Boolean) -> Unit,
    onRecordSetback: () -> Unit,
    onSkip: () -> Unit,
    onOpenDetail: () -> Unit,
    onOpenEdit: () -> Unit,
    onOpenNote: () -> Unit,
    onOpenTimer: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
    onPinWidget: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val type = runCatching { HabitType.valueOf(item.habit.habitType) }.getOrDefault(HabitType.YES_NO)
    val status = item.entry?.status ?: if (item.isPaused) EntryStatus.PAUSED.name else EntryStatus.PENDING.name
    val isDone = status == EntryStatus.COMPLETED.name
    val isSkipped = status == EntryStatus.SKIPPED.name
    val accent = parseHexColor(item.habit.color)
    val currentVal = item.entry?.currentValue ?: 0.0
    val targetVal = item.habit.targetValue.coerceAtLeast(1.0)
    val progress = when (type) {
        HabitType.YES_NO, HabitType.QUIT -> if (isDone) 1f else 0f
        HabitType.LIMIT -> (currentVal / targetVal).toFloat().coerceIn(0f, 1f)
        else -> (currentVal / targetVal).toFloat().coerceIn(0f, 1f)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isDone) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            when {
                isDone -> ApexTheme.extended.success.copy(alpha = 0.45f)
                isSkipped -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                else -> ApexTheme.extended.cardBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onOpenDetail,
                onLongClick = { menuOpen = true }
            )
            .testTag("habit_card_${item.habit.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HabitBadgeIcon(item.habit.icon, item.habit.emoji, item.habit.color, size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.stats.currentStreak > 0) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "🔥${item.stats.currentStreak}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ApexTheme.extended.warning
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    val sub = when {
                        item.isPaused -> "Paused"
                        isSkipped -> "Skipped · streak preserved"
                        type == HabitType.NUMERIC -> "${formatNum(currentVal)} / ${formatNum(targetVal)} ${item.habit.targetUnit}"
                        type == HabitType.DURATION -> "${formatNum(currentVal)} / ${formatNum(targetVal)} min"
                        type == HabitType.LIMIT -> "Used ${formatNum(currentVal)} / max ${formatNum(targetVal)} ${item.habit.targetUnit}"
                        type == HabitType.QUIT -> if (isDone) "Clean day ✓ · ${item.stats.elapsedQuitDays}d total" else "Did you stay clean today?"
                        item.habit.description.isNotBlank() -> item.habit.description
                        else -> item.category?.name ?: "Daily habit"
                    }
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Primary complete button
                IconButton(
                    onClick = { if (!isFuture && !item.isPaused) onToggle() },
                    modifier = Modifier.testTag("habit_toggle_${item.habit.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isDone -> ApexTheme.extended.success
                                    isSkipped -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                                    else -> accent.copy(alpha = 0.14f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isDone -> Icons.Rounded.Check
                                isSkipped -> Icons.Rounded.SkipNext
                                else -> Icons.Rounded.Check
                            },
                            contentDescription = stringResource(R.string.cd_complete_habit),
                            tint = when {
                                isDone -> Color.White
                                isSkipped -> MaterialTheme.colorScheme.secondary
                                else -> accent.copy(alpha = 0.45f)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More options", modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Details & Analytics") }, onClick = { menuOpen = false; onOpenDetail() }, leadingIcon = { Icon(Icons.Rounded.Insights, null) })
                        DropdownMenuItem(text = { Text("Edit Habit") }, onClick = { menuOpen = false; onOpenEdit() }, leadingIcon = { Icon(Icons.Rounded.Edit, null) })
                        DropdownMenuItem(text = { Text("Add Daily Note") }, onClick = { menuOpen = false; onOpenNote() }, leadingIcon = { Icon(Icons.Rounded.EditNote, null) })
                        DropdownMenuItem(text = { Text("Skip Today") }, onClick = { menuOpen = false; onSkip() }, leadingIcon = { Icon(Icons.Rounded.SkipNext, null) })
                        if (onMoveUp != null) {
                            DropdownMenuItem(text = { Text("Move Up") }, onClick = { menuOpen = false; onMoveUp() }, leadingIcon = { Icon(Icons.Rounded.ArrowUpward, null) })
                        }
                        if (onMoveDown != null) {
                            DropdownMenuItem(text = { Text("Move Down") }, onClick = { menuOpen = false; onMoveDown() }, leadingIcon = { Icon(Icons.Rounded.ArrowDownward, null) })
                        }
                        DropdownMenuItem(text = { Text("Pin to Widget") }, onClick = { menuOpen = false; onPinWidget() }, leadingIcon = { Icon(Icons.Rounded.Widgets, null) })
                    }
                }
            }

            // Progress bar & type-specific inline controls
            if (type == HabitType.NUMERIC || type == HabitType.DURATION || type == HabitType.LIMIT) {
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (type == HabitType.LIMIT && currentVal > targetVal) MaterialTheme.colorScheme.error else if (isDone) ApexTheme.extended.success else accent,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val step = item.habit.stepValue.coerceAtLeast(1.0)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalIconButton(
                            onClick = { if (!isFuture) onIncrement(-step) }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                        }
                        FilledTonalIconButton(
                            onClick = { if (!isFuture) onIncrement(step) }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
                        }
                    }
                    when (type) {
                        HabitType.DURATION -> {
                            FilledTonalButton(
                                onClick = onOpenTimer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Focus Timer")
                            }
                        }
                        HabitType.LIMIT -> {
                            TextButton(onClick = { if (!isFuture) onConfirmLimit(currentVal <= targetVal) }) {
                                Text(if (currentVal <= targetVal) "Confirm Kept" else "Over Limit")
                            }
                        }
                        else -> {
                            Text(
                                text = "+${formatNum(step)} ${item.habit.targetUnit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (type == HabitType.QUIT && !isFuture) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item.habit.costPerDaySaved > 0) {
                        PillTag("Saved ₹${(item.stats.estimatedMoneySaved).roundToInt()}", ApexTheme.extended.success)
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onRecordSetback) {
                        Text("Log Setback", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

fun formatNum(value: Double): String {
    return if (value % 1.0 == 0.0) value.toLong().toString() else String.format("%.1f", value)
}
