package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET totalXpCached = :xp WHERE id = 1")
    suspend fun updateCachedXp(xp: Int)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY isCompleted ASC, targetDate ASC")
    fun observeAllGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals")
    suspend fun getAllGoals(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT * FROM goal_habit_cross_ref")
    fun observeAllRefs(): Flow<List<GoalHabitCrossRef>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkHabit(ref: GoalHabitCrossRef)

    @Query("DELETE FROM goal_habit_cross_ref WHERE goalId = :goalId")
    suspend fun clearLinks(goalId: Long)

    @Query("SELECT * FROM goal_milestones ORDER BY id ASC")
    fun observeAllMilestones(): Flow<List<GoalMilestoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: GoalMilestoneEntity): Long

    @Update
    suspend fun updateMilestone(milestone: GoalMilestoneEntity)

    @Delete
    suspend fun deleteMilestone(milestone: GoalMilestoneEntity)
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges ORDER BY isJoined DESC, isCompleted ASC, durationDays ASC")
    fun observeAllChallenges(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges")
    suspend fun getAllChallenges(): List<ChallengeEntity>

    @Query("SELECT COUNT(*) FROM challenges")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(challenge: ChallengeEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(challenges: List<ChallengeEntity>)

    @Update
    suspend fun update(challenge: ChallengeEntity)

    @Delete
    suspend fun delete(challenge: ChallengeEntity)

    @Query("SELECT * FROM challenge_habit_cross_ref")
    fun observeAllLinks(): Flow<List<ChallengeHabitCrossRef>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkHabit(ref: ChallengeHabitCrossRef)
}

@Dao
interface GamificationDao {
    @Query("SELECT * FROM achievements ORDER BY targetCount ASC, id ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievements(): List<AchievementEntity>

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun countAchievements(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievements(items: List<AchievementEntity>)

    @Query("SELECT * FROM user_achievements")
    fun observeUserAchievements(): Flow<List<UserAchievementEntity>>

    @Query("SELECT * FROM user_achievements")
    suspend fun getUserAchievements(): List<UserAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserAchievement(item: UserAchievementEntity)

    @Query("SELECT * FROM xp_transactions ORDER BY createdAt DESC")
    fun observeXpTransactions(): Flow<List<XpTransactionEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_transactions")
    fun observeTotalXp(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_transactions")
    suspend fun getTotalXp(): Int

    @Query("SELECT * FROM xp_transactions")
    suspend fun getAllTransactions(): List<XpTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertXpTransaction(tx: XpTransactionEntity): Long

    @Query("DELETE FROM xp_transactions WHERE dedupeKey = :dedupeKey")
    suspend fun deleteXpByKey(dedupeKey: String)

    @Query("DELETE FROM xp_transactions")
    suspend fun deleteAllXp()

    @Query("DELETE FROM user_achievements")
    suspend fun deleteAllUserAchievements()
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY entryDate DESC")
    fun observeAllJournals(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY entryDate DESC")
    suspend fun getAllJournals(): List<JournalEntryEntity>

    @Query("SELECT * FROM journal_entries WHERE entryDate = :date LIMIT 1")
    suspend fun getByDate(date: String): JournalEntryEntity?

    @Query("SELECT * FROM journal_entries WHERE personalNotes LIKE '%' || :q || '%' OR gratefulFor LIKE '%' || :q || '%' OR achievements LIKE '%' || :q || '%' OR lessonsLearned LIKE '%' || :q || '%' ORDER BY entryDate DESC")
    fun searchJournals(q: String): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournal(entry: JournalEntryEntity): Long

    @Delete
    suspend fun deleteJournal(entry: JournalEntryEntity)

    @Query("SELECT * FROM mood_entries ORDER BY entryDate DESC")
    fun observeAllMoods(): Flow<List<MoodEntryEntity>>

    @Query("SELECT * FROM mood_entries ORDER BY entryDate DESC")
    suspend fun getAllMoods(): List<MoodEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMood(entry: MoodEntryEntity)
}

@Dao
interface MotivationDao {
    @Query("SELECT * FROM motivational_quotes ORDER BY id ASC")
    fun observeAllQuotes(): Flow<List<MotivationalQuoteEntity>>

    @Query("SELECT * FROM motivational_quotes")
    suspend fun getAllQuotes(): List<MotivationalQuoteEntity>

    @Query("SELECT COUNT(*) FROM motivational_quotes")
    suspend fun countQuotes(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuotes(quotes: List<MotivationalQuoteEntity>)

    @Query("SELECT * FROM favorite_quotes")
    fun observeFavorites(): Flow<List<FavoriteQuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(fav: FavoriteQuoteEntity)

    @Query("DELETE FROM favorite_quotes WHERE quoteId = :quoteId")
    suspend fun removeFavorite(quoteId: Long)

    @Query("SELECT * FROM affirmations ORDER BY isFavorite DESC, id ASC")
    fun observeAffirmations(): Flow<List<AffirmationEntity>>

    @Query("SELECT COUNT(*) FROM affirmations")
    suspend fun countAffirmations(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAffirmations(items: List<AffirmationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAffirmation(item: AffirmationEntity): Long

    @Update
    suspend fun updateAffirmation(item: AffirmationEntity)

    @Delete
    suspend fun deleteAffirmation(item: AffirmationEntity)
}

@Dao
interface TemplateAndBackupDao {
    @Query("SELECT * FROM habit_templates ORDER BY categoryName ASC, name ASC")
    fun observeAllTemplates(): Flow<List<HabitTemplateEntity>>

    @Query("SELECT COUNT(*) FROM habit_templates")
    suspend fun countTemplates(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTemplates(items: List<HabitTemplateEntity>)

    @Query("SELECT * FROM backup_history ORDER BY timestamp DESC")
    fun observeBackupHistory(): Flow<List<BackupHistoryEntity>>

    @Insert
    suspend fun insertBackupHistory(item: BackupHistoryEntity)
}
