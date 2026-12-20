package com.example.presentation.motivation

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
import androidx.compose.ui.unit.dp
import com.example.data.local.entities.AffirmationEntity
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexTheme

@Composable
fun MotivationScreen(
    state: ApexUiState,
    onBack: () -> Unit,
    onToggleFavQuote: (Long, Boolean) -> Unit,
    onAddAffirmation: (String, String) -> Unit,
    onToggleFavAffirmation: (AffirmationEntity) -> Unit,
    onDeleteAffirmation: (AffirmationEntity) -> Unit,
    onSaveWhyVision: (String, String) -> Unit,
    onShare: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0 Quotes, 1 Affirmations, 2 Vision
    var catFilter by remember { mutableStateOf("All") }
    var randomOffset by remember { mutableIntStateOf(0) }
    var newAff by remember { mutableStateOf("") }
    var whyText by remember(state.profile) { mutableStateOf(state.profile?.whyIStarted ?: "") }
    var visionText by remember(state.profile) { mutableStateOf(state.profile?.personalVision ?: "") }

    val quoteCategories = remember(state.quotes) {
        listOf("All", "Favorites") + state.quotes.map { it.category }.distinct()
    }

    val filteredQuotes = remember(state.quotes, state.favoriteQuoteIds, catFilter) {
        when (catFilter) {
            "All" -> state.quotes
            "Favorites" -> state.quotes.filter { it.id in state.favoriteQuoteIds }
            else -> state.quotes.filter { it.category == catFilter }
        }
    }

    val featured = remember(state.quotes, randomOffset) {
        if (state.quotes.isEmpty()) null else state.quotes[(randomOffset * 17) % state.quotes.size]
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(
            title = "Motivation",
            subtitle = "${state.quotes.size} offline quotes · Daily affirmations",
            onBack = onBack
        )

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Quotes") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Affirmations") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("My Vision") })
        }

        when (tab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    featured?.let { q ->
                        item {
                            ApexCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                                PillTag(q.category, MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                Text("\"${q.text}\"", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(6.dp))
                                Text("— ${q.author}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { randomOffset++ }) {
                                        Icon(Icons.Rounded.Shuffle, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Shuffle")
                                    }
                                    TextButton(onClick = { onShare("\"${q.text}\" — ${q.author}") }) {
                                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Share")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quoteCategories) { c ->
                                FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c) })
                            }
                        }
                    }

                    items(filteredQuotes.take(60), key = { it.id }) { q ->
                        val fav = q.id in state.favoriteQuoteIds
                        ApexCard {
                            Text("\"${q.text}\"", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("— ${q.author} · ${q.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onToggleFavQuote(q.id, fav) }) {
                                    Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Favorite quote", tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onShare("\"${q.text}\" — ${q.author}") }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share quote")
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newAff,
                                onValueChange = { newAff = it },
                                placeholder = { Text("Write a custom affirmation...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilledIconButton(onClick = {
                                if (newAff.isNotBlank()) { onAddAffirmation(newAff, "Custom"); newAff = "" }
                            }) { Icon(Icons.Rounded.Add, contentDescription = "Add affirmation") }
                        }
                    }
                    items(state.affirmations, key = { it.id }) { a ->
                        ApexCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(a.text, style = MaterialTheme.typography.bodyLarge)
                                    Text(a.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onToggleFavAffirmation(a) }) {
                                    Icon(if (a.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder, contentDescription = "Favorite", tint = ApexTheme.extended.warning)
                                }
                                if (a.isCustom) {
                                    IconButton(onClick = { onDeleteAffirmation(a) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ApexCard {
                        Text("Why I Started", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = whyText, onValueChange = { whyText = it }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    }
                    ApexCard {
                        Text("Personal Vision", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = visionText, onValueChange = { visionText = it }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = { onSaveWhyVision(whyText, visionText) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Vision") }
                }
            }
        }
    }
}
