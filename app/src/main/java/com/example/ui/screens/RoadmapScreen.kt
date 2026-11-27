package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.CefrLevel
import com.example.domain.model.NodeState
import com.example.domain.model.RoadmapLessonUi
import com.example.domain.model.RoadmapUnitUi
import com.example.domain.model.UnitSeed
import com.example.ui.components.CefrLevelBadge
import com.example.ui.components.DailyGoalProgressCard
import com.example.ui.components.DuolingoTopStatusBar
import com.example.ui.components.GemShopBottomSheet
import com.example.ui.components.OutOfHeartsDialog
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.skillIcon
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenShadow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LegendaryAmethyst
import com.example.ui.theme.LegendaryAmethystShadow
import com.example.ui.theme.MacawGold
import com.example.ui.theme.MacawGoldShadow
import com.example.ui.theme.SkyBlue
import com.example.ui.viewmodel.RoadmapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapScreen(
    viewModel: RoadmapViewModel,
    onStartLesson: (lessonId: String, isLegendary: Boolean) -> Unit,
    onPracticeToEarnHearts: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedLessonForAction by remember { mutableStateOf<RoadmapLessonUi?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DuolingoTopStatusBar(
            stats = state.userStats,
            onOpenShop = viewModel::openShop,
            onOpenHearts = {
                if (state.userStats.hearts < 5) {
                    viewModel.openOutOfHeartsModal()
                } else {
                    viewModel.openShop()
                }
            }
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    DailyGoalProgressCard(
                        dailyXp = state.userStats.dailyXpEarned,
                        dailyGoalXp = state.dailyGoalXp
                    )
                }

                // CEFR Section Switcher
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CefrLevel.entries) { level ->
                            val selected = state.selectedLevel == level
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.selectLevel(level) },
                                label = { Text("${level.code} · ${level.title}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FeatherGreen,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("cefr_tab_${level.code}")
                            )
                        }
                    }
                }

                // Zig-Zag Units
                items(state.filteredUnits, key = { it.unitId }) { unit ->
                    ZigZagUnitSection(
                        unit = unit,
                        onOpenGuidebook = { viewModel.openGuidebook(unit.unitId) },
                        onTapLesson = { lesson ->
                            if (state.userStats.hearts <= 0) {
                                viewModel.openOutOfHeartsModal()
                            } else if (lesson.nodeState == NodeState.COMPLETED || lesson.nodeState == NodeState.LEGENDARY) {
                                selectedLessonForAction = lesson
                            } else if (lesson.nodeState == NodeState.ACTIVE) {
                                onStartLesson(lesson.lessonId, false)
                            }
                        }
                    )
                }
            }
        }
    }

    // Completed Lesson Modal Sheet (Practice Normally OR Legendary Gold Crown Challenge)
    val actionLesson = selectedLessonForAction
    if (actionLesson != null) {
        ModalBottomSheet(onDismissRequest = { selectedLessonForAction = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CefrLevelBadge(level = actionLesson.cefrLevel)
                    Text(actionLesson.title, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "Best score: ${actionLesson.bestScorePercent}% · Choose how you want to replay:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Tactile3DButton(
                    text = "Practice (+${actionLesson.xpReward} XP)",
                    onClick = {
                        selectedLessonForAction = null
                        onStartLesson(actionLesson.lessonId, false)
                    },
                    containerColor = FeatherGreen,
                    shadowColor = FeatherGreenShadow
                )
                Tactile3DButton(
                    text = if (actionLesson.isLegendaryCompleted) {
                        "Replay Legendary 👑 (+25 💎)"
                    } else {
                        "Legendary Challenge 👑 (90s · No Hints · +25 💎)"
                    },
                    onClick = {
                        selectedLessonForAction = null
                        onStartLesson(actionLesson.lessonId, true)
                    },
                    containerColor = LegendaryAmethyst,
                    shadowColor = LegendaryAmethystShadow,
                    modifier = Modifier.testTag("start_legendary_button")
                )
            }
        }
    }

    // Guidebook Bottom Sheet
    val guideUnit = state.guidebookUnit
    if (guideUnit != null) {
        GuidebookBottomSheet(
            unit = guideUnit,
            onSpeak = viewModel::speakPhrase,
            onDismiss = viewModel::closeGuidebook
        )
    }

    // Gem Shop Bottom Sheet
    if (state.showShopSheet) {
        GemShopBottomSheet(
            stats = state.userStats,
            feedbackMessage = state.shopMessage,
            onPurchase = viewModel::purchaseItem,
            onDismiss = viewModel::closeShop
        )
    }

    // Out of Hearts Modal
    if (state.showOutOfHeartsModal) {
        OutOfHeartsDialog(
            currentGems = state.userStats.gems,
            onRefillWithGems = { viewModel.purchaseItem(com.example.domain.model.ShopItemType.HEART_REFILL) },
            onPracticeToEarnHearts = {
                viewModel.closeOutOfHeartsModal()
                onPracticeToEarnHearts()
            },
            onDismiss = viewModel::closeOutOfHeartsModal
        )
    }
}

@Composable
private fun ZigZagUnitSection(
    unit: RoadmapUnitUi,
    onOpenGuidebook: () -> Unit,
    onTapLesson: (RoadmapLessonUi) -> Unit
) {
    val bannerColor = when (unit.cefrLevel) {
        CefrLevel.A1, CefrLevel.A2 -> FeatherGreen
        CefrLevel.B1, CefrLevel.B2 -> SkyBlue
        CefrLevel.C1, CefrLevel.C2 -> LegendaryAmethyst
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Unit Header Card with Guidebook button
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = if (unit.isUnlocked) bannerColor else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${unit.cefrLevel.code} · UNIT ${unit.orderIndex}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (unit.isUnlocked) Color.White.copy(alpha = 0.9f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (unit.isUnlocked) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = unit.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (unit.isUnlocked) Color.White.copy(alpha = 0.88f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenGuidebook)
                        .testTag("guidebook_button_${unit.unitId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "Open Guidebook",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Guidebook",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Zig-Zag Winding Path of Circular 3D Nodes
        val zigOffsets = listOf(0.dp, (-64).dp, 0.dp, 64.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            unit.lessons.forEachIndexed { idx, lesson ->
                val currentOffset = zigOffsets[idx % zigOffsets.size]
                val nextOffset = if (idx < unit.lessons.lastIndex) zigOffsets[(idx + 1) % zigOffsets.size] else 0.dp

                ZigZagLessonNode(
                    lesson = lesson,
                    offsetX = currentOffset,
                    accentColor = bannerColor,
                    onClick = { onTapLesson(lesson) }
                )

                if (idx < unit.lessons.lastIndex) {
                    ZigZagConnectorCanvas(
                        fromOffset = currentOffset,
                        toOffset = nextOffset,
                        isCompleted = lesson.isCompleted,
                        accentColor = bannerColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ZigZagLessonNode(
    lesson: RoadmapLessonUi,
    offsetX: Dp,
    accentColor: Color,
    onClick: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "active_node_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val (faceColor, shadowColor, iconColor) = when (lesson.nodeState) {
        NodeState.LEGENDARY -> Triple(MacawGold, MacawGoldShadow, Color(0xFF422006))
        NodeState.COMPLETED -> Triple(accentColor, FeatherGreenShadow, Color.White)
        NodeState.ACTIVE -> Triple(accentColor, FeatherGreenShadow, Color.White)
        NodeState.LOCKED -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.outline,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Column(
        modifier = Modifier
            .offset(x = offsetX)
            .widthIn(max = 170.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (lesson.nodeState == NodeState.ACTIVE) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f))
                )
            }

            // 3D circular button
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 74.dp)
                    .testTag("lesson_node_${lesson.lessonId}")
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .align(Alignment.BottomCenter)
                        .clip(CircleShape)
                        .background(shadowColor)
                )
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .align(Alignment.TopCenter)
                        .clip(CircleShape)
                        .background(faceColor)
                        .clickable(enabled = lesson.nodeState != NodeState.LOCKED, onClick = onClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (lesson.nodeState) {
                            NodeState.LEGENDARY -> Icons.Rounded.WorkspacePremium
                            NodeState.COMPLETED -> Icons.Rounded.Check
                            NodeState.LOCKED -> Icons.Rounded.Lock
                            NodeState.ACTIVE -> skillIcon(lesson.skillType)
                        },
                        contentDescription = lesson.title,
                        tint = iconColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Text(
                text = when (lesson.nodeState) {
                    NodeState.LEGENDARY -> "👑 ${lesson.skillType.shortLabel}"
                    else -> lesson.skillType.shortLabel
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ZigZagConnectorCanvas(
    fromOffset: Dp,
    toOffset: Dp,
    isCompleted: Boolean,
    accentColor: Color
) {
    val lineColor = if (isCompleted) accentColor else MaterialTheme.colorScheme.outline
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        val centerX = size.width / 2f
        val startX = centerX + fromOffset.toPx()
        val endX = centerX + toOffset.toPx()
        val path = Path().apply {
            moveTo(startX, 0f)
            cubicTo(
                startX, size.height * 0.55f,
                endX, size.height * 0.45f,
                endX, size.height
            )
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 8f, cap = StrokeCap.Round)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuidebookBottomSheet(
    unit: UnitSeed,
    onSpeak: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CefrLevelBadge(level = unit.cefrLevel)
                Text(
                    text = "Unit ${unit.orderIndex} Guidebook",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            Text(
                text = unit.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "KEY PHRASES",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            unit.guidebookKeyPhrases.forEach { phrase ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { onSpeak(phrase.english) },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(SkyBlue.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Listen",
                                tint = SkyBlue
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = phrase.english,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = phrase.ipa,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = SkyBlue
                            )
                            Text(
                                text = phrase.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Text(
                text = "GRAMMAR SPOTLIGHT",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = unit.grammarLesson.ruleTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = unit.grammarLesson.explanation,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = unit.grammarLesson.formulaExample,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Got It")
            }
        }
    }
}
