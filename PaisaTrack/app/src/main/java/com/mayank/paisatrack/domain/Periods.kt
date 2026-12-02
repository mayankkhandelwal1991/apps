package com.mayank.paisatrack.domain

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Calendar helpers in the device time zone (passed in so tests are deterministic). */
object Periods {
    fun monthOf(millis: Long, zone: ZoneId): YearMonth = YearMonth.from(Instant.ofEpochMilli(millis).atZone(zone))

    /** [start, end) of the month in epoch millis. */
    fun monthRange(month: YearMonth, zone: ZoneId): LongRange {
        val start = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start until end
    }

    fun dayOf(millis: Long, zone: ZoneId): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    /** Days left in [month] counting today, when today is inside it; the whole month if it is in the future; 0 if past. */
    fun daysLeft(month: YearMonth, today: LocalDate): Int = when {
        YearMonth.from(today) == month -> month.lengthOfMonth() - today.dayOfMonth + 1
        month.isAfter(YearMonth.from(today)) -> month.lengthOfMonth()
        else -> 0
    }
}
