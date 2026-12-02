package com.kendrick.dicodingevent.data.retrofit

import com.kendrick.dicodingevent.data.response.DetailEventResponse
import com.kendrick.dicodingevent.data.response.EventResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("events")
    suspend fun getEvents(@Query("active") active: Int): EventResponse

    @GET("events")
    suspend fun searchEvents(
        @Query("active") active: Int,
        @Query("q") query: String
    ): EventResponse

    @GET("events/{id}")
    suspend fun getDetailEvent(@Path("id") id: Int): DetailEventResponse
}
