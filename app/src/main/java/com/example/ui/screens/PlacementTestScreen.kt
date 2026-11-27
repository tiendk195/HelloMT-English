package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.CefrLevel
import com.example.ui.components.CefrLevelBadge
import com.example.ui.theme.CorrectGreenContainerLight
import com.example.ui.theme.CorrectGreenLight
import com.example.ui.viewmodel.PlacementStage
import com.example.ui.viewmodel.PlacementViewModel

@Composable
fun PlacementTestScreen(
    viewModel: PlacementViewModel,
    onCompleted: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (state.stage) {
                    PlacementStage.WELCOME -> WelcomeStage(
                        onStartQuiz = viewModel::startQuiz,
                        onSkipToA1 = { viewModel.skipToBeginner(onCompleted) }
                    )

                    PlacementStage.QUIZ -> {
                        val question = state.questions.getOrNull(state.currentIndex)
                        if (question != null) {
                            QuizStage(
                                currentIndex = state.currentIndex,
                                totalCount = state.questions.size,
                                targetLevel = question.targetLevel,
                                prompt = question.prompt,
                                contextSentence = question.contextSentence,
                                options = question.options,
                                correctIndex = question.correctIndex,
                                explanation = question.explanation,
                                selectedIndex = state.selectedOptionIndex,
                                isSubmitted = state.isAnswerSubmitted,
                                onSelectOption = viewModel::selectOption,
                                onSubmit = viewModel::submitCurrentAnswer,
                                onNext = viewModel::nextQuestion
                            )
                        }
                    }

                    PlacementStage.RESULT -> ResultStage(
                        correctCount = state.correctCount,
                        totalCount = state.questions.size,
                        placedLevel = state.placedLevel,
                        isSaving = state.isSaving,
                        onContinue = { viewModel.confirmPlacement(onCompleted) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeStage(
    onStartQuiz: () -> Unit,
    onSkipToA1: () -> Unit
) {
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
        Column {
            Text(
                text = "HelloMT",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Adaptive CEFR English Studio",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_hero),
                contentDescription = "HelloMT learning journey illustration",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Find your exact English starting point",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Take a 2-minute diagnostic quiz across vocabulary, grammar, and nuanced rhetoric to unlock your personalized CEFR roadmap.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CefrLevel.entries.forEach { level ->
                        CefrLevelBadge(level = level)
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))

    Button(
        onClick = onStartQuiz,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("start_placement_quiz_button"),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = stringResource(R.string.placement_start_cta),
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.size(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null
        )
    }

    OutlinedButton(
        onClick = onSkipToA1,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("skip_placement_a1_button"),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = stringResource(R.string.placement_skip_cta),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun QuizStage(
    currentIndex: Int,
    totalCount: Int,
    targetLevel: CefrLevel,
    prompt: String,
    contextSentence: String?,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    selectedIndex: Int?,
    isSubmitted: Boolean,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    val progress = (currentIndex + 1).toFloat() / totalCount.coerceAtLeast(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Diagnostic Question ${currentIndex + 1} of $totalCount",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        CefrLevelBadge(level = targetLevel)
    }

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        strokeCap = StrokeCap.Round
    )

    Text(
        text = prompt,
        style = MaterialTheme.typography.headlineSmall
    )

    if (!contextSentence.isNullOrBlank()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Text(
                text = contextSentence,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(18.dp)
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { idx, option ->
            val isSelected = selectedIndex == idx
            val isCorrectOption = idx == correctIndex

            val borderColor = when {
                isSubmitted && isCorrectOption -> CorrectGreenLight
                isSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }

            val containerColor = when {
                isSubmitted && isCorrectOption -> CorrectGreenContainerLight.copy(alpha = 0.45f)
                isSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.surface
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isSubmitted) { onSelectOption(idx) }
                    .testTag("placement_option_$idx"),
                shape = RoundedCornerShape(16.dp),
                color = containerColor,
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSubmitted && isCorrectOption) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct",
                            tint = CorrectGreenLight
                        )
                    } else if (isSubmitted && isSelected && !isCorrectOption) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Incorrect",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    AnimatedVisibility(
        visible = isSubmitted,
        enter = fadeIn() + slideInVertically { it / 3 }
    ) {
        val wasCorrect = selectedIndex == correctIndex
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = if (wasCorrect) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            }
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (wasCorrect) "Correct!" else "Learning Note",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Button(
        onClick = { if (isSubmitted) onNext() else onSubmit() },
        enabled = selectedIndex != null,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("placement_action_button"),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = when {
                !isSubmitted -> "Check Answer"
                currentIndex + 1 == totalCount -> "See My Level"
                else -> "Next Question"
            },
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun ResultStage(
    correctCount: Int,
    totalCount: Int,
    placedLevel: CefrLevel,
    isSaving: Boolean,
    onContinue: () -> Unit
) {
    Spacer(modifier = Modifier.height(16.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Text(
                text = "Your Placed CEFR Level",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "${placedLevel.code} · ${placedLevel.title}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                )
            }

            Text(
                text = placedLevel.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "Diagnostic score: $correctCount / $totalCount • +${25 + correctCount * 5} XP unlocked",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            Text(
                text = "Units up to ${placedLevel.code} are unlocked on your roadmap, and you can explore every level anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }

    Button(
        onClick = onContinue,
        enabled = !isSaving,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("confirm_placement_button"),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = if (isSaving) "Preparing Your Roadmap..." else "Open My Learning Path",
            style = MaterialTheme.typography.labelLarge
        )
    }
}
