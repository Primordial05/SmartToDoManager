package com.example.caexam.notification

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.caexam.util.Constants

object NotificationHelper {

    // Show the notification when alarm fires
    fun showNotification(
        context: Context,
        title: String,
        taskId: String
    ) {
        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        val notification = NotificationCompat
            .Builder(
                context,
                Constants.NOTIF_CHANNEL_ID
            )
            .setSmallIcon(
                android.R.drawable.ic_popup_reminder
            )
            .setContentTitle("Task Reminder")
            .setContentText(title)
            .setPriority(
                NotificationCompat.PRIORITY_HIGH
            )
            .setAutoCancel(true)
            .build()

        // Use hashCode of taskId as notification ID
        // so each task has its own notification
        // and they do not overwrite each other
        manager.notify(
            taskId.hashCode(),
            notification
        )
    }

    // Schedule an exact alarm for a task reminder
    fun scheduleReminder(
        context: Context,
        taskId: String,
        taskTitle: String,
        reminderMillis: Long
    ) {
        // Never schedule reminders in the past
        if (reminderMillis <=
            System.currentTimeMillis()
        ) return

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        // On API 31+ check if exact alarms are
        // permitted before scheduling. If not
        // permitted the app would crash with a
        // SecurityException
        if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.S
        ) {
            if (!alarmManager.canScheduleExactAlarms()) {
                return
            }
        }

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        ).apply {
            putExtra("task_title", taskTitle)
            putExtra("task_id", taskId)
        }

        // FLAG_IMMUTABLE is required on API 31+
        // FLAG_UPDATE_CURRENT updates existing alarm
        // if same taskId is rescheduled
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or
                    PendingIntent.FLAG_UPDATE_CURRENT
        )

        // setExactAndAllowWhileIdle fires reliably
        // even in Doze mode. This is the only method
        // that works correctly on modern Android
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminderMillis,
            pendingIntent
        )
    }

    // Cancel an existing alarm for a task
    fun cancelReminder(
        context: Context,
        taskId: String
    ) {
        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or
                    PendingIntent.FLAG_NO_CREATE
        )

        pendingIntent?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }
}
