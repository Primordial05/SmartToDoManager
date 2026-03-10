package com.example.caexam

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.FirebaseApp
import com.example.caexam.util.Constants

class SmartToDoApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        applyStoredTheme()
        createNotificationChannel()
        setupExceptionHandler()
    }

    private fun applyStoredTheme() {
        val prefs = getSharedPreferences(
            Constants.PREF_NAME,
            Context.MODE_PRIVATE
        )
        val theme = prefs.getString(
            Constants.PREF_THEME,
            Constants.THEME_SYSTEM
        )
        val mode = when (theme) {
            Constants.THEME_LIGHT ->
                AppCompatDelegate.MODE_NIGHT_NO
            Constants.THEME_DARK ->
                AppCompatDelegate.MODE_NIGHT_YES
            else ->
                AppCompatDelegate
                    .MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {
            val channel = NotificationChannel(
                Constants.NOTIF_CHANNEL_ID,
                Constants.NOTIF_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Reminders for your tasks"
                enableVibration(true)
                setShowBadge(true)
            }
            val manager = getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(channel)
        }
    }

    private fun setupExceptionHandler() {
        val defaultHandler = Thread
            .getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler {
            thread, throwable ->
            Log.e(
                "SMART_TODO_CRASH",
                "Uncaught exception: " +
                "${throwable.message}",
                throwable
            )
            defaultHandler?.uncaughtException(
                thread, throwable
            )
        }
    }
}
