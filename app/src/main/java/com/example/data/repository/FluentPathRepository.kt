package com.example.data.repository

import com.example.data.local.DailyQuestEntity
import com.example.data.local.FluentPathDao
import com.example.data.local.LessonEntity
import com.example.data.local.MistakeEntity
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.UserStatsEntity
import com.example.data.local.VocabCardEntity
import com.example.data.local.seed.CurriculumSeedData
import com.example.domain.model.CefrLevel
import com.example.domain.model.MiniStoryContent
import com.example.domain.model.NodeState
import com.example.domain.model.PlacementQuestion
import com.example.domain.model.RoadmapLessonUi
import com.example.domain.model.RoadmapUnitUi
import com.example.domain.model.ShopItemType
import com.example.domain.model.SkillType
import com.example.domain.model.UnitSeed
import com.example.service.EconomyManager
import com.example.service.ReviewGrade
import com.example.service.SRSAlgorithm
import com.example.service.StreakManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FluentPathRepository(
    private val dao: FluentPathDao,
    private val preferencesStore: UserPreferencesDataStore
) {
    private val seedMutex = Mutex()

    val userPreferences: Flow<UserPreferences> = preferencesStore.preferences

    val userStats: Flow<UserStatsEntity> = dao.observeUserStats().map { stats ->
        stats ?: UserStatsEntity()
    }

    val dailyQuests: Flow<List<DailyQuestEntity>> = combine(
        dao.observeDailyQuests(StreakManager.currentLocalEpochDay()),
        userStats
    ) { quests, stats ->
        val today = StreakManager.currentLocalEpochDay()
        val effective = quests.ifEmpty { EconomyManager.generateDailyQuests(today) }
        EconomyManager.syncQuestProgress(effective, stats)
    }

    val roadmapUnits: Flow<List<RoadmapUnitUi>> = combine(
        dao.observeAllUnits(),
        dao.observeAllLessons()
    ) { units, lessons ->
        val lessonsByUnit = lessons.groupBy { it.unitId }
        units.map { unit ->
            val unitLevel = CefrLevel.fromCode(unit.cefrLevel)
            val unitLessons = lessonsByUnit[unit.unitId].orEmpty().sortedBy { it.orderIndex }
            val mappedLessons = unitLessons.mapIndexed { idx, lesson ->
                val prevCompleted = idx == 0 || unitLessons[idx - 1].isCompleted
                val nodeState = when {
                    !unit.isUnlocked -> NodeState.LOCKED
                    lesson.isLegendaryCompleted -> NodeState.LEGENDARY
                    lesson.isCompleted -> NodeState.COMPLETED
                    prevCompleted -> NodeState.ACTIVE
                    else -> NodeState.LOCKED
                }
                RoadmapLessonUi(
                    lessonId = lesson.lessonId,
                    unitId = lesson.unitId,
                    cefrLevel = CefrLevel.fromCode(lesson.cefrLevel),
                    skillType = SkillType.entries.firstOrNull { it.name == lesson.skillType }
                        ?: SkillType.VOCABULARY,
                    title = lesson.title,
                    description = lesson.description,
                    xpReward = lesson.xpReward,
                    isCompleted = lesson.isCompleted,
                    isLegendaryCompleted = lesson.isLegendaryCompleted,
                    bestScorePercent = lesson.bestScorePercent,
                    nodeState = nodeState
                )
            }
            RoadmapUnitUi(
                unitId = unit.unitId,
                cefrLevel = unitLevel,
                orderIndex = unit.orderIndex,
                title = unit.title,
                subtitle = unit.subtitle,
                lessons = mappedLessons,
                completedCount = mappedLessons.count { it.isCompleted },
                isUnlocked = unit.isUnlocked
            )
        }.sortedWith(compareBy({ it.cefrLevel.orderIndex }, { it.orderIndex }))
    }

    val allVocabCards: Flow<List<VocabCardEntity>> = dao.observeAllVocabCards()

    fun observeDueVocabCards(nowEpochMs: Long = System.currentTimeMillis()): Flow<List<VocabCardEntity>> =
        dao.observeDueVocabCards(nowEpochMs)

    val allMistakes: Flow<List<MistakeEntity>> = dao.observeAllMistakes()

    val unresolvedMistakeCount: Flow<Int> = dao.observeUnresolvedMistakeCount()

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (dao.getUnitCount() == 0) {
                dao.insertUnits(CurriculumSeedData.toUnitEntities(CefrLevel.A1))
                dao.insertLessons(CurriculumSeedData.toLessonEntities())
                dao.insertVocabCards(CurriculumSeedData.toVocabEntities())
            }
            if (dao.getUserStatsOnce() == null) {
                dao.upsertUserStats(UserStatsEntity())
            }
            ensureTodayQuests()
        }
    }

    suspend fun ensureTodayQuests() {
        val today = StreakManager.currentLocalEpochDay()
        dao.pruneOldQuests(today)
        if (dao.getDailyQuestsOnce(today).isEmpty()) {
            dao.upsertDailyQuests(EconomyManager.generateDailyQuests(today))
        }
    }

    fun getPlacementQuestions(): List<PlacementQuestion> = CurriculumSeedData.placementQuestions

    fun getUnitSeed(unitId: String): UnitSeed? = CurriculumSeedData.getUnitSeed(unitId)

    fun getUnitSeedForLesson(lessonId: String): UnitSeed? =
        CurriculumSeedData.findUnitForLesson(lessonId)

    fun getAllStories(): List<MiniStoryContent> = CurriculumSeedData.allStories

    fun getStoryById(storyId: String): MiniStoryContent? = CurriculumSeedData.getStoryById(storyId)

    suspend fun getLessonEntity(lessonId: String): LessonEntity? =
        dao.getLessonById(lessonId)

    suspend fun completePlacementTest(correctCount: Int, skippedToA1: Boolean = false) {
        ensureSeeded()
        val placedLevel = if (skippedToA1) {
            CefrLevel.A1
        } else {
            CefrLevel.fromPlacementScore(correctCount)
        }
        val levelsToUnlock = CefrLevel.entries
            .filter { it.orderIndex <= placedLevel.orderIndex }
            .map { it.code }
        dao.unlockUnitsForLevels(levelsToUnlock)

        val bonusXp = if (skippedToA1) 10 else 25 + correctCount * 5
        val bonusGems = if (skippedToA1) 0 else 25
        val current = dao.getUserStatsOnce() ?: UserStatsEntity()
        val today = StreakManager.currentLocalEpochDay()
        val updated = applyXpAndStreak(
            stats = current,
            baseXpDelta = bonusXp,
            todayEpochDay = today
        ).copy(
            currentCefrLevel = placedLevel.code,
            placementCompleted = true,
            placementScore = if (skippedToA1) 0 else correctCount,
            gems = current.gems + bonusGems
        )
        dao.upsertUserStats(updated)
    }

    suspend fun resetPlacementForRetake() {
        val current = dao.getUserStatsOnce() ?: UserStatsEntity()
        dao.upsertUserStats(current.copy(placementCompleted = false))
    }

    suspend fun deductHeart(): Int {
        val current = dao.getUserStatsOnce() ?: UserStatsEntity()
        val newHearts = (current.hearts - 1).coerceAtLeast(0)
        dao.upsertUserStats(current.copy(hearts = newHearts))
        return newHearts
    }

    suspend fun purchaseShopItem(item: ShopItemType): Result<UserStatsEntity> {
        val current = dao.getUserStatsOnce() ?: UserStatsEntity()
        val result = EconomyManager.purchaseItem(current, item)
        result.onSuccess { updated ->
            dao.upsertUserStats(updated)
        }
        return result
    }

    suspend fun claimQuestReward(quest: DailyQuestEntity): Boolean {
        if (quest.isClaimed || quest.currentCount < quest.targetCount) return false
        dao.markQuestClaimed(quest.questId)
        val current = dao.getUserStatsOnce() ?: UserStatsEntity()
        dao.upsertUserStats(current.copy(gems = current.gems + quest.rewardGems))
        return true
    }

    suspend fun completeLesson(
        lessonId: String,
        scorePercent: Int,
        baseXpReward: Int,
        isLegendaryChallenge: Boolean = false
    ): Int {
        dao.markLessonCompleted(lessonId, scorePercent, isLegendaryChallenge && scorePercent >= 80)

        val unitSeed = CurriculumSeedData.findUnitForLesson(lessonId)
        if (unitSeed != null) {
            val allSeeds = CurriculumSeedData.allUnits
            val currentIdx = allSeeds.indexOfFirst { it.unitId == unitSeed.unitId }
            if (currentIdx >= 0 && currentIdx + 1 < allSeeds.size) {
                dao.unlockUnit(allSeeds[currentIdx + 1].unitId)
            }
        }

        val currentStats = dao.getUserStatsOnce() ?: UserStatsEntity()
        val today = StreakManager.currentLocalEpochDay()
        val accuracyBonus = if (scorePercent >= 90) 5 else 0
        val legendaryBonus = if (isLegendaryChallenge && scorePercent >= 80) 20 else 0
        val gemReward = when {
            isLegendaryChallenge && scorePercent >= 80 -> 25
            scorePercent >= 90 -> 15
            else -> 10
        }

        val effectiveXp = EconomyManager.effectiveXp(
            baseXp = baseXpReward + accuracyBonus + legendaryBonus,
            stats = currentStats
        )

        val updated = applyXpAndStreak(
            stats = currentStats,
            baseXpDelta = effectiveXp,
            todayEpochDay = today,
            completedLesson = true,
            perfectLesson = scorePercent >= 90
        ).copy(
            gems = currentStats.gems + gemReward
        )
        dao.upsertUserStats(updated)
        return effectiveXp
    }

    suspend fun completeMiniStory(xpReward: Int = 25): Int {
        val currentStats = dao.getUserStatsOnce() ?: UserStatsEntity()
        val today = StreakManager.currentLocalEpochDay()
        val effectiveXp = EconomyManager.effectiveXp(xpReward, currentStats)
        val updated = applyXpAndStreak(
            stats = currentStats,
            baseXpDelta = effectiveXp,
            todayEpochDay = today,
            completedLesson = true,
            perfectLesson = true
        ).copy(gems = currentStats.gems + 15)
        dao.upsertUserStats(updated)
        return effectiveXp
    }

    suspend fun recordMistake(
        lessonId: String,
        skillType: SkillType,
        cefrLevel: CefrLevel,
        prompt: String,
        userAnswer: String,
        correctAnswer: String,
        explanation: String
    ) {
        dao.insertMistake(
            MistakeEntity(
                lessonId = lessonId,
                skillType = skillType.name,
                cefrLevel = cefrLevel.code,
                prompt = prompt,
                userAnswer = userAnswer,
                correctAnswer = correctAnswer,
                explanation = explanation
            )
        )
    }

    suspend fun resolveMistakeAndEarnHeart(mistakeId: Long): Int {
        dao.resolveMistake(mistakeId)
        val currentStats = dao.getUserStatsOnce() ?: UserStatsEntity()
        val today = StreakManager.currentLocalEpochDay()
        val newHearts = (currentStats.hearts + 1).coerceAtMost(EconomyManager.MAX_HEARTS)
        val updated = applyXpAndStreak(
            stats = currentStats,
            baseXpDelta = EconomyManager.effectiveXp(10, currentStats),
            todayEpochDay = today
        ).copy(hearts = newHearts)
        dao.upsertUserStats(updated)
        return newHearts
    }

    suspend fun earnHeartFromQuickDrill(): Int {
        val currentStats = dao.getUserStatsOnce() ?: UserStatsEntity()
        val today = StreakManager.currentLocalEpochDay()
        val newHearts = (currentStats.hearts + 1).coerceAtMost(EconomyManager.MAX_HEARTS)
        val updated = applyXpAndStreak(
            stats = currentStats,
            baseXpDelta = EconomyManager.effectiveXp(10, currentStats),
            todayEpochDay = today
        ).copy(hearts = newHearts)
        dao.upsertUserStats(updated)
        return newHearts
    }

    suspend fun reviewVocabCard(card: VocabCardEntity, grade: ReviewGrade) {
        val now = System.currentTimeMillis()
        val result = SRSAlgorithm.calculateNextReview(
            currentRepetition = card.srsRepetition,
            currentIntervalDays = card.srsIntervalDays,
            currentEaseFactor = card.srsEaseFactor,
            grade = grade,
            nowEpochMs = now
        )
        dao.updateVocabCard(
            card.copy(
                srsRepetition = result.newRepetition,
                srsIntervalDays = result.newIntervalDays,
                srsEaseFactor = result.newEaseFactor,
                nextReviewEpochMs = result.nextReviewEpochMs,
                lastReviewedEpochMs = now
            )
        )
        val baseXp = if (grade == ReviewGrade.AGAIN) 2 else 5
        val currentStats = dao.getUserStatsOnce() ?: UserStatsEntity()
        val today = StreakManager.currentLocalEpochDay()
        val updated = applyXpAndStreak(
            stats = currentStats,
            baseXpDelta = EconomyManager.effectiveXp(baseXp, currentStats),
            todayEpochDay = today,
            flashcardReviewed = true
        )
        dao.upsertUserStats(updated)
    }

    suspend fun setThemeMode(mode: ThemeMode) = preferencesStore.setThemeMode(mode)
    suspend fun setDynamicColor(enabled: Boolean) = preferencesStore.setDynamicColor(enabled)
    suspend fun setDailyGoalXp(goalXp: Int) = preferencesStore.setDailyGoalXp(goalXp)
    suspend fun setDefaultTtsRate(rate: Float) = preferencesStore.setDefaultTtsRate(rate)

    private fun applyXpAndStreak(
        stats: UserStatsEntity,
        baseXpDelta: Int,
        todayEpochDay: Long,
        completedLesson: Boolean = false,
        perfectLesson: Boolean = false,
        flashcardReviewed: Boolean = false
    ): UserStatsEntity {
        val isSameDay = stats.lastActiveEpochDay == todayEpochDay
        val streakResult = StreakManager.evaluateStreak(
            currentStreak = stats.currentStreak,
            lastActiveEpochDay = stats.lastActiveEpochDay,
            streakFreezes = stats.streakFreezes,
            todayEpochDay = todayEpochDay
        )

        val newDailyXp = if (isSameDay) stats.dailyXpEarned + baseXpDelta else baseXpDelta
        val lessonsToday = (if (isSameDay) stats.lessonsCompletedToday else 0) + if (completedLesson) 1 else 0
        val perfectToday = (if (isSameDay) stats.perfectLessonsToday else 0) + if (perfectLesson) 1 else 0
        val flashcardsToday = (if (isSameDay) stats.flashcardsReviewedToday else 0) + if (flashcardReviewed) 1 else 0

        val newWeeklyXp = stats.weeklyXp + baseXpDelta
        val autoTierBump = when {
            newWeeklyXp >= 2500 -> 9
            newWeeklyXp >= 1800 -> 7
            newWeeklyXp >= 1200 -> 5
            newWeeklyXp >= 700 -> 3
            newWeeklyXp >= 300 -> 1
            else -> stats.leagueTierIndex
        }.coerceAtLeast(stats.leagueTierIndex)

        return stats.copy(
            totalXp = stats.totalXp + baseXpDelta,
            weeklyXp = newWeeklyXp,
            leagueTierIndex = autoTierBump,
            currentStreak = streakResult.newStreak,
            longestStreak = maxOf(stats.longestStreak, streakResult.newStreak),
            streakFreezes = streakResult.remainingFreezes,
            dailyXpEarned = newDailyXp,
            lessonsCompletedToday = lessonsToday,
            perfectLessonsToday = perfectToday,
            flashcardsReviewedToday = flashcardsToday,
            lastActiveEpochDay = todayEpochDay
        )
    }
}
