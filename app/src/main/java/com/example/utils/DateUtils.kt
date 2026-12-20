package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * API-24-compatible, timezone-aware, rollover-aware, leap-year-safe date helper.
 * Canonical date representation is ISO-8601 "yyyy-MM-dd".
 */
object DateUtils {
    const val ISO_FORMAT = "yyyy-MM-dd"

    fun todayIso(rolloverHour: Int = 0, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone)
        if (rolloverHour > 0 && cal.get(Calendar.HOUR_OF_DAY) < rolloverHour) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return formatCalendar(cal)
    }

    fun formatCalendar(cal: Calendar): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun parseToCalendar(isoDate: String, timeZone: TimeZone = TimeZone.getDefault()): Calendar {
        val cal = Calendar.getInstance(timeZone)
        cal.clear()
        val parts = isoDate.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        cal.set(y, m, d, 12, 0, 0) // Noon avoids DST midnight transitions
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    fun addDays(isoDate: String, days: Int): String {
        val cal = parseToCalendar(isoDate)
        cal.add(Calendar.DAY_OF_YEAR, days)
        return formatCalendar(cal)
    }

    fun addMonths(isoDate: String, months: Int): String {
        val cal = parseToCalendar(isoDate)
        cal.add(Calendar.MONTH, months)
        return formatCalendar(cal)
    }

    /** Returns 1 = Monday ... 7 = Sunday */
    fun dayOfWeekIso(isoDate: String): Int {
        val cal = parseToCalendar(isoDate)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun dayOfMonth(isoDate: String): Int = parseToCalendar(isoDate).get(Calendar.DAY_OF_MONTH)

    fun yearOf(isoDate: String): Int = parseToCalendar(isoDate).get(Calendar.YEAR)

    fun monthOf(isoDate: String): Int = parseToCalendar(isoDate).get(Calendar.MONTH) + 1

    fun daysInMonth(year: Int, month1Based: Int): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month1Based - 1, 1, 12, 0, 0)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    /** Positive if dateB > dateA */
    fun daysBetween(dateA: String, dateB: String): Int {
        val epochA = toEpochDay(dateA)
        val epochB = toEpochDay(dateB)
        return (epochB - epochA).toInt()
    }

    fun toEpochDay(isoDate: String): Long {
        val parts = isoDate.split("-")
        val y = parts.getOrNull(0)?.toLongOrNull() ?: 1970L
        val m = parts.getOrNull(1)?.toLongOrNull() ?: 1L
        val d = parts.getOrNull(2)?.toLongOrNull() ?: 1L
        // Howard Hinnant civil-from-days algorithm (exact Gregorian, DST-free, leap-year accurate)
        val yy = if (m <= 2) y - 1 else y
        val era = (if (yy >= 0) yy else yy - 399) / 400
        val yoe = yy - era * 400
        val mp = m + (if (m > 2) -3 else 9)
        val doy = (153 * mp + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun fromEpochDay(epochDay: Long): String {
        val z = epochDay + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = mp + (if (mp < 10) 3 else -9)
        val year = y + (if (m <= 2) 1 else 0)
        return String.format(Locale.US, "%04d-%02d-%02d", year, m, d)
    }

    fun startOfWeek(isoDate: String, firstDayOfWeekIso: Int = 1): String {
        val current = dayOfWeekIso(isoDate)
        val diff = (current - firstDayOfWeekIso + 7) % 7
        return addDays(isoDate, -diff)
    }

    fun endOfWeek(isoDate: String, firstDayOfWeekIso: Int = 1): String {
        return addDays(startOfWeek(isoDate, firstDayOfWeekIso), 6)
    }

    fun startOfMonth(isoDate: String): String {
        val cal = parseToCalendar(isoDate)
        return String.format(Locale.US, "%04d-%02d-01", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun endOfMonth(isoDate: String): String {
        val cal = parseToCalendar(isoDate)
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val last = daysInMonth(y, m)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, last)
    }

    fun weekKey(isoDate: String, firstDayOfWeekIso: Int = 1): String =
        startOfWeek(isoDate, firstDayOfWeekIso)

    fun monthKey(isoDate: String): String = isoDate.take(7)

    fun datesInRange(startIso: String, endIso: String): List<String> {
        val start = toEpochDay(startIso)
        val end = toEpochDay(endIso)
        if (end < start) return emptyList()
        return (start..end).map { fromEpochDay(it) }
    }

    fun formatDisplay(isoDate: String, pattern: String = "EEE, MMM d"): String {
        val cal = parseToCalendar(isoDate)
        return SimpleDateFormat(pattern, Locale.getDefault()).format(cal.time)
    }

    fun formatDayShort(isoDate: String): String {
        val cal = parseToCalendar(isoDate)
        return SimpleDateFormat("EEE", Locale.getDefault()).format(cal.time).take(3)
    }

    fun formatMonthYear(year: Int, month1Based: Int): String {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month1Based - 1, 1, 12, 0, 0)
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatTime(hour: Int, minute: Int, use24Hour: Boolean = false): String {
        return if (use24Hour) {
            String.format(Locale.US, "%02d:%02d", hour, minute)
        } else {
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            val amPm = if (hour < 12) "AM" else "PM"
            String.format(Locale.US, "%d:%02d %s", h12, minute, amPm)
        }
    }

    fun formatTimestamp(epochMillis: Long, pattern: String = "MMM d, yyyy · h:mm a"): String {
        return SimpleDateFormat(pattern, Locale.getDefault()).format(epochMillis)
    }

    fun formatDurationSeconds(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0L)
        val hours = s / 3600
        val mins = (s % 3600) / 60
        val secs = s % 60
        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun currentHourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
}
