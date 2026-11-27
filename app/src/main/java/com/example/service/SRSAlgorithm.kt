package com.example.service

import kotlin.math.max
import kotlin.math.roundToInt

enum class ReviewGrade(val label: String, val quality: Int) {
    AGAIN("Again", 1),
    HARD("Hard", 3),
    GOOD("Good", 4),
    EASY("Easy", 5)
}

data class SrsScheduleResult(
    val newRepetition: Int,
    val newIntervalDays: Int,
    val newEaseFactor: Double,
    val nextReviewEpochMs: Long
)

/**
 * SuperMemo-2 (SM-2) spaced repetition scheduler.
 */
object SRSAlgorithm {
    private const val MIN_EASE_FACTOR = 1.3
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private const val AGAIN_DELAY_MS = 60L * 1000L // 1 minute re-queue for failed recall

    fun calculateNextReview(
        currentRepetition: Int,
        currentIntervalDays: Int,
        currentEaseFactor: Double,
        grade: ReviewGrade,
        nowEpochMs: Long = System.currentTimeMillis()
    ): SrsScheduleResult {
        val q = grade.quality

        val updatedEase = max(
            MIN_EASE_FACTOR,
            currentEaseFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        )

        if (q < 3) {
            return SrsScheduleResult(
                newRepetition = 0,
                newIntervalDays = 0,
                newEaseFactor = updatedEase,
                nextReviewEpochMs = nowEpochMs + AGAIN_DELAY_MS
            )
        }

        val nextRepetition = currentRepetition + 1
        val baseInterval = when (nextRepetition) {
            1 -> 1
            2 -> 6
            else -> (currentIntervalDays * updatedEase).roundToInt().coerceAtLeast(1)
        }

        val adjustedInterval = when (grade) {
            ReviewGrade.HARD -> max(1, (baseInterval * 0.8).roundToInt())
            ReviewGrade.GOOD -> baseInterval
            ReviewGrade.EASY -> max(baseInterval + 1, (baseInterval * 1.3).roundToInt())
            ReviewGrade.AGAIN -> 0
        }

        return SrsScheduleResult(
            newRepetition = nextRepetition,
            newIntervalDays = adjustedInterval,
            newEaseFactor = updatedEase,
            nextReviewEpochMs = nowEpochMs + adjustedInterval * DAY_MS
        )
    }

    fun previewIntervalLabel(
        currentRepetition: Int,
        currentIntervalDays: Int,
        currentEaseFactor: Double,
        grade: ReviewGrade
    ): String {
        val result = calculateNextReview(
            currentRepetition = currentRepetition,
            currentIntervalDays = currentIntervalDays,
            currentEaseFactor = currentEaseFactor,
            grade = grade,
            nowEpochMs = 0L
        )
        return when {
            result.newIntervalDays == 0 -> "1m"
            result.newIntervalDays == 1 -> "1d"
            result.newIntervalDays < 30 -> "${result.newIntervalDays}d"
            else -> "${(result.newIntervalDays / 30.0).roundToInt()}mo"
        }
    }
}
