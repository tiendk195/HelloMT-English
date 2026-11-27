package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.MistakeEntity
import com.example.data.repository.FluentPathRepository
import com.example.service.TTSManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MistakeFilter(val label: String) {
    UNRESOLVED("Needs Review"),
    ALL("All History")
}

data class MistakeVaultUiState(
    val filter: MistakeFilter = MistakeFilter.UNRESOLVED,
    val mistakes: List<MistakeEntity> = emptyList(),
    val unresolvedCount: Int = 0,
    val activePracticeMistake: MistakeEntity? = null
)

class MistakeVaultViewModel(
    private val repository: FluentPathRepository,
    private val ttsManager: TTSManager
) : ViewModel() {

    private val filter = MutableStateFlow(MistakeFilter.UNRESOLVED)
    private val activeMistake = MutableStateFlow<MistakeEntity?>(null)

    val uiState: StateFlow<MistakeVaultUiState> = combine(
        filter,
        repository.allMistakes,
        activeMistake
    ) { currentFilter, all, practiceItem ->
        val unresolved = all.filter { !it.isResolved }
        val filtered = if (currentFilter == MistakeFilter.UNRESOLVED) unresolved else all
        MistakeVaultUiState(
            filter = currentFilter,
            mistakes = filtered,
            unresolvedCount = unresolved.size,
            activePracticeMistake = practiceItem
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MistakeVaultUiState()
    )

    fun setFilter(newFilter: MistakeFilter) {
        filter.value = newFilter
    }

    fun openPractice(mistake: MistakeEntity) {
        activeMistake.value = mistake
    }

    fun closePractice() {
        activeMistake.value = null
    }

    fun speakCorrection(text: String) {
        ttsManager.speak(text)
    }

    fun markResolved(mistakeId: Long) {
        viewModelScope.launch {
            repository.resolveMistakeAndEarnHeart(mistakeId)
            activeMistake.value = null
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
                    return MistakeVaultViewModel(repository, ttsManager) as T
                }
            }
    }
}
