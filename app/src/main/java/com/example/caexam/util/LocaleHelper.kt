package com.example.caexam.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LocaleHelper {

    fun applyLocale(
        context: Context,
        langCode: String
    ): Context {
        val locale = Locale(langCode)
        Locale.setDefault(locale)

        val config = Configuration(
            context.resources.configuration
        )

        return if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.N
        ) {
            config.setLocale(locale)
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(
                config,
                context.resources.displayMetrics
            )
            context
        }
    }

    fun getSavedLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(
            Constants.PREF_NAME,
            Context.MODE_PRIVATE
        )
        return prefs.getString(
            Constants.PREF_LANGUAGE,
            Constants.LANG_ENGLISH
        ) ?: Constants.LANG_ENGLISH
    }

    fun saveLanguage(
        context: Context,
        langCode: String
    ) {
        val prefs = context.getSharedPreferences(
            Constants.PREF_NAME,
            Context.MODE_PRIVATE
        )
        prefs.edit()
            .putString(
                Constants.PREF_LANGUAGE,
                langCode
            )
            .apply()
    }
}
