package com.example.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entities.*
import com.example.data.preferences.AppPreferences
import com.example.di.AppContainer
import com.example.domain.calculator.HabitStats
import com.example.domain.calculator.InsightItem
import com.example.domain.calculator.StreakEngine
import com.example.domain.model.*
import com.example.notifications.NotificationHelper
import com.example.security.SecurityManager
import com.example.utils.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class DashboardHabitItem(
    val habit: HabitEntity,
    val category: HabitCategoryEntity?,
    val schedule: HabitScheduleEntity?,
    val entry: HabitEntryEntity?,
    val stats: HabitStats,
    val isPaused: Boolean
)

data class ApexUiState(
    val isLoading: Boolean = true,
    val prefs: AppPreferences = AppPreferences(),
    val profile: UserProfileEntity? = null,
    val todayIso: String = DateUtils.todayIso(),
    val selectedDate: String = DateUtils.todayIso(),
    val categories: List<HabitCategoryEntity> = emptyList(),
    val allHabits: List<HabitEntity> = emptyList(),
    val activeHabits: List<HabitEntity> = emptyList(),
    val archivedHabits: List<HabitEntity> = emptyList(),
    val schedulesMap: Map<Long, HabitScheduleEntity> = emptyMap(),
    val versionsMap: Map<Long, List<HabitScheduleVersionEntity>> = emptyMap(),
    val pausesMap: Map<Long, List<HabitPauseEntity>> = emptyMap(),
    val allEntries: List<HabitEntryEntity> = emptyList(),
    val statsMap: Map<Long, HabitStats> = emptyMap(),
    val dashboardItems: List<DashboardHabitItem> = emptyList(),
    val completedTodayCount: Int = 0,
    val pendingTodayCount: Int = 0,
    val skippedTodayCount: Int = 0,
    val completionRatioToday: Float = 0f,
    val insights: List<InsightItem> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val goalRefs: List<GoalHabitCrossRef> = emptyList(),
    val goalMilestones: List<GoalMilestoneEntity> = emptyList(),
    val challenges: List<ChallengeEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val userAchievements: List<UserAchievementEntity> = emptyList(),
    val totalXp: Int = 0,
    val levelInfo: LevelInfo = GamificationRules.levelForXp(0),
    val xpTransactions: List<XpTransactionEntity> = emptyList(),
    val journals: List<JournalEntryEntity> = emptyList(),
    val moods: List<MoodEntryEntity> = emptyList(),
    val quotes: List<MotivationalQuoteEntity> = emptyList(),
    val favoriteQuoteIds: Set<Long> = emptySet(),
    val affirmations: List<AffirmationEntity> = emptyList(),
    val templates: List<HabitTemplateEntity> = emptyList(),
    val backupHistory: List<BackupHistoryEntity> = emptyList(),
    val dailyQuote: MotivationalQuoteEntity? = null,
    val bestCurrentStreak: Int = 0,
    val bestEverStreak: Int = 0,
    val isUnlocked: Boolean = true,
    val timerDisplaySeconds: Long = 1500L,
    val timerPhaseLabel: String = "Focus",
    val celebrationNonce: Int = 0,
    val message: String? = null
)

class ApexHabitsViewModel(
    private val appContext: Context,
    private val container: AppContainer
) : ViewModel() {

    private val repo = container.repository
    private val prefsMgr = container.preferencesManager

    private val _selectedDate = MutableStateFlow(DateUtils.todayIso())
    private val _message = MutableStateFlow<String?>(null)
    private val _isUnlocked = MutableStateFlow(false)
    private val _timerDisplaySeconds = MutableStateFlow(1500L)
    private val _timerPhaseLabel = MutableStateFlow("Focus")
    private val _celebrationNonce = MutableStateFlow(0)
    private var lockCheckedOnce = false
    private var timerJob: Job? = null
    private var currentSessionToken: String = UUID.randomUUID().toString()

    private data class CoreBundle(
        val prefs: AppPreferences,
        val profile: UserProfileEntity?,
        val cats: List<HabitCategoryEntity>,
        val habits: List<HabitEntity>,
        val schedules: List<HabitScheduleEntity>,
        val versions: List<HabitScheduleVersionEntity>,
        val pauses: List<HabitPauseEntity>,
        val entries: List<HabitEntryEntity>
    )

    private data class FeatureBundle(
        val sessions: List<FocusSessionEntity>,
        val goals: List<GoalEntity>,
        val goalRefs: List<GoalHabitCrossRef>,
        val milestones: List<GoalMilestoneEntity>,
        val challenges: List<ChallengeEntity>,
        val achievements: List<AchievementEntity>,
        val userAch: List<UserAchievementEntity>,
        val xp: Int,
        val xpTx: List<XpTransactionEntity>
    )

    private data class ContentBundle(
        val journals: List<JournalEntryEntity>,
        val moods: List<MoodEntryEntity>,
        val quotes: List<MotivationalQuoteEntity>,
        val favQuotes: List<FavoriteQuoteEntity>,
        val affirmations: List<AffirmationEntity>,
        val templates: List<HabitTemplateEntity>,
        val backups: List<BackupHistoryEntity>
    )

    private val coreFlow = combine(
        prefsMgr.preferencesFlow,
        repo.userProfile,
        repo.categories,
        repo.allHabits,
        repo.schedules
    ) { prefs, profile, cats, habits, schedules ->
        arrayOf(prefs, profile, cats, habits, schedules)
    }.combine(
        combine(repo.scheduleVersions, repo.pauses, repo.entries) { v, p, e -> Triple(v, p, e) }
    ) { arr, (versions, pauses, entries) ->
        @Suppress("UNCHECKED_CAST")
        CoreBundle(
            prefs = arr[0] as AppPreferences,
            profile = arr[1] as UserProfileEntity?,
            cats = arr[2] as List<HabitCategoryEntity>,
            habits = arr[3] as List<HabitEntity>,
            schedules = arr[4] as List<HabitScheduleEntity>,
            versions = versions,
            pauses = pauses,
            entries = entries
        )
    }

    private val featureFlow = combine(
        repo.focusSessions,
        repo.goals,
        repo.goalHabitRefs,
        repo.goalMilestones,
        repo.challenges
    ) { sessions, goals, refs, milestones, challenges ->
        arrayOf(sessions, goals, refs, milestones, challenges)
    }.combine(
        combine(repo.achievements, repo.userAchievements, repo.totalXp, repo.xpTransactions) { a, ua, xp, tx ->
            arrayOf(a, ua, xp, tx)
        }
    ) { arr1, arr2 ->
        @Suppress("UNCHECKED_CAST")
        FeatureBundle(
            sessions = arr1[0] as List<FocusSessionEntity>,
            goals = arr1[1] as List<GoalEntity>,
            goalRefs = arr1[2] as List<GoalHabitCrossRef>,
            milestones = arr1[3] as List<GoalMilestoneEntity>,
            challenges = arr1[4] as List<ChallengeEntity>,
            achievements = arr2[0] as List<AchievementEntity>,
            userAch = arr2[1] as List<UserAchievementEntity>,
            xp = arr2[2] as Int,
            xpTx = arr2[3] as List<XpTransactionEntity>
        )
    }

    private val contentFlow = combine(
        repo.journals,
        repo.moods,
        repo.quotes,
        repo.favoriteQuotes,
        repo.affirmations
    ) { journals, moods, quotes, favs, affs ->
        arrayOf(journals, moods, quotes, favs, affs)
    }.combine(
        combine(repo.templates, repo.backupHistory) { t, b -> t to b }
    ) { arr, (templates, backups) ->
        @Suppress("UNCHECKED_CAST")
        ContentBundle(
            journals = arr[0] as List<JournalEntryEntity>,
            moods = arr[1] as List<MoodEntryEntity>,
            quotes = arr[2] as List<MotivationalQuoteEntity>,
            favQuotes = arr[3] as List<FavoriteQuoteEntity>,
            affirmations = arr[4] as List<AffirmationEntity>,
            templates = templates,
            backups = backups
        )
    }

    private data class UiInputBundle(
        val selectedDate: String,
        val msg: String?,
        val unlockedState: Boolean,
        val timerSec: Long,
        val timerPhase: String
    )

    val uiState: StateFlow<ApexUiState> = combine(
        coreFlow,
        featureFlow,
        contentFlow,
        combine(_selectedDate, _message, _isUnlocked, _timerDisplaySeconds, _timerPhaseLabel) { d, m, u, ts, tp ->
            UiInputBundle(d, m, u, ts, tp)
        },
        _celebrationNonce
    ) { core, feat, content, ui, celebNonce ->
        val selectedDate = ui.selectedDate
        val msg = ui.msg
        val unlockedState = ui.unlockedState
        val timerSec = ui.timerSec
        val timerPhase = ui.timerPhase

        val today = DateUtils.todayIso(core.prefs.dayRolloverHour)
        if (!lockCheckedOnce) {
            lockCheckedOnce = true
            _isUnlocked.value = !core.prefs.appLockEnabled
        }
        val effectiveUnlocked = if (!core.prefs.appLockEnabled) true else unlockedState

        val catMap = core.cats.associateBy { it.id }
        val schedMap = core.schedules.associateBy { it.habitId }
        val verMap = core.versions.groupBy { it.habitId }
        val pauseMap = core.pauses.groupBy { it.habitId }
        val entriesByHabit = core.entries.groupBy { it.habitId }
        val active = core.habits.filter { !it.isArchived }
        val archived = core.habits.filter { it.isArchived }

        val statsMap = active.associate { h ->
            h.id to StreakEngine.calculateStats(
                habit = h,
                schedule = schedMap[h.id],
                versions = verMap[h.id].orEmpty(),
                entries = entriesByHabit[h.id].orEmpty(),
                pauses = pauseMap[h.id].orEmpty(),
                todayIso = today,
                firstDayOfWeek = core.prefs.firstDayOfWeek
            )
        }

        val dayEntries = core.entries.filter { it.entryDate == selectedDate }.associateBy { it.habitId }
        val dashItems = active.mapNotNull { h ->
            val paused = StreakEngine.isPausedOn(pauseMap[h.id].orEmpty(), selectedDate)
            val scheduled = StreakEngine.isHabitScheduledOn(
                h, schedMap[h.id], verMap[h.id].orEmpty(), pauseMap[h.id].orEmpty(), selectedDate
            )
            if (!scheduled && !paused) return@mapNotNull null
            DashboardHabitItem(
                habit = h,
                category = h.categoryId?.let { catMap[it] },
                schedule = schedMap[h.id],
                entry = dayEntries[h.id],
                stats = statsMap[h.id] ?: HabitStats(h.id),
                isPaused = paused
            )
        }.sortedWith(compareBy({ TimeOfDay.entries.find { t -> t.name == it.habit.timeOfDay }?.sortRank ?: 5 }, { it.habit.sortOrder }))

        val schedOnly = dashItems.filter { !it.isPaused }
        val completed = schedOnly.count { it.entry?.status == EntryStatus.COMPLETED.name }
        val skipped = schedOnly.count { it.entry?.status == EntryStatus.SKIPPED.name }
        val pending = (schedOnly.size - completed - skipped).coerceAtLeast(0)
        val effectiveTotal = (schedOnly.size - skipped).coerceAtLeast(1)
        val ratio = if (schedOnly.isEmpty() || schedOnly.size == skipped) 0f else (completed.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 1f)

        val insights = StreakEngine.generateLocalInsights(
            habits = active,
            statsMap = statsMap,
            entries = core.entries,
            schedulesMap = schedMap,
            versionsMap = verMap,
            pausesMap = pauseMap,
            todayIso = today
        )

        val dailyQuote = if (content.quotes.isNotEmpty()) {
            val idx = (DateUtils.toEpochDay(today) % content.quotes.size).toInt().coerceAtLeast(0)
            content.quotes[idx]
        } else null

        ApexUiState(
            isLoading = false,
            prefs = core.prefs,
            profile = core.profile,
            todayIso = today,
            selectedDate = selectedDate,
            categories = core.cats,
            allHabits = core.habits,
            activeHabits = active,
            archivedHabits = archived,
            schedulesMap = schedMap,
            versionsMap = verMap,
            pausesMap = pauseMap,
            allEntries = core.entries,
            statsMap = statsMap,
            dashboardItems = dashItems,
            completedTodayCount = completed,
            pendingTodayCount = pending,
            skippedTodayCount = skipped,
            completionRatioToday = ratio,
            insights = insights,
            focusSessions = feat.sessions,
            goals = feat.goals,
            goalRefs = feat.goalRefs,
            goalMilestones = feat.milestones,
            challenges = feat.challenges,
            achievements = feat.achievements,
            userAchievements = feat.userAch,
            totalXp = feat.xp,
            levelInfo = GamificationRules.levelForXp(feat.xp),
            xpTransactions = feat.xpTx,
            journals = content.journals,
            moods = content.moods,
            quotes = content.quotes,
            favoriteQuoteIds = content.favQuotes.map { it.quoteId }.toSet(),
            affirmations = content.affirmations,
            templates = content.templates,
            backupHistory = content.backups,
            dailyQuote = dailyQuote,
            bestCurrentStreak = statsMap.values.maxOfOrNull { it.currentStreak } ?: 0,
            bestEverStreak = statsMap.values.maxOfOrNull { it.longestStreak } ?: 0,
            isUnlocked = effectiveUnlocked,
            timerDisplaySeconds = timerSec,
            timerPhaseLabel = timerPhase,
            celebrationNonce = celebNonce,
            message = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ApexUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            val prefs = prefsMgr.preferencesFlow.first()
            _selectedDate.value = DateUtils.todayIso(prefs.dayRolloverHour)
            _isUnlocked.value = !prefs.appLockEnabled
            if (prefs.timerRunning && !prefs.timerPaused) {
                startTimerTicker()
            } else {
                refreshTimerDisplay(prefs)
            }
        }
    }

    fun selectDate(iso: String) {
        _selectedDate.value = iso
    }

    fun consumeMessage() {
        _message.value = null
    }

    fun postMessage(text: String) {
        _message.value = text
    }

    // ---- Onboarding ----
    fun completeOnboarding(
        userName: String,
        wakeTime: String,
        bedTime: String,
        reminderTime: String,
        firstDayOfWeek: Int,
        starterTemplates: List<HabitTemplateEntity>
    ) = viewModelScope.launch {
        val today = DateUtils.todayIso()
        val existing = uiState.value.profile ?: UserProfileEntity(memberSince = today)
        repo.updateProfile(
            existing.copy(
                name = userName.ifBlank { "Champion" }.trim(),
                wakeUpTime = wakeTime,
                bedtime = bedTime,
                preferredReminderTime = reminderTime,
                firstDayOfWeek = firstDayOfWeek
            )
        )
        prefsMgr.setFirstDayOfWeek(firstDayOfWeek)
        starterTemplates.forEach { tpl ->
            repo.addHabitFromTemplate(tpl, today)
        }
        prefsMgr.setOnboardingCompleted(true)
        container.widgetUpdater.updateAll()
        if (starterTemplates.isNotEmpty()) {
            postMessage("Added ${starterTemplates.size} starter habits!")
        }
    }

    fun skipOnboarding() = viewModelScope.launch {
        prefsMgr.setOnboardingCompleted(true)
    }

    // ---- Habit Actions ----
    fun toggleHabit(habitId: Long, dateIso: String = uiState.value.selectedDate) = viewModelScope.launch {
        if (dateIso > uiState.value.todayIso) {
            postMessage("Future entries cannot be completed early.")
            return@launch
        }
        val wasAllDone = uiState.value.pendingTodayCount == 0
        val completedNow = repo.toggleHabitCompletion(habitId, dateIso, uiState.value.prefs.gamificationEnabled)
        container.widgetUpdater.updateAll()
        if (completedNow && !wasAllDone && dateIso == uiState.value.todayIso) {
            delay(150)
            val snap = uiState.value
            if (snap.dashboardItems.isNotEmpty() && snap.pendingTodayCount == 0 && snap.prefs.celebrationEnabled) {
                _celebrationNonce.value++
            }
        }
    }

    fun incrementHabit(habitId: Long, delta: Double, dateIso: String = uiState.value.selectedDate) = viewModelScope.launch {
        if (dateIso > uiState.value.todayIso) {
            postMessage("Future entries cannot be completed early.")
            return@launch
        }
        repo.incrementHabitValue(habitId, dateIso, delta, "MANUAL", uiState.value.prefs.gamificationEnabled)
        container.widgetUpdater.updateAll()
    }

    fun confirmLimit(habitId: Long, withinLimit: Boolean, dateIso: String = uiState.value.selectedDate) = viewModelScope.launch {
        if (dateIso > uiState.value.todayIso) return@launch
        repo.confirmLimitResult(habitId, dateIso, withinLimit)
        container.widgetUpdater.updateAll()
    }

    fun recordSetback(habitId: Long, dateIso: String = uiState.value.selectedDate, note: String = "") = viewModelScope.launch {
        repo.recordQuitSetback(habitId, dateIso, note)
        container.widgetUpdater.updateAll()
        postMessage("Setback logged. Reset, learn, and keep moving forward.")
    }

    fun skipHabit(habitId: Long, dateIso: String = uiState.value.selectedDate) = viewModelScope.launch {
        repo.skipHabit(habitId, dateIso)
        container.widgetUpdater.updateAll()
        postMessage("Marked as skipped — streak preserved.")
    }

    fun completeAllBinaryToday() = viewModelScope.launch {
        val date = uiState.value.selectedDate
        if (date > uiState.value.todayIso) {
            postMessage("Cannot complete future dates.")
            return@launch
        }
        val ids = uiState.value.dashboardItems
            .filter { !it.isPaused && it.habit.habitType == HabitType.YES_NO.name && it.entry?.status != EntryStatus.COMPLETED.name }
            .map { it.habit.id }
        repo.completeAllBinaryHabits(date, ids)
        container.widgetUpdater.updateAll()
        if (ids.isNotEmpty()) {
            _celebrationNonce.value++
            postMessage("Completed ${ids.size} habits!")
        }
    }

    fun setEntryManual(habitId: Long, dateIso: String, status: EntryStatus, value: Double, note: String) = viewModelScope.launch {
        if (dateIso > uiState.value.todayIso) return@launch
        repo.setEntryStatusManual(habitId, dateIso, status, value, note)
        container.widgetUpdater.updateAll()
        postMessage("Entry updated and stats recalculated.")
    }

    fun saveHabit(
        habit: HabitEntity,
        schedule: HabitScheduleEntity,
        reminders: List<HabitReminderEntity>,
        onSaved: (Long) -> Unit = {}
    ) = viewModelScope.launch {
        val id = repo.createOrUpdateHabit(habit, schedule, reminders, uiState.value.todayIso)
        reminders.forEachIndexed { idx, rem ->
            NotificationHelper.scheduleHabitReminder(appContext, rem.copy(id = id * 10 + idx + 1, habitId = id), habit.name)
        }
        container.widgetUpdater.updateAll()
        postMessage(if (habit.id == 0L) "Habit created!" else "Habit updated!")
        onSaved(id)
    }

    fun addFromTemplate(template: HabitTemplateEntity, onAdded: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = repo.addHabitFromTemplate(template, uiState.value.todayIso)
        container.widgetUpdater.updateAll()
        postMessage("Added \"${template.name}\"")
        onAdded(id)
    }

    fun duplicateHabit(habitId: Long) = viewModelScope.launch {
        repo.duplicateHabit(habitId, uiState.value.todayIso)
        container.widgetUpdater.updateAll()
        postMessage("Habit duplicated.")
    }

    fun reorderHabit(fromIndex: Int, toIndex: Int, currentList: List<HabitEntity>) = viewModelScope.launch {
        val mutable = currentList.toMutableList()
        if (fromIndex !in mutable.indices || toIndex !in mutable.indices) return@launch
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        repo.reorderHabits(mutable.map { it.id })
    }

    fun pauseHabit(habitId: Long, resumeDateIso: String?, reason: String) = viewModelScope.launch {
        repo.pauseHabit(habitId, uiState.value.todayIso, resumeDateIso, reason)
        container.widgetUpdater.updateAll()
        postMessage("Habit paused.")
    }

    fun resumeHabit(habitId: Long) = viewModelScope.launch {
        repo.resumeHabit(habitId, uiState.value.todayIso)
        container.widgetUpdater.updateAll()
        postMessage("Habit resumed.")
    }

    fun archiveHabit(habitId: Long, archive: Boolean) = viewModelScope.launch {
        repo.archiveHabit(habitId, archive)
        container.widgetUpdater.updateAll()
        postMessage(if (archive) "Habit archived." else "Habit restored.")
    }

    fun resetHabitProgress(habitId: Long) = viewModelScope.launch {
        repo.resetHabitProgress(habitId)
        container.widgetUpdater.updateAll()
        postMessage("Progress reset.")
    }

    fun deleteHabit(habitId: Long) = viewModelScope.launch {
        repo.deleteHabit(habitId)
        container.widgetUpdater.updateAll()
        postMessage("Habit deleted.")
    }

    fun addHabitNote(habitId: Long, dateIso: String, note: String) = viewModelScope.launch {
        repo.addHabitNote(habitId, dateIso, note)
        postMessage("Note saved.")
    }

    fun pinWidgetHabit(habitId: Long) = viewModelScope.launch {
        prefsMgr.setPinnedWidgetHabitId(habitId)
        container.widgetUpdater.updateAll()
        postMessage("Pinned to Single Habit widget.")
    }

    fun observeHabitDetail(habitId: Long) = repo.observeHabit(habitId)
    fun observeHabitEntries(habitId: Long) = repo.observeHabitEntries(habitId)
    fun observeHabitNotes(habitId: Long) = repo.observeHabitNotes(habitId)
    fun observeHabitReminders(habitId: Long) = repo.observeHabitReminders(habitId)
    fun observeHabitPauses(habitId: Long) = repo.observeHabitPauses(habitId)

    // ---- Categories ----
    fun saveCategory(name: String, icon: String, color: String) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        repo.saveCategory(HabitCategoryEntity(name = name.trim(), icon = icon, color = color, isCustom = true, sortOrder = uiState.value.categories.size))
        postMessage("Category saved.")
    }

    fun deleteCategory(cat: HabitCategoryEntity) = viewModelScope.launch {
        repo.deleteCategory(cat)
        postMessage("Category removed.")
    }

    // ---- Focus Timer ----
    fun configureTimer(mode: TimerMode, targetSeconds: Long, habitId: Long, habitName: String) = viewModelScope.launch {
        timerJob?.cancel()
        currentSessionToken = UUID.randomUUID().toString()
        prefsMgr.saveTimerState(false, false, mode.name, habitId, habitName, targetSeconds, 0L, 0L)
        _timerDisplaySeconds.value = if (mode == TimerMode.STOPWATCH) 0L else targetSeconds
        _timerPhaseLabel.value = if (mode == TimerMode.POMODORO) "Focus" else mode.label
        NotificationHelper.cancelTimerNotification(appContext)
    }

    fun startOrResumeTimer() = viewModelScope.launch {
        val p = prefsMgr.preferencesFlow.first()
        if (p.timerRunning && !p.timerPaused) return@launch
        val now = System.currentTimeMillis()
        prefsMgr.saveTimerState(true, false, p.timerMode, p.timerHabitId, p.timerHabitName, p.timerTargetSeconds, p.timerElapsedBeforeStartMs, now)
        startTimerTicker()
    }

    fun pauseTimer() = viewModelScope.launch {
        timerJob?.cancel()
        val p = prefsMgr.preferencesFlow.first()
        if (!p.timerRunning || p.timerPaused) return@launch
        val elapsed = p.timerElapsedBeforeStartMs + (System.currentTimeMillis() - p.timerStartedAtMs)
        prefsMgr.saveTimerState(true, true, p.timerMode, p.timerHabitId, p.timerHabitName, p.timerTargetSeconds, elapsed, 0L)
        NotificationHelper.updateTimerNotification(appContext, p.timerHabitName, DateUtils.formatDurationSeconds(_timerDisplaySeconds.value), false)
    }

    fun stopAndSaveTimer() = viewModelScope.launch {
        timerJob?.cancel()
        val p = prefsMgr.preferencesFlow.first()
        val totalMs = p.timerElapsedBeforeStartMs + if (p.timerRunning && !p.timerPaused && p.timerStartedAtMs > 0L) {
            System.currentTimeMillis() - p.timerStartedAtMs
        } else 0L
        val elapsedSec = (totalMs / 1000L).coerceAtLeast(0L)
        if (elapsedSec >= 10L) {
            repo.saveFocusSession(
                FocusSessionEntity(
                    habitId = p.timerHabitId.takeIf { it > 0L },
                    habitName = p.timerHabitName,
                    mode = p.timerMode,
                    sessionDate = uiState.value.todayIso,
                    durationSeconds = elapsedSec,
                    targetSeconds = p.timerTargetSeconds,
                    startedAt = System.currentTimeMillis() - totalMs,
                    endedAt = System.currentTimeMillis(),
                    completed = elapsedSec >= p.timerTargetSeconds || p.timerMode == TimerMode.STOPWATCH.name,
                    sessionToken = currentSessionToken
                )
            )
            postMessage("Saved ${DateUtils.formatDurationSeconds(elapsedSec)} focus session!")
        }
        currentSessionToken = UUID.randomUUID().toString()
        prefsMgr.saveTimerState(false, false, p.timerMode, p.timerHabitId, p.timerHabitName, p.timerTargetSeconds, 0L, 0L)
        _timerDisplaySeconds.value = if (p.timerMode == TimerMode.STOPWATCH.name) 0L else p.timerTargetSeconds
        NotificationHelper.cancelTimerNotification(appContext)
        container.widgetUpdater.updateAll()
    }

    private fun startTimerTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val p = prefsMgr.preferencesFlow.first()
                if (!p.timerRunning || p.timerPaused) break
                val elapsedSec = ((p.timerElapsedBeforeStartMs + (System.currentTimeMillis() - p.timerStartedAtMs)) / 1000L).coerceAtLeast(0L)
                if (p.timerMode == TimerMode.STOPWATCH.name) {
                    _timerDisplaySeconds.value = elapsedSec
                } else {
                    val rem = (p.timerTargetSeconds - elapsedSec).coerceAtLeast(0L)
                    _timerDisplaySeconds.value = rem
                    if (rem == 0L) {
                        stopAndSaveTimer()
                        NotificationHelper.showSummaryNotification(appContext, "Focus Complete!", "Great job finishing your ${p.timerHabitName} session.", 9002)
                        break
                    }
                }
                if (elapsedSec % 5L == 0L) {
                    NotificationHelper.updateTimerNotification(appContext, p.timerHabitName, DateUtils.formatDurationSeconds(_timerDisplaySeconds.value), true)
                }
                delay(500L)
            }
        }
    }

    private fun refreshTimerDisplay(p: AppPreferences) {
        val elapsedSec = p.timerElapsedBeforeStartMs / 1000L
        _timerDisplaySeconds.value = if (p.timerMode == TimerMode.STOPWATCH.name) elapsedSec else (p.timerTargetSeconds - elapsedSec).coerceAtLeast(0L)
    }

    // ---- Goals & Challenges ----
    fun saveGoal(goal: GoalEntity, linkedIds: List<Long>) = viewModelScope.launch {
        repo.saveGoal(goal, linkedIds)
        postMessage("Goal saved!")
    }

    fun deleteGoal(goal: GoalEntity) = viewModelScope.launch { repo.deleteGoal(goal) }
    fun addMilestone(goalId: Long, title: String) = viewModelScope.launch { repo.addMilestone(goalId, title) }
    fun toggleMilestone(m: GoalMilestoneEntity) = viewModelScope.launch { repo.toggleMilestone(m) }

    fun joinChallenge(ch: ChallengeEntity) = viewModelScope.launch {
        repo.joinChallenge(ch, uiState.value.todayIso)
        postMessage("Joined ${ch.title}!")
    }

    fun completeChallenge(ch: ChallengeEntity) = viewModelScope.launch {
        repo.completeChallenge(ch, uiState.value.todayIso)
        _celebrationNonce.value++
        postMessage("Challenge complete! +${ch.xpReward} XP")
    }

    fun createCustomChallenge(title: String, desc: String, days: Int, target: String, reward: String) = viewModelScope.launch {
        repo.createCustomChallenge(
            ChallengeEntity(
                title = title.trim(),
                description = desc.trim(),
                durationDays = days.coerceIn(1, 365),
                startDate = uiState.value.todayIso,
                isJoined = true,
                dailyTargetText = target.trim(),
                reward = reward.trim(),
                xpReward = 250
            )
        )
        postMessage("Custom challenge launched!")
    }

    // ---- Journal & Motivation ----
    fun saveJournal(entry: JournalEntryEntity) = viewModelScope.launch {
        repo.saveJournal(entry)
        postMessage("Reflection saved privately.")
    }

    fun toggleFavoriteQuote(quoteId: Long, isFav: Boolean) = viewModelScope.launch {
        repo.toggleFavoriteQuote(quoteId, isFav)
    }

    fun addAffirmation(text: String, category: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch
        repo.addAffirmation(text, category)
        postMessage("Affirmation added.")
    }

    fun toggleFavoriteAffirmation(item: AffirmationEntity) = viewModelScope.launch {
        repo.toggleFavoriteAffirmation(item)
    }

    fun deleteAffirmation(item: AffirmationEntity) = viewModelScope.launch {
        repo.deleteAffirmation(item)
    }

    fun saveWhyAndVision(why: String, vision: String) = viewModelScope.launch {
        val p = uiState.value.profile ?: UserProfileEntity(memberSince = uiState.value.todayIso)
        repo.updateProfile(p.copy(whyIStarted = why, personalVision = vision))
        postMessage("Vision updated.")
    }

    // ---- Profile & Settings ----
    fun updateProfile(name: String, bio: String, emoji: String, wake: String, bed: String) = viewModelScope.launch {
        val p = uiState.value.profile ?: UserProfileEntity(memberSince = uiState.value.todayIso)
        repo.updateProfile(p.copy(name = name.ifBlank { "Champion" }.trim(), bio = bio.trim(), avatarEmoji = emoji, wakeUpTime = wake, bedtime = bed))
        postMessage("Profile saved.")
    }

    fun setThemeMode(mode: String) = viewModelScope.launch { prefsMgr.setThemeMode(mode) }
    fun setAccent(accent: String) = viewModelScope.launch { prefsMgr.setAccentColor(accent) }
    fun setFontScale(scale: Float) = viewModelScope.launch { prefsMgr.setFontScale(scale) }
    fun setLanguage(code: String) = viewModelScope.launch { prefsMgr.setLanguage(code) }
    fun setFirstDayOfWeek(day: Int) = viewModelScope.launch { prefsMgr.setFirstDayOfWeek(day) }
    fun setRolloverHour(hour: Int) = viewModelScope.launch {
        prefsMgr.setDayRolloverHour(hour)
        _selectedDate.value = DateUtils.todayIso(hour)
    }
    fun setUse24Hour(use: Boolean) = viewModelScope.launch { prefsMgr.setUse24Hour(use) }
    fun setHaptics(enabled: Boolean) = viewModelScope.launch { prefsMgr.setHaptics(enabled) }
    fun setAnimations(enabled: Boolean) = viewModelScope.launch { prefsMgr.setAnimations(enabled) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { prefsMgr.setReducedMotion(enabled) }
    fun setCelebration(enabled: Boolean) = viewModelScope.launch { prefsMgr.setCelebration(enabled) }
    fun setGamification(enabled: Boolean) = viewModelScope.launch { prefsMgr.setGamification(enabled) }
    fun setMorningSummary(enabled: Boolean, time: String? = null) = viewModelScope.launch { prefsMgr.setMorningSummary(enabled, time) }
    fun setEveningSummary(enabled: Boolean, time: String? = null) = viewModelScope.launch { prefsMgr.setEveningSummary(enabled, time) }
    fun setQuietHours(enabled: Boolean, start: Int? = null, end: Int? = null) = viewModelScope.launch { prefsMgr.setQuietHours(enabled, start, end) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { prefsMgr.setSoundEnabled(enabled) }
    fun setVibrationEnabled(enabled: Boolean) = viewModelScope.launch { prefsMgr.setVibrationEnabled(enabled) }
    fun setScreenshotProtection(enabled: Boolean) = viewModelScope.launch { prefsMgr.setScreenshotProtection(enabled) }
    fun setAutoBackup(enabled: Boolean) = viewModelScope.launch { prefsMgr.setAutoBackup(enabled) }
    fun setBiometric(enabled: Boolean) = viewModelScope.launch { prefsMgr.setBiometric(enabled) }

    fun configurePinLock(enabled: Boolean, pin: String = "") = viewModelScope.launch {
        if (!enabled) {
            prefsMgr.setPin(false, "", "")
            _isUnlocked.value = true
            postMessage("PIN lock disabled.")
        } else if (pin.length >= 4) {
            val (hash, salt) = SecurityManager.hashPin(pin)
            prefsMgr.setPin(true, hash, salt)
            _isUnlocked.value = true
            postMessage("PIN lock enabled securely.")
        }
    }

    fun tryUnlockWithPin(pin: String): Boolean {
        val p = uiState.value.prefs
        val ok = SecurityManager.verifyPin(pin, p.pinHash, p.pinSalt)
        if (ok) _isUnlocked.value = true
        return ok
    }

    fun unlockViaBiometric() {
        _isUnlocked.value = true
    }

    fun testNotification() {
        NotificationHelper.showSummaryNotification(
            appContext,
            "Apex Habits Reminder",
            "Notifications are working! Keep your streak alive today.",
            7777
        )
    }

    // ---- Backup & Export ----
    fun exportJsonToUri(uri: Uri, password: String? = null) = viewModelScope.launch {
        runCatching {
            val payload = container.backupManager.exportJson(password)
            appContext.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val now = System.currentTimeMillis()
            prefsMgr.setLastBackupTimestamp(now)
            repo.recordBackupHistory(if (password.isNullOrBlank()) "JSON" else "JSON_ENCRYPTED", "Saved via Files", uiState.value.allHabits.size, true)
            postMessage(if (password.isNullOrBlank()) "JSON backup saved!" else "Encrypted backup saved!")
        }.onFailure { postMessage("Backup failed: ${it.message}") }
    }

    fun restoreFromUri(uri: Uri, password: String? = null, replaceExisting: Boolean) = viewModelScope.launch {
        runCatching {
            val raw = appContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Could not read file")
            val res = container.backupManager.restoreFromJson(raw, password, replaceExisting)
            container.widgetUpdater.updateAll()
            postMessage("Restored ${res.habitsRestored} habits, ${res.entriesRestored} entries, ${res.journalsRestored} notes!")
        }.onFailure { postMessage("Restore failed: ${it.message}") }
    }

    fun shareCsvExport() = viewModelScope.launch {
        runCatching {
            val csv = container.backupManager.exportCsv()
            val file = container.backupManager.writeTempExport("apex_habits_history_${uiState.value.todayIso}.csv", csv)
            repo.recordBackupHistory("CSV", file.name, uiState.value.allEntries.size, true)
            shareFile(file, "text/csv", "Export Apex Habits CSV")
        }.onFailure { postMessage("CSV export failed: ${it.message}") }
    }

    fun sharePdfReport(isYearly: Boolean) = viewModelScope.launch {
        runCatching {
            val file = container.backupManager.generatePdfReport(isYearly)
            repo.recordBackupHistory("PDF", file.name, uiState.value.activeHabits.size, true)
            shareFile(file, "application/pdf", "Share Apex Habits PDF Report")
        }.onFailure { postMessage("PDF report failed: ${it.message}") }
    }

    fun shareText(text: String, title: String = "Share from Apex Habits") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    private fun shareFile(file: java.io.File, mime: String, title: String) {
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun resetEntireApp() = viewModelScope.launch {
        repo.resetAllAppData()
        prefsMgr.clearAll()
        container.widgetUpdater.updateAll()
        postMessage("Application reset complete.")
    }

    class Factory(private val context: Context, private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ApexHabitsViewModel(context.applicationContext, container) as T
        }
    }
}
