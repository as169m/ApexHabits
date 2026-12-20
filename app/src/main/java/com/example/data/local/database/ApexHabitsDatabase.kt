package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.*
import com.example.data.local.entities.*

@Database(
    entities = [
        UserProfileEntity::class,
        HabitCategoryEntity::class,
        HabitEntity::class,
        HabitScheduleEntity::class,
        HabitScheduleVersionEntity::class,
        HabitEntryEntity::class,
        HabitProgressLogEntity::class,
        HabitReminderEntity::class,
        HabitPauseEntity::class,
        HabitNoteEntity::class,
        FocusSessionEntity::class,
        GoalEntity::class,
        GoalHabitCrossRef::class,
        GoalMilestoneEntity::class,
        ChallengeEntity::class,
        ChallengeHabitCrossRef::class,
        AchievementEntity::class,
        UserAchievementEntity::class,
        XpTransactionEntity::class,
        JournalEntryEntity::class,
        MoodEntryEntity::class,
        AffirmationEntity::class,
        MotivationalQuoteEntity::class,
        FavoriteQuoteEntity::class,
        HabitTemplateEntity::class,
        BackupHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ApexHabitsDatabase : RoomDatabase() {
    abstract fun categoryDao(): HabitCategoryDao
    abstract fun habitDao(): HabitDao
    abstract fun scheduleDao(): HabitScheduleDao
    abstract fun entryDao(): HabitEntryDao
    abstract fun auxDao(): HabitAuxDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun goalDao(): GoalDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun gamificationDao(): GamificationDao
    abstract fun journalDao(): JournalDao
    abstract fun motivationDao(): MotivationDao
    abstract fun templateAndBackupDao(): TemplateAndBackupDao

    companion object {
        const val DB_NAME = "apex_habits.db"

        /**
         * Placeholder for future non-destructive migrations. No destructive fallback is enabled.
         */
        val ALL_MIGRATIONS: Array<Migration> = emptyArray()

        @Volatile
        private var INSTANCE: ApexHabitsDatabase? = null

        fun getInstance(context: Context): ApexHabitsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ApexHabitsDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .addCallback(object : Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            db.execSQL("PRAGMA foreign_keys = ON;")
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
