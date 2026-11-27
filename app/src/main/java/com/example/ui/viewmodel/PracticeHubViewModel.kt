package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.MistakeEntity
import com.example.data.local.UserStatsEntity
import com.example.data.repository.FluentPathRepository
import com.example.domain.model.MiniStoryContent
import com.example.service.TTSManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PracticeSection(val label: String) {
    MISTAKES("Mistakes & Hearts"),
    FLASHCARDS("SRS Deck"),
    STORIES("Mini-Stories")
}

data class ActiveStoryState(
    val story: MiniStoryContent,
    val questionIndex: Int = 0,
    val selectedOption: Int? = null,
    val isSubmitted: Boolean = false,
    val isFinished: Boolean = false,
    val earnedXp: Int = 0
)

data class PracticeHubUiState(
    val selectedSection: PracticeSection = PracticeSection.MISTAKES,
    val userStats: UserStatsEntity = UserStatsEntity(),
    val stories: List<MiniStoryContent> = emptyList(),
    val activeStory: ActiveStoryState? = null,
    val heartEarnedBanner: String? = null
)

class PracticeHubViewModel(
    private val repository: FluentPathRepository,
    private val ttsManager: TTSManager
) : ViewModel() {

    private val selectedSection = MutableStateFlow(PracticeSection.MISTAKES)
    private val activeStory = MutableStateFlow<ActiveStoryState?>(null)
    private val heartEarnedBanner = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PracticeHubUiState> = combine(
        selectedSection,
        repository.userStats,
        activeStory,
        heartEarnedBanner
    ) { section, stats, storyState, banner ->
        PracticeHubUiState(
            selectedSection = section,
            userStats = stats,
            stories = repository.getAllStories(),
            activeStory = storyState,
            heartEarnedBanner = banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PracticeHubUiState()
    )

    fun selectSection(section: PracticeSection) {
        selectedSection.value = section
    }

    fun speakLine(text: String, slow: Boolean = false) {
        if (slow) ttsManager.speakTurtle(text) else ttsManager.speakNormal(text)
    }

    fun openStory(story: MiniStoryContent) {
        activeStory.value = ActiveStoryState(story = story)
    }

    fun closeStory() {
        ttsManager.stop()
        activeStory.value = null
    }

    fun selectStoryOption(index: Int) {
        activeStory.update { cur ->
            if (cur == null || cur.isSubmitted) cur else cur.copy(selectedOption = index)
        }
    }

    fun submitStoryAnswer() {
        activeStory.update { cur ->
            if (cur == null || cur.selectedOption == null) cur else cur.copy(isSubmitted = true)
        }
    }

    fun nextStoryQuestion() {
        val cur = activeStory.value ?: return
        if (cur.questionIndex + 1 < cur.story.questions.size) {
            activeStory.value = cur.copy(
                questionIndex = cur.questionIndex + 1,
                selectedOption = null,
                isSubmitted = false
            )
        } else {
            viewModelScope.launch {
                val xp = repository.completeMiniStory(25)
                activeStory.value = cur.copy(isFinished = true, earnedXp = xp)
            }
        }
    }

    fun earnHeartFromQuickDrill() {
        viewModelScope.launch {
            val hearts = repository.earnHeartFromQuickDrill()
            heartEarnedBanner.value = "Practice complete! Hearts: $hearts / 5 ❤️ (+10 XP)"
        }
    }

    fun resolveMistakeForHeart(mistake: MistakeEntity) {
        viewModelScope.launch {
            val hearts = repository.resolveMistakeAndEarnHeart(mistake.id)
            heartEarnedBanner.value = "Mistake mastered! Earned +1 ❤️ ($hearts/5) & +10 XP"
        }
    }

    fun clearBanner() {
        heartEarnedBanner.value = null
    }

    companion object {
        fun factory(
            repository: FluentPathRepository,
            ttsManager: TTSManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PracticeHubViewModel(repository, ttsManager) as T
                }
            }
    }
}
