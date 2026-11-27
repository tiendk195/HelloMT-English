package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.GrammarExercise
import com.example.ui.components.CefrLevelBadge
import com.example.ui.components.OutOfHeartsDialog
import com.example.ui.components.SkillBadge
import com.example.ui.components.Tactile3DButton
import com.example.ui.theme.CorrectGreenContainerLight
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.FeatherGreenShadow
import com.example.ui.theme.HeartRose
import com.example.ui.theme.HeartRoseContainer
import com.example.ui.theme.HeartRoseShadow
import com.example.ui.theme.LegendaryAmethyst
import com.example.ui.theme.MacawGold
import com.example.ui.viewmodel.LessonContentPayload
import com.example.ui.viewmodel.LessonPlayerUiState
import com.example.ui.viewmodel.LessonViewModel

@Composable
fun LessonPlayerScreen(
    viewModel: LessonViewModel,
    onClose: () -> Unit,
    onPracticeToEarnHearts: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.isFinished -> {
                LessonCompletionSummary(state = state, onDone = onClose)
            }

            else -> {
                val isPreview = viewModel.isInVocabPreviewStep(state)
                val isMatchMadness = viewModel.isInMatchMadnessStep(state)

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxSize()
                    ) {
                        // Top bar with Close, Progress, Timer (if Legendary) & Hearts
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("close_lesson_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Exit lesson")
                            }

                            LinearProgressIndicator(
                                progress = {
                                    (state.stepIndex + 1).toFloat() / state.totalSteps.coerceAtLeast(1)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = if (state.isLegendary) LegendaryAmethyst else FeatherGreen,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )

                            if (state.isLegendary) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MacawGold.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "👑 ${state.legendarySecondsLeft}s",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (state.legendarySecondsLeft <= 15) HeartRose else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = HeartRose.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "❤️ ${state.currentHearts}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = HeartRose,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CefrLevelBadge(level = state.cefrLevel)
                                SkillBadge(skill = state.skillType)
                            }
                            if (state.isLegendary) {
                                Text(
                                    text = "LEGENDARY MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LegendaryAmethyst,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Exercise Content
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            when (val payload = state.payload) {
                                is LessonContentPayload.Vocabulary -> VocabularyLessonBody(
                                    payload = payload,
                                    state = state,
                                    isPreviewStep = isPreview,
                                    isMatchMadnessStep = isMatchMadness,
                                    onSpeakNormal = viewModel::speakNormal,
                                    onSelectOption = viewModel::selectOption,
                                    onTapMatchLeft = viewModel::tapMatchLeft,
                                    onTapMatchRight = viewModel::tapMatchRight
                                )

                                is LessonContentPayload.Grammar -> GrammarLessonBody(
                                    payload = payload,
                                    state = state,
                                    onSelectOption = viewModel::selectOption,
                                    onToggleToken = viewModel::toggleReorderToken,
                                    onClearTokens = viewModel::clearReorderTokens
                                )

                                is LessonContentPayload.Listening -> ListeningLessonBody(
                                    payload = payload,
                                    state = state,
                                    onPlayNormal = viewModel::speakNormal,
                                    onPlayTurtle = viewModel::speakTurtle,
                                    onStopAudio = viewModel::stopAudio,
                                    onToggleTranscript = viewModel::toggleTranscript,
                                    onSelectOption = viewModel::selectOption
                                )

                                is LessonContentPayload.Speaking -> SpeakingLessonBody(
                                    payload = payload,
                                    state = state,
                                    onPlayNormal = viewModel::speakNormal,
                                    onPlayTurtle = viewModel::speakTurtle,
                                    onStartRecording = viewModel::startSpeechRecording,
                                    onStopRecording = viewModel::stopSpeechRecording,
                                    onSkipSpeakingNow = viewModel::skipSpeakingNow,
                                    onSelfCheckPractice = {
                                        viewModel.submitSpeakingEvaluation(selfCheckedSuccess = true)
                                    }
                                )

                                null -> Text("Lesson content unavailable.")
                            }
                        }

                        // Duolingo-style Slide-Up Tactile Feedback Banner + Action Button
                        val canSubmit = isReadyToSubmit(state, isPreview, isMatchMadness)
                        val actionLabel = resolveBottomActionLabel(state, isPreview)

                        AnimatedVisibility(
                            visible = state.isSubmitted && state.feedbackText.isNotBlank(),
                            enter = slideInVertically { it },
                            exit = slideOutVertically { it }
                        ) {
                            val bannerBg = if (state.isLastCorrect) CorrectGreenContainerLight else HeartRoseContainer
                            val bannerFg = if (state.isLastCorrect) FeatherGreenShadow else HeartRose
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = bannerBg,
                                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (state.isLastCorrect) "✅ Nicely done!" else "❌ Not quite — rule check:",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = bannerFg
                                    )
                                    Text(
                                        text = state.feedbackText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Tactile3DButton(
                                        text = actionLabel,
                                        onClick = viewModel::advanceStep,
                                        containerColor = if (state.isLastCorrect) FeatherGreen else HeartRose,
                                        shadowColor = if (state.isLastCorrect) FeatherGreenShadow else HeartRoseShadow,
                                        modifier = Modifier.testTag("lesson_primary_action_button")
                                    )
                                }
                            }
                        }

                        if (!state.isSubmitted) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 12.dp)
                            ) {
                                Tactile3DButton(
                                    text = actionLabel,
                                    onClick = {
                                        if (isPreview) viewModel.advanceStep() else viewModel.submitStep()
                                    },
                                    enabled = canSubmit,
                                    modifier = Modifier.testTag("lesson_primary_action_button")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showOutOfHeartsModal) {
        OutOfHeartsDialog(
            currentGems = state.currentGems,
            onRefillWithGems = viewModel::refillHeartsWithGems,
            onPracticeToEarnHearts = {
                viewModel.dismissOutOfHeartsModal()
                onClose()
                onPracticeToEarnHearts()
            },
            onDismiss = {
                viewModel.dismissOutOfHeartsModal()
                onClose()
            }
        )
    }
}

private fun isReadyToSubmit(
    state: LessonPlayerUiState,
    isPreview: Boolean,
    isMatchMadness: Boolean
): Boolean {
    if (isPreview) return true
    if (isMatchMadness) return state.isSubmitted
    return when (val payload = state.payload) {
        is LessonContentPayload.Vocabulary -> state.selectedOptionIndex != null
        is LessonContentPayload.Grammar -> {
            when (val ex = payload.content.exercises.getOrNull(state.stepIndex)) {
                is GrammarExercise.FillInTheBlank -> state.selectedOptionIndex != null
                is GrammarExercise.SentenceReorder -> state.selectedTokens.size == ex.shuffledTokens.size
                null -> false
            }
        }
        is LessonContentPayload.Listening -> state.selectedOptionIndex != null
        is LessonContentPayload.Speaking -> state.pronunciationResult != null
        null -> false
    }
}

private fun resolveBottomActionLabel(state: LessonPlayerUiState, isPreview: Boolean): String {
    if (isPreview) return "Next Word"
    if (state.isSubmitted) {
        return if (state.stepIndex + 1 >= state.totalSteps) "Complete Lesson" else "Continue"
    }
    return "Check"
}

@Composable
private fun LessonCompletionSummary(
    state: LessonPlayerUiState,
    onDone: () -> Unit
) {
    val accuracy = if (state.attemptedCount == 0) {
        100
    } else {
        ((state.correctCount.toFloat() / state.attemptedCount) * 100f).toInt().coerceIn(0, 100)
    }
    val gemReward = when {
        state.isLegendary && !state.legendaryTimedOut && accuracy >= 80 -> 25
        accuracy >= 90 -> 15
        else -> 10
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 500.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.isLegendary) MacawGold.copy(alpha = 0.25f)
                            else FeatherGreen.copy(alpha = 0.2f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (state.isLegendary) MacawGold else FeatherGreen,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = if (state.isLegendary && !state.legendaryTimedOut) "Legendary Crown Unlocked! 👑"
                    else "Lesson Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryChip("+${state.earnedXpTotal} XP", "Earned", FeatherGreen, Modifier.weight(1f))
                    SummaryChip("+$gemReward 💎", "Gems", com.example.ui.theme.SkyBlue, Modifier.weight(1f))
                    SummaryChip("$accuracy%", "Accuracy", com.example.ui.theme.FoxOrange, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(4.dp))

                Tactile3DButton(
                    text = "Continue",
                    onClick = onDone,
                    modifier = Modifier.testTag("lesson_finish_button")
                )
            }
        }
    }
}

@Composable
private fun SummaryChip(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Text(text = label, style = MaterialTheme.typography.bodySmall)
        }
    }
}
