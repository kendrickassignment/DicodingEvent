package com.kendrick.dicodingevent.data.response

import com.google.gson.annotations.SerializedName

data class DetailEventResponse(
    @field:SerializedName("event")
    val event: DetailEvent = DetailEvent()
)

data class DetailEvent(
    @field:SerializedName("id")
    val id: Int = 0,

    @field:SerializedName("name")
    val name: String = "",

    @field:SerializedName("description")
    val description: String = "",

    @field:SerializedName("imageLogo")
    val imageLogo: String = "",

    @field:SerializedName("mediaCover")
    val mediaCover: String = "",

    @field:SerializedName("ownerName")
    val ownerName: String = "",

    @field:SerializedName("quota")
    val quota: Int = 0,

    @field:SerializedName("registrants")
    val registrants: Int = 0,

    @field:SerializedName("beginTime")
    val beginTime: String = "",

    @field:SerializedName("link")
    val link: String = ""
)
