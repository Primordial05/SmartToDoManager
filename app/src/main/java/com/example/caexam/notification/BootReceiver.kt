package com.example.caexam.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.caexam.data.model.Task
import com.example.caexam.util.Constants

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context?,
        intent: Intent?
    ) {
        if (context == null) return

        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action !=
            "android.intent.action.LOCKED_BOOT_COMPLETED"
        ) return

        val userId = FirebaseAuth.getInstance()
            .currentUser?.uid ?: return

        // Read all pending tasks from Firestore
        // and reschedule their reminders
        FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_USERS)
            .document(userId)
            .collection(Constants.COLLECTION_TASKS)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { doc ->
                    val task = doc.toObject(
                        Task::class.java
                    ) ?: return@forEach

                    // Only reschedule if reminder is
                    // set and still in the future
                    if (task.reminderMillis > 0 &&
                        task.reminderMillis >
                        System.currentTimeMillis() &&
                        !task.isCompleted
                    ) {
                        NotificationHelper.scheduleReminder(
                            context,
                            task.id,
                            task.title,
                            task.reminderMillis
                        )
                    }
                }
            }
    }
}
