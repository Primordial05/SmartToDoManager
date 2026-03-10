package com.example.caexam.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    private val dateFormatter = SimpleDateFormat(
        "EEE, MMM dd yyyy", Locale.getDefault()
    )

    private val dateTimeFormatter = SimpleDateFormat(
        "EEE, MMM dd yyyy  hh:mm a", Locale.getDefault()
    )

    private val timeFormatter = SimpleDateFormat(
        "hh:mm a", Locale.getDefault()
    )

    fun formatDate(millis: Long): String {
        if (millis == 0L) return "No date set"
        return dateFormatter.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        if (millis == 0L) return "No reminder set"
        return dateTimeFormatter.format(Date(millis))
    }

    fun formatTime(millis: Long): String {
        if (millis == 0L) return ""
        return timeFormatter.format(Date(millis))
    }

    fun isFutureTime(millis: Long): Boolean {
        return millis > System.currentTimeMillis()
    }
}
