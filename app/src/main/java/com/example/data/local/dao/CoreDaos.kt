package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCategoryDao {
    @Query("SELECT * FROM habit_categories ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<HabitCategoryEntity>>

    @Query("SELECT * FROM habit_categories ORDER BY sortOrder ASC, name ASC")
    suspend fun getAll(): List<HabitCategoryEntity>

    @Query("SELECT * FROM habit_categories WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): HabitCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<HabitCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: HabitCategoryEntity): Long

    @Update
    suspend fun update(category: HabitCategoryEntity)

    @Delete
    suspend fun delete(category: HabitCategoryEntity)

    @Query("SELECT COUNT(*) FROM habit_categories")
    suspend fun count(): Int
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE isArchived = 1 ORDER BY updatedAt DESC")
    fun observeArchivedHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, id ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllHabits(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<HabitEntity?>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: HabitEntity): Long

    @Update
    suspend fun update(habit: HabitEntity)

    @Query("UPDATE habits SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Long, sortOrder: Int)

    @Query("UPDATE habits SET isArchived = :archived, updatedAt = :now WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM habits")
    suspend fun deleteAll()
}

@Dao
interface HabitScheduleDao {
    @Query("SELECT * FROM habit_schedules")
    fun observeAll(): Flow<List<HabitScheduleEntity>>

    @Query("SELECT * FROM habit_schedules")
    suspend fun getAll(): List<HabitScheduleEntity>

    @Query("SELECT * FROM habit_schedules WHERE habitId = :habitId LIMIT 1")
    fun observeForHabit(habitId: Long): Flow<HabitScheduleEntity?>

    @Query("SELECT * FROM habit_schedules WHERE habitId = :habitId LIMIT 1")
    suspend fun getForHabit(habitId: Long): HabitScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(schedule: HabitScheduleEntity)

    @Query("SELECT * FROM habit_schedule_versions WHERE habitId = :habitId ORDER BY effectiveFrom DESC")
    suspend fun getVersionsForHabit(habitId: Long): List<HabitScheduleVersionEntity>

    @Query("SELECT * FROM habit_schedule_versions")
    fun observeAllVersions(): Flow<List<HabitScheduleVersionEntity>>

    @Query("SELECT * FROM habit_schedule_versions")
    suspend fun getAllVersions(): List<HabitScheduleVersionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: HabitScheduleVersionEntity)

    @Query("UPDATE habit_schedule_versions SET effectiveTo = :effectiveTo WHERE habitId = :habitId AND effectiveTo IS NULL")
    suspend fun closeCurrentVersion(habitId: Long, effectiveTo: String)
}

@Dao
interface HabitEntryDao {
    @Query("SELECT * FROM habit_entries ORDER BY entryDate DESC")
    fun observeAll(): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries ORDER BY entryDate ASC")
    suspend fun getAll(): List<HabitEntryEntity>

    @Query("SELECT * FROM habit_entries WHERE entryDate = :date")
    fun observeByDate(date: String): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries WHERE entryDate = :date")
    suspend fun getByDate(date: String): List<HabitEntryEntity>

    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId ORDER BY entryDate DESC")
    fun observeForHabit(habitId: Long): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId ORDER BY entryDate ASC")
    suspend fun getForHabit(habitId: Long): List<HabitEntryEntity>

    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId AND entryDate = :date AND scheduledOccurrenceId = :occId LIMIT 1")
    suspend fun getOne(habitId: Long, date: String, occId: Int = 0): HabitEntryEntity?

    @Query("SELECT * FROM habit_entries WHERE entryDate BETWEEN :start AND :end")
    fun observeInRange(start: String, end: String): Flow<List<HabitEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: HabitEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<HabitEntryEntity>)

    @Query("DELETE FROM habit_entries WHERE habitId = :habitId")
    suspend fun deleteForHabit(habitId: Long)

    @Query("DELETE FROM habit_entries")
    suspend fun deleteAll()
}

@Dao
interface HabitAuxDao {
    // Progress logs
    @Insert
    suspend fun insertProgressLog(log: HabitProgressLogEntity)

    @Query("SELECT * FROM habit_progress_logs WHERE habitId = :habitId ORDER BY createdAt DESC LIMIT 100")
    fun observeLogsForHabit(habitId: Long): Flow<List<HabitProgressLogEntity>>

    // Reminders
    @Query("SELECT * FROM habit_reminders WHERE habitId = :habitId ORDER BY hour ASC, minute ASC")
    fun observeRemindersForHabit(habitId: Long): Flow<List<HabitReminderEntity>>

    @Query("SELECT * FROM habit_reminders WHERE isEnabled = 1")
    suspend fun getAllEnabledReminders(): List<HabitReminderEntity>

    @Query("SELECT * FROM habit_reminders")
    suspend fun getAllReminders(): List<HabitReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: HabitReminderEntity): Long

    @Query("DELETE FROM habit_reminders WHERE habitId = :habitId")
    suspend fun deleteRemindersForHabit(habitId: Long)

    @Query("DELETE FROM habit_reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    // Pauses
    @Query("SELECT * FROM habit_pauses")
    fun observeAllPauses(): Flow<List<HabitPauseEntity>>

    @Query("SELECT * FROM habit_pauses")
    suspend fun getAllPauses(): List<HabitPauseEntity>

    @Query("SELECT * FROM habit_pauses WHERE habitId = :habitId ORDER BY startDate DESC")
    fun observePausesForHabit(habitId: Long): Flow<List<HabitPauseEntity>>

    @Query("SELECT * FROM habit_pauses WHERE habitId = :habitId")
    suspend fun getPausesForHabit(habitId: Long): List<HabitPauseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPause(pause: HabitPauseEntity): Long

    @Query("DELETE FROM habit_pauses WHERE habitId = :habitId")
    suspend fun deletePausesForHabit(habitId: Long)

    @Query("UPDATE habit_pauses SET endDate = :endDate WHERE habitId = :habitId AND (endDate IS NULL OR endDate > :endDate)")
    suspend fun resumeHabit(habitId: Long, endDate: String)

    // Notes
    @Query("SELECT * FROM habit_notes WHERE habitId = :habitId ORDER BY noteDate DESC, createdAt DESC")
    fun observeNotesForHabit(habitId: Long): Flow<List<HabitNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: HabitNoteEntity): Long

    @Query("DELETE FROM habit_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    // Focus sessions
    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun observeAllSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    suspend fun getAllSessions(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSession(session: FocusSessionEntity): Long
}
