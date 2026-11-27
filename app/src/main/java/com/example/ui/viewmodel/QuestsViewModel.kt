package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DailyQuestEntity
import com.example.data.local.UserStatsEntity
import com.example.data.repository.FluentPathRepository
import com.example.domain.model.ShopItemType
import com.example.service.EconomyManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuestsUiState(
    val userStats: UserStatsEntity = UserStatsEntity(),
    val quests: List<DailyQuestEntity> = emptyList(),
    val isXpBoostActive: Boolean = false,
    val xpBoostMinutesLeft: Int = 0,
    val statusBanner: String? = null
)

class QuestsViewModel(
    private val repository: FluentPathRepository
) : ViewModel() {

    private val statusBanner = MutableStateFlow<String?>(null)

    val uiState: StateFlow<QuestsUiState> = combine(
        repository.userStats,
        repository.dailyQuests,
        statusBanner
    ) { stats, quests, banner ->
        QuestsUiState(
            userStats = stats,
            quests = quests,
            isXpBoostActive = EconomyManager.isXpBoostActive(stats),
            xpBoostMinutesLeft = EconomyManager.xpBoostRemainingMinutes(stats),
            statusBanner = banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuestsUiState()
    )

    fun claimQuest(quest: DailyQuestEntity) {
        viewModelScope.launch {
            val claimed = repository.claimQuestReward(quest)
            if (claimed) {
                statusBanner.value = "Chest opened! +${quest.rewardGems} 💎 added to your balance."
            }
        }
    }

    fun purchaseItem(item: ShopItemType) {
        viewModelScope.launch {
            val res = repository.purchaseShopItem(item)
            statusBanner.value = res.fold(
                onSuccess = { "Equipped ${item.title}!" },
                onFailure = { it.message ?: "Purchase failed." }
            )
        }
    }

    fun dismissBanner() {
        statusBanner.value = null
    }

    companion object {
        fun factory(repository: FluentPathRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return QuestsViewModel(repository) as T
                }
            }
    }
}
