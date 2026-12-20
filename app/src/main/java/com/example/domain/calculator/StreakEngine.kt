package com.example.domain.calculator

import com.example.data.local.entities.*
import com.example.domain.model.EntryStatus
import com.example.domain.model.HabitType
import com.example.domain.model.RecurrenceType
import com.example.utils.DateUtils
import kotlin.math.roundToInt

data class HabitStats(
    val habitId: Long,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalCompleted: Int = 0,
    val totalMissed: Int = 0,
    val totalSkipped: Int = 0,
    val totalPausedDays: Int = 0,
    val completionRate: Float = 0f,
    val weeklyConsistency: Float = 0f,
    val monthlyConsistency: Float = 0f,
    val totalAccumulatedProgress: Double = 0.0,
    val averageDailyProgress: Double = 0.0,
    val elapsedQuitDays: Int = 0,
    val totalSetbacks: Int = 0,
    val estimatedMoneySaved: Double = 0.0
)

data class DayStatusSummary(
    val date: String,
    val scheduledCount: Int,
    val completedCount: Int,
    val partialCount: Int,
    val skippedCount: Int,
    val missedCount: Int,
    val ratio: Float
)

data class InsightItem(
    val title: String,
    val body: String,
    val accentHex: String
)

object StreakEngine {

    fun parseCsvInts(csv: String): Set<Int> {
        if (csv.isBlank()) return emptySet()
        return csv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun isPausedOn(pauses: List<HabitPauseEntity>, dateIso: String): Boolean {
        return pauses.any { p ->
            dateIso >= p.startDate && (p.endDate == null || dateIso <= p.endDate)
        }
    }

    fun scheduleSnapshotForDate(
        habit: HabitEntity,
        currentSchedule: HabitScheduleEntity?,
        versions: List<HabitScheduleVersionEntity>,
        dateIso: String
    ): HabitScheduleEntity? {
        val matchingVersion = versions
            .sortedByDescending { it.effectiveFrom }
            .firstOrNull { v ->
                dateIso >= v.effectiveFrom && (v.effectiveTo == null || dateIso <= v.effectiveTo)
            }
        return if (matchingVersion != null) {
            HabitScheduleEntity(
                habitId = habit.id,
                recurrenceType = matchingVersion.recurrenceType,
                weekdaysCsv = matchingVersion.weekdaysCsv,
                intervalDays = matchingVersion.intervalDays,
                targetPerPeriod = matchingVersion.targetPerPeriod,
                monthDaysCsv = matchingVersion.monthDaysCsv
            )
        } else {
            currentSchedule
        }
    }

    fun isHabitScheduledOn(
        habit: HabitEntity,
        schedule: HabitScheduleEntity?,
        versions: List<HabitScheduleVersionEntity>,
        pauses: List<HabitPauseEntity>,
        dateIso: String
    ): Boolean {
        if (!habit.isActive) return false
        if (dateIso < habit.startDate) return false
        if (habit.endDate != null && dateIso > habit.endDate) return false
        if (isPausedOn(pauses, dateIso)) return false

        val eff = scheduleSnapshotForDate(habit, schedule, versions, dateIso) ?: return true
        val type = runCatching { RecurrenceType.valueOf(eff.recurrenceType) }.getOrDefault(RecurrenceType.DAILY)
        val dow = DateUtils.dayOfWeekIso(dateIso) // 1=Mon..7=Sun

        return when (type) {
            RecurrenceType.DAILY -> true
            RecurrenceType.SELECTED_WEEKDAYS -> parseCsvInts(eff.weekdaysCsv).contains(dow)
            RecurrenceType.WEEKDAYS_ONLY -> dow in 1..5
            RecurrenceType.WEEKENDS_ONLY -> dow == 6 || dow == 7
            RecurrenceType.ALTERNATE_DAYS -> {
                val diff = DateUtils.daysBetween(habit.startDate, dateIso)
                diff >= 0 && diff % 2 == 0
            }
            RecurrenceType.EVERY_X_DAYS -> {
                val step = eff.intervalDays.coerceAtLeast(1)
                val diff = DateUtils.daysBetween(habit.startDate, dateIso)
                diff >= 0 && diff % step == 0
            }
            RecurrenceType.TIMES_PER_WEEK -> true // Eligible every day of the week until weekly target met
            RecurrenceType.TIMES_PER_MONTH -> true
            RecurrenceType.MONTHLY_DATES -> parseCsvInts(eff.monthDaysCsv).contains(DateUtils.dayOfMonth(dateIso))
            RecurrenceType.CUSTOM_RANGE -> {
                val s = eff.customStartDate ?: habit.startDate
                val e = eff.customEndDate ?: habit.endDate ?: "9999-12-31"
                dateIso >= s && dateIso <= e
            }
        }
    }

    fun isEntryCompleted(habitType: HabitType, status: String, currentValue: Double, targetValue: Double): Boolean {
        if (status == EntryStatus.COMPLETED.name) return true
        if (status == EntryStatus.SKIPPED.name || status == EntryStatus.PAUSED.name) return false
        return when (habitType) {
            HabitType.YES_NO, HabitType.QUIT -> status == EntryStatus.COMPLETED.name
            HabitType.NUMERIC, HabitType.DURATION -> targetValue > 0 && currentValue >= targetValue
            HabitType.LIMIT -> status == EntryStatus.COMPLETED.name
        }
    }

    fun calculateStats(
        habit: HabitEntity,
        schedule: HabitScheduleEntity?,
        versions: List<HabitScheduleVersionEntity>,
        entries: List<HabitEntryEntity>,
        pauses: List<HabitPauseEntity>,
        todayIso: String,
        firstDayOfWeek: Int = 1
    ): HabitStats {
        val type = runCatching { HabitType.valueOf(habit.habitType) }.getOrDefault(HabitType.YES_NO)
        val recType = schedule?.let { runCatching { RecurrenceType.valueOf(it.recurrenceType) }.getOrDefault(RecurrenceType.DAILY) }
            ?: RecurrenceType.DAILY

        val entryByDate = entries.groupBy { it.entryDate }
            .mapValues { (_, list) ->
                // Primary occurrence or aggregated value
                list.maxByOrNull { it.currentValue } ?: list.first()
            }

        val startDate = if (habit.startDate <= todayIso) habit.startDate else todayIso
        val endDate = if (habit.endDate != null && habit.endDate < todayIso) habit.endDate else todayIso
        val allDates = DateUtils.datesInRange(startDate, endDate)

        var totalCompleted = 0
        var totalMissed = 0
        var totalSkipped = 0
        var totalPaused = 0
        var totalAccumulated = 0.0
        var totalSetbacks = 0

        for (e in entries) {
            if (e.entryDate <= todayIso) {
                totalAccumulated += e.currentValue
                totalSetbacks += e.setbackCount
            }
        }

        // Special handling for weekly / monthly frequency goals
        if (recType == RecurrenceType.TIMES_PER_WEEK || recType == RecurrenceType.TIMES_PER_MONTH) {
            val targetPerPeriod = (schedule?.targetPerPeriod ?: 3).coerceAtLeast(1)
            val periodBuckets = mutableMapOf<String, MutableList<String>>()
            for (d in allDates) {
                if (isPausedOn(pauses, d)) {
                    totalPaused++
                    continue
                }
                val e = entryByDate[d]
                val done = e != null && isEntryCompleted(type, e.status, e.currentValue, e.targetSnapshot)
                if (done) totalCompleted++
                else if (e?.status == EntryStatus.SKIPPED.name) totalSkipped++
                val key = if (recType == RecurrenceType.TIMES_PER_WEEK) DateUtils.weekKey(d, firstDayOfWeek) else DateUtils.monthKey(d)
                periodBuckets.getOrPut(key) { mutableListOf() }.add(d)
            }

            val currentKey = if (recType == RecurrenceType.TIMES_PER_WEEK) DateUtils.weekKey(todayIso, firstDayOfWeek) else DateUtils.monthKey(todayIso)
            val orderedKeys = periodBuckets.keys.sorted()
            var longest = 0
            var running = 0
            for (k in orderedKeys) {
                val days = periodBuckets[k] ?: continue
                val doneCount = days.count { d ->
                    val e = entryByDate[d]
                    e != null && isEntryCompleted(type, e.status, e.currentValue, e.targetSnapshot)
                }
                if (doneCount >= targetPerPeriod) {
                    running++
                    if (running > longest) longest = running
                } else if (k != currentKey) {
                    running = 0
                    totalMissed += (targetPerPeriod - doneCount).coerceAtLeast(0)
                }
            }
            val denom = (totalCompleted + totalMissed).coerceAtLeast(1)
            val rate = (totalCompleted.toFloat() / denom.toFloat()).coerceIn(0f, 1f)
            return HabitStats(
                habitId = habit.id,
                currentStreak = running,
                longestStreak = longest,
                totalCompleted = totalCompleted,
                totalMissed = totalMissed,
                totalSkipped = totalSkipped,
                totalPausedDays = totalPaused,
                completionRate = if (totalCompleted == 0 && totalMissed == 0) 0f else rate,
                weeklyConsistency = consistencyInLastDays(habit, schedule, versions, entryByDate, pauses, todayIso, 7),
                monthlyConsistency = consistencyInLastDays(habit, schedule, versions, entryByDate, pauses, todayIso, 30),
                totalAccumulatedProgress = totalAccumulated,
                averageDailyProgress = if (allDates.isNotEmpty()) totalAccumulated / allDates.size else 0.0,
                elapsedQuitDays = if (type == HabitType.QUIT) totalCompleted else 0,
                totalSetbacks = totalSetbacks,
                estimatedMoneySaved = if (type == HabitType.QUIT) totalCompleted * habit.costPerDaySaved else 0.0
            )
        }

        // Day-by-day streak calculation
        var runningStreak = 0
        var longestStreak = 0

        for (d in allDates) {
            if (isPausedOn(pauses, d)) {
                totalPaused++
                continue
            }
            if (!isHabitScheduledOn(habit, schedule, versions, pauses, d)) {
                continue
            }
            val entry = entryByDate[d]
            val completed = entry != null && isEntryCompleted(type, entry.status, entry.currentValue, entry.targetSnapshot)
            val skipped = entry?.status == EntryStatus.SKIPPED.name

            when {
                completed -> {
                    totalCompleted++
                    runningStreak++
                    if (runningStreak > longestStreak) longestStreak = runningStreak
                }
                skipped -> {
                    totalSkipped++
                    // Skipped days neither increment nor break streak
                }
                d == todayIso -> {
                    // Open day today does NOT break streak
                }
                else -> {
                    totalMissed++
                    runningStreak = 0
                }
            }
        }

        val currentStreak = runningStreak
        val eligibleDenom = totalCompleted + totalMissed
        val completionRate = if (eligibleDenom > 0) (totalCompleted.toFloat() / eligibleDenom.toFloat()).coerceIn(0f, 1f) else 0f

        return HabitStats(
            habitId = habit.id,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalCompleted = totalCompleted,
            totalMissed = totalMissed,
            totalSkipped = totalSkipped,
            totalPausedDays = totalPaused,
            completionRate = completionRate,
            weeklyConsistency = consistencyInLastDays(habit, schedule, versions, entryByDate, pauses, todayIso, 7),
            monthlyConsistency = consistencyInLastDays(habit, schedule, versions, entryByDate, pauses, todayIso, 30),
            totalAccumulatedProgress = totalAccumulated,
            averageDailyProgress = if (allDates.isNotEmpty()) totalAccumulated / allDates.size else 0.0,
            elapsedQuitDays = if (type == HabitType.QUIT) totalCompleted else 0,
            totalSetbacks = totalSetbacks,
            estimatedMoneySaved = if (type == HabitType.QUIT) totalCompleted * habit.costPerDaySaved else 0.0
        )
    }

    private fun consistencyInLastDays(
        habit: HabitEntity,
        schedule: HabitScheduleEntity?,
        versions: List<HabitScheduleVersionEntity>,
        entryByDate: Map<String, HabitEntryEntity>,
        pauses: List<HabitPauseEntity>,
        todayIso: String,
        days: Int
    ): Float {
        val type = runCatching { HabitType.valueOf(habit.habitType) }.getOrDefault(HabitType.YES_NO)
        val start = DateUtils.addDays(todayIso, -(days - 1))
        val dates = DateUtils.datesInRange(start, todayIso)
        var completed = 0
        var eligible = 0
        for (d in dates) {
            if (!isHabitScheduledOn(habit, schedule, versions, pauses, d)) continue
            val e = entryByDate[d]
            if (e?.status == EntryStatus.SKIPPED.name) continue
            val done = e != null && isEntryCompleted(type, e.status, e.currentValue, e.targetSnapshot)
            if (done) {
                completed++
                eligible++
            } else if (d < todayIso) {
                eligible++
            } else if (d == todayIso && e != null && e.currentValue > 0) {
                eligible++
            }
        }
        return if (eligible > 0) (completed.toFloat() / eligible.toFloat()).coerceIn(0f, 1f) else 0f
    }

    fun generateLocalInsights(
        habits: List<HabitEntity>,
        statsMap: Map<Long, HabitStats>,
        entries: List<HabitEntryEntity>,
        schedulesMap: Map<Long, HabitScheduleEntity>,
        versionsMap: Map<Long, List<HabitScheduleVersionEntity>>,
        pausesMap: Map<Long, List<HabitPauseEntity>>,
        todayIso: String
    ): List<InsightItem> {
        val insights = mutableListOf<InsightItem>()
        if (habits.isEmpty() || entries.isEmpty()) return insights

        // 1. This week vs last week comparison
        val thisWeekStart = DateUtils.addDays(todayIso, -6)
        val prevWeekStart = DateUtils.addDays(todayIso, -13)
        val prevWeekEnd = DateUtils.addDays(todayIso, -7)

        val thisWeekRate = rangeCompletionRate(habits, entries, schedulesMap, versionsMap, pausesMap, thisWeekStart, todayIso)
        val prevWeekRate = rangeCompletionRate(habits, entries, schedulesMap, versionsMap, pausesMap, prevWeekStart, prevWeekEnd)

        if (thisWeekRate != null) {
            val pct = (thisWeekRate * 100).roundToInt()
            insights.add(
                InsightItem(
                    title = "Weekly Consistency",
                    body = "You completed $pct% of your scheduled habits over the last 7 days.",
                    accentHex = if (pct >= 75) "#22C55E" else if (pct >= 50) "#2563EB" else "#F59E0B"
                )
            )
            if (prevWeekRate != null) {
                val diff = pct - (prevWeekRate * 100).roundToInt()
                if (diff != 0) {
                    insights.add(
                        InsightItem(
                            title = if (diff > 0) "Momentum Up" else "Room to Rebound",
                            body = if (diff > 0)
                                "Your consistency improved by +$diff percentage points compared with the prior week."
                            else
                                "Your consistency dipped by ${-diff} percentage points compared with last week. Focus on one small win tomorrow.",
                            accentHex = if (diff > 0) "#22C55E" else "#F59E0B"
                        )
                    )
                }
            }
        }

        // 2. Most productive day of week
        val dayCompleted = IntArray(8)
        val dayNames = listOf("", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        entries.filter { it.status == EntryStatus.COMPLETED.name && it.entryDate <= todayIso }.forEach {
            dayCompleted[DateUtils.dayOfWeekIso(it.entryDate)]++
        }
        val bestDayIdx = (1..7).maxByOrNull { dayCompleted[it] } ?: 0
        if (bestDayIdx > 0 && dayCompleted[bestDayIdx] >= 2) {
            insights.add(
                InsightItem(
                    title = "Strongest Day",
                    body = "${dayNames[bestDayIdx]} is your most productive day with ${dayCompleted[bestDayIdx]} completions.",
                    accentHex = "#7C3AED"
                )
            )
        }

        // 3. Morning vs Evening consistency
        val morningIds = habits.filter { it.timeOfDay == "EARLY_MORNING" || it.timeOfDay == "MORNING" }.map { it.id }
        val eveningIds = habits.filter { it.timeOfDay == "EVENING" || it.timeOfDay == "NIGHT" }.map { it.id }
        val morningAvg = morningIds.mapNotNull { statsMap[it]?.monthlyConsistency }.takeIf { it.isNotEmpty() }?.average()
        val eveningAvg = eveningIds.mapNotNull { statsMap[it]?.monthlyConsistency }.takeIf { it.isNotEmpty() }?.average()
        if (morningAvg != null && eveningAvg != null && (morningAvg + eveningAvg) > 0.05) {
            val mPct = (morningAvg * 100).roundToInt()
            val ePct = (eveningAvg * 100).roundToInt()
            if (mPct - ePct >= 15) {
                insights.add(
                    InsightItem(
                        title = "Evening Routine Gap",
                        body = "Morning habits average $mPct% while evening habits sit at $ePct%. Consider shifting one evening habit earlier.",
                        accentHex = "#F59E0B"
                    )
                )
            } else if (ePct - mPct >= 15) {
                insights.add(
                    InsightItem(
                        title = "Strong Closer",
                        body = "You finish strong! Evening habits average $ePct% compared with $mPct% in the morning.",
                        accentHex = "#06B6D4"
                    )
                )
            }
        }

        // 4. Personal record proximity
        habits.forEach { h ->
            val st = statsMap[h.id] ?: return@forEach
            val gap = st.longestStreak - st.currentStreak
            if (st.currentStreak >= 2 && gap in 1..4) {
                insights.add(
                    InsightItem(
                        title = "Record Within Reach",
                        body = "You are $gap successful ${if (gap == 1) "day" else "days"} away from beating your best streak on \"${h.name}\".",
                        accentHex = "#22C55E"
                    )
                )
                return@forEach
            }
        }

        return insights.take(6)
    }

    private fun rangeCompletionRate(
        habits: List<HabitEntity>,
        entries: List<HabitEntryEntity>,
        schedulesMap: Map<Long, HabitScheduleEntity>,
        versionsMap: Map<Long, List<HabitScheduleVersionEntity>>,
        pausesMap: Map<Long, List<HabitPauseEntity>>,
        startIso: String,
        endIso: String
    ): Float? {
        val dates = DateUtils.datesInRange(startIso, endIso)
        val entryMap = entries.associateBy { "${it.habitId}_${it.entryDate}" }
        var scheduled = 0
        var completed = 0
        for (d in dates) {
            for (h in habits) {
                if (!isHabitScheduledOn(h, schedulesMap[h.id], versionsMap[h.id].orEmpty(), pausesMap[h.id].orEmpty(), d)) continue
                val e = entryMap["${h.id}_$d"]
                if (e?.status == EntryStatus.SKIPPED.name) continue
                scheduled++
                val type = runCatching { HabitType.valueOf(h.habitType) }.getOrDefault(HabitType.YES_NO)
                if (e != null && isEntryCompleted(type, e.status, e.currentValue, e.targetSnapshot)) {
                    completed++
                }
            }
        }
        return if (scheduled > 0) completed.toFloat() / scheduled.toFloat() else null
    }
}
