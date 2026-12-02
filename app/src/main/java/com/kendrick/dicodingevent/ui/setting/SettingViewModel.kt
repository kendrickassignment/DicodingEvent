package com.kendrick.dicodingevent.ui.setting

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.kendrick.dicodingevent.data.local.datastore.SettingPreferences
import com.kendrick.dicodingevent.worker.ReminderScheduler
import kotlinx.coroutines.launch

class SettingViewModel(
    private val preferences: SettingPreferences,
    private val scheduler: ReminderScheduler
) : ViewModel() {

    val darkMode: LiveData<Boolean> = preferences.darkMode.asLiveData()
    val dailyReminder: LiveData<Boolean> = preferences.dailyReminder.asLiveData()

    fun saveDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferences.saveDarkMode(enabled) }
    }

    fun saveDailyReminder(enabled: Boolean) {
        viewModelScope.launch { preferences.saveDailyReminder(enabled) }
        if (enabled) scheduler.schedule() else scheduler.cancel()
    }
}
