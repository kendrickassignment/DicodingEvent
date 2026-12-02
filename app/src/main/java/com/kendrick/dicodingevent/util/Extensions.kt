package com.kendrick.dicodingevent.util

import retrofit2.HttpException
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

/** Converts any failure into a short message that can be shown to the user. */
fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "Cannot reach the server. Please check your internet connection."
    is HttpException -> "Server error (code ${code()}). Please try again later."
    else -> "Something went wrong while loading data."
}

/** "2024-05-10 19:00:00" -> "Friday, 10 May 2024, 19:00". Falls back to the raw text. */
fun formatEventTime(raw: String): String {
    return try {
        val parsed = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(raw)
        if (parsed == null) raw
        else SimpleDateFormat("EEEE, d MMMM yyyy, HH:mm", Locale.getDefault()).format(parsed)
    } catch (e: ParseException) {
        raw
    }
}
