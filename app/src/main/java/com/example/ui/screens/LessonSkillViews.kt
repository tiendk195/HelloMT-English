package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.model.GrammarExercise
import com.example.ui.theme.CorrectGreenContainerLight
import com.example.ui.theme.CorrectGreenLight
import com.example.ui.theme.FeatherGreen
import com.example.ui.theme.HeartRose
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SkyBlue
import com.example.ui.viewmodel.LessonContentPayload
import com.example.ui.viewmodel.LessonPlayerUiState

@Composable
fun VocabularyLessonBody(
    payload: LessonContentPayload.Vocabulary,
    state: LessonPlayerUiState,
    isPreviewStep: Boolean,
    isMatchMadnessStep: Boolean,
    onSpeakNormal: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onTapMatchLeft: (String) -> Unit,
    onTapMatchRight: (String) -> Unit
) {
    when {
        isMatchMadnessStep -> {
            MatchMadnessBody(
                state = state,
                onTapLeft = onTapMatchLeft,
                onTapRight = onTapMatchRight
            )
        }
        isPreviewStep -> {
            val vocab = payload.words[state.stepIndex]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = vocab.partOfSpeech,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(
                            onClick = { onSpeakNormal(vocab.word) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBlue.copy(alpha = 0.16f))
                                .testTag("vocab_speak_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Listen to ${vocab.word}",
                                tint = SkyBlue
                            )
                        }
                    }

                    Text(text = vocab.word, style = MaterialTheme.typography.displaySmall)
                    Text(
                        text = "${vocab.ipa} · ${vocab.vietnameseGloss}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = SkyBlue
                    )
                    Text(text = vocab.definition, style = MaterialTheme.typography.bodyLarge)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSpeakNormal(vocab.exampleSentence) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Hear example",
                                tint = SkyBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "\"${vocab.exampleSentence}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
        else -> {
            val offset = if (state.isLegendary) 0 else payload.words.size
            val quizItem = payload.quizItems.getOrNull(state.stepIndex - offset) ?: return
            Text(
                text = "Tap the matching meaning",
                style = MaterialTheme.typography.labelLarge,
                color = SkyBlue
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = quizItem.targetWord.word, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = quizItem.targetWord.ipa,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = SkyBlue
                )
                IconButton(
                    onClick = { onSpeakNormal(quizItem.targetWord.word) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce ${quizItem.targetWord.word}",
                        tint = SkyBlue
                    )
                }
            }
            OptionChoiceList(
                options = quizItem.options,
                selectedOption = state.selectedOptionIndex,
                correctOption = quizItem.correctIndex,
                isSubmitted = state.isSubmitted,
                onSelect = onSelectOption
            )
        }
    }
}

@Composable
private fun MatchMadnessBody(
    state: LessonPlayerUiState,
    onTapLeft: (String) -> Unit,
    onTapRight: (String) -> Unit
) {
    val mm = state.matchMadness
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⚡ Match Madness Pairs",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${mm.matchedIds.size}/${mm.leftWords.size} matched",
                style = MaterialTheme.typography.labelLarge,
                color = FeatherGreen
            )
        }
        Text(
            text = "Tap an English word on the left and its matching Vietnamese meaning on the right!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (mm.mismatchPair) {
            Text(
                text = "Not a match — try another pair!",
                style = MaterialTheme.typography.labelMedium,
                color = HeartRose
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                mm.leftWords.forEach { item ->
                    val matched = mm.matchedIds.contains(item.wordId)
                    val selected = mm.selectedLeftId == item.wordId
                    MatchTile(
                        text = item.word,
                        matched = matched,
                        selected = selected,
                        onClick = { onTapLeft(item.wordId) },
                        tag = "match_left_${item.wordId}"
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                mm.rightGlosses.forEach { item ->
                    val matched = mm.matchedIds.contains(item.wordId)
                    val selected = mm.selectedRightId == item.wordId
                    MatchTile(
                        text = item.vietnameseGloss,
                        matched = matched,
                        selected = selected,
                        onClick = { onTapRight(item.wordId) },
                        tag = "match_right_${item.wordId}"
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchTile(
    text: String,
    matched: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val bg = when {
        matched -> FeatherGreen.copy(alpha = 0.16f)
        selected -> SkyBlue.copy(alpha = 0.2f)
        else -> MaterialTheme.colorScheme.surface
    }
    val border = when {
        matched -> FeatherGreen
        selected -> SkyBlue
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !matched, onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (selected) 2.dp else 1.5.dp, border)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected || matched) FontWeight.Bold else FontWeight.Medium,
                color = if (matched) FeatherGreen else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarLessonBody(
    payload: LessonContentPayload.Grammar,
    state: LessonPlayerUiState,
    onSelectOption: (Int) -> Unit,
    onToggleToken: (Int) -> Unit,
    onClearTokens: () -> Unit
) {
    val content = payload.content
    val exercise = content.exercises.getOrNull(state.stepIndex) ?: return

    if (!state.isLegendary) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = content.ruleTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = SkyBlue,
                    fontWeight = FontWeight.Bold
                )
                Text(text = content.explanation, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = content.formulaExample,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)

    when (exercise) {
        is GrammarExercise.FillInTheBlank -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                val chosenWord = state.selectedOptionIndex?.let { exercise.options.getOrNull(it) } ?: "______"
                Text(
                    text = "${exercise.sentenceBeforeBlank}[$chosenWord]${exercise.sentenceAfterBlank}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(18.dp)
                )
            }
            OptionChoiceList(
                options = exercise.options,
                selectedOption = state.selectedOptionIndex,
                correctOption = exercise.correctOptionIndex,
                isSubmitted = state.isSubmitted,
                onSelect = onSelectOption
            )
        }

        is GrammarExercise.SentenceReorder -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .height(96.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, SkyBlue.copy(alpha = 0.5f))
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    if (state.selectedTokens.isEmpty()) {
                        Text(
                            text = "Tap the word chips below to build the sentence...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.selectedTokens.forEach { tokenIdx ->
                                AssistChip(
                                    onClick = { if (!state.isSubmitted) onToggleToken(tokenIdx) },
                                    label = { Text(exercise.shuffledTokens[tokenIdx]) }
                                )
                            }
                        }
                    }
                }
            }

            if (!state.isSubmitted && state.selectedTokens.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onClearTokens) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear Order")
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercise.shuffledTokens.forEachIndexed { idx, token ->
                    val used = state.selectedTokens.contains(idx)
                    FilterChip(
                        selected = used,
                        onClick = { if (!state.isSubmitted) onToggleToken(idx) },
                        label = { Text(token) },
                        enabled = !used && !state.isSubmitted,
                        modifier = Modifier.testTag("reorder_chip_$idx")
                    )
                }
            }
        }
    }
}

@Composable
fun ListeningLessonBody(
    payload: LessonContentPayload.Listening,
    state: LessonPlayerUiState,
    onPlayNormal: (String) -> Unit,
    onPlayTurtle: (String) -> Unit,
    onStopAudio: () -> Unit,
    onToggleTranscript: () -> Unit,
    onSelectOption: (Int) -> Unit
) {
    val content = payload.content
    val question = content.questions.getOrNull(state.stepIndex) ?: return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = content.speakerContext,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (state.ttsState.isSpeaking) onStopAudio() else onPlayNormal(content.audioTranscript)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("listening_play_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (state.ttsState.isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.ttsState.isSpeaking) "Stop" else "Listen (1.0x)")
                }

                OutlinedButton(
                    onClick = { onPlayTurtle(content.audioTranscript) },
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("listening_turtle_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("🐢 0.65x", fontWeight = FontWeight.Bold)
                }
            }

            if (!state.isLegendary) {
                TextButton(
                    onClick = onToggleTranscript,
                    modifier = Modifier.testTag("toggle_transcript_button")
                ) {
                    Text(if (state.showTranscript) "Hide Transcript" else "Show Transcript")
                }

                if (state.showTranscript) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = content.audioTranscript,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }

    Text(text = question.question, style = MaterialTheme.typography.titleLarge)

    OptionChoiceList(
        options = question.options,
        selectedOption = state.selectedOptionIndex,
        correctOption = question.correctIndex,
        isSubmitted = state.isSubmitted,
        onSelect = onSelectOption
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeakingLessonBody(
    payload: LessonContentPayload.Speaking,
    state: LessonPlayerUiState,
    onPlayNormal: (String) -> Unit,
    onPlayTurtle: (String) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onSkipSpeakingNow: () -> Unit,
    onSelfCheckPractice: () -> Unit
) {
    val context = LocalContext.current
    val prompt = payload.content.prompts.getOrNull(state.stepIndex) ?: return
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMsg = null
            onStartRecording()
        } else {
            permissionDeniedMsg = context.getString(R.string.permission_mic_rationale)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(600), repeatMode = RepeatMode.Reverse),
        label = "pulse_scale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prompt.contextLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBlue
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { onPlayNormal(prompt.targetSentence) }) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("1.0x")
                    }
                    OutlinedButton(onClick = { onPlayTurtle(prompt.targetSentence) }) {
                        Text("🐢")
                    }
                }
            }

            Text(text = prompt.targetSentence, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = prompt.ipaHint,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.speechState.isAvailable) {
            Button(
                onClick = {
                    if (state.speechState.isListening) {
                        onStopRecording()
                    } else {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            permissionDeniedMsg = null
                            onStartRecording()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                enabled = !state.isSubmitted,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.speechState.isListening) HeartRose else SkyBlue
                ),
                modifier = Modifier
                    .size(76.dp)
                    .scale(if (state.speechState.isListening) pulseScale else 1f)
                    .testTag("speaking_mic_button")
            ) {
                Icon(
                    imageVector = if (state.speechState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = "Tap to speak",
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = when {
                    state.speechState.isListening -> "Listening... Speak clearly now"
                    state.speechState.partialTranscript.isNotBlank() ->
                        "Heard: \"${state.speechState.partialTranscript}\""
                    else -> "Tap the mic and read the sentence aloud"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.speech_unavailable_notice),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = onSelfCheckPractice,
                        enabled = !state.isSubmitted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("I Practiced Aloud — Check")
                    }
                }
            }
        }

        if (!state.isSubmitted) {
            TextButton(
                onClick = onSkipSpeakingNow,
                modifier = Modifier.testTag("cant_speak_now_button")
            ) {
                Text("Can't speak now (Skip)")
            }
        }

        val errorToShow = permissionDeniedMsg ?: state.speechState.errorMessage
        if (!errorToShow.isNullOrBlank()) {
            Text(
                text = errorToShow,
                style = MaterialTheme.typography.bodySmall,
                color = HeartRose
            )
        }
    }

    val eval = state.pronunciationResult
    if (eval != null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pronunciation Match", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${eval.accuracyPercent}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (eval.accuracyPercent >= 65) FeatherGreen else HeartRose
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eval.wordResults.forEach { word ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (word.isMatched) CorrectGreenContainerLight else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = word.displayWord,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (word.isMatched) TextDecoration.None else TextDecoration.Underline,
                                color = if (word.isMatched) CorrectGreenLight else HeartRose,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChoiceList(
    options: List<String>,
    selectedOption: Int?,
    correctOption: Int,
    isSubmitted: Boolean,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { idx, option ->
            val isSelected = selectedOption == idx
            val isCorrect = idx == correctOption
            val borderColor = when {
                isSubmitted && isCorrect -> FeatherGreen
                isSubmitted && isSelected && !isCorrect -> HeartRose
                isSelected -> SkyBlue
                else -> MaterialTheme.colorScheme.outline
            }
            val bgColor = when {
                isSubmitted && isCorrect -> CorrectGreenContainerLight.copy(alpha = 0.5f)
                isSubmitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                isSelected -> SkyBlue.copy(alpha = 0.14f)
                else -> MaterialTheme.colorScheme.surface
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isSubmitted) { onSelect(idx) }
                    .testTag("lesson_option_$idx"),
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(2.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSubmitted && isCorrect) {
                        Icon(Icons.Rounded.CheckCircle, "Correct", tint = FeatherGreen)
                    } else if (isSubmitted && isSelected && !isCorrect) {
                        Icon(Icons.Rounded.Close, "Incorrect", tint = HeartRose)
                    }
                }
            }
        }
    }
}
