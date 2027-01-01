package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "krishna_ai_prefs")

data class LocalAppPreferences(
    val language: String = "hi", // Hindi default
    val themeMode: String = "night", // "day" or "night"
    val welcomePhotoUri: String? = null,
    val notificationsEnabled: Boolean = false,
    val dailyGoalMinutes: Int = 15
)

class AppPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("preferred_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WELCOME_PHOTO_URI = stringPreferencesKey("welcome_photo_uri")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
    }

    val preferencesFlow: Flow<LocalAppPreferences> = context.dataStore.data.map { prefs ->
        LocalAppPreferences(
            language = prefs[Keys.LANGUAGE] ?: "hi",
            themeMode = prefs[Keys.THEME_MODE] ?: "night",
            welcomePhotoUri = prefs[Keys.WELCOME_PHOTO_URI],
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 15
        )
    }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = if (language == "en") "en" else "hi" }
    }

    suspend fun setThemeMode(themeMode: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = if (themeMode == "day") "day" else "night" }
    }

    suspend fun setWelcomePhotoUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri.isNullOrBlank()) prefs.remove(Keys.WELCOME_PHOTO_URI)
            else prefs[Keys.WELCOME_PHOTO_URI] = uri
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(5, 180) }
    }
}

object L10n {
    fun text(lang: String, hi: String, en: String): String = if (lang == "en") en else hi
}
