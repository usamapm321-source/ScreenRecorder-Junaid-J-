package com.example.screenrecorder.Utils.Objects

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import java.util.Locale

object LocalizationManager {
    private const val PREF_NAME = "localization_prefs"
    private const val KEY_LANGUAGE = "selected_language"
    private const val DEFAULT_LANGUAGE = "en" // English as default
    private const val KEY_LANGUAGE_NAME = "selected_language_name"

    /**
     * Set locale for the context
     * Call this in attachBaseContext of each activity
     */
    fun setLocale(context: Context, languageCode: String, languageName: String): Context {
        saveLanguage(context, languageCode, languageName)
        return updateResources(context, languageCode)
    }

    /**
     * Set locale with specific language code
     * Call this in attachBaseContext when you want to apply a specific language
     */
    fun setLocale(context: Context, languageCode: String): Context {
        saveLanguage(context, languageCode)
        return updateResources(context, languageCode)
    }

    /**
     * Update app language and restart activity
     * Call this when user changes language from settings
     */
    fun setNewLocale(context: Context, languageCode: String, languageName: String) {
        saveLanguage(context, languageCode, languageName)
    }

    /**
     * Get currently selected language
     */
    fun getLanguage(context: Context): String {
        return getPreferences(context).getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
    }

    /**
     * Get locale object for current language
     */
    fun getLocale(context: Context): Locale {
        val language = getLanguage(context)
        return Locale(language)
    }

    /**
     * Save language preference
     */
    private fun saveLanguage(context: Context, languageCode: String, languageName: String? = null) {
        getPreferences(context).edit().apply {
            putString(KEY_LANGUAGE, languageCode)
            if (languageName != null)
                putString(KEY_LANGUAGE_NAME, languageName)
            apply()
        }
    }

    fun getLanguageName(context: Context): String {
        return getPreferences(context).getString(KEY_LANGUAGE_NAME, "English") ?: "English"
    }

    /**
     * Update context resources with new locale
     */
    private fun updateResources(context: Context, languageCode: String): Context {
        val locale = Locale.forLanguageTag(languageCode)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.fontScale = 1.0f
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }

    /**
     * Get shared preferences
     */
    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }
}