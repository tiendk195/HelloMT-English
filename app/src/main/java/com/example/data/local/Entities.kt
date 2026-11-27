package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_units")
data class UnitEntity(
    @PrimaryKey val unitId: String,
    val cefrLevel: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val isUnlocked: Boolean
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val lessonId: String,
    val unitId: String,
    val cefrLevel: String,
    val skillType: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val orderIndex: Int,
    val isCompleted: Boolean = false,
    val isLegendaryCompleted: Boolean = false,
    val bestScorePercent: Int = 0
)

@Entity(tableName = "vocab_cards")
data class VocabCardEntity(
    @PrimaryKey val wordId: String,
    val unitId: String,
    val cefrLevel: String,
    val word: String,
    val ipa: String,
    val partOfSpeech: String,
    val definition: String,
    val vietnameseGloss: String,
    val exampleSentence: String,
    val srsRepetition: Int = 0,
    val srsIntervalDays: Int = 0,
    val srsEaseFactor: Double = 2.5,
    val nextReviewEpochMs: Long = 0L,
    val lastReviewedEpochMs: Long = 0L
)

@Entity(tableName = "mistake_vault")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val lessonId: String,
    val skillType: String,
    val cefrLevel: String,
    val prompt: String,
    val userAnswer: String,
    val correctAnswer: String,
    val explanation: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)

@Entity(tableName = "daily_quests")
data class DailyQuestEntity(
    @PrimaryKey val questId: String,
    val epochDay: Long,
    val title: String,
    val description: String,
    val questType: String, // XP_EARNED, PERFECT_LESSONS, FLASHCARDS_REVIEWED
    val targetCount: Int,
    val currentCount: Int = 0,
    val rewardGems: Int,
    val isClaimed: Boolean = false
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val currentCefrLevel: String = "A1",
    val placementCompleted: Boolean = false,
    val placementScore: Int = 0,
    val totalXp: Int = 0,
    val weeklyXp: Int = 0,
    val gems: Int = 150,
    val hearts: Int = 5,
    val streakFreezes: Int = 1,
    val xpBoostExpiresAtMs: Long = 0L,
    val leagueTierIndex: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val dailyXpEarned: Int = 0,
    val lessonsCompletedToday: Int = 0,
    val perfectLessonsToday: Int = 0,
    val flashcardsReviewedToday: Int = 0,
    val lastActiveEpochDay: Long = 0L
)
