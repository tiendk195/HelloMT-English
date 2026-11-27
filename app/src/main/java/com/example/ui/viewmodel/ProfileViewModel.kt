package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.local.UserStatsEntity
import com.example.data.repository.FluentPathRepository
import com.example.domain.model.CefrLevel
import com.example.domain.model.RoadmapUnitUi
import com.example.service.TTSManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CefrProgressItem(
    val level: CefrLevel,
    val completedLessons: Int,
    val totalLessons: Int
)

data class ProfileUiState(
    val userStats: UserStatsEntity = UserStatsEntity(),
    val preferences: UserPreferences = UserPreferences(),
    val levelBreakdown: List<CefrProgressItem> = emptyList(),
    val masteredVocabCount: Int = 0,
    val totalVocabCount: Int = 0
)

class ProfileViewModel(
    private val repository: FluentPathRepository,
    private val ttsManager: TTSManager
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.userStats,
        repository.userPreferences,
        repository.roadmapUnits,
        repository.allVocabCards
    ) { stats, prefs, units, cards ->
        val unitsByLevel = units.groupBy { it.cefrLevel }
        val breakdown = CefrLevel.entries.map { level ->
            val levelUnits: List<RoadmapUnitUi> = unitsByLevel[level].orEmpty()
            val allLessons = levelUnits.flatMap { it.lessons }
            CefrProgressItem(
                level = level,
                completedLessons = allLessons.count { it.isCompleted },
                totalLessons = allLessons.size
            )
        }
        ProfileUiState(
            userStats = stats,
            preferences = prefs,
            levelBreakdown = breakdown,
            masteredVocabCount = cards.count { it.srsRepetition >= 2 },
            totalVocabCount = cards.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState()
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.setDynamicColor(enabled) }
    }

    fun setDailyGoalXp(goalXp: Int) {
        viewModelScope.launch { repository.setDailyGoalXp(goalXp) }
    }

    fun setDefaultTtsRate(rate: Float) {
        ttsManager.setSpeechRate(rate)
        viewModelScope.launch { repository.setDefaultTtsRate(rate) }
    }

    fun retakePlacementTest(onResetComplete: () -> Unit) {
        viewModelScope.launch {
            repository.resetPlacementForRetake()
            onResetComplete()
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
                    return ProfileViewModel(repository, ttsManager) as T
                }
            }
    }
}
