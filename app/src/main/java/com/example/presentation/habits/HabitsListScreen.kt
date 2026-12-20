package com.example.presentation.habits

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entities.HabitTemplateEntity
import com.example.domain.model.HabitType
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.parseHexColor
import kotlin.math.roundToInt

@Composable
fun HabitsListScreen(
    state: ApexUiState,
    onOpenCreate: () -> Unit,
    onOpenDetail: (Long) -> Unit,
    onOpenEdit: (Long) -> Unit,
    onOpenLibrary: () -> Unit,
    onAddFromTemplate: (HabitTemplateEntity) -> Unit,
    onRestoreArchived: (Long) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Active, 1 = Library, 2 = Archived
    var search by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("All") }

    val filteredHabits = remember(state.activeHabits, search, selectedCat, state.categories) {
        val catMap = state.categories.associateBy { it.id }
        state.activeHabits.filter { h ->
            val matchText = search.isBlank() || h.name.contains(search, true) || h.description.contains(search, true)
            val matchCat = selectedCat == "All" || (h.categoryId?.let { catMap[it]?.name } == selectedCat)
            matchText && matchCat
        }
    }

    val filteredTemplates = remember(state.templates, search, selectedCat) {
        state.templates.filter { t ->
            val matchText = search.isBlank() || t.name.contains(search, true) || t.description.contains(search, true) || t.categoryName.contains(search, true)
            val matchCat = selectedCat == "All" || t.categoryName == selectedCat
            matchText && matchCat
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ApexTopBar(
            title = "Habits",
            subtitle = "${state.activeHabits.size} active · ${state.templates.size} templates",
            actions = {
                IconButton(onClick = onOpenLibrary) {
                    Icon(Icons.Rounded.LibraryAdd, contentDescription = "Habit library")
                }
                IconButton(onClick = onOpenCreate, modifier = Modifier.testTag("habits_add_icon")) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create habit")
                }
            }
        )

        // Tabs
        TabRow(
            selectedTabIndex = tab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = tab == 0, onClick = { tab = 0; selectedCat = "All" }, text = { Text("Active (${state.activeHabits.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1; selectedCat = "All" }, text = { Text("Library (${state.templates.size})") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Archived (${state.archivedHabits.size})") })
        }

        // Search
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(if (tab == 1) "Search 105+ templates..." else "Search your habits...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (search.isNotBlank()) {
                    IconButton(onClick = { search = "" }) { Icon(Icons.Rounded.Close, contentDescription = "Clear search") }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("habits_search_input")
        )

        if (tab != 2) {
            val catNames = remember(state.categories) { listOf("All") + state.categories.map { it.name } }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(catNames) { c ->
                    FilterChip(
                        selected = selectedCat == c,
                        onClick = { selectedCat = c },
                        label = { Text(c) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tab) {
                0 -> {
                    if (filteredHabits.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.Checklist,
                                title = "No habits yet",
                                subtitle = "Create a custom habit or tap Library to choose from 105+ templates.",
                                actionLabel = "Browse Library",
                                onAction = { tab = 1 }
                            )
                        }
                    } else {
                        items(filteredHabits, key = { it.id }) { h ->
                            val stats = state.statsMap[h.id]
                            val type = runCatching { HabitType.valueOf(h.habitType) }.getOrDefault(HabitType.YES_NO)
                            val cat = state.categories.firstOrNull { it.id == h.categoryId }
                            val paused = state.pausesMap[h.id].orEmpty().any { p ->
                                state.todayIso >= p.startDate && (p.endDate == null || state.todayIso <= p.endDate)
                            }
                            ApexCard(onClick = { onOpenDetail(h.id) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HabitBadgeIcon(h.icon, h.emoji, h.color, size = 46.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(h.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(Modifier.height(3.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            PillTag(type.shortLabel, parseHexColor(h.color))
                                            cat?.let { PillTag(it.name, MaterialTheme.colorScheme.onSurfaceVariant) }
                                            if (paused) PillTag("Paused", ApexTheme.extended.warning)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${((stats?.completionRate ?: 0f) * 100).roundToInt()}%",
                                            style = com.example.ui.theme.ApexMonoStyle,
                                            color = ApexTheme.extended.success
                                        )
                                        Text(
                                            text = "🔥 ${stats?.currentStreak ?: 0}d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ApexTheme.extended.warning
                                        )
                                    }
                                }
                                if (h.description.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(h.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    items(filteredTemplates, key = { it.id }) { tpl ->
                        ApexCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HabitBadgeIcon(tpl.icon, tpl.emoji, tpl.color, size = 44.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tpl.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tpl.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        PillTag(tpl.categoryName, parseHexColor(tpl.color))
                                        val lbl = if (tpl.habitType == "YES_NO") "Daily" else "${tpl.targetValue.toInt()} ${tpl.targetUnit}"
                                        PillTag(lbl, MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                FilledTonalIconButton(
                                    onClick = { onAddFromTemplate(tpl) },
                                    modifier = Modifier.testTag("add_tpl_${tpl.id}")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add template habit")
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (state.archivedHabits.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.Archive,
                                title = "No archived habits",
                                subtitle = "Archived habits keep all their historical stats and can be restored anytime."
                            )
                        }
                    } else {
                        items(state.archivedHabits, key = { it.id }) { h ->
                            ApexCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HabitBadgeIcon(h.icon, h.emoji, h.color, size = 42.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(h.name, style = MaterialTheme.typography.titleSmall)
                                        Text("Started ${h.startDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    TextButton(onClick = { onRestoreArchived(h.id) }) {
                                        Text("Restore")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
