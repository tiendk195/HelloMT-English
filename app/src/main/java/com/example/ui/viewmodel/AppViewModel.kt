package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferences
import com.example.data.local.UserStatsEntity
import com.example.data.repository.FluentPathRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppRootUiState(
    val isInitialized: Boolean = false,
    val userStats: UserStatsEntity = UserStatsEntity(),
    val preferences: UserPreferences = UserPreferences()
)

class AppViewModel(
    private val repository: FluentPathRepository
) : ViewModel() {

    private val isSeeded = MutableStateFlow(false)

    val uiState: StateFlow<AppRootUiState> = combine(
        isSeeded,
        repository.userStats,
        repository.userPreferences
    ) { seeded, stats, prefs ->
        AppRootUiState(
            isInitialized = seeded,
            userStats = stats,
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppRootUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
        }
    }

    companion object {
        fun factory(repository: FluentPathRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppViewModel(repository) as T
                }
            }
    }
}
