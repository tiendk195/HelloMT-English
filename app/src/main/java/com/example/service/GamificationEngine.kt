package com.example.service

import com.example.data.local.DailyQuestEntity
import com.example.data.local.UserStatsEntity
import com.example.domain.model.LeagueCompetitor
import com.example.domain.model.LeagueTier
import com.example.domain.model.LeagueZone
import com.example.domain.model.ShopItemType
import java.util.Calendar
import java.util.concurrent.TimeUnit

object StreakManager {
    fun currentLocalEpochDay(nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val offsetMs = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)
        return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis + offsetMs)
    }

    data class StreakUpdateResult(
        val newStreak: Int,
        val remainingFreezes: Int,
        val usedFreeze: Boolean
    )

    fun evaluateStreak(
        currentStreak: Int,
        lastActiveEpochDay: Long,
        streakFreezes: Int,
        todayEpochDay: Long
    ): StreakUpdateResult {
        return when {
            lastActiveEpochDay == todayEpochDay -> StreakUpdateResult(
                newStreak = maxOf(1, currentStreak),
                remainingFreezes = streakFreezes,
                usedFreeze = false
            )
            lastActiveEpochDay == todayEpochDay - 1 -> StreakUpdateResult(
                newStreak = currentStreak + 1,
                remainingFreezes = streakFreezes,
                usedFreeze = false
            )
            lastActiveEpochDay == todayEpochDay - 2 && streakFreezes > 0 && currentStreak > 0 -> {
                // Consume 1 Streak Freeze to bridge the single missed day
                StreakUpdateResult(
                    newStreak = currentStreak + 1,
                    remainingFreezes = streakFreezes - 1,
                    usedFreeze = true
                )
            }
            else -> StreakUpdateResult(
                newStreak = 1,
                remainingFreezes = streakFreezes,
                usedFreeze = false
            )
        }
    }
}

object EconomyManager {
    const val MAX_HEARTS = 5
    const val XP_BOOST_DURATION_MS = 15L * 60L * 1000L

    fun isXpBoostActive(stats: UserStatsEntity, nowMs: Long = System.currentTimeMillis()): Boolean =
        stats.xpBoostExpiresAtMs > nowMs

    fun xpBoostRemainingMinutes(stats: UserStatsEntity, nowMs: Long = System.currentTimeMillis()): Int {
        val remainingMs = (stats.xpBoostExpiresAtMs - nowMs).coerceAtLeast(0L)
        return ((remainingMs + 59_999L) / 60_000L).toInt()
    }

    fun effectiveXp(baseXp: Int, stats: UserStatsEntity, nowMs: Long = System.currentTimeMillis()): Int =
        if (isXpBoostActive(stats, nowMs)) baseXp * 2 else baseXp

    fun purchaseItem(
        stats: UserStatsEntity,
        item: ShopItemType,
        nowMs: Long = System.currentTimeMillis()
    ): Result<UserStatsEntity> {
        if (stats.gems < item.gemCost) {
            return Result.failure(IllegalStateException("Not enough Gems. Need ${item.gemCost} 💎."))
        }
        return when (item) {
            ShopItemType.HEART_REFILL -> {
                if (stats.hearts >= MAX_HEARTS) {
                    Result.failure(IllegalStateException("Your hearts are already full!"))
                } else {
                    Result.success(
                        stats.copy(
                            gems = stats.gems - item.gemCost,
                            hearts = MAX_HEARTS
                        )
                    )
                }
            }
            ShopItemType.STREAK_FREEZE -> {
                if (stats.streakFreezes >= 5) {
                    Result.failure(IllegalStateException("You already carry the max 5 Streak Freezes."))
                } else {
                    Result.success(
                        stats.copy(
                            gems = stats.gems - item.gemCost,
                            streakFreezes = stats.streakFreezes + 1
                        )
                    )
                }
            }
            ShopItemType.XP_BOOST_15M -> {
                val baseTime = maxOf(nowMs, stats.xpBoostExpiresAtMs)
                Result.success(
                    stats.copy(
                        gems = stats.gems - item.gemCost,
                        xpBoostExpiresAtMs = baseTime + XP_BOOST_DURATION_MS
                    )
                )
            }
        }
    }

    fun generateDailyQuests(epochDay: Long): List<DailyQuestEntity> = listOf(
        DailyQuestEntity(
            questId = "q_${epochDay}_xp",
            epochDay = epochDay,
            title = "Earn 50 XP",
            description = "Complete lessons, stories, or reviews to earn 50 XP today.",
            questType = "XP_EARNED",
            targetCount = 50,
            currentCount = 0,
            rewardGems = 20
        ),
        DailyQuestEntity(
            questId = "q_${epochDay}_perfect",
            epochDay = epochDay,
            title = "Sharp Focus",
            description = "Finish 2 lessons with 90%+ accuracy.",
            questType = "PERFECT_LESSONS",
            targetCount = 2,
            currentCount = 0,
            rewardGems = 30
        ),
        DailyQuestEntity(
            questId = "q_${epochDay}_srs",
            epochDay = epochDay,
            title = "Memory Builder",
            description = "Review 10 vocabulary flashcards in Practice Hub.",
            questType = "FLASHCARDS_REVIEWED",
            targetCount = 10,
            currentCount = 0,
            rewardGems = 25
        )
    )

    fun syncQuestProgress(
        quests: List<DailyQuestEntity>,
        stats: UserStatsEntity
    ): List<DailyQuestEntity> {
        return quests.map { q ->
            val progress = when (q.questType) {
                "XP_EARNED" -> stats.dailyXpEarned
                "PERFECT_LESSONS" -> stats.perfectLessonsToday
                "FLASHCARDS_REVIEWED" -> stats.flashcardsReviewedToday
                else -> q.currentCount
            }
            q.copy(currentCount = progress.coerceAtMost(q.targetCount))
        }
    }
}

object LeagueSimulator {
    private data class SeedBot(val name: String, val emoji: String, val baseXp: Int)

    private val botPool = listOf(
        SeedBot("Minh Anh", "🦊", 420),
        SeedBot("Lucas Silva", "🦉", 375),
        SeedBot("Hana Sato", "🐼", 340),
        SeedBot("Sofia Chen", "🦁", 295),
        SeedBot("Mateo Ruiz", "🐯", 260),
        SeedBot("Linh Pham", "🐸", 230),
        SeedBot("Noah Weber", "🐨", 205),
        SeedBot("Aria Kim", "🦄", 180),
        SeedBot("Tariq Ali", "🐙", 155),
        SeedBot("Elena Rossi", "🐝", 130),
        SeedBot("Kai Nguyen", "🐬", 105),
        SeedBot("Maya Patel", "🦋", 80),
        SeedBot("David Park", "🐧", 55),
        SeedBot("Chloe Moreau", "🐢", 30)
    )

    fun buildLeaderboard(
        userWeeklyXp: Int,
        tierIndex: Int
    ): Pair<LeagueTier, List<LeagueCompetitor>> {
        val tier = LeagueTier.fromIndex(tierIndex)
        val tierScale = 1.0 + (tierIndex * 0.25)

        // Subtle time-of-day oscillation so the board feels alive
        val cal = Calendar.getInstance()
        val dayProgress = (cal.get(Calendar.DAY_OF_WEEK) - 1) * 12 + (cal.get(Calendar.HOUR_OF_DAY) / 2)

        val entries = botPool.mapIndexed { idx, bot ->
            val dynamicXp = ((bot.baseXp * tierScale) + ((idx % 3) * dayProgress)).toInt()
            Triple("bot_$idx", bot, dynamicXp)
        }.map { (_, bot, xp) ->
            LeagueCompetitor(
                rank = 0,
                name = bot.name,
                avatarEmoji = bot.emoji,
                weeklyXp = xp,
                isCurrentUser = false,
                zone = LeagueZone.SAFE
            )
        } + LeagueCompetitor(
            rank = 0,
            name = "You (HelloMT)",
            avatarEmoji = "🌟",
            weeklyXp = userWeeklyXp,
            isCurrentUser = true,
            zone = LeagueZone.SAFE
        )

        val sorted = entries.sortedByDescending { it.weeklyXp }
        val total = sorted.size
        val ranked = sorted.mapIndexed { idx, item ->
            val rank = idx + 1
            val zone = when {
                rank <= 3 -> LeagueZone.PROMOTION
                rank > total - 3 -> LeagueZone.DEMOTION
                else -> LeagueZone.SAFE
            }
            item.copy(rank = rank, zone = zone)
        }
        return tier to ranked
    }
}
