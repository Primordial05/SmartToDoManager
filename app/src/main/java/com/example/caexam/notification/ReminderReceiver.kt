package com.example.caexam.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context?,
        intent: Intent?
    ) {
        // Always null-check context and intent
        // because the system can call this receiver
        // with null values in edge cases
        if (context == null || intent == null) return

        val title = intent.getStringExtra("task_title")
            ?: "Task Reminder"
        val taskId = intent.getStringExtra("task_id")
            ?: return

        NotificationHelper.showNotification(
            context,
            title,
            taskId
        )
    }
}
