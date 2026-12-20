package com.example

import com.example.data.local.entities.*
import com.example.domain.calculator.StreakEngine
import com.example.domain.model.EntryStatus
import com.example.domain.model.GamificationRules
import com.example.utils.DateUtils
import org.junit.Assert.*
import org.junit.Test

class StreakEngineTest {

    @Test
    fun leapYearAndDateMathAreAccurate() {
        assertTrue(DateUtils.isLeapYear(2024))
        assertFalse(DateUtils.isLeapYear(2026))
        assertEquals(29, DateUtils.daysInMonth(2024, 2))
        assertEquals(28, DateUtils.daysInMonth(2026, 2))
        assertEquals("2024-02-29", DateUtils.addDays("2024-02-28", 1))
        assertEquals("2024-03-01", DateUtils.addDays("2024-02-29", 1))
        assertEquals(1, DateUtils.dayOfWeekIso("2026-12-21")) // Monday
    }

    @Test
    fun dailyHabitStreakIgnoresOpenToday() {
        val h = HabitEntity(id = 1, name = "Read", startDate = "2026-12-01")
        val entries = listOf(
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-01", status = EntryStatus.COMPLETED.name, currentValue = 1.0),
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-02", status = EntryStatus.COMPLETED.name, currentValue = 1.0),
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-03", status = EntryStatus.COMPLETED.name, currentValue = 1.0)
        )
        val stats = StreakEngine.calculateStats(h, null, emptyList(), entries, emptyList(), "2026-12-04")
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.longestStreak)
        assertEquals(0, stats.totalMissed)
    }

    @Test
    fun skippedDaysPreserveStreakWithoutIncrementing() {
        val h = HabitEntity(id = 1, name = "Meditate", startDate = "2026-12-01")
        val entries = listOf(
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-01", status = EntryStatus.COMPLETED.name, currentValue = 1.0),
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-02", status = EntryStatus.SKIPPED.name, currentValue = 0.0),
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-03", status = EntryStatus.COMPLETED.name, currentValue = 1.0)
        )
        val stats = StreakEngine.calculateStats(h, null, emptyList(), entries, emptyList(), "2026-12-03")
        assertEquals(2, stats.currentStreak)
        assertEquals(1, stats.totalSkipped)
        assertEquals(0, stats.totalMissed)
    }

    @Test
    fun scheduledWeekdaysPreserveStreakAcrossWeekend() {
        val h = HabitEntity(id = 1, name = "Gym", startDate = "2026-12-18") // Fri
        val s = HabitScheduleEntity(habitId = 1, recurrenceType = "SELECTED_WEEKDAYS", weekdaysCsv = "1,3,5") // Mon, Wed, Fri
        val entries = listOf(
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-18", status = EntryStatus.COMPLETED.name, currentValue = 1.0), // Fri
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-21", status = EntryStatus.COMPLETED.name, currentValue = 1.0)  // Mon
        )
        val stats = StreakEngine.calculateStats(h, s, emptyList(), entries, emptyList(), "2026-12-21")
        assertEquals(2, stats.currentStreak)
        assertEquals(0, stats.totalMissed)
    }

    @Test
    fun pausedDaysAreExcludedFromMissedCount() {
        val h = HabitEntity(id = 1, name = "Run", startDate = "2026-12-01")
        val pauses = listOf(HabitPauseEntity(habitId = 1, startDate = "2026-12-02", endDate = "2026-12-04"))
        val entries = listOf(
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-01", status = EntryStatus.COMPLETED.name, currentValue = 1.0),
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-05", status = EntryStatus.COMPLETED.name, currentValue = 1.0)
        )
        val stats = StreakEngine.calculateStats(h, null, emptyList(), entries, pauses, "2026-12-05")
        assertEquals(2, stats.currentStreak)
        assertEquals(3, stats.totalPausedDays)
        assertEquals(0, stats.totalMissed)
    }

    @Test
    fun weeklyFrequencyGoalEvaluatesPeriodsFairly() {
        val h = HabitEntity(id = 1, name = "Yoga", startDate = "2026-12-07") // Monday
        val s = HabitScheduleEntity(habitId = 1, recurrenceType = "TIMES_PER_WEEK", targetPerPeriod = 2)
        val entries = listOf(
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-07", status = EntryStatus.COMPLETED.name, currentValue = 1.0),
            HabitEntryEntity(habitId = 1, entryDate = "2026-12-10", status = EntryStatus.COMPLETED.name, currentValue = 1.0)
        )
        val stats = StreakEngine.calculateStats(h, s, emptyList(), entries, emptyList(), "2026-12-15")
        assertEquals(1, stats.currentStreak)
        assertEquals(1, stats.longestStreak)
    }

    @Test
    fun gamificationLevelsProgressCorrectly() {
        assertEquals("Beginner", GamificationRules.levelForXp(0).title)
        assertEquals("Explorer", GamificationRules.levelForXp(150).title)
        assertEquals("Legend", GamificationRules.levelForXp(9000).title)
    }
}
