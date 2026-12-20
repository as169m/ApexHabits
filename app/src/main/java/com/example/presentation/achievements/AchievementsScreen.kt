package com.example.presentation.achievements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.presentation.ApexUiState
import com.example.presentation.components.*
import com.example.ui.theme.ApexMonoStyle
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.parseHexColor
import com.example.utils.IconRegistry

@Composable
fun AchievementsScreen(
    state: ApexUiState,
    onBack: () -> Unit
) {
    val uaMap = state.userAchievements.associateBy { it.achievementId }
    val unlockedCount = state.userAchievements.count { it.unlockedAt != null }
    val lv = state.levelInfo
    val levelProg = ((state.totalXp - lv.minXp).toFloat() / (lv.nextXp - lv.minXp).coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ApexTopBar(
            title = "Achievements",
            subtitle = "$unlockedCount / ${state.achievements.size} badges unlocked",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Level Banner with generated artwork
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_achievement_banner),
                        contentDescription = "Achievement banner background",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xCC0B1120), Color(0x880B1120))))
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedProgressRing(progress = levelProg, size = 86.dp, strokeWidth = 8.dp) {
                            Text("L${lv.level}", style = ApexMonoStyle.copy(fontSize = 22.sp), color = Color.White)
                        }
                        Spacer(Modifier.width(18.dp))
                        Column {
                            Text(lv.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text("${state.totalXp} / ${lv.nextXp} XP", style = ApexMonoStyle.copy(fontSize = 14.sp), color = Color(0xFFE2E8F0))
                            Spacer(Modifier.height(6.dp))
                            PillTag("$unlockedCount Badges Unlocked", ApexTheme.extended.success)
                        }
                    }
                }
            }

            // Badge list
            items(state.achievements, key = { it.id }) { ach ->
                val ua = uaMap[ach.id]
                val unlocked = ua?.unlockedAt != null
                val progress = ua?.currentProgress ?: 0
                val ratio = (progress.toFloat() / ach.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                val color = parseHexColor(ach.color)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, if (unlocked) color.copy(alpha = 0.5f) else ApexTheme.extended.cardBorder)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (unlocked) color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (unlocked) IconRegistry.iconFor(ach.icon) else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) color else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall)
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            PillTag(if (unlocked) "+${ach.xpBonus} XP" else "$progress/${ach.targetCount}", if (unlocked) ApexTheme.extended.success else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!unlocked) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                                color = color,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }
}
