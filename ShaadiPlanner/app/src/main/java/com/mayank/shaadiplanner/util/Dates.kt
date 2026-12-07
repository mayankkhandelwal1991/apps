package com.mayank.shaadiplanner.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Date formatting in the app's current language (month names localise; digits stay Latin). */
object Dates {
    fun locale(): Locale = Locale.getDefault().let {
        if (it.language == "hi") Locale.Builder().setLanguage("hi").setRegion("IN").setExtension('u', "nu-latn").build() else Locale("en", "IN")
    }
    private fun f(p: String) = DateTimeFormatter.ofPattern(p, locale())
    fun date(d: LocalDate): String = d.format(f("d MMM yyyy"))
    fun shortDate(d: LocalDate): String = d.format(f("d MMM"))
    /** Short weekday names starting Monday. */
    fun weekdays(): List<String> = java.time.DayOfWeek.entries.map { it.getDisplayName(java.time.format.TextStyle.SHORT, locale()) }
    fun dayLabel(d: LocalDate): String = d.format(f("EEE, d MMM"))
    fun month(m: YearMonth): String = m.format(f("MMMM yyyy"))
    fun shortMonth(m: YearMonth): String = m.format(f("MMM"))
    fun hour(h: Int): String = java.time.LocalTime.of(h, 0).format(f("h:mm a"))
    fun time(t: java.time.LocalTime): String = t.format(f("h:mm a"))
}
