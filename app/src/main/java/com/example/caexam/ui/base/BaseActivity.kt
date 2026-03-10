package com.example.caexam.ui.base

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.example.caexam.util.LocaleHelper

open class BaseActivity : AppCompatActivity() {

    // attachBaseContext is called before onCreate
    // and before any view is inflated. Applying
    // the locale here guarantees every string
    // resource is loaded in the correct language
    override fun attachBaseContext(newBase: Context) {
        val lang = LocaleHelper.getSavedLanguage(newBase)
        val localizedContext = LocaleHelper.applyLocale(newBase, lang)
        super.attachBaseContext(localizedContext)
    }
}
