package com.example.domain.model

enum class HabitType(val label: String, val shortLabel: String) {
    YES_NO("Yes / No", "Check"),
    NUMERIC("Numeric Target", "Count"),
    DURATION("Duration / Timer", "Timer"),
    QUIT("Quit Bad Habit", "Quit"),
    LIMIT("Limit Based", "Limit")
}

enum class TimeOfDay(val label: String, val sortRank: Int) {
    EARLY_MORNING("Early Morning", 0),
    MORNING("Morning Routine", 1),
    AFTERNOON("Afternoon Routine", 2),
    EVENING("Evening Routine", 3),
    NIGHT("Night Routine", 4),
    ANYTIME("Anytime", 5)
}

enum class EntryStatus(val label: String) {
    PENDING("Pending"),
    PARTIAL("Partial"),
    COMPLETED("Completed"),
    SKIPPED("Skipped"),
    MISSED("Missed"),
    PAUSED("Paused")
}

enum class RecurrenceType(val label: String) {
    DAILY("Every Day"),
    SELECTED_WEEKDAYS("Selected Weekdays"),
    WEEKDAYS_ONLY("Weekdays Only"),
    WEEKENDS_ONLY("Weekends Only"),
    ALTERNATE_DAYS("Every Alternate Day"),
    EVERY_X_DAYS("Every X Days"),
    TIMES_PER_WEEK("X Times Per Week"),
    TIMES_PER_MONTH("X Times Per Month"),
    MONTHLY_DATES("Specific Dates of Month"),
    CUSTOM_RANGE("Custom Date Range")
}

enum class Priority(val label: String, val rank: Int) {
    HIGH("High", 0),
    MEDIUM("Medium", 1),
    LOW("Low", 2)
}

enum class GoalType(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    QUARTERLY("Quarterly"),
    YEARLY("Yearly"),
    CUSTOM("Custom Deadline")
}

enum class MoodType(val label: String, val emoji: String, val score: Int, val colorHex: String) {
    EXCELLENT("Excellent", "😄", 5, "#22C55E"),
    HAPPY("Happy", "😊", 4, "#06B6D4"),
    NEUTRAL("Neutral", "😐", 3, "#94A3B8"),
    TIRED("Tired", "😴", 2, "#F59E0B"),
    FRUSTRATED("Frustrated", "😤", 2, "#F97316"),
    SAD("Sad", "😔", 1, "#EF4444")
}

enum class TimerMode(val label: String) {
    COUNTDOWN("Countdown"),
    STOPWATCH("Stopwatch"),
    POMODORO("Pomodoro")
}

enum class DateRangeFilter(val label: String) {
    TODAY("Today"),
    LAST_7("7 Days"),
    LAST_30("30 Days"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    PREV_MONTH("Prev Month"),
    LAST_90("90 Days"),
    THIS_YEAR("This Year"),
    ALL_TIME("All Time")
}

data class LevelInfo(
    val level: Int,
    val title: String,
    val minXp: Int,
    val nextXp: Int
)

object GamificationRules {
    const val XP_HABIT_COMPLETE = 10
    const val XP_PERFECT_DAY = 50
    const val XP_STREAK_7 = 100
    const val XP_STREAK_30 = 500
    const val XP_CHALLENGE_COMPLETE = 250

    private val levelThresholds = listOf(
        0 to "Beginner",
        100 to "Explorer",
        300 to "Consistent",
        600 to "Dedicated",
        1000 to "Achiever",
        1600 to "Professional",
        2400 to "Master",
        3500 to "Champion",
        5000 to "Elite",
        7000 to "Legend"
    )

    fun levelForXp(xp: Int): LevelInfo {
        var idx = 0
        for (i in levelThresholds.indices) {
            if (xp >= levelThresholds[i].first) idx = i
        }
        val minXp = levelThresholds[idx].first
        val nextXp = levelThresholds.getOrNull(idx + 1)?.first ?: (minXp + 2000)
        return LevelInfo(
            level = idx + 1,
            title = levelThresholds[idx].second,
            minXp = minXp,
            nextXp = nextXp
        )
    }
}
