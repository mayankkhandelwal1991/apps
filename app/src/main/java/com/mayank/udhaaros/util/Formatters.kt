package com.mayank.udhaaros.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Date formatting in the app's current language (month names localise; digits stay Latin). */
object Dates {
    private fun locale(): Locale = Locale.getDefault().let {
        if (it.language == "hi") Locale.Builder().setLanguage("hi").setRegion("IN").setExtension('u', "nu-latn").build() else Locale("en", "IN")
    }
    fun dateTime(millis: Long): String = SimpleDateFormat("d MMM yyyy, h:mm a", locale()).format(Date(millis))
    fun date(millis: Long): String = SimpleDateFormat("d MMM yyyy", locale()).format(Date(millis))
    fun time(millis: Long): String = SimpleDateFormat("h:mm a", locale()).format(Date(millis))
    fun shortDate(millis: Long): String = SimpleDateFormat("d MMM", locale()).format(Date(millis))
    fun monthYear(millis: Long): String = SimpleDateFormat("MMMM yyyy", locale()).format(Date(millis))
    fun dayLabel(millis: Long): String = SimpleDateFormat("EEE, d MMM yyyy", locale()).format(Date(millis))
}
