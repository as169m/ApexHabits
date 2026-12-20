package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.database.ApexHabitsDatabase
import com.example.data.local.entities.*
import com.example.data.seed.SeedDataProvider
import com.example.domain.calculator.HabitStats
import com.example.domain.calculator.StreakEngine
import com.example.domain.model.EntryStatus
import com.example.domain.model.GamificationRules
import com.example.domain.model.HabitType
import com.example.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ApexHabitsRepository(private val db: ApexHabitsDatabase) {

    // Reactive streams
    val userProfile: Flow<UserProfileEntity?> = db.userProfileDao().observeProfile()
    val categories: Flow<List<HabitCategoryEntity>> = db.categoryDao().observeAll()
    val activeHabits: Flow<List<HabitEntity>> = db.habitDao().observeActiveHabits()
    val archivedHabits: Flow<List<HabitEntity>> = db.habitDao().observeArchivedHabits()
    val allHabits: Flow<List<HabitEntity>> = db.habitDao().observeAllHabits()
    val schedules: Flow<List<HabitScheduleEntity>> = db.scheduleDao().observeAll()
    val scheduleVersions: Flow<List<HabitScheduleVersionEntity>> = db.scheduleDao().observeAllVersions()
    val entries: Flow<List<HabitEntryEntity>> = db.entryDao().observeAll()
    val pauses: Flow<List<HabitPauseEntity>> = db.auxDao().observeAllPauses()
    val focusSessions: Flow<List<FocusSessionEntity>> = db.auxDao().observeAllSessions()
    val goals: Flow<List<GoalEntity>> = db.goalDao().observeAllGoals()
    val goalHabitRefs: Flow<List<GoalHabitCrossRef>> = db.goalDao().observeAllRefs()
    val goalMilestones: Flow<List<GoalMilestoneEntity>> = db.goalDao().observeAllMilestones()
    val challenges: Flow<List<ChallengeEntity>> = db.challengeDao().observeAllChallenges()
    val challengeLinks: Flow<List<ChallengeHabitCrossRef>> = db.challengeDao().observeAllLinks()
    val achievements: Flow<List<AchievementEntity>> = db.gamificationDao().observeAchievements()
    val userAchievements: Flow<List<UserAchievementEntity>> = db.gamificationDao().observeUserAchievements()
    val xpTransactions: Flow<List<XpTransactionEntity>> = db.gamificationDao().observeXpTransactions()
    val totalXp: Flow<Int> = db.gamificationDao().observeTotalXp()
    val journals: Flow<List<JournalEntryEntity>> = db.journalDao().observeAllJournals()
    val moods: Flow<List<MoodEntryEntity>> = db.journalDao().observeAllMoods()
    val quotes: Flow<List<MotivationalQuoteEntity>> = db.motivationDao().observeAllQuotes()
    val favoriteQuotes: Flow<List<FavoriteQuoteEntity>> = db.motivationDao().observeFavorites()
    val affirmations: Flow<List<AffirmationEntity>> = db.motivationDao().observeAffirmations()
    val templates: Flow<List<HabitTemplateEntity>> = db.templateAndBackupDao().observeAllTemplates()
    val backupHistory: Flow<List<BackupHistoryEntity>> = db.templateAndBackupDao().observeBackupHistory()

    fun observeHabit(habitId: Long) = db.habitDao().observeById(habitId)
    fun observeHabitEntries(habitId: Long) = db.entryDao().observeForHabit(habitId)
    fun observeHabitNotes(habitId: Long) = db.auxDao().observeNotesForHabit(habitId)
    fun observeHabitReminders(habitId: Long) = db.auxDao().observeRemindersForHabit(habitId)
    fun observeHabitPauses(habitId: Long) = db.auxDao().observePausesForHabit(habitId)
    fun observeHabitSchedule(habitId: Long) = db.scheduleDao().observeForHabit(habitId)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (db.userProfileDao().getProfile() == null) {
            db.userProfileDao().upsert(UserProfileEntity(memberSince = DateUtils.todayIso()))
        }
        if (db.categoryDao().count() == 0) {
            db.categoryDao().insertAll(SeedDataProvider.defaultCategories)
        }
        if (db.templateAndBackupDao().countTemplates() == 0) {
            db.templateAndBackupDao().insertTemplates(SeedDataProvider.defaultTemplates)
        }
        if (db.challengeDao().count() == 0) {
            db.challengeDao().insertAll(SeedDataProvider.defaultChallenges)
        }
        if (db.gamificationDao().countAchievements() == 0) {
            db.gamificationDao().insertAchievements(SeedDataProvider.defaultAchievements)
        }
        if (db.motivationDao().countQuotes() < 100) {
            db.motivationDao().insertQuotes(SeedDataProvider.defaultQuotes)
        }
        if (db.motivationDao().countAffirmations() == 0) {
            db.motivationDao().insertAffirmations(SeedDataProvider.defaultAffirmations)
        }
    }

    suspend fun updateProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        db.userProfileDao().upsert(profile)
    }

    suspend fun saveCategory(category: HabitCategoryEntity): Long = withContext(Dispatchers.IO) {
        db.categoryDao().insert(category)
    }

    suspend fun deleteCategory(category: HabitCategoryEntity) = withContext(Dispatchers.IO) {
        db.categoryDao().delete(category)
    }

    suspend fun createOrUpdateHabit(
        habit: HabitEntity,
        schedule: HabitScheduleEntity,
        reminders: List<HabitReminderEntity> = emptyList(),
        todayIso: String = DateUtils.todayIso()
    ): Long = withContext(Dispatchers.IO) {
        db.withTransaction {
            val isNew = habit.id == 0L
            val savedId = db.habitDao().insert(habit.copy(updatedAt = System.currentTimeMillis()))
            val existingSchedule = db.scheduleDao().getForHabit(savedId)
            val scheduleChanged = existingSchedule == null ||
                existingSchedule.recurrenceType != schedule.recurrenceType ||
                existingSchedule.weekdaysCsv != schedule.weekdaysCsv ||
                existingSchedule.intervalDays != schedule.intervalDays ||
                existingSchedule.targetPerPeriod != schedule.targetPerPeriod ||
                existingSchedule.monthDaysCsv != schedule.monthDaysCsv

            db.scheduleDao().upsert(schedule.copy(id = existingSchedule?.id ?: 0L, habitId = savedId))

            if (isNew || scheduleChanged) {
                if (!isNew) {
                    db.scheduleDao().closeCurrentVersion(savedId, DateUtils.addDays(todayIso, -1))
                }
                db.scheduleDao().insertVersion(
                    HabitScheduleVersionEntity(
                        habitId = savedId,
                        effectiveFrom = if (isNew) habit.startDate else todayIso,
                        effectiveTo = null,
                        recurrenceType = schedule.recurrenceType,
                        weekdaysCsv = schedule.weekdaysCsv,
                        intervalDays = schedule.intervalDays,
                        targetPerPeriod = schedule.targetPerPeriod,
                        monthDaysCsv = schedule.monthDaysCsv,
                        targetValueSnapshot = habit.targetValue
                    )
                )
            }

            if (reminders.isNotEmpty() || !isNew) {
                db.auxDao().deleteRemindersForHabit(savedId)
                reminders.forEach { rem ->
                    db.auxDao().insertReminder(rem.copy(id = 0, habitId = savedId))
                }
            }
            savedId
        }
    }

    suspend fun addHabitFromTemplate(template: HabitTemplateEntity, todayIso: String): Long = withContext(Dispatchers.IO) {
        val cat = db.categoryDao().getByName(template.categoryName)
        val habit = HabitEntity(
            name = template.name,
            description = template.description,
            icon = template.icon,
            emoji = template.emoji,
            color = template.color,
            categoryId = cat?.id,
            habitType = template.habitType,
            targetValue = template.targetValue,
            targetUnit = template.targetUnit,
            stepValue = if (template.targetValue >= 1000) 500.0 else if (template.targetValue >= 100) 25.0 else if (template.targetValue >= 10) 5.0 else 1.0,
            startDate = todayIso,
            timeOfDay = template.timeOfDay
        )
        createOrUpdateHabit(habit, HabitScheduleEntity(habitId = 0, recurrenceType = "DAILY"), emptyList(), todayIso)
    }

    suspend fun duplicateHabit(habitId: Long, todayIso: String): Long? = withContext(Dispatchers.IO) {
        val original = db.habitDao().getById(habitId) ?: return@withContext null
        val sched = db.scheduleDao().getForHabit(habitId) ?: HabitScheduleEntity(habitId = 0)
        val copy = original.copy(id = 0, name = "${original.name} (Copy)", startDate = todayIso, createdAt = System.currentTimeMillis())
        createOrUpdateHabit(copy, sched.copy(id = 0, habitId = 0), emptyList(), todayIso)
    }

    suspend fun reorderHabits(orderedIds: List<Long>) = withContext(Dispatchers.IO) {
        db.withTransaction {
            orderedIds.forEachIndexed { idx, id ->
                db.habitDao().updateSortOrder(id, idx)
            }
        }
    }

    suspend fun archiveHabit(habitId: Long, archived: Boolean) = withContext(Dispatchers.IO) {
        db.habitDao().setArchived(habitId, archived)
    }

    suspend fun pauseHabit(habitId: Long, startDate: String, endDate: String?, reason: String) = withContext(Dispatchers.IO) {
        db.auxDao().insertPause(HabitPauseEntity(habitId = habitId, startDate = startDate, endDate = endDate, reason = reason))
    }

    suspend fun resumeHabit(habitId: Long, todayIso: String) = withContext(Dispatchers.IO) {
        db.auxDao().resumeHabit(habitId, DateUtils.addDays(todayIso, -1))
    }

    suspend fun resetHabitProgress(habitId: Long) = withContext(Dispatchers.IO) {
        db.entryDao().deleteForHabit(habitId)
    }

    suspend fun deleteHabit(habitId: Long) = withContext(Dispatchers.IO) {
        db.habitDao().deleteById(habitId)
    }

    /**
     * Prevents duplicate XP when users toggle complete <-> undo.
     */
    suspend fun toggleHabitCompletion(habitId: Long, dateIso: String, gamificationEnabled: Boolean = true): Boolean = withContext(Dispatchers.IO) {
        val habit = db.habitDao().getById(habitId) ?: return@withContext false
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        val type = runCatching { HabitType.valueOf(habit.habitType) }.getOrDefault(HabitType.YES_NO)
        val isNowDone = existing?.status == EntryStatus.COMPLETED.name

        if (isNowDone) {
            // Undo back to pending
            db.entryDao().upsert(
                existing.copy(
                    status = EntryStatus.PENDING.name,
                    currentValue = if (type == HabitType.LIMIT) existing.currentValue else 0.0,
                    completedAt = null,
                    updatedAt = System.currentTimeMillis()
                )
            )
            // Keep XP immutable or remove only exact habit key so repeated toggle never farms XP
            db.gamificationDao().deleteXpByKey("HABIT_${habitId}_$dateIso")
            syncCachedXp()
            false
        } else {
            val newVal = if (type == HabitType.LIMIT) (existing?.currentValue ?: 0.0) else habit.targetValue
            db.entryDao().upsert(
                HabitEntryEntity(
                    id = existing?.id ?: 0L,
                    habitId = habitId,
                    entryDate = dateIso,
                    scheduledOccurrenceId = 0,
                    targetSnapshot = habit.targetValue,
                    currentValue = newVal,
                    status = EntryStatus.COMPLETED.name,
                    completedAt = System.currentTimeMillis(),
                    notes = existing?.notes ?: "",
                    setbackCount = existing?.setbackCount ?: 0,
                    updatedAt = System.currentTimeMillis()
                )
            )
            db.auxDao().insertProgressLog(
                HabitProgressLogEntity(habitId = habitId, logDate = dateIso, deltaValue = newVal, resultingValue = newVal, source = "MANUAL")
            )
            if (gamificationEnabled) {
                awardXpAndEvaluate("HABIT_${habitId}_$dateIso", "Completed: ${habit.name}", GamificationRules.XP_HABIT_COMPLETE, dateIso)
            }
            true
        }
    }

    suspend fun completeHabitQuick(habitId: Long, dateIso: String, source: String = "MANUAL") = withContext(Dispatchers.IO) {
        val habit = db.habitDao().getById(habitId) ?: return@withContext
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        db.entryDao().upsert(
            HabitEntryEntity(
                id = existing?.id ?: 0L,
                habitId = habitId,
                entryDate = dateIso,
                scheduledOccurrenceId = 0,
                targetSnapshot = habit.targetValue,
                currentValue = habit.targetValue,
                status = EntryStatus.COMPLETED.name,
                completedAt = System.currentTimeMillis(),
                notes = existing?.notes ?: "",
                updatedAt = System.currentTimeMillis()
            )
        )
        db.auxDao().insertProgressLog(HabitProgressLogEntity(habitId = habitId, logDate = dateIso, deltaValue = habit.targetValue, resultingValue = habit.targetValue, source = source))
        awardXpAndEvaluate("HABIT_${habitId}_$dateIso", "Completed: ${habit.name}", GamificationRules.XP_HABIT_COMPLETE, dateIso)
    }

    suspend fun incrementHabitValue(habitId: Long, dateIso: String, delta: Double, source: String = "MANUAL", gamificationEnabled: Boolean = true) = withContext(Dispatchers.IO) {
        val habit = db.habitDao().getById(habitId) ?: return@withContext
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        val type = runCatching { HabitType.valueOf(habit.habitType) }.getOrDefault(HabitType.NUMERIC)
        val newValue = ((existing?.currentValue ?: 0.0) + delta).coerceAtLeast(0.0)
        val newStatus = when (type) {
            HabitType.LIMIT -> {
                if (newValue <= habit.targetValue) EntryStatus.PARTIAL.name else EntryStatus.MISSED.name
            }
            else -> when {
                newValue >= habit.targetValue -> EntryStatus.COMPLETED.name
                newValue > 0.0 -> EntryStatus.PARTIAL.name
                else -> EntryStatus.PENDING.name
            }
        }
        db.entryDao().upsert(
            HabitEntryEntity(
                id = existing?.id ?: 0L,
                habitId = habitId,
                entryDate = dateIso,
                scheduledOccurrenceId = 0,
                targetSnapshot = habit.targetValue,
                currentValue = newValue,
                status = newStatus,
                completedAt = if (newStatus == EntryStatus.COMPLETED.name) System.currentTimeMillis() else null,
                notes = existing?.notes ?: "",
                setbackCount = existing?.setbackCount ?: 0,
                updatedAt = System.currentTimeMillis()
            )
        )
        db.auxDao().insertProgressLog(HabitProgressLogEntity(habitId = habitId, logDate = dateIso, deltaValue = delta, resultingValue = newValue, source = source))
        if (gamificationEnabled) {
            if (newStatus == EntryStatus.COMPLETED.name) {
                awardXpAndEvaluate("HABIT_${habitId}_$dateIso", "Completed: ${habit.name}", GamificationRules.XP_HABIT_COMPLETE, dateIso)
            } else if (type != HabitType.LIMIT && newValue < habit.targetValue) {
                db.gamificationDao().deleteXpByKey("HABIT_${habitId}_$dateIso")
                syncCachedXp()
            }
        }
    }

    suspend fun confirmLimitResult(habitId: Long, dateIso: String, withinLimit: Boolean) = withContext(Dispatchers.IO) {
        val habit = db.habitDao().getById(habitId) ?: return@withContext
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        db.entryDao().upsert(
            HabitEntryEntity(
                id = existing?.id ?: 0L,
                habitId = habitId,
                entryDate = dateIso,
                scheduledOccurrenceId = 0,
                targetSnapshot = habit.targetValue,
                currentValue = existing?.currentValue ?: 0.0,
                status = if (withinLimit) EntryStatus.COMPLETED.name else EntryStatus.MISSED.name,
                completedAt = if (withinLimit) System.currentTimeMillis() else null,
                notes = existing?.notes ?: "",
                updatedAt = System.currentTimeMillis()
            )
        )
        if (withinLimit) awardXpAndEvaluate("HABIT_${habitId}_$dateIso", "Limit kept: ${habit.name}", GamificationRules.XP_HABIT_COMPLETE, dateIso)
    }

    suspend fun recordQuitSetback(habitId: Long, dateIso: String, note: String = "") = withContext(Dispatchers.IO) {
        val habit = db.habitDao().getById(habitId) ?: return@withContext
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        db.entryDao().upsert(
            HabitEntryEntity(
                id = existing?.id ?: 0L,
                habitId = habitId,
                entryDate = dateIso,
                scheduledOccurrenceId = 0,
                targetSnapshot = habit.targetValue,
                currentValue = 0.0,
                status = EntryStatus.MISSED.name,
                completedAt = null,
                notes = note.ifBlank { existing?.notes ?: "" },
                setbackCount = (existing?.setbackCount ?: 0) + 1,
                updatedAt = System.currentTimeMillis()
            )
        )
        db.gamificationDao().deleteXpByKey("HABIT_${habitId}_$dateIso")
        syncCachedXp()
    }

    suspend fun skipHabit(habitId: Long, dateIso: String) = withContext(Dispatchers.IO) {
        val habit = db.habitDao().getById(habitId) ?: return@withContext
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        db.entryDao().upsert(
            HabitEntryEntity(
                id = existing?.id ?: 0L,
                habitId = habitId,
                entryDate = dateIso,
                scheduledOccurrenceId = 0,
                targetSnapshot = habit.targetValue,
                currentValue = existing?.currentValue ?: 0.0,
                status = EntryStatus.SKIPPED.name,
                completedAt = null,
                notes = existing?.notes ?: "",
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setEntryStatusManual(habitId: Long, dateIso: String, status: EntryStatus, value: Double, note: String) = withContext(Dispatchers.IO) {
        val habit = db.habitDao().getById(habitId) ?: return@withContext
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        db.entryDao().upsert(
            HabitEntryEntity(
                id = existing?.id ?: 0L,
                habitId = habitId,
                entryDate = dateIso,
                scheduledOccurrenceId = 0,
                targetSnapshot = habit.targetValue,
                currentValue = value,
                status = status.name,
                completedAt = if (status == EntryStatus.COMPLETED) System.currentTimeMillis() else null,
                notes = note,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (status == EntryStatus.COMPLETED) {
            awardXpAndEvaluate("HABIT_${habitId}_$dateIso", "Logged: ${habit.name}", GamificationRules.XP_HABIT_COMPLETE, dateIso)
        }
    }

    suspend fun completeAllBinaryHabits(dateIso: String, habitIds: List<Long>) = withContext(Dispatchers.IO) {
        habitIds.forEach { id ->
            val h = db.habitDao().getById(id) ?: return@forEach
            if (h.habitType == HabitType.YES_NO.name) {
                completeHabitQuick(id, dateIso, "COMPLETE_ALL")
            }
        }
    }

    suspend fun addHabitNote(habitId: Long, dateIso: String, content: String) = withContext(Dispatchers.IO) {
        if (content.isBlank()) return@withContext
        db.auxDao().insertNote(HabitNoteEntity(habitId = habitId, noteDate = dateIso, content = content.trim()))
        val existing = db.entryDao().getOne(habitId, dateIso, 0)
        if (existing != null) {
            db.entryDao().upsert(existing.copy(notes = content.trim(), updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun deleteHabitNote(noteId: Long) = withContext(Dispatchers.IO) {
        db.auxDao().deleteNoteById(noteId)
    }

    suspend fun saveFocusSession(session: FocusSessionEntity): Long = withContext(Dispatchers.IO) {
        val inserted = db.auxDao().insertSession(session)
        if (inserted > 0L && session.habitId != null && session.habitId > 0 && session.durationSeconds > 0) {
            val mins = (session.durationSeconds / 60.0).coerceAtLeast(1.0 / 60.0)
            incrementHabitValue(session.habitId, session.sessionDate, mins, "TIMER")
        }
        inserted
    }

    // Goals
    suspend fun saveGoal(goal: GoalEntity, linkedHabitIds: List<Long>): Long = withContext(Dispatchers.IO) {
        val id = db.goalDao().insertGoal(goal)
        db.goalDao().clearLinks(id)
        linkedHabitIds.forEach { hid -> db.goalDao().linkHabit(GoalHabitCrossRef(id, hid)) }
        id
    }

    suspend fun deleteGoal(goal: GoalEntity) = withContext(Dispatchers.IO) { db.goalDao().deleteGoal(goal) }
    suspend fun addMilestone(goalId: Long, title: String) = withContext(Dispatchers.IO) {
        db.goalDao().insertMilestone(GoalMilestoneEntity(goalId = goalId, title = title.trim()))
    }
    suspend fun toggleMilestone(m: GoalMilestoneEntity) = withContext(Dispatchers.IO) {
        db.goalDao().updateMilestone(m.copy(isCompleted = !m.isCompleted, completedAt = if (!m.isCompleted) System.currentTimeMillis() else null))
    }

    // Challenges
    suspend fun joinChallenge(challenge: ChallengeEntity, todayIso: String) = withContext(Dispatchers.IO) {
        db.challengeDao().update(challenge.copy(isJoined = true, startDate = todayIso, isCompleted = false))
    }

    suspend fun completeChallenge(challenge: ChallengeEntity, todayIso: String) = withContext(Dispatchers.IO) {
        db.challengeDao().update(challenge.copy(isCompleted = true))
        awardXpAndEvaluate("CHALLENGE_${challenge.id}", "Challenge Completed: ${challenge.title}", challenge.xpReward, todayIso)
    }

    suspend fun createCustomChallenge(challenge: ChallengeEntity): Long = withContext(Dispatchers.IO) {
        db.challengeDao().insert(challenge.copy(isCustom = true))
    }

    suspend fun deleteChallenge(challenge: ChallengeEntity) = withContext(Dispatchers.IO) {
        db.challengeDao().delete(challenge)
    }

    // Journal & Mood
    suspend fun saveJournal(entry: JournalEntryEntity) = withContext(Dispatchers.IO) {
        db.journalDao().upsertJournal(entry.copy(updatedAt = System.currentTimeMillis()))
        db.journalDao().upsertMood(
            MoodEntryEntity(
                entryDate = entry.entryDate,
                mood = entry.mood,
                energyLevel = entry.energyLevel,
                stressLevel = entry.stressLevel,
                note = entry.personalNotes.take(120)
            )
        )
    }

    suspend fun saveMoodOnly(dateIso: String, mood: String, energy: Int, stress: Int) = withContext(Dispatchers.IO) {
        db.journalDao().upsertMood(MoodEntryEntity(entryDate = dateIso, mood = mood, energyLevel = energy, stressLevel = stress))
    }

    // Motivation
    suspend fun toggleFavoriteQuote(quoteId: Long, isFav: Boolean) = withContext(Dispatchers.IO) {
        if (isFav) db.motivationDao().removeFavorite(quoteId)
        else db.motivationDao().addFavorite(FavoriteQuoteEntity(quoteId))
    }

    suspend fun addAffirmation(text: String, category: String) = withContext(Dispatchers.IO) {
        db.motivationDao().insertAffirmation(AffirmationEntity(text = text.trim(), category = category, isCustom = true))
    }

    suspend fun toggleFavoriteAffirmation(item: AffirmationEntity) = withContext(Dispatchers.IO) {
        db.motivationDao().updateAffirmation(item.copy(isFavorite = !item.isFavorite))
    }

    suspend fun deleteAffirmation(item: AffirmationEntity) = withContext(Dispatchers.IO) {
        db.motivationDao().deleteAffirmation(item)
    }

    suspend fun awardXpAndEvaluate(dedupeKey: String, source: String, amount: Int, dateIso: String) = withContext(Dispatchers.IO) {
        val inserted = db.gamificationDao().insertXpTransaction(
            XpTransactionEntity(dedupeKey = dedupeKey, source = source, amount = amount, earnedDate = dateIso)
        )
        if (inserted > 0L) {
            syncCachedXp()
            evaluateAchievements(dateIso)
        }
    }

    private suspend fun syncCachedXp() {
        val total = db.gamificationDao().getTotalXp()
        db.userProfileDao().updateCachedXp(total)
    }

    suspend fun evaluateAchievements(todayIso: String) = withContext(Dispatchers.IO) {
        val habits = db.habitDao().getAllHabits()
        val categories = db.categoryDao().getAll().associateBy { it.id }
        val allEntries = db.entryDao().getAll()
        val schedules = db.scheduleDao().getAll().associateBy { it.habitId }
        val versions = db.scheduleDao().getAllVersions().groupBy { it.habitId }
        val pauses = db.auxDao().getAllPauses().groupBy { it.habitId }

        val stats = habits.map { h ->
            StreakEngine.calculateStats(h, schedules[h.id], versions[h.id].orEmpty(), allEntries.filter { it.habitId == h.id }, pauses[h.id].orEmpty(), todayIso)
        }
        val maxStreak = stats.maxOfOrNull { it.longestStreak } ?: 0
        val totalCompleted = allEntries.count { it.status == EntryStatus.COMPLETED.name }

        val activeToday = habits.filter { !it.isArchived && StreakEngine.isHabitScheduledOn(it, schedules[it.id], versions[it.id].orEmpty(), pauses[it.id].orEmpty(), todayIso) }
        val todayEntries = allEntries.filter { it.entryDate == todayIso }.associateBy { it.habitId }
        val isPerfectDay = activeToday.isNotEmpty() && activeToday.all { todayEntries[it.id]?.status == EntryStatus.COMPLETED.name }
        if (isPerfectDay) {
            db.gamificationDao().insertXpTransaction(
                XpTransactionEntity(dedupeKey = "PERFECT_$todayIso", source = "Perfect Day Bonus", amount = GamificationRules.XP_PERFECT_DAY, earnedDate = todayIso)
            )
        }
        if (maxStreak >= 7) {
            db.gamificationDao().insertXpTransaction(
                XpTransactionEntity(dedupeKey = "STREAK_BONUS_7", source = "7-Day Streak Milestone", amount = GamificationRules.XP_STREAK_7, earnedDate = todayIso)
            )
        }
        if (maxStreak >= 30) {
            db.gamificationDao().insertXpTransaction(
                XpTransactionEntity(dedupeKey = "STREAK_BONUS_30", source = "30-Day Streak Milestone", amount = GamificationRules.XP_STREAK_30, earnedDate = todayIso)
            )
        }

        val morningCount = allEntries.count { e -> e.status == EntryStatus.COMPLETED.name && habits.firstOrNull { it.id == e.habitId }?.timeOfDay in listOf("EARLY_MORNING", "MORNING") }
        val fitnessCount = allEntries.count { e ->
            val catName = habits.firstOrNull { it.id == e.habitId }?.categoryId?.let { categories[it]?.name }
            e.status == EntryStatus.COMPLETED.name && (catName == "Fitness" || catName == "Health")
        }
        val bookCount = allEntries.count { e ->
            val catName = habits.firstOrNull { it.id == e.habitId }?.categoryId?.let { categories[it]?.name }
            e.status == EntryStatus.COMPLETED.name && catName == "Learning"
        }
        val prodCount = allEntries.count { e ->
            val catName = habits.firstOrNull { it.id == e.habitId }?.categoryId?.let { categories[it]?.name }
            e.status == EntryStatus.COMPLETED.name && catName == "Productivity"
        }
        val finCount = allEntries.count { e ->
            val catName = habits.firstOrNull { it.id == e.habitId }?.categoryId?.let { categories[it]?.name }
            e.status == EntryStatus.COMPLETED.name && catName == "Financial Discipline"
        }
        val hasComeback = stats.any { it.totalMissed > 0 && it.currentStreak >= 1 }

        val existingMap = db.gamificationDao().getUserAchievements().associateBy { it.achievementId }
        db.gamificationDao().getAchievements().forEach { ach ->
            val progress = when (ach.code) {
                "FIRST_STEP" -> totalCompleted
                "FIRST_PERFECT" -> if (isPerfectDay || existingMap[ach.id]?.unlockedAt != null) 1 else 0
                "STREAK_7", "STREAK_21", "STREAK_30", "STREAK_50", "STREAK_100", "STREAK_365" -> maxStreak
                "EARLY_BIRD" -> morningCount
                "FITNESS_FAN" -> fitnessCount
                "BOOK_LOVER" -> bookCount
                "PROD_MASTER" -> prodCount
                "FIN_DISC" -> finCount
                "CONSISTENCY_CHAMP" -> totalCompleted
                "COMEBACK_HERO" -> if (hasComeback) 1 else 0
                else -> 0
            }
            val alreadyUnlocked = existingMap[ach.id]?.unlockedAt
            val unlockedNow = if (alreadyUnlocked == null && progress >= ach.targetCount) System.currentTimeMillis() else alreadyUnlocked
            db.gamificationDao().upsertUserAchievement(
                UserAchievementEntity(ach.id, progress.coerceAtMost(ach.targetCount), unlockedNow)
            )
            if (alreadyUnlocked == null && unlockedNow != null) {
                db.gamificationDao().insertXpTransaction(
                    XpTransactionEntity(dedupeKey = "ACH_${ach.code}", source = "Badge: ${ach.title}", amount = ach.xpBonus, earnedDate = todayIso)
                )
            }
        }
        syncCachedXp()
    }

    suspend fun recordBackupHistory(format: String, destination: String, count: Int, success: Boolean) = withContext(Dispatchers.IO) {
        db.templateAndBackupDao().insertBackupHistory(
            BackupHistoryEntity(timestamp = System.currentTimeMillis(), format = format, destinationLabel = destination, itemCount = count, isSuccess = success)
        )
    }

    suspend fun resetAllAppData() = withContext(Dispatchers.IO) {
        db.clearAllTables()
        ensureSeeded()
    }
}
