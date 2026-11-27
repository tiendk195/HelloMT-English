package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FluentPathDao {
    // Units & Lessons
    @Query("SELECT * FROM learning_units ORDER BY cefrLevel, orderIndex ASC")
    fun observeAllUnits(): Flow<List<UnitEntity>>

    @Query("SELECT * FROM lessons ORDER BY orderIndex ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): LessonEntity?

    @Query("SELECT COUNT(*) FROM learning_units")
    suspend fun getUnitCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnits(units: List<UnitEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Query("UPDATE learning_units SET isUnlocked = 1 WHERE unitId = :unitId")
    suspend fun unlockUnit(unitId: String)

    @Query("UPDATE learning_units SET isUnlocked = 1 WHERE cefrLevel IN (:levels)")
    suspend fun unlockUnitsForLevels(levels: List<String>)

    @Query(
        "UPDATE lessons SET isCompleted = 1, isLegendaryCompleted = CASE WHEN :isLegendary = 1 THEN 1 ELSE isLegendaryCompleted END, bestScorePercent = CASE WHEN :scorePercent > bestScorePercent THEN :scorePercent ELSE bestScorePercent END WHERE lessonId = :lessonId"
    )
    suspend fun markLessonCompleted(lessonId: String, scorePercent: Int, isLegendary: Boolean)

    // Vocab SRS & Match Madness
    @Query("SELECT * FROM vocab_cards ORDER BY nextReviewEpochMs ASC")
    fun observeAllVocabCards(): Flow<List<VocabCardEntity>>

    @Query("SELECT * FROM vocab_cards WHERE nextReviewEpochMs <= :nowEpochMs ORDER BY nextReviewEpochMs ASC")
    fun observeDueVocabCards(nowEpochMs: Long): Flow<List<VocabCardEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVocabCards(cards: List<VocabCardEntity>)

    @Update
    suspend fun updateVocabCard(card: VocabCardEntity)

    // Mistake Vault
    @Query("SELECT * FROM mistake_vault ORDER BY isResolved ASC, createdAtMs DESC")
    fun observeAllMistakes(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistake_vault WHERE isResolved = 0 ORDER BY createdAtMs DESC")
    suspend fun getUnresolvedMistakesOnce(): List<MistakeEntity>

    @Query("SELECT COUNT(*) FROM mistake_vault WHERE isResolved = 0")
    fun observeUnresolvedMistakeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity)

    @Query("UPDATE mistake_vault SET isResolved = 1 WHERE id = :mistakeId")
    suspend fun resolveMistake(mistakeId: Long)

    // Daily Quests
    @Query("SELECT * FROM daily_quests WHERE epochDay = :epochDay ORDER BY questId ASC")
    fun observeDailyQuests(epochDay: Long): Flow<List<DailyQuestEntity>>

    @Query("SELECT * FROM daily_quests WHERE epochDay = :epochDay")
    suspend fun getDailyQuestsOnce(epochDay: Long): List<DailyQuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyQuests(quests: List<DailyQuestEntity>)

    @Query("UPDATE daily_quests SET isClaimed = 1 WHERE questId = :questId")
    suspend fun markQuestClaimed(questId: String)

    @Query("DELETE FROM daily_quests WHERE epochDay < :epochDay")
    suspend fun pruneOldQuests(epochDay: Long)

    // User Stats
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun observeUserStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStatsOnce(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserStats(stats: UserStatsEntity)
}
