package com.kendrick.dicodingevent.data.response

import com.google.gson.annotations.SerializedName

data class EventResponse(
    @field:SerializedName("listEvents")
    val listEvents: List<ListEventsItem> = listOf()
)

data class ListEventsItem(
    @field:SerializedName("id")
    val id: Int = 0,

    @field:SerializedName("name")
    val name: String = "",

    @field:SerializedName("imageLogo")
    val imageLogo: String = "",

    @field:SerializedName("mediaCover")
    val mediaCover: String = "",

    @field:SerializedName("beginTime")
    val beginTime: String = ""
)
