package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.VocabCardEntity
import com.example.data.repository.FluentPathRepository
import com.example.service.ReviewGrade
import com.example.service.TTSManager
import com.example.service.TtsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FlashcardFilterMode(val label: String) {
    DUE_TODAY("Due Now"),
    ALL_CARDS("All Deck")
}

data class FlashcardsUiState(
    val filterMode: FlashcardFilterMode = FlashcardFilterMode.DUE_TODAY,
    val dueCards: List<VocabCardEntity> = emptyList(),
    val allCards: List<VocabCardEntity> = emptyList(),
    val activeDeck: List<VocabCardEntity> = emptyList(),
    val currentCardIndex: Int = 0,
    val isFlipped: Boolean = false,
    val reviewedThisSession: Int = 0,
    val ttsState: TtsUiState = TtsUiState()
)

class FlashcardsViewModel(
    private val repository: FluentPathRepository,
    private val ttsManager: TTSManager
) : ViewModel() {

    private val filterMode = MutableStateFlow(FlashcardFilterMode.DUE_TODAY)
    private val cardIndex = MutableStateFlow(0)
    private val isFlipped = MutableStateFlow(false)
    private val reviewedSessionCount = MutableStateFlow(0)

    val uiState: StateFlow<FlashcardsUiState> = combine(
        filterMode,
        repository.allVocabCards,
        cardIndex,
        isFlipped,
        reviewedSessionCount,
        ttsManager.state
    ) { values ->
        val mode = values[0] as FlashcardFilterMode
        @Suppress("UNCHECKED_CAST")
        val all = values[1] as List<VocabCardEntity>
        val idx = values[2] as Int
        val flipped = values[3] as Boolean
        val reviewed = values[4] as Int
        val tts = values[5] as TtsUiState

        val now = System.currentTimeMillis()
        val due = all.filter { it.nextReviewEpochMs <= now }
        val active = if (mode == FlashcardFilterMode.DUE_TODAY) due else all
        val safeIdx = if (active.isEmpty()) 0 else idx.coerceIn(0, active.lastIndex)

        FlashcardsUiState(
            filterMode = mode,
            dueCards = due,
            allCards = all,
            activeDeck = active,
            currentCardIndex = safeIdx,
            isFlipped = flipped,
            reviewedThisSession = reviewed,
            ttsState = tts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FlashcardsUiState()
    )

    fun setFilterMode(mode: FlashcardFilterMode) {
        filterMode.value = mode
        cardIndex.value = 0
        isFlipped.value = false
    }

    fun toggleFlip() {
        isFlipped.update { !it }
    }

    fun speakWord(word: String) {
        ttsManager.speak(word)
    }

    fun speakExample(sentence: String) {
        ttsManager.speak(sentence)
    }

    fun gradeCurrentCard(grade: ReviewGrade) {
        val current = uiState.value.activeDeck.getOrNull(uiState.value.currentCardIndex) ?: return
        viewModelScope.launch {
            repository.reviewVocabCard(current, grade)
            reviewedSessionCount.update { it + 1 }
            isFlipped.value = false
            if (uiState.value.filterMode == FlashcardFilterMode.ALL_CARDS) {
                val nextIdx = uiState.value.currentCardIndex + 1
                cardIndex.value = if (nextIdx < uiState.value.activeDeck.size) nextIdx else 0
            } else {
                cardIndex.value = 0
            }
        }
    }

    companion object {
        fun factory(
            repository: FluentPathRepository,
            ttsManager: TTSManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FlashcardsViewModel(repository, ttsManager) as T
                }
            }
    }
}
