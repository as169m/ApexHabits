package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.entities.HabitReminderEntity
import com.example.receivers.HabitActionReceiver
import com.example.receivers.ReminderReceiver
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_REMINDERS = "apex_habit_reminders"
    const val CHANNEL_SUMMARIES = "apex_daily_summaries"
    const val CHANNEL_TIMER = "apex_focus_timer"

    const val EXTRA_HABIT_ID = "extra_habit_id"
    const val EXTRA_HABIT_NAME = "extra_habit_name"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_ACTION_TYPE = "extra_action_type"

    const val ACTION_COMPLETE = "complete"
    const val ACTION_SNOOZE_10 = "snooze_10"
    const val ACTION_SKIP = "skip"

    const val TIMER_NOTIFICATION_ID = 9001

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_REMINDERS,
                    context.getString(R.string.notifications_channel_reminders),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notifications_channel_reminders_desc)
                    enableVibration(true)
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_SUMMARIES,
                    context.getString(R.string.notifications_channel_summaries),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notifications_channel_summaries_desc)
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_TIMER,
                    context.getString(R.string.notifications_channel_timer),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = context.getString(R.string.notifications_channel_timer_desc)
                    setShowBadge(false)
                }
            )
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showHabitReminder(
        context: Context,
        habitId: Long,
        habitName: String,
        message: String,
        notificationId: Int
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val openIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_HABIT_ID, habitId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val completeIntent = actionPendingIntent(context, habitId, habitName, ACTION_COMPLETE, notificationId * 10 + 1)
        val snoozeIntent = actionPendingIntent(context, habitId, habitName, ACTION_SNOOZE_10, notificationId * 10 + 2)
        val skipIntent = actionPendingIntent(context, habitId, habitName, ACTION_SKIP, notificationId * 10 + 3)

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(habitName)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .addAction(0, context.getString(R.string.notif_action_complete), completeIntent)
            .addAction(0, context.getString(R.string.notif_action_snooze), snoozeIntent)
            .addAction(0, context.getString(R.string.notif_action_skip), skipIntent)
            .build()

        runCatching { NotificationManagerCompat.from(context).notify(notificationId, notification) }
    }

    fun showSummaryNotification(context: Context, title: String, message: String, notificationId: Int) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        val openIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_SUMMARIES)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(notificationId, notification) }
    }

    fun updateTimerNotification(context: Context, habitName: String, timeText: String, running: Boolean) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        val openIntent = PendingIntent.getActivity(
            context,
            TIMER_NOTIFICATION_ID,
            Intent(context, MainActivity::class.java).apply { putExtra("open_route", "timer") },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(if (running) "Focusing · $habitName" else "Paused · $habitName")
            .setContentText(timeText)
            .setOngoing(running)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(TIMER_NOTIFICATION_ID, notification) }
    }

    fun cancelTimerNotification(context: Context) {
        runCatching { NotificationManagerCompat.from(context).cancel(TIMER_NOTIFICATION_ID) }
    }

    private fun actionPendingIntent(
        context: Context,
        habitId: Long,
        habitName: String,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, HabitActionReceiver::class.java).apply {
            putExtra(EXTRA_HABIT_ID, habitId)
            putExtra(EXTRA_HABIT_NAME, habitName)
            putExtra(EXTRA_ACTION_TYPE, action)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleHabitReminder(context: Context, reminder: HabitReminderEntity, habitName: String) {
        if (!reminder.isEnabled) {
            cancelReminder(context, reminder.id)
            return
        }
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, reminder.hour)
            set(Calendar.MINUTE, reminder.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_HABIT_ID, reminder.habitId)
            putExtra(EXTRA_HABIT_NAME, habitName)
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_MESSAGE, reminder.label.ifBlank { "Time to build momentum on $habitName." })
        }
        val pi = PendingIntent.getBroadcast(
            context,
            (reminder.id.toInt() and 0x7FFF) + 1000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactWithFallback(am, cal.timeInMillis, pi)
    }

    fun scheduleSnooze(context: Context, habitId: Long, habitName: String, delayMinutes: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + delayMinutes * 60_000L
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_HABIT_ID, habitId)
            putExtra(EXTRA_HABIT_NAME, habitName)
            putExtra(EXTRA_REMINDER_ID, habitId * 100 + 99)
            putExtra(EXTRA_MESSAGE, "Snoozed reminder: $habitName is waiting for you.")
        }
        val pi = PendingIntent.getBroadcast(
            context,
            (habitId.toInt() and 0x3FFF) + 5000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactWithFallback(am, triggerAt, pi)
    }

    fun cancelReminder(context: Context, reminderId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            (reminderId.toInt() and 0x7FFF) + 1000,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }

    private fun scheduleExactWithFallback(am: AlarmManager, triggerAtMs: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
                }
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }
    }
}
