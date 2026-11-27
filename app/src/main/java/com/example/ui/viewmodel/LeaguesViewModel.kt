package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserStatsEntity
import com.example.data.repository.FluentPathRepository
import com.example.domain.model.LeagueCompetitor
import com.example.domain.model.LeagueTier
import com.example.service.LeagueSimulator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LeaguesUiState(
    val currentTier: LeagueTier = LeagueTier.BRONZE,
    val userStats: UserStatsEntity = UserStatsEntity(),
    val competitors: List<LeagueCompetitor> = emptyList(),
    val userRank: Int = 1
)

class LeaguesViewModel(
    repository: FluentPathRepository
) : ViewModel() {

    val uiState: StateFlow<LeaguesUiState> = repository.userStats.map { stats ->
        val (tier, board) = LeagueSimulator.buildLeaderboard(
            userWeeklyXp = stats.weeklyXp,
            tierIndex = stats.leagueTierIndex
        )
        val userRank = board.firstOrNull { it.isCurrentUser }?.rank ?: 1
        LeaguesUiState(
            currentTier = tier,
            userStats = stats,
            competitors = board,
            userRank = userRank
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LeaguesUiState()
    )

    companion object {
        fun factory(repository: FluentPathRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LeaguesViewModel(repository) as T
                }
            }
    }
}
