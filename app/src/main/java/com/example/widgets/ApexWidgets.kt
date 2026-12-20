package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.database.ApexHabitsDatabase
import com.example.data.preferences.UserPreferencesManager
import com.example.domain.calculator.StreakEngine
import com.example.domain.model.EntryStatus
import com.example.utils.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WidgetUpdater(private val context: Context) {
    fun updateAll() {
        val mgr = AppWidgetManager.getInstance(context)
        listOf(
            TodayHabitsWidgetProvider::class.java,
            DailyProgressWidgetProvider::class.java,
            StreakCounterWidgetProvider::class.java,
            QuoteWidgetProvider::class.java,
            WaterTrackerWidgetProvider::class.java,
            SingleHabitWidgetProvider::class.java
        ).forEach { cls ->
            val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}

private fun openAppIntent(context: Context): PendingIntent = PendingIntent.getActivity(
    context, 0,
    Intent(context, MainActivity::class.java),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

class TodayHabitsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ApexHabitsDatabase.getInstance(context)
                val prefs = UserPreferencesManager(context).preferencesFlow.first()
                val today = DateUtils.todayIso(prefs.dayRolloverHour)
                val habits = db.habitDao().getAllHabits().filter { !it.isArchived && it.isActive }
                val entries = db.entryDao().getByDate(today).associateBy { it.habitId }
                val completed = habits.count { entries[it.id]?.status == EntryStatus.COMPLETED.name }
                val pct = if (habits.isNotEmpty()) (completed * 100) / habits.size else 0
                val pendingList = habits.filter { entries[it.id]?.status != EntryStatus.COMPLETED.name }

                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_today)
                    views.setTextViewText(R.id.widget_today_percent, "$pct%")
                    views.setTextViewText(R.id.widget_today_item_1, pendingList.getOrNull(0)?.name?.let { "○ $it" } ?: "All habits completed today!")
                    views.setTextViewText(R.id.widget_today_item_2, pendingList.getOrNull(1)?.name?.let { "○ $it" } ?: "")
                    views.setTextViewText(R.id.widget_today_item_3, pendingList.getOrNull(2)?.name?.let { "○ $it" } ?: "")
                    views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
                    views.setOnClickPendingIntent(R.id.widget_today_action, openAppIntent(context))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

class DailyProgressWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ApexHabitsDatabase.getInstance(context)
                val prefs = UserPreferencesManager(context).preferencesFlow.first()
                val today = DateUtils.todayIso(prefs.dayRolloverHour)
                val habits = db.habitDao().getAllHabits().filter { !it.isArchived && it.isActive }
                val entries = db.entryDao().getByDate(today).associateBy { it.habitId }
                val completed = habits.count { entries[it.id]?.status == EntryStatus.COMPLETED.name }
                val pct = if (habits.isNotEmpty()) (completed * 100) / habits.size else 0

                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_progress)
                    views.setTextViewText(R.id.widget_progress_value, "$pct%")
                    views.setProgressBar(R.id.widget_progress_bar, 100, pct, false)
                    views.setTextViewText(R.id.widget_progress_subtitle, "$completed / ${habits.size} completed")
                    views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

class StreakCounterWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ApexHabitsDatabase.getInstance(context)
                val prefs = UserPreferencesManager(context).preferencesFlow.first()
                val today = DateUtils.todayIso(prefs.dayRolloverHour)
                val habits = db.habitDao().getAllHabits().filter { !it.isArchived }
                val schedules = db.scheduleDao().getAll().associateBy { it.habitId }
                val versions = db.scheduleDao().getAllVersions().groupBy { it.habitId }
                val entries = db.entryDao().getAll().groupBy { it.habitId }
                val pauses = db.auxDao().getAllPauses().groupBy { it.habitId }

                val stats = habits.map { h ->
                    StreakEngine.calculateStats(h, schedules[h.id], versions[h.id].orEmpty(), entries[h.id].orEmpty(), pauses[h.id].orEmpty(), today, prefs.firstDayOfWeek)
                }
                val current = stats.maxOfOrNull { it.currentStreak } ?: 0
                val best = stats.maxOfOrNull { it.longestStreak } ?: 0

                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_streak)
                    views.setTextViewText(R.id.widget_streak_current, "$current days")
                    views.setTextViewText(R.id.widget_streak_best, "Best: $best days")
                    views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

class QuoteWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ApexHabitsDatabase.getInstance(context)
                val quotes = db.motivationDao().getAllQuotes()
                val dayIdx = (DateUtils.toEpochDay(DateUtils.todayIso()) % quotes.size.coerceAtLeast(1)).toInt()
                val quote = quotes.getOrNull(dayIdx)

                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_quote)
                    views.setTextViewText(R.id.widget_quote_text, quote?.text ?: "Small steps every day create extraordinary results.")
                    views.setTextViewText(R.id.widget_quote_author, "— ${quote?.author ?: "Apex Habits"}")
                    views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

class WaterTrackerWidgetProvider : AppWidgetProvider() {
    companion object {
        const val ACTION_ADD_WATER = "com.example.widgets.ACTION_ADD_WATER"
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_ADD_WATER) {
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val app = context.applicationContext as? com.example.ApexHabitsApplication ?: return@launch
                    val prefs = app.container.preferencesManager.preferencesFlow.first()
                    val today = DateUtils.todayIso(prefs.dayRolloverHour)
                    val waterHabit = app.container.database.habitDao().getAllHabits()
                        .firstOrNull { !it.isArchived && it.name.contains("water", ignoreCase = true) }
                    if (waterHabit != null) {
                        app.container.repository.incrementHabitValue(waterHabit.id, today, 1.0, "WIDGET")
                    }
                    app.container.widgetUpdater.updateAll()
                } finally {
                    pending.finish()
                }
            }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ApexHabitsDatabase.getInstance(context)
                val prefs = UserPreferencesManager(context).preferencesFlow.first()
                val today = DateUtils.todayIso(prefs.dayRolloverHour)
                val waterHabit = db.habitDao().getAllHabits()
                    .firstOrNull { !it.isArchived && it.name.contains("water", ignoreCase = true) }
                val entry = waterHabit?.let { db.entryDao().getOne(it.id, today, 0) }
                val current = (entry?.currentValue ?: 0.0).toInt()
                val target = (waterHabit?.targetValue ?: 8.0).toInt()

                val addIntent = PendingIntent.getBroadcast(
                    context, 4201,
                    Intent(context, WaterTrackerWidgetProvider::class.java).apply { action = ACTION_ADD_WATER },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_water)
                    views.setTextViewText(R.id.widget_water_count, "$current / $target")
                    views.setOnClickPendingIntent(R.id.widget_water_add_btn, addIntent)
                    views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

class SingleHabitWidgetProvider : AppWidgetProvider() {
    companion object {
        const val ACTION_TOGGLE_SINGLE = "com.example.widgets.ACTION_TOGGLE_SINGLE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_SINGLE) {
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val app = context.applicationContext as? com.example.ApexHabitsApplication ?: return@launch
                    val prefs = app.container.preferencesManager.preferencesFlow.first()
                    val today = DateUtils.todayIso(prefs.dayRolloverHour)
                    val habitId = prefs.pinnedWidgetHabitId.takeIf { it > 0 }
                        ?: app.container.database.habitDao().getAllHabits().firstOrNull { !it.isArchived }?.id
                        ?: return@launch
                    app.container.repository.toggleHabitCompletion(habitId, today)
                    app.container.widgetUpdater.updateAll()
                } finally {
                    pending.finish()
                }
            }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ApexHabitsDatabase.getInstance(context)
                val prefs = UserPreferencesManager(context).preferencesFlow.first()
                val today = DateUtils.todayIso(prefs.dayRolloverHour)
                val habit = (if (prefs.pinnedWidgetHabitId > 0) db.habitDao().getById(prefs.pinnedWidgetHabitId) else null)
                    ?: db.habitDao().getAllHabits().firstOrNull { !it.isArchived }
                val entry = habit?.let { db.entryDao().getOne(it.id, today, 0) }
                val done = entry?.status == EntryStatus.COMPLETED.name

                val toggleIntent = PendingIntent.getBroadcast(
                    context, 4301,
                    Intent(context, SingleHabitWidgetProvider::class.java).apply { action = ACTION_TOGGLE_SINGLE },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_single)
                    views.setTextViewText(R.id.widget_single_title, habit?.name ?: "No Habit Pinned")
                    views.setTextViewText(R.id.widget_single_status, if (done) "Completed today ✓" else "Tap to mark done")
                    views.setTextViewText(R.id.widget_single_btn, if (done) "Undo" else "Mark Done")
                    views.setOnClickPendingIntent(R.id.widget_single_btn, toggleIntent)
                    views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
