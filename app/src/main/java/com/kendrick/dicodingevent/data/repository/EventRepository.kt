package com.kendrick.dicodingevent.data.repository

import androidx.lifecycle.LiveData
import com.kendrick.dicodingevent.data.EventType
import com.kendrick.dicodingevent.data.local.entity.FavoriteEvent
import com.kendrick.dicodingevent.data.local.room.FavoriteEventDao
import com.kendrick.dicodingevent.data.response.DetailEvent
import com.kendrick.dicodingevent.data.response.ListEventsItem
import com.kendrick.dicodingevent.data.retrofit.ApiService

/** Single source of data for the UI: network (Retrofit) and local favorites (Room). */
class EventRepository(
    private val apiService: ApiService,
    private val favoriteDao: FavoriteEventDao
) {
    suspend fun getEvents(active: Int): List<ListEventsItem> =
        apiService.getEvents(active).listEvents

    suspend fun searchEvents(query: String): List<ListEventsItem> =
        apiService.searchEvents(EventType.ALL, query).listEvents

    suspend fun getEventDetail(id: Int): DetailEvent =
        apiService.getDetailEvent(id).event

    /** The active event that starts first, used by the daily reminder. */
    suspend fun getNearestUpcomingEvent(): ListEventsItem? =
        getEvents(EventType.UPCOMING).minByOrNull { it.beginTime }

    fun getFavoriteEvents(): LiveData<List<FavoriteEvent>> = favoriteDao.getAll()

    fun getFavoriteEventById(id: Int): LiveData<FavoriteEvent?> = favoriteDao.getById(id)

    suspend fun addFavorite(event: FavoriteEvent) = favoriteDao.insert(event)

    suspend fun removeFavorite(id: Int) = favoriteDao.deleteById(id)
}
