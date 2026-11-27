package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LessonEntity
import com.example.data.local.UserStatsEntity
import com.example.data.repository.FluentPathRepository
import com.example.domain.model.CefrLevel
import com.example.domain.model.GrammarExercise
import com.example.domain.model.GrammarLessonContent
import com.example.domain.model.ListeningLessonContent
import com.example.domain.model.ShopItemType
import com.example.domain.model.SkillType
import com.example.domain.model.SpeakingLessonContent
import com.example.domain.model.VocabSeed
import com.example.service.PronunciationEvaluation
import com.example.service.PronunciationEvaluator
import com.example.service.SpeechRecognitionState
import com.example.service.SpeechToTextManager
import com.example.service.TTSManager
import com.example.service.TtsUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VocabQuizItem(
    val targetWord: VocabSeed,
    val options: List<String>,
    val correctIndex: Int
)

data class MatchMadnessState(
    val leftWords: List<VocabSeed> = emptyList(),
    val rightGlosses: List<VocabSeed> = emptyList(),
    val selectedLeftId: String? = null,
    val selectedRightId: String? = null,
    val matchedIds: Set<String> = emptySet(),
    val mismatchPair: Boolean = false
)

sealed class LessonContentPayload {
    data class Vocabulary(
        val words: List<VocabSeed>,
        val quizItems: List<VocabQuizItem>,
        val matchItems: List<VocabSeed>
    ) : LessonContentPayload()

    data class Grammar(val content: GrammarLessonContent) : LessonContentPayload()
    data class Listening(val content: ListeningLessonContent) : LessonContentPayload()
    data class Speaking(val content: SpeakingLessonContent) : LessonContentPayload()
}

data class LessonPlayerUiState(
    val isLoading: Boolean = true,
    val lessonId: String = "",
    val unitTitle: String = "",
    val cefrLevel: CefrLevel = CefrLevel.A1,
    val skillType: SkillType = SkillType.VOCABULARY,
    val xpReward: Int = 20,
    val isLegendary: Boolean = false,
    val legendarySecondsLeft: Int = 90,
    val legendaryTimedOut: Boolean = false,
    val payload: LessonContentPayload? = null,
    val stepIndex: Int = 0,
    val totalSteps: Int = 1,
    // Match Madness
    val matchMadness: MatchMadnessState = MatchMadnessState(),
    // Selection & Feedback
    val selectedOptionIndex: Int? = null,
    val selectedTokens: List<Int> = emptyList(),
    val isSubmitted: Boolean = false,
    val isLastCorrect: Boolean = false,
    val feedbackText: String = "",
    // Listening controls
    val selectedSpeed: Float = TTSManager.NORMAL_SPEED,
    val showTranscript: Boolean = false,
    // Speaking controls
    val pronunciationResult: PronunciationEvaluation? = null,
    // Hearts & Economy
    val currentHearts: Int = 5,
    val currentGems: Int = 0,
    val showOutOfHeartsModal: Boolean = false,
    // Summary
    val correctCount: Int = 0,
    val attemptedCount: Int = 0,
    val earnedXpTotal: Int = 0,
    val isFinished: Boolean = false,
    val ttsState: TtsUiState = TtsUiState(),
    val speechState: SpeechRecognitionState = SpeechRecognitionState()
)

class LessonViewModel(
    private val lessonId: String,
    private val isLegendaryChallenge: Boolean,
    private val repository: FluentPathRepository,
    private val ttsManager: TTSManager,
    private val speechManager: SpeechToTextManager
) : ViewModel() {

    private val _session = MutableStateFlow(
        LessonPlayerUiState(lessonId = lessonId, isLegendary = isLegendaryChallenge)
    )
    private var timerJob: Job? = null

    val uiState: StateFlow<LessonPlayerUiState> = combine(
        _session,
        repository.userStats,
        ttsManager.state,
        speechManager.state
    ) { session, stats, tts, speech ->
        val updatedEval = if (
            session.skillType == SkillType.SPEAKING &&
            speech.finalTranscript.isNotBlank() &&
            !session.isSubmitted
        ) {
            val speakingPayload = session.payload as? LessonContentPayload.Speaking
            val prompt = speakingPayload?.content?.prompts?.getOrNull(session.stepIndex)
            if (prompt != null) {
                PronunciationEvaluator.evaluate(prompt.targetSentence, speech.finalTranscript)
            } else {
                session.pronunciationResult
            }
        } else {
            session.pronunciationResult
        }

        session.copy(
            currentHearts = stats.hearts,
            currentGems = stats.gems,
            pronunciationResult = updatedEval,
            ttsState = tts,
            speechState = speech
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LessonPlayerUiState(lessonId = lessonId, isLegendary = isLegendaryChallenge)
    )

    init {
        loadLesson()
    }

    private fun loadLesson() {
        viewModelScope.launch {
            val prefs = repository.userPreferences.first()
            ttsManager.setSpeechRate(prefs.defaultTtsRate)
            speechManager.clearTranscript()

            val lessonEntity: LessonEntity? = repository.getLessonEntity(lessonId)
            val unitSeed = repository.getUnitSeedForLesson(lessonId)
            if (lessonEntity == null || unitSeed == null) {
                _session.update { it.copy(isLoading = false) }
                return@launch
            }

            val skill = SkillType.entries.firstOrNull { it.name == lessonEntity.skillType }
                ?: SkillType.VOCABULARY

            val payload = when (skill) {
                SkillType.VOCABULARY -> {
                    val quizItems = unitSeed.vocabWords.mapIndexed { idx, target ->
                        val distractors = unitSeed.vocabWords
                            .filterIndexed { i, _ -> i != idx }
                            .take(2)
                            .map { it.definition }
                        val allOptions = (distractors + target.definition).sorted()
                        VocabQuizItem(
                            targetWord = target,
                            options = allOptions,
                            correctIndex = allOptions.indexOf(target.definition)
                        )
                    }
                    val matchSubset = unitSeed.vocabWords.take(4)
                    LessonContentPayload.Vocabulary(
                        words = unitSeed.vocabWords,
                        quizItems = quizItems,
                        matchItems = matchSubset
                    )
                }
                SkillType.GRAMMAR -> LessonContentPayload.Grammar(unitSeed.grammarLesson)
                SkillType.LISTENING -> LessonContentPayload.Listening(unitSeed.listeningLesson)
                SkillType.SPEAKING -> LessonContentPayload.Speaking(unitSeed.speakingLesson)
            }

            // Vocab: (skip preview cards in Legendary mode) + quiz items + 1 Match Madness round
            val totalSteps = when (payload) {
                is LessonContentPayload.Vocabulary -> {
                    val previewCount = if (isLegendaryChallenge) 0 else payload.words.size
                    previewCount + payload.quizItems.size + 1
                }
                is LessonContentPayload.Grammar -> payload.content.exercises.size
                is LessonContentPayload.Listening -> payload.content.questions.size
                is LessonContentPayload.Speaking -> payload.content.prompts.size
            }

            val matchState = if (payload is LessonContentPayload.Vocabulary) {
                MatchMadnessState(
                    leftWords = payload.matchItems,
                    rightGlosses = payload.matchItems.shuffled()
                )
            } else {
                MatchMadnessState()
            }

            _session.update {
                it.copy(
                    isLoading = false,
                    unitTitle = unitSeed.title,
                    cefrLevel = unitSeed.cefrLevel,
                    skillType = skill,
                    xpReward = lessonEntity.xpReward,
                    payload = payload,
                    totalSteps = totalSteps.coerceAtLeast(1),
                    selectedSpeed = prefs.defaultTtsRate,
                    matchMadness = matchState
                )
            }

            if (isLegendaryChallenge) {
                startLegendaryTimer()
            }
        }
    }

    private fun startLegendaryTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_session.value.legendarySecondsLeft > 0 && !_session.value.isFinished) {
                delay(1000L)
                _session.update { state ->
                    val next = (state.legendarySecondsLeft - 1).coerceAtLeast(0)
                    state.copy(
                        legendarySecondsLeft = next,
                        legendaryTimedOut = next == 0
                    )
                }
            }
        }
    }

    fun isInMatchMadnessStep(state: LessonPlayerUiState = _session.value): Boolean {
        val vocab = state.payload as? LessonContentPayload.Vocabulary ?: return false
        return state.stepIndex == state.totalSteps - 1 && vocab.matchItems.isNotEmpty()
    }

    fun isInVocabPreviewStep(state: LessonPlayerUiState = _session.value): Boolean {
        if (state.isLegendary) return false
        val vocab = state.payload as? LessonContentPayload.Vocabulary ?: return false
        return state.stepIndex < vocab.words.size
    }

    fun tapMatchLeft(wordId: String) {
        val cur = _session.value.matchMadness
        if (cur.matchedIds.contains(wordId)) return
        val updated = cur.copy(selectedLeftId = wordId, mismatchPair = false)
        evaluateMatchSelection(updated)
    }

    fun tapMatchRight(wordId: String) {
        val cur = _session.value.matchMadness
        if (cur.matchedIds.contains(wordId)) return
        val updated = cur.copy(selectedRightId = wordId, mismatchPair = false)
        evaluateMatchSelection(updated)
    }

    private fun evaluateMatchSelection(updated: MatchMadnessState) {
        val left = updated.selectedLeftId
        val right = updated.selectedRightId
        if (left == null || right == null) {
            _session.update { it.copy(matchMadness = updated) }
            return
        }

        if (left == right) {
            val newMatched = updated.matchedIds + left
            val allMatched = newMatched.size >= updated.leftWords.size
            _session.update {
                it.copy(
                    matchMadness = updated.copy(
                        selectedLeftId = null,
                        selectedRightId = null,
                        matchedIds = newMatched,
                        mismatchPair = false
                    ),
                    isSubmitted = allMatched,
                    isLastCorrect = allMatched,
                    attemptedCount = if (allMatched) it.attemptedCount + 1 else it.attemptedCount,
                    correctCount = if (allMatched) it.correctCount + 1 else it.correctCount,
                    feedbackText = if (allMatched) "All pairs matched! Lightning-fast recall!" else ""
                )
            }
        } else {
            _session.update {
                it.copy(
                    matchMadness = updated.copy(
                        selectedLeftId = null,
                        selectedRightId = null,
                        mismatchPair = true
                    )
                )
            }
        }
    }

    fun speakNormal(text: String) {
        ttsManager.speakNormal(text)
        _session.update { it.copy(selectedSpeed = TTSManager.NORMAL_SPEED) }
    }

    fun speakTurtle(text: String) {
        ttsManager.speakTurtle(text)
        _session.update { it.copy(selectedSpeed = TTSManager.TURTLE_SPEED) }
    }

    fun stopAudio() = ttsManager.stop()

    fun toggleTranscript() {
        if (_session.value.isLegendary) return
        _session.update { it.copy(showTranscript = !it.showTranscript) }
    }

    fun selectOption(index: Int) {
        if (_session.value.isSubmitted) return
        _session.update { it.copy(selectedOptionIndex = index) }
    }

    fun toggleReorderToken(tokenIndex: Int) {
        if (_session.value.isSubmitted) return
        _session.update { state ->
            val current = state.selectedTokens.toMutableList()
            if (current.contains(tokenIndex)) current.remove(tokenIndex) else current.add(tokenIndex)
            state.copy(selectedTokens = current)
        }
    }

    fun clearReorderTokens() {
        if (_session.value.isSubmitted) return
        _session.update { it.copy(selectedTokens = emptyList()) }
    }

    fun startSpeechRecording() {
        _session.update { it.copy(pronunciationResult = null) }
        speechManager.clearTranscript()
        speechManager.startListening()
    }

    fun stopSpeechRecording() = speechManager.stopListening()

    fun skipSpeakingNow() {
        speechManager.stopListening()
        speechManager.clearTranscript()
        _session.update {
            it.copy(
                isSubmitted = true,
                isLastCorrect = true,
                feedbackText = "Speaking skipped for now—no heart lost! Keep going."
            )
        }
    }

    fun submitSpeakingEvaluation(selfCheckedSuccess: Boolean = false) {
        val state = uiState.value
        val speakingPayload = state.payload as? LessonContentPayload.Speaking ?: return
        val prompt = speakingPayload.content.prompts.getOrNull(state.stepIndex) ?: return

        val eval = state.pronunciationResult
        val isCorrect = if (eval != null) eval.accuracyPercent >= 65 else selfCheckedSuccess

        viewModelScope.launch {
            if (!isCorrect) {
                if (eval != null) {
                    repository.recordMistake(
                        lessonId = lessonId,
                        skillType = SkillType.SPEAKING,
                        cefrLevel = state.cefrLevel,
                        prompt = "Pronounce: \"${prompt.targetSentence}\"",
                        userAnswer = eval.spokenTranscript.ifBlank { "(Unrecognized speech)" },
                        correctAnswer = prompt.targetSentence,
                        explanation = speakingPayload.content.tip
                    )
                }
                handleWrongAnswerHeartLoss()
            }
        }

        _session.update {
            it.copy(
                isSubmitted = true,
                isLastCorrect = isCorrect,
                attemptedCount = it.attemptedCount + 1,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                feedbackText = when {
                    eval != null && eval.accuracyPercent >= 85 ->
                        "Spot on! ${eval.accuracyPercent}% clarity match."
                    eval != null && eval.accuracyPercent >= 65 ->
                        "Nice effort (${eval.accuracyPercent}% match)! Review highlighted words."
                    eval != null ->
                        "Accuracy: ${eval.accuracyPercent}%. Saved to Mistakes Vault (-1 ❤️)."
                    selfCheckedSuccess ->
                        "Marked as practiced!"
                    else -> "Keep practicing with the model audio."
                }
            )
        }
    }

    fun submitStep() {
        val state = _session.value
        if (state.isSubmitted) return

        when (val payload = state.payload) {
            is LessonContentPayload.Vocabulary -> {
                if (isInVocabPreviewStep(state) || isInMatchMadnessStep(state)) {
                    advanceStep()
                    return
                }
                val previewOffset = if (state.isLegendary) 0 else payload.words.size
                val quizIdx = state.stepIndex - previewOffset
                val item = payload.quizItems.getOrNull(quizIdx) ?: return
                val selected = state.selectedOptionIndex ?: return
                val isCorrect = selected == item.correctIndex

                viewModelScope.launch {
                    if (!isCorrect) {
                        repository.recordMistake(
                            lessonId = lessonId,
                            skillType = SkillType.VOCABULARY,
                            cefrLevel = state.cefrLevel,
                            prompt = "What does '${item.targetWord.word}' (${item.targetWord.ipa}) mean?",
                            userAnswer = item.options[selected],
                            correctAnswer = item.options[item.correctIndex],
                            explanation = "Example: ${item.targetWord.exampleSentence}"
                        )
                        handleWrongAnswerHeartLoss()
                    }
                }
                _session.update {
                    it.copy(
                        isSubmitted = true,
                        isLastCorrect = isCorrect,
                        attemptedCount = it.attemptedCount + 1,
                        correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                        feedbackText = if (isCorrect) {
                            "Awesome! \"${item.targetWord.word}\" — ${item.targetWord.exampleSentence}"
                        } else {
                            "Correct meaning: ${item.options[item.correctIndex]}"
                        }
                    )
                }
            }

            is LessonContentPayload.Grammar -> {
                val ex = payload.content.exercises.getOrNull(state.stepIndex) ?: return
                when (ex) {
                    is GrammarExercise.FillInTheBlank -> {
                        val selected = state.selectedOptionIndex ?: return
                        val isCorrect = selected == ex.correctOptionIndex
                        viewModelScope.launch {
                            if (!isCorrect) {
                                repository.recordMistake(
                                    lessonId = lessonId,
                                    skillType = SkillType.GRAMMAR,
                                    cefrLevel = state.cefrLevel,
                                    prompt = "${ex.sentenceBeforeBlank}___${ex.sentenceAfterBlank}",
                                    userAnswer = ex.options[selected],
                                    correctAnswer = ex.options[ex.correctOptionIndex],
                                    explanation = ex.explanation
                                )
                                handleWrongAnswerHeartLoss()
                            }
                        }
                        _session.update {
                            it.copy(
                                isSubmitted = true,
                                isLastCorrect = isCorrect,
                                attemptedCount = it.attemptedCount + 1,
                                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                                feedbackText = ex.explanation
                            )
                        }
                    }

                    is GrammarExercise.SentenceReorder -> {
                        if (state.selectedTokens.size != ex.shuffledTokens.size) return
                        val userSentence = state.selectedTokens.joinToString(" ") { ex.shuffledTokens[it] }
                        val correctSentence = ex.correctTokens.joinToString(" ")
                        val isCorrect = userSentence == correctSentence
                        viewModelScope.launch {
                            if (!isCorrect) {
                                repository.recordMistake(
                                    lessonId = lessonId,
                                    skillType = SkillType.GRAMMAR,
                                    cefrLevel = state.cefrLevel,
                                    prompt = ex.prompt,
                                    userAnswer = userSentence,
                                    correctAnswer = correctSentence,
                                    explanation = ex.explanation
                                )
                                handleWrongAnswerHeartLoss()
                            }
                        }
                        _session.update {
                            it.copy(
                                isSubmitted = true,
                                isLastCorrect = isCorrect,
                                attemptedCount = it.attemptedCount + 1,
                                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                                feedbackText = if (isCorrect) ex.explanation else "Correct order: \"$correctSentence\". ${ex.explanation}"
                            )
                        }
                    }
                }
            }

            is LessonContentPayload.Listening -> {
                val q = payload.content.questions.getOrNull(state.stepIndex) ?: return
                val selected = state.selectedOptionIndex ?: return
                val isCorrect = selected == q.correctIndex
                viewModelScope.launch {
                    if (!isCorrect) {
                        repository.recordMistake(
                            lessonId = lessonId,
                            skillType = SkillType.LISTENING,
                            cefrLevel = state.cefrLevel,
                            prompt = q.question,
                            userAnswer = q.options[selected],
                            correctAnswer = q.options[q.correctIndex],
                            explanation = q.explanation
                        )
                        handleWrongAnswerHeartLoss()
                    }
                }
                _session.update {
                    it.copy(
                        isSubmitted = true,
                        isLastCorrect = isCorrect,
                        attemptedCount = it.attemptedCount + 1,
                        correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                        feedbackText = q.explanation
                    )
                }
            }

            is LessonContentPayload.Speaking -> submitSpeakingEvaluation(false)
            null -> Unit
        }
    }

    private suspend fun handleWrongAnswerHeartLoss() {
        val remaining = repository.deductHeart()
        if (remaining <= 0) {
            _session.update { it.copy(showOutOfHeartsModal = true) }
        }
    }

    fun refillHeartsWithGems() {
        viewModelScope.launch {
            val res = repository.purchaseShopItem(ShopItemType.HEART_REFILL)
            if (res.isSuccess) {
                _session.update { it.copy(showOutOfHeartsModal = false) }
            }
        }
    }

    fun dismissOutOfHeartsModal() {
        _session.update { it.copy(showOutOfHeartsModal = false) }
    }

    fun advanceStep() {
        ttsManager.stop()
        speechManager.stopListening()
        speechManager.clearTranscript()

        val state = _session.value
        val nextIndex = state.stepIndex + 1
        if (nextIndex >= state.totalSteps) {
            timerJob?.cancel()
            val scorePercent = if (state.attemptedCount == 0) {
                100
            } else {
                ((state.correctCount.toFloat() / state.attemptedCount) * 100f).toInt().coerceIn(0, 100)
            }
            viewModelScope.launch {
                val earned = repository.completeLesson(
                    lessonId = lessonId,
                    scorePercent = scorePercent,
                    baseXpReward = state.xpReward,
                    isLegendaryChallenge = state.isLegendary && !state.legendaryTimedOut
                )
                _session.update { it.copy(isFinished = true, earnedXpTotal = earned) }
            }
        } else {
            _session.update {
                it.copy(
                    stepIndex = nextIndex,
                    selectedOptionIndex = null,
                    selectedTokens = emptyList(),
                    isSubmitted = false,
                    isLastCorrect = false,
                    feedbackText = "",
                    pronunciationResult = null
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        ttsManager.stop()
        speechManager.stopListening()
    }

    companion object {
        fun factory(
            lessonId: String,
            isLegendary: Boolean,
            repository: FluentPathRepository,
            ttsManager: TTSManager,
            speechManager: SpeechToTextManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LessonViewModel(
                        lessonId = lessonId,
                        isLegendaryChallenge = isLegendary,
                        repository = repository,
                        ttsManager = ttsManager,
                        speechManager = speechManager
                    ) as T
                }
            }
    }
}
