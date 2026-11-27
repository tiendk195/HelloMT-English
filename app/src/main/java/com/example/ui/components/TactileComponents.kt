package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.UserStatsEntity
import com.example.domain.model.CefrLevel
import com.example.domain.model.ShopItemType
import com.example.service.EconomyManager
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenShadow
import com.example.ui.theme.FoxOrange
import com.example.ui.theme.HeartRose
import com.example.ui.theme.SkyBlue

@Composable
fun Tactile3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = FeatherGreen,
    shadowColor: Color = FeatherGreenShadow,
    contentColor: Color = Color.White,
    height: Dp = 54.dp
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val depth = 4.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) depth else 0.dp,
        label = "tactile_offset"
    )

    val effectiveBg = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveShadow = if (enabled) shadowColor else MaterialTheme.colorScheme.outline
    val effectiveFg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height + depth)
    ) {
        // Bottom 3D bevel layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(16.dp))
                .background(effectiveShadow)
        )
        // Top pressable face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(16.dp))
                .background(effectiveBg)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = effectiveFg
            )
        }
    }
}

@Composable
fun DuolingoTopStatusBar(
    stats: UserStatsEntity,
    onOpenShop: () -> Unit,
    onOpenHearts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boostActive = EconomyManager.isXpBoostActive(stats)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CefrLevelBadge(level = CefrLevel.fromCode(stats.currentCefrLevel))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Streak counter
                StatusBadgeChip(
                    emoji = if (stats.streakFreezes > 0) "🔥" else "🔥",
                    value = "${stats.currentStreak}",
                    tint = FoxOrange,
                    onClick = onOpenShop,
                    tag = "top_streak_pill"
                )

                // Gems currency
                StatusBadgeChip(
                    emoji = "💎",
                    value = "${stats.gems}",
                    tint = SkyBlue,
                    onClick = onOpenShop,
                    tag = "top_gems_pill"
                )

                // Hearts
                StatusBadgeChip(
                    emoji = "❤️",
                    value = "${stats.hearts}",
                    tint = HeartRose,
                    onClick = onOpenHearts,
                    tag = "top_hearts_pill"
                )

                if (boostActive) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "2x",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgeChip(
    emoji: String,
    value: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = emoji, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = tint
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GemShopBottomSheet(
    stats: UserStatsEntity,
    feedbackMessage: String?,
    onPurchase: (ShopItemType) -> Unit,
    onDismiss: () -> Unit
) {
    val boostActive = EconomyManager.isXpBoostActive(stats)
    val boostMins = EconomyManager.xpBoostRemainingMinutes(stats)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Gem Shop", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Streak Freezes held: ${stats.streakFreezes}/5" +
                            if (boostActive) " · 2x XP active (${boostMins}m)" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SkyBlue.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "💎 ${stats.gems}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SkyBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (!feedbackMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            ShopItemType.entries.forEach { item ->
                val canAfford = stats.gems >= item.gemCost
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = item.emoji, style = MaterialTheme.typography.headlineSmall)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = canAfford) { onPurchase(item) }
                                .testTag("shop_buy_${item.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (canAfford) SkyBlue else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "💎 ${item.gemCost}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OutOfHeartsDialog(
    currentGems: Int,
    onRefillWithGems: () -> Unit,
    onPracticeToEarnHearts: () -> Unit,
    onDismiss: () -> Unit
) {
    val canAffordRefill = currentGems >= ShopItemType.HEART_REFILL.gemCost
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Out of Hearts! ❤️", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "You ran out of hearts! Refill all 5 hearts with Gems or practice your past mistakes to earn hearts for free.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Tactile3DButton(
                    text = if (canAffordRefill) "Refill Hearts · 50 💎" else "Need 50 💎 (Have $currentGems)",
                    onClick = onRefillWithGems,
                    enabled = canAffordRefill,
                    containerColor = SkyBlue,
                    shadowColor = Color(0xFF1899D6),
                    modifier = Modifier.testTag("refill_hearts_gems_button")
                )
                Tactile3DButton(
                    text = "Practice to Earn ❤️",
                    onClick = onPracticeToEarnHearts,
                    containerColor = FeatherGreen,
                    shadowColor = FeatherGreenShadow,
                    modifier = Modifier.testTag("practice_earn_hearts_button")
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not Now")
            }
        }
    )
}
