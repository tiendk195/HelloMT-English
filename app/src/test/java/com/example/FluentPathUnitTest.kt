package com.example

import com.example.data.local.UserStatsEntity
import com.example.data.local.seed.CurriculumSeedData
import com.example.domain.model.CefrLevel
import com.example.domain.model.ShopItemType
import com.example.service.EconomyManager
import com.example.service.LeagueSimulator
import com.example.service.PronunciationEvaluator
import com.example.service.ReviewGrade
import com.example.service.SRSAlgorithm
import com.example.service.StreakManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FluentPathUnitTest {

    @Test
    fun `sm2 schedules 1 day then 6 days on good reviews and resets on again`() {
        val first = SRSAlgorithm.calculateNextReview(0, 0, 2.5, ReviewGrade.GOOD, 1_000_000L)
        assertEquals(1, first.newRepetition)
        assertEquals(1, first.newIntervalDays)

        val second = SRSAlgorithm.calculateNextReview(
            first.newRepetition,
            first.newIntervalDays,
            first.newEaseFactor,
            ReviewGrade.GOOD,
            2_000_000L
        )
        assertEquals(2, second.newRepetition)
        assertEquals(6, second.newIntervalDays)

        val failed = SRSAlgorithm.calculateNextReview(
            second.newRepetition,
            second.newIntervalDays,
            second.newEaseFactor,
            ReviewGrade.AGAIN,
            3_000_000L
        )
        assertEquals(0, failed.newRepetition)
        assertEquals(0, failed.newIntervalDays)
        assertTrue(failed.newEaseFactor >= 1.3)
    }

    @Test
    fun `pronunciation evaluator highlights missed words accurately`() {
        val eval = PronunciationEvaluator.evaluate(
            targetSentence = "Hello, I am pleased to meet you today.",
            spokenSentence = "Hello I am to meet you"
        )
        assertEquals(8, eval.wordResults.size)
        assertFalse(eval.wordResults[3].isMatched)
        assertFalse(eval.wordResults[7].isMatched)
        assertEquals(75, eval.accuracyPercent)
    }

    @Test
    fun `streak freeze protects streak after a single missed day`() {
        val result = StreakManager.evaluateStreak(
            currentStreak = 7,
            lastActiveEpochDay = 100L,
            streakFreezes = 2,
            todayEpochDay = 102L
        )
        assertTrue(result.usedFreeze)
        assertEquals(8, result.newStreak)
        assertEquals(1, result.remainingFreezes)
    }

    @Test
    fun `economy manager deducts gems and applies 2x xp boost and heart refill`() {
        val initial = UserStatsEntity(gems = 200, hearts = 2, streakFreezes = 0)
        val afterRefill = EconomyManager.purchaseItem(initial, ShopItemType.HEART_REFILL, nowMs = 1000L).getOrThrow()
        assertEquals(5, afterRefill.hearts)
        assertEquals(150, afterRefill.gems)

        val afterBoost = EconomyManager.purchaseItem(afterRefill, ShopItemType.XP_BOOST_15M, nowMs = 1000L).getOrThrow()
        assertTrue(EconomyManager.isXpBoostActive(afterBoost, nowMs = 2000L))
        assertEquals(40, EconomyManager.effectiveXp(20, afterBoost, nowMs = 2000L))
    }

    @Test
    fun `league simulator ranks user within 15 learners with promotion and demotion zones`() {
        val (_, board) = LeagueSimulator.buildLeaderboard(userWeeklyXp = 9999, tierIndex = 0)
        assertEquals(15, board.size)
        assertTrue(board.first().isCurrentUser)
        assertEquals(1, board.first().rank)
    }

    @Test
    fun `curriculum seed data includes 10 placement questions and 6+ full units with stories`() {
        assertEquals(10, CurriculumSeedData.placementQuestions.size)
        assertTrue(CurriculumSeedData.allUnits.size >= 6)
        assertTrue(CurriculumSeedData.allStories.size == CurriculumSeedData.allUnits.size)
        assertEquals(CefrLevel.C2, CefrLevel.fromPlacementScore(10))
    }
}
