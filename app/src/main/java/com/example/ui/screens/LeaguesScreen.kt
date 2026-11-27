package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.LeagueCompetitor
import com.example.domain.model.LeagueTier
import com.example.domain.model.LeagueZone
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.HeartRose
import com.example.ui.theme.SkyBlue
import com.example.ui.viewmodel.LeaguesViewModel

@Composable
fun LeaguesScreen(
    viewModel: LeaguesViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${state.currentTier.title} League",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = "Your Rank: #${state.userRank} · ${state.userStats.weeklyXp} Weekly XP",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SkyBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = state.currentTier.badgeEmoji,
                                style = MaterialTheme.typography.displaySmall
                            )
                        }

                        // 10-Tier Badge Strip
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LeagueTier.entries) { tier ->
                                val isCurrent = tier == state.currentTier
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCurrent) {
                                        Color(tier.colorHex).copy(alpha = 0.2f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    },
                                    border = if (isCurrent) BorderStroke(1.5.dp, Color(tier.colorHex)) else null
                                ) {
                                    Text(
                                        text = "${tier.badgeEmoji} ${tier.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "▲ PROMOTION ZONE (TOP 3)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = FeatherGreen
                )
            }

            items(state.competitors, key = { "${it.rank}_${it.name}" }) { entry ->
                if (entry.rank == 4) {
                    Text(
                        text = "SAFE ZONE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else if (entry.rank == state.competitors.size - 2) {
                    Text(
                        text = "▼ DEMOTION ZONE (BOTTOM 3)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = HeartRose,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                LeaderboardRow(entry = entry)
            }
        }
    }
}

@Composable
private fun LeaderboardRow(entry: LeagueCompetitor) {
    val zoneColor = when (entry.zone) {
        LeagueZone.PROMOTION -> FeatherGreen
        LeagueZone.DEMOTION -> HeartRose
        LeagueZone.SAFE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (entry.isCurrentUser) {
            SkyBlue.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (entry.isCurrentUser) 2.dp else 1.dp,
            color = if (entry.isCurrentUser) SkyBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "#${entry.rank}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = zoneColor,
                modifier = Modifier.widthIn(min = 32.dp)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(text = entry.avatarEmoji, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (entry.isCurrentUser) FontWeight.ExtraBold else FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${entry.weeklyXp} XP",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (entry.isCurrentUser) SkyBlue else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
