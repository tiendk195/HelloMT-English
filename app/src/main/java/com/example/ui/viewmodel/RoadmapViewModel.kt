package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferences
import com.example.data.local.UserStatsEntity
import com.example.data.local.VocabCardEntity
import com.example.data.repository.FluentPathRepository
import com.example.domain.model.CefrLevel
import com.example.domain.model.RoadmapUnitUi
import com.example.domain.model.ShopItemType
import com.example.domain.model.UnitSeed
import com.example.service.TTSManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoadmapUiState(
    val userStats: UserStatsEntity = UserStatsEntity(),
    val dailyGoalXp: Int = 50,
    val selectedLevel: CefrLevel = CefrLevel.A1,
    val allUnits: List<RoadmapUnitUi> = emptyList(),
    val filteredUnits: List<RoadmapUnitUi> = emptyList(),
    val dueFlashcardCount: Int = 0,
    val unresolvedMistakeCount: Int = 0,
    val guidebookUnit: UnitSeed? = null,
    val showShopSheet: Boolean = false,
    val showOutOfHeartsModal: Boolean = false,
    val shopMessage: String? = null
)

class RoadmapViewModel(
    private val repository: FluentPathRepository,
    private val ttsManager: TTSManager
) : ViewModel() {

    private val selectedLevelOverride = MutableStateFlow<CefrLevel?>(null)
    private val guidebookUnit = MutableStateFlow<UnitSeed?>(null)
    private val showShopSheet = MutableStateFlow(false)
    private val showOutOfHeartsModal = MutableStateFlow(false)
    private val shopMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RoadmapUiState> = combine(
        repository.userStats,
        repository.userPreferences,
        repository.roadmapUnits,
        repository.observeDueVocabCards(),
        repository.unresolvedMistakeCount,
        selectedLevelOverride,
        guidebookUnit,
        showShopSheet,
        showOutOfHeartsModal,
        shopMessage
    ) { values ->
        val stats = values[0] as UserStatsEntity
        val prefs = values[1] as UserPreferences
        @Suppress("UNCHECKED_CAST")
        val units = values[2] as List<RoadmapUnitUi>
        @Suppress("UNCHECKED_CAST")
        val dueCards = values[3] as List<VocabCardEntity>
        val mistakeCount = values[4] as Int
        val overrideLevel = values[5] as CefrLevel?
        val guide = values[6] as UnitSeed?
        val shopOpen = values[7] as Boolean
        val heartsModal = values[8] as Boolean
        val msg = values[9] as String?

        val activeLevel = overrideLevel ?: CefrLevel.fromCode(stats.currentCefrLevel)
        val levelUnits = units.filter { it.cefrLevel == activeLevel }

        RoadmapUiState(
            userStats = stats,
            dailyGoalXp = prefs.dailyGoalXp,
            selectedLevel = activeLevel,
            allUnits = units,
            filteredUnits = levelUnits,
            dueFlashcardCount = dueCards.size,
            unresolvedMistakeCount = mistakeCount,
            guidebookUnit = guide,
            showShopSheet = shopOpen,
            showOutOfHeartsModal = heartsModal,
            shopMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoadmapUiState()
    )

    fun selectLevel(level: CefrLevel) {
        selectedLevelOverride.value = level
    }

    fun openGuidebook(unitId: String) {
        guidebookUnit.value = repository.getUnitSeed(unitId)
    }

    fun closeGuidebook() {
        guidebookUnit.value = null
    }

    fun speakPhrase(text: String) {
        ttsManager.speakNormal(text)
    }

    fun openShop() {
        shopMessage.value = null
        showShopSheet.value = true
    }

    fun closeShop() {
        showShopSheet.value = false
    }

    fun openOutOfHeartsModal() {
        showOutOfHeartsModal.value = true
    }

    fun closeOutOfHeartsModal() {
        showOutOfHeartsModal.value = false
    }

    fun purchaseItem(item: ShopItemType) {
        viewModelScope.launch {
            val res = repository.purchaseShopItem(item)
            shopMessage.value = res.fold(
                onSuccess = {
                    if (item == ShopItemType.HEART_REFILL) {
                        showOutOfHeartsModal.value = false
                    }
                    "Purchased ${item.title}!"
                },
                onFailure = { it.message ?: "Unable to purchase." }
            )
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
                    return RoadmapViewModel(repository, ttsManager) as T
                }
            }
    }
}
