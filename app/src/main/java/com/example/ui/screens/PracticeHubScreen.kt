package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.MiniStoryContent
import com.example.ui.components.CefrLevelBadge
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.HeartRose
import com.example.ui.theme.SkyBlue
import com.example.ui.viewmodel.ActiveStoryState
import com.example.ui.viewmodel.FlashcardsViewModel
import com.example.ui.viewmodel.MistakeVaultViewModel
import com.example.ui.viewmodel.PracticeHubViewModel
import com.example.ui.viewmodel.PracticeSection

@Composable
fun PracticeHubScreen(
    hubViewModel: PracticeHubViewModel,
    flashcardsViewModel: FlashcardsViewModel,
    mistakeVaultViewModel: MistakeVaultViewModel
) {
    val state by hubViewModel.uiState.collectAsStateWithLifecycle()

    val activeStory = state.activeStory
    if (activeStory != null) {
        MiniStoryReaderView(
            storyState = activeStory,
            onBack = hubViewModel::closeStory,
            onSpeak = hubViewModel::speakLine,
            onSelectOption = hubViewModel::selectStoryOption,
            onSubmit = hubViewModel::submitStoryAnswer,
            onNext = hubViewModel::nextStoryQuestion
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Section Selector Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Practice Hub", style = MaterialTheme.typography.headlineMedium)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HeartRose.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "❤️ ${state.userStats.hearts}/5",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = HeartRose,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (!state.heartEarnedBanner.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = hubViewModel::clearBanner),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = state.heartEarnedBanner.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PracticeSection.entries.forEach { section ->
                    FilterChip(
                        selected = state.selectedSection == section,
                        onClick = { hubViewModel.selectSection(section) },
                        label = { Text(section.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("practice_tab_${section.name.lowercase()}")
                    )
                }
            }
        }

        when (state.selectedSection) {
            PracticeSection.MISTAKES -> {
                Column(modifier = Modifier.weight(1f)) {
                    // Practice-to-earn-heart quick drill banner
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = HeartRose.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, HeartRose.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Practice to Earn Hearts",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Resolve any mistake below or run a quick heart drill (+1 ❤️).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = hubViewModel::earnHeartFromQuickDrill,
                                modifier = Modifier.testTag("quick_heart_drill_button")
                            ) {
                                Icon(Icons.Rounded.Favorite, null, tint = HeartRose, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+1 ❤️")
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        MistakeVaultScreen(viewModel = mistakeVaultViewModel)
                    }
                }
            }

            PracticeSection.FLASHCARDS -> {
                Box(modifier = Modifier.weight(1f)) {
                    FlashcardsScreen(viewModel = flashcardsViewModel)
                }
            }

            PracticeSection.STORIES -> {
                MiniStoriesList(
                    stories = state.stories,
                    onOpenStory = hubViewModel::openStory
                )
            }
        }
    }
}

@Composable
private fun MiniStoriesList(
    stories: List<MiniStoryContent>,
    onOpenStory: (MiniStoryContent) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(stories, key = { it.storyId }) { story ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenStory(story) }
                        .testTag("story_card_${story.storyId}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CefrLevelBadge(level = story.cefrLevel)
                                Text(
                                    text = "+25 XP · +15 💎",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FeatherGreen
                                )
                            }
                            Text(story.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                story.setting,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Read ${story.title}",
                            tint = SkyBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStoryReaderView(
    storyState: ActiveStoryState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    val story = storyState.story

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to stories")
                }
                CefrLevelBadge(level = story.cefrLevel)
                Text(story.title, style = MaterialTheme.typography.titleLarge)
            }

            Text(
                text = story.setting,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Dialogue lines with speaker TTS
            story.lines.forEach { line ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(onClick = { onSpeak(line.text, false) }) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Listen", tint = SkyBlue)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = line.speaker,
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = line.text, style = MaterialTheme.typography.bodyLarge)
                        }
                        OutlinedButton(onClick = { onSpeak(line.text, true) }) {
                            Text("🐢")
                        }
                    }
                }
            }

            if (storyState.isFinished) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Story Complete! +${storyState.earnedXp} XP · +15 💎",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Tactile3DButton(text = "Back to Practice Hub", onClick = onBack)
                    }
                }
            } else {
                val q = story.questions.getOrNull(storyState.questionIndex)
                if (q != null) {
                    Text(
                        text = "Comprehension (${storyState.questionIndex + 1}/${story.questions.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyBlue
                    )
                    Text(text = q.question, style = MaterialTheme.typography.titleMedium)

                    q.options.forEachIndexed { idx, opt ->
                        val selected = storyState.selectedOption == idx
                        val isCorrect = idx == q.correctIndex
                        val border = when {
                            storyState.isSubmitted && isCorrect -> FeatherGreen
                            storyState.isSubmitted && selected && !isCorrect -> HeartRose
                            selected -> SkyBlue
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !storyState.isSubmitted) { onSelectOption(idx) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(2.dp, border)
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    if (storyState.isSubmitted) {
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FeatherGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Tactile3DButton(
                        text = if (storyState.isSubmitted) "Continue" else "Check",
                        onClick = { if (storyState.isSubmitted) onNext() else onSubmit() },
                        enabled = storyState.selectedOption != null
                    )
                }
            }
        }
    }
}
