package com.kendrick.dicodingevent.di

import android.content.Context
import com.kendrick.dicodingevent.data.local.datastore.SettingPreferences
import com.kendrick.dicodingevent.data.local.room.FavoriteDatabase
import com.kendrick.dicodingevent.data.repository.EventRepository
import com.kendrick.dicodingevent.data.retrofit.ApiConfig
import com.kendrick.dicodingevent.worker.ReminderScheduler

object Injection {
    fun provideRepository(context: Context): EventRepository {
        val dao = FavoriteDatabase.getInstance(context).favoriteEventDao()
        return EventRepository(ApiConfig.service, dao)
    }

    fun provideSettingPreferences(context: Context) = SettingPreferences(context)

    fun provideReminderScheduler(context: Context) = ReminderScheduler(context)
}
