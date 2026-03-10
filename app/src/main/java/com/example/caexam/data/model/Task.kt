package com.example.caexam.data.model

import androidx.annotation.Keep

@Keep
data class Task(
    var id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val dueDateMillis: Long = 0L,
    val reminderMillis: Long = 0L,
    val priority: String = "MEDIUM",
    var isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val PRIORITY_HIGH = "HIGH"
        const val PRIORITY_MEDIUM = "MEDIUM"
        const val PRIORITY_LOW = "LOW"
    }
}
