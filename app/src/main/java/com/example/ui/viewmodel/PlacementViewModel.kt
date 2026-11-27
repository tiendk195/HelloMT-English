package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.FluentPathRepository
import com.example.domain.model.CefrLevel
import com.example.domain.model.PlacementQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PlacementStage {
    WELCOME,
    QUIZ,
    RESULT
}

data class PlacementUiState(
    val stage: PlacementStage = PlacementStage.WELCOME,
    val questions: List<PlacementQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswerSubmitted: Boolean = false,
    val correctCount: Int = 0,
    val placedLevel: CefrLevel = CefrLevel.A1,
    val isSaving: Boolean = false
)

class PlacementViewModel(
    private val repository: FluentPathRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PlacementUiState(questions = repository.getPlacementQuestions())
    )
    val uiState: StateFlow<PlacementUiState> = _uiState.asStateFlow()

    fun startQuiz() {
        _uiState.update {
            PlacementUiState(
                stage = PlacementStage.QUIZ,
                questions = repository.getPlacementQuestions()
            )
        }
    }

    fun selectOption(index: Int) {
        if (_uiState.value.isAnswerSubmitted) return
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    fun submitCurrentAnswer() {
        val state = _uiState.value
        val question = state.questions.getOrNull(state.currentIndex) ?: return
        val selected = state.selectedOptionIndex ?: return
        if (state.isAnswerSubmitted) return

        val isCorrect = selected == question.correctIndex
        _uiState.update {
            it.copy(
                isAnswerSubmitted = true,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (state.currentIndex + 1 < state.questions.size) {
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOptionIndex = null,
                    isAnswerSubmitted = false
                )
            }
        } else {
            val placed = CefrLevel.fromPlacementScore(state.correctCount)
            _uiState.update {
                it.copy(
                    stage = PlacementStage.RESULT,
                    placedLevel = placed
                )
            }
        }
    }

    fun confirmPlacement(onDone: () -> Unit) {
        val score = _uiState.value.correctCount
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.completePlacementTest(correctCount = score, skippedToA1 = false)
            _uiState.update { it.copy(isSaving = false) }
            onDone()
        }
    }

    fun skipToBeginner(onDone: () -> Unit) {
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.completePlacementTest(correctCount = 0, skippedToA1 = true)
            _uiState.update { it.copy(isSaving = false) }
            onDone()
        }
    }

    companion object {
        fun factory(repository: FluentPathRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlacementViewModel(repository) as T
                }
            }
    }
}
