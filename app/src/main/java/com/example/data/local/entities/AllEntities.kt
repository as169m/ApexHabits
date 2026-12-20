package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Champion",
    val bio: String = "Building extraordinary consistency one day at a time.",
    val wakeUpTime: String = "06:30",
    val bedtime: String = "22:30",
    val preferredReminderTime: String = "08:00",
    val firstDayOfWeek: Int = 1, // 1=Mon, 7=Sun
    val avatarEmoji: String = "🚀",
    val memberSince: String,
    val whyIStarted: String = "To become sharper, healthier, and more consistent every day.",
    val personalVision: String = "Showing up daily compounds into remarkable results.",
    val totalXpCached: Int = 0
)

@Entity(
    tableName = "habit_categories",
    indices = [Index("name", unique = true)]
)
data class HabitCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val sortOrder: Int = 0,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "habits",
    foreignKeys = [
        ForeignKey(
            entity = HabitCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId"), Index("isArchived"), Index("sortOrder")]
)
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val icon: String = "check",
    val emoji: String = "",
    val color: String = "#2563EB",
    val categoryId: Long? = null,
    val habitType: String = "YES_NO",
    val targetValue: Double = 1.0,
    val targetUnit: String = "times",
    val stepValue: Double = 1.0,
    val priority: String = "MEDIUM",
    val startDate: String,
    val endDate: String? = null,
    val timeOfDay: String = "MORNING",
    val scheduledTime: String? = null, // e.g., "07:30"
    val motivation: String = "",
    val reward: String = "",
    val costPerDaySaved: Double = 0.0, // for Quit habits
    val sessionsPerDay: Int = 1,
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_schedules",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId", unique = true)]
)
data class HabitScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val recurrenceType: String = "DAILY",
    val weekdaysCsv: String = "1,2,3,4,5,6,7", // 1=Mon..7=Sun
    val intervalDays: Int = 2,
    val targetPerPeriod: Int = 3, // for X times/week or X times/month
    val monthDaysCsv: String = "1,15",
    val customStartDate: String? = null,
    val customEndDate: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_schedule_versions",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId"), Index("effectiveFrom")]
)
data class HabitScheduleVersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val effectiveFrom: String,
    val effectiveTo: String? = null,
    val recurrenceType: String,
    val weekdaysCsv: String,
    val intervalDays: Int,
    val targetPerPeriod: Int,
    val monthDaysCsv: String,
    val targetValueSnapshot: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_entries",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "entryDate", "scheduledOccurrenceId"], unique = true),
        Index("entryDate"),
        Index("status")
    ]
)
data class HabitEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val entryDate: String, // yyyy-MM-dd
    val scheduledOccurrenceId: Int = 0,
    val targetSnapshot: Double = 1.0,
    val currentValue: Double = 0.0,
    val status: String = "PENDING",
    val completedAt: Long? = null,
    val notes: String = "",
    val setbackCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_progress_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId"), Index("logDate")]
)
data class HabitProgressLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val logDate: String,
    val deltaValue: Double,
    val resultingValue: Double,
    val source: String = "MANUAL", // MANUAL, TIMER, WIDGET, NOTIFICATION
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_reminders",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)
data class HabitReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val weekdaysCsv: String = "1,2,3,4,5,6,7",
    val isEnabled: Boolean = true
)

@Entity(
    tableName = "habit_pauses",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)
data class HabitPauseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val startDate: String,
    val endDate: String? = null, // resume date (inclusive active again after endDate)
    val reason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_notes",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId"), Index("noteDate")]
)
data class HabitNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val noteDate: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "focus_sessions",
    indices = [Index("habitId"), Index("sessionDate"), Index("sessionToken", unique = true)]
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long? = null,
    val habitName: String = "Deep Focus",
    val mode: String = "COUNTDOWN", // COUNTDOWN, STOPWATCH, POMODORO
    val sessionDate: String,
    val durationSeconds: Long,
    val targetSeconds: Long,
    val startedAt: Long,
    val endedAt: Long,
    val completed: Boolean = true,
    val sessionToken: String // prevents duplicate session logging
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val goalType: String = "QUARTERLY",
    val color: String = "#2563EB",
    val icon: String = "target",
    val startDate: String,
    val targetDate: String,
    val manualProgress: Float = 0f,
    val useLinkedHabits: Boolean = true,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "goal_habit_cross_ref",
    primaryKeys = ["goalId", "habitId"],
    foreignKeys = [
        ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = HabitEntity::class, parentColumns = ["id"], childColumns = ["habitId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("habitId")]
)
data class GoalHabitCrossRef(
    val goalId: Long,
    val habitId: Long
)

@Entity(
    tableName = "goal_milestones",
    foreignKeys = [
        ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("goalId")]
)
data class GoalMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val durationDays: Int,
    val startDate: String? = null,
    val isJoined: Boolean = false,
    val isCompleted: Boolean = false,
    val isCustom: Boolean = false,
    val reward: String = "",
    val dailyTargetText: String = "",
    val color: String = "#7C3AED",
    val icon: String = "trophy",
    val xpReward: Int = 250
)

@Entity(
    tableName = "challenge_habit_cross_ref",
    primaryKeys = ["challengeId", "habitId"],
    foreignKeys = [
        ForeignKey(entity = ChallengeEntity::class, parentColumns = ["id"], childColumns = ["challengeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = HabitEntity::class, parentColumns = ["id"], childColumns = ["habitId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("habitId")]
)
data class ChallengeHabitCrossRef(
    val challengeId: Long,
    val habitId: Long
)

@Entity(
    tableName = "achievements",
    indices = [Index("code", unique = true)]
)
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val title: String,
    val description: String,
    val icon: String,
    val color: String,
    val targetCount: Int,
    val xpBonus: Int
)

@Entity(
    tableName = "user_achievements",
    primaryKeys = ["achievementId"],
    foreignKeys = [
        ForeignKey(entity = AchievementEntity::class, parentColumns = ["id"], childColumns = ["achievementId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class UserAchievementEntity(
    val achievementId: Long,
    val currentProgress: Int = 0,
    val unlockedAt: Long? = null
)

@Entity(
    tableName = "xp_transactions",
    indices = [Index("dedupeKey", unique = true), Index("earnedDate")]
)
data class XpTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dedupeKey: String, // e.g., "HABIT_12_2026-12-20", "PERFECT_2026-12-20"
    val source: String,
    val amount: Int,
    val earnedDate: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "journal_entries",
    indices = [Index("entryDate", unique = true)]
)
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entryDate: String,
    val mood: String = "NEUTRAL",
    val energyLevel: Int = 3, // 1..5
    val stressLevel: Int = 3, // 1..5
    val sleepHours: Float = 7.5f,
    val achievements: String = "",
    val gratefulFor: String = "",
    val lessonsLearned: String = "",
    val improvements: String = "",
    val tomorrowPriorities: String = "",
    val personalNotes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mood_entries",
    indices = [Index("entryDate", unique = true)]
)
data class MoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entryDate: String,
    val mood: String,
    val energyLevel: Int = 3,
    val stressLevel: Int = 3,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "affirmations")
data class AffirmationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val category: String = "Mindset",
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false
)

@Entity(
    tableName = "motivational_quotes",
    indices = [Index("text", unique = true), Index("category")]
)
data class MotivationalQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val author: String,
    val category: String
)

@Entity(
    tableName = "favorite_quotes",
    primaryKeys = ["quoteId"],
    foreignKeys = [
        ForeignKey(entity = MotivationalQuoteEntity::class, parentColumns = ["id"], childColumns = ["quoteId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class FavoriteQuoteEntity(
    val quoteId: Long,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_templates",
    indices = [Index("categoryName"), Index("name", unique = true)]
)
data class HabitTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val categoryName: String,
    val icon: String,
    val emoji: String,
    val color: String,
    val habitType: String = "YES_NO",
    val targetValue: Double = 1.0,
    val targetUnit: String = "times",
    val timeOfDay: String = "MORNING"
)

@Entity(tableName = "backup_history")
data class BackupHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val format: String, // JSON, JSON_ENCRYPTED, CSV, PDF
    val destinationLabel: String,
    val itemCount: Int,
    val isSuccess: Boolean = true
)
