package com.kendrick.dicodingevent.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kendrick.dicodingevent.data.local.datastore.SettingPreferences
import com.kendrick.dicodingevent.data.repository.EventRepository
import com.kendrick.dicodingevent.di.Injection
import com.kendrick.dicodingevent.ui.detail.DetailViewModel
import com.kendrick.dicodingevent.ui.favorite.FavoriteViewModel
import com.kendrick.dicodingevent.ui.list.EventViewModel
import com.kendrick.dicodingevent.ui.search.SearchViewModel
import com.kendrick.dicodingevent.ui.setting.SettingViewModel
import com.kendrick.dicodingevent.worker.ReminderScheduler

class ViewModelFactory private constructor(
    private val repository: EventRepository,
    private val preferences: SettingPreferences,
    private val scheduler: ReminderScheduler
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(EventViewModel::class.java) -> EventViewModel(repository) as T
        modelClass.isAssignableFrom(SearchViewModel::class.java) -> SearchViewModel(repository) as T
        modelClass.isAssignableFrom(DetailViewModel::class.java) -> DetailViewModel(repository) as T
        modelClass.isAssignableFrom(FavoriteViewModel::class.java) -> FavoriteViewModel(repository) as T
        modelClass.isAssignableFrom(SettingViewModel::class.java) ->
            SettingViewModel(preferences, scheduler) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }

    companion object {
        @Volatile
        private var instance: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory =
            instance ?: synchronized(this) {
                instance ?: ViewModelFactory(
                    Injection.provideRepository(context),
                    Injection.provideSettingPreferences(context),
                    Injection.provideReminderScheduler(context)
                ).also { instance = it }
            }
    }
}
