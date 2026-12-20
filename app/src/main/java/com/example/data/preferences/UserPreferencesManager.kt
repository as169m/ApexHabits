package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "apex_habits_prefs")

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val themeMode: String = "dark", // dark, light, amoled, system
    val accentColor: String = "blue",
    val fontScale: Float = 1.0f,
    val languageCode: String = "en", // en, hi
    val firstDayOfWeek: Int = 1, // 1=Mon, 7=Sun
    val dayRolloverHour: Int = 0, // 0..6
    val dateFormat: String = "MMM d, yyyy",
    val use24HourTime: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val celebrationEnabled: Boolean = true,
    val gamificationEnabled: Boolean = true,
    val morningSummaryEnabled: Boolean = true,
    val morningSummaryTime: String = "08:00",
    val eveningSummaryEnabled: Boolean = true,
    val eveningSummaryTime: String = "20:30",
    val quietHoursEnabled: Boolean = false,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val screenshotProtection: Boolean = false,
    val autoLockTimeoutMinutes: Int = 2,
    val autoBackupEnabled: Boolean = false,
    val lastBackupTimestamp: Long = 0L,
    val pinnedWidgetHabitId: Long = 0L,
    // Active timer persistence (survives process death)
    val timerRunning: Boolean = false,
    val timerPaused: Boolean = false,
    val timerMode: String = "COUNTDOWN",
    val timerHabitId: Long = 0L,
    val timerHabitName: String = "Deep Focus",
    val timerTargetSeconds: Long = 1500L,
    val timerElapsedBeforeStartMs: Long = 0L,
    val timerStartedAtMs: Long = 0L
)

class UserPreferencesManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LANGUAGE = stringPreferencesKey("language_code")
        val FIRST_DAY_OF_WEEK = intPreferencesKey("first_day_of_week")
        val ROLLOVER_HOUR = intPreferencesKey("day_rollover_hour")
        val DATE_FORMAT = stringPreferencesKey("date_format")
        val USE_24H = booleanPreferencesKey("use_24h_time")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val CELEBRATION = booleanPreferencesKey("celebration_enabled")
        val GAMIFICATION = booleanPreferencesKey("gamification_enabled")
        val MORNING_SUMMARY = booleanPreferencesKey("morning_summary_enabled")
        val MORNING_TIME = stringPreferencesKey("morning_summary_time")
        val EVENING_SUMMARY = booleanPreferencesKey("evening_summary_enabled")
        val EVENING_TIME = stringPreferencesKey("evening_summary_time")
        val QUIET_HOURS = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_START = intPreferencesKey("quiet_hours_start")
        val QUIET_END = intPreferencesKey("quiet_hours_end")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val APP_LOCK = booleanPreferencesKey("app_lock_enabled")
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val SCREENSHOT_PROT = booleanPreferencesKey("screenshot_protection")
        val AUTO_LOCK_MIN = intPreferencesKey("auto_lock_minutes")
        val AUTO_BACKUP = booleanPreferencesKey("auto_backup_enabled")
        val LAST_BACKUP = longPreferencesKey("last_backup_ts")
        val PINNED_WIDGET_HABIT = longPreferencesKey("pinned_widget_habit_id")
        val TIMER_RUNNING = booleanPreferencesKey("timer_running")
        val TIMER_PAUSED = booleanPreferencesKey("timer_paused")
        val TIMER_MODE = stringPreferencesKey("timer_mode")
        val TIMER_HABIT_ID = longPreferencesKey("timer_habit_id")
        val TIMER_HABIT_NAME = stringPreferencesKey("timer_habit_name")
        val TIMER_TARGET_SEC = longPreferencesKey("timer_target_sec")
        val TIMER_ELAPSED_MS = longPreferencesKey("timer_elapsed_before_start_ms")
        val TIMER_STARTED_MS = longPreferencesKey("timer_started_at_ms")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { p ->
            AppPreferences(
                onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
                themeMode = p[Keys.THEME_MODE] ?: "dark",
                accentColor = p[Keys.ACCENT_COLOR] ?: "blue",
                fontScale = p[Keys.FONT_SCALE] ?: 1.0f,
                languageCode = p[Keys.LANGUAGE] ?: "en",
                firstDayOfWeek = p[Keys.FIRST_DAY_OF_WEEK] ?: 1,
                dayRolloverHour = p[Keys.ROLLOVER_HOUR] ?: 0,
                dateFormat = p[Keys.DATE_FORMAT] ?: "MMM d, yyyy",
                use24HourTime = p[Keys.USE_24H] ?: false,
                hapticsEnabled = p[Keys.HAPTICS] ?: true,
                animationsEnabled = p[Keys.ANIMATIONS] ?: true,
                reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
                celebrationEnabled = p[Keys.CELEBRATION] ?: true,
                gamificationEnabled = p[Keys.GAMIFICATION] ?: true,
                morningSummaryEnabled = p[Keys.MORNING_SUMMARY] ?: true,
                morningSummaryTime = p[Keys.MORNING_TIME] ?: "08:00",
                eveningSummaryEnabled = p[Keys.EVENING_SUMMARY] ?: true,
                eveningSummaryTime = p[Keys.EVENING_TIME] ?: "20:30",
                quietHoursEnabled = p[Keys.QUIET_HOURS] ?: false,
                quietHoursStart = p[Keys.QUIET_START] ?: 22,
                quietHoursEnd = p[Keys.QUIET_END] ?: 7,
                soundEnabled = p[Keys.SOUND] ?: true,
                vibrationEnabled = p[Keys.VIBRATION] ?: true,
                appLockEnabled = p[Keys.APP_LOCK] ?: false,
                biometricEnabled = p[Keys.BIOMETRIC] ?: false,
                pinHash = p[Keys.PIN_HASH] ?: "",
                pinSalt = p[Keys.PIN_SALT] ?: "",
                screenshotProtection = p[Keys.SCREENSHOT_PROT] ?: false,
                autoLockTimeoutMinutes = p[Keys.AUTO_LOCK_MIN] ?: 2,
                autoBackupEnabled = p[Keys.AUTO_BACKUP] ?: false,
                lastBackupTimestamp = p[Keys.LAST_BACKUP] ?: 0L,
                pinnedWidgetHabitId = p[Keys.PINNED_WIDGET_HABIT] ?: 0L,
                timerRunning = p[Keys.TIMER_RUNNING] ?: false,
                timerPaused = p[Keys.TIMER_PAUSED] ?: false,
                timerMode = p[Keys.TIMER_MODE] ?: "COUNTDOWN",
                timerHabitId = p[Keys.TIMER_HABIT_ID] ?: 0L,
                timerHabitName = p[Keys.TIMER_HABIT_NAME] ?: "Deep Focus",
                timerTargetSeconds = p[Keys.TIMER_TARGET_SEC] ?: 1500L,
                timerElapsedBeforeStartMs = p[Keys.TIMER_ELAPSED_MS] ?: 0L,
                timerStartedAtMs = p[Keys.TIMER_STARTED_MS] ?: 0L
            )
        }

    suspend fun update(block: (MutablePreferences) -> Unit) {
        context.dataStore.edit { prefs -> block(prefs) }
    }

    suspend fun setOnboardingCompleted(done: Boolean) = update { it[Keys.ONBOARDING_DONE] = done }
    suspend fun setThemeMode(mode: String) = update { it[Keys.THEME_MODE] = mode }
    suspend fun setAccentColor(accent: String) = update { it[Keys.ACCENT_COLOR] = accent }
    suspend fun setFontScale(scale: Float) = update { it[Keys.FONT_SCALE] = scale }
    suspend fun setLanguage(code: String) = update { it[Keys.LANGUAGE] = code }
    suspend fun setFirstDayOfWeek(day: Int) = update { it[Keys.FIRST_DAY_OF_WEEK] = day }
    suspend fun setDayRolloverHour(hour: Int) = update { it[Keys.ROLLOVER_HOUR] = hour }
    suspend fun setDateFormat(fmt: String) = update { it[Keys.DATE_FORMAT] = fmt }
    suspend fun setUse24Hour(use24: Boolean) = update { it[Keys.USE_24H] = use24 }
    suspend fun setHaptics(enabled: Boolean) = update { it[Keys.HAPTICS] = enabled }
    suspend fun setAnimations(enabled: Boolean) = update { it[Keys.ANIMATIONS] = enabled }
    suspend fun setReducedMotion(enabled: Boolean) = update { it[Keys.REDUCED_MOTION] = enabled }
    suspend fun setCelebration(enabled: Boolean) = update { it[Keys.CELEBRATION] = enabled }
    suspend fun setGamification(enabled: Boolean) = update { it[Keys.GAMIFICATION] = enabled }
    suspend fun setMorningSummary(enabled: Boolean, time: String? = null) = update {
        it[Keys.MORNING_SUMMARY] = enabled
        if (time != null) it[Keys.MORNING_TIME] = time
    }
    suspend fun setEveningSummary(enabled: Boolean, time: String? = null) = update {
        it[Keys.EVENING_SUMMARY] = enabled
        if (time != null) it[Keys.EVENING_TIME] = time
    }
    suspend fun setQuietHours(enabled: Boolean, start: Int? = null, end: Int? = null) = update {
        it[Keys.QUIET_HOURS] = enabled
        if (start != null) it[Keys.QUIET_START] = start
        if (end != null) it[Keys.QUIET_END] = end
    }
    suspend fun setSoundEnabled(enabled: Boolean) = update { it[Keys.SOUND] = enabled }
    suspend fun setVibrationEnabled(enabled: Boolean) = update { it[Keys.VIBRATION] = enabled }
    suspend fun setPin(enabled: Boolean, hash: String, salt: String) = update {
        it[Keys.APP_LOCK] = enabled
        it[Keys.PIN_HASH] = hash
        it[Keys.PIN_SALT] = salt
    }
    suspend fun setBiometric(enabled: Boolean) = update { it[Keys.BIOMETRIC] = enabled }
    suspend fun setScreenshotProtection(enabled: Boolean) = update { it[Keys.SCREENSHOT_PROT] = enabled }
    suspend fun setAutoLockTimeout(minutes: Int) = update { it[Keys.AUTO_LOCK_MIN] = minutes }
    suspend fun setAutoBackup(enabled: Boolean) = update { it[Keys.AUTO_BACKUP] = enabled }
    suspend fun setLastBackupTimestamp(ts: Long) = update { it[Keys.LAST_BACKUP] = ts }
    suspend fun setPinnedWidgetHabitId(habitId: Long) = update { it[Keys.PINNED_WIDGET_HABIT] = habitId }

    suspend fun saveTimerState(
        running: Boolean,
        paused: Boolean,
        mode: String,
        habitId: Long,
        habitName: String,
        targetSeconds: Long,
        elapsedBeforeStartMs: Long,
        startedAtMs: Long
    ) = update {
        it[Keys.TIMER_RUNNING] = running
        it[Keys.TIMER_PAUSED] = paused
        it[Keys.TIMER_MODE] = mode
        it[Keys.TIMER_HABIT_ID] = habitId
        it[Keys.TIMER_HABIT_NAME] = habitName
        it[Keys.TIMER_TARGET_SEC] = targetSeconds
        it[Keys.TIMER_ELAPSED_MS] = elapsedBeforeStartMs
        it[Keys.TIMER_STARTED_MS] = startedAtMs
    }

    suspend fun clearAll() = update { it.clear() }
}
