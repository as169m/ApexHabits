package com.example.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.database.ApexHabitsDatabase
import com.example.data.preferences.UserPreferencesManager
import com.example.notifications.NotificationHelper
import com.example.utils.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val habitId = intent.getLongExtra(NotificationHelper.EXTRA_HABIT_ID, -1L)
        val habitName = intent.getStringExtra(NotificationHelper.EXTRA_HABIT_NAME) ?: "Habit Reminder"
        val reminderId = intent.getLongExtra(NotificationHelper.EXTRA_REMINDER_ID, 0L)
        val message = intent.getStringExtra(NotificationHelper.EXTRA_MESSAGE) ?: "Time for your habit!"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesManager(context).preferencesFlow.first()
                val hour = DateUtils.currentHourOfDay()
                val inQuietHours = prefs.quietHoursEnabled && isInQuietHours(hour, prefs.quietHoursStart, prefs.quietHoursEnd)

                if (!inQuietHours) {
                    val db = ApexHabitsDatabase.getInstance(context)
                    val habit = if (habitId > 0) db.habitDao().getById(habitId) else null
                    val today = DateUtils.todayIso(prefs.dayRolloverHour)
                    val existing = if (habitId > 0) db.entryDao().getOne(habitId, today, 0) else null
                    val alreadyDone = existing?.status == "COMPLETED"

                    if (habit == null || (!habit.isArchived && habit.isActive && !alreadyDone)) {
                        NotificationHelper.showHabitReminder(
                            context,
                            habitId,
                            habitName,
                            message,
                            (reminderId.toInt() and 0x7FFF) + 100
                        )
                    }
                    // Reschedule for next day
                    if (reminderId > 0 && habit != null && !habit.isArchived) {
                        val reminders = db.auxDao().getAllEnabledReminders()
                        reminders.firstOrNull { it.id == reminderId }?.let {
                            NotificationHelper.scheduleHabitReminder(context, it, habit.name)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun isInQuietHours(hour: Int, start: Int, end: Int): Boolean {
        return if (start <= end) hour in start until end else hour >= start || hour < end
    }
}

class HabitActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val habitId = intent.getLongExtra(NotificationHelper.EXTRA_HABIT_ID, -1L)
        val habitName = intent.getStringExtra(NotificationHelper.EXTRA_HABIT_NAME) ?: "Habit"
        val action = intent.getStringExtra(NotificationHelper.EXTRA_ACTION_TYPE) ?: return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (action == NotificationHelper.ACTION_SNOOZE_10) {
                    NotificationHelper.scheduleSnooze(context, habitId, habitName, 10)
                    return@launch
                }
                if (habitId <= 0) return@launch
                val app = context.applicationContext as? com.example.ApexHabitsApplication ?: return@launch
                val prefs = app.container.preferencesManager.preferencesFlow.first()
                val today = DateUtils.todayIso(prefs.dayRolloverHour)
                when (action) {
                    NotificationHelper.ACTION_COMPLETE -> app.container.repository.completeHabitQuick(habitId, today, "NOTIFICATION")
                    NotificationHelper.ACTION_SKIP -> app.container.repository.skipHabit(habitId, today)
                }
                app.container.widgetUpdater.updateAll()
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootAndTimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ApexHabitsDatabase.getInstance(context)
                val habits = db.habitDao().getAllHabits().associateBy { it.id }
                db.auxDao().getAllEnabledReminders().forEach { rem ->
                    val h = habits[rem.habitId]
                    if (h != null && h.isActive && !h.isArchived) {
                        NotificationHelper.scheduleHabitReminder(context, rem, h.name)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
