package com.kendrick.dicodingevent.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingPreferences(context: Context) {

    private val dataStore = context.applicationContext.dataStore

    val darkMode: Flow<Boolean> = dataStore.data.map { it[DARK_MODE_KEY] ?: false }
    val dailyReminder: Flow<Boolean> = dataStore.data.map { it[DAILY_REMINDER_KEY] ?: false }

    suspend fun saveDarkMode(enabled: Boolean) {
        dataStore.edit { it[DARK_MODE_KEY] = enabled }
    }

    suspend fun saveDailyReminder(enabled: Boolean) {
        dataStore.edit { it[DAILY_REMINDER_KEY] = enabled }
    }

    private companion object {
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        val DAILY_REMINDER_KEY = booleanPreferencesKey("daily_reminder")
    }
}
