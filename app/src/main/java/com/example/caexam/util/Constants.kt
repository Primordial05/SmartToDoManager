package com.example.caexam.util

object Constants {

    // Firestore collection names
    const val COLLECTION_USERS = "users"
    const val COLLECTION_TASKS = "tasks"

    // SharedPreferences file name
    const val PREF_NAME = "smart_todo_prefs"

    // SharedPreferences keys
    const val PREF_THEME = "app_theme"
    const val PREF_LANGUAGE = "app_language"

    // Notification channel
    const val NOTIF_CHANNEL_ID = "task_reminders"
    const val NOTIF_CHANNEL_NAME = "Task Reminders"

    // Theme values — must match exactly what is
    // stored and read in SharedPreferences
    const val THEME_LIGHT = "LIGHT"
    const val THEME_DARK = "DARK"
    const val THEME_SYSTEM = "SYSTEM"

    // Language codes — must match Android locale
    // codes exactly for Locale(langCode) to work
    const val LANG_ENGLISH = "en"
    const val LANG_FRENCH = "fr"
    const val LANG_SPANISH = "es"
}
