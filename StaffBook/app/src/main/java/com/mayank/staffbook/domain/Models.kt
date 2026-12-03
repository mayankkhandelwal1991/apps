package com.mayank.staffbook.domain

import java.time.LocalDate
import java.time.YearMonth

/** [code]s are stored in the database and backups: never change them once released. */
enum class PayType(val code: String) {
    MONTHLY("monthly"), DAILY("daily");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/**
 * Attendance for one day. Monthly staff: an unmarked day counts as present (mark only absences).
 * Daily-wage staff: only marked present / half / leave days are paid.
 */
enum class Mark(val code: String, val short: String, val color: Long, val paidShare: Double) {
    PRESENT("p", "P", 0xFF2E7D32, 1.0),
    HALF("h", "½", 0xFFF2A541, 0.5),
    ABSENT("a", "A", 0xFFC62828, 0.0),
    LEAVE("l", "L", 0xFF1E88E5, 1.0),       // paid leave / weekly off
    UNPAID_LEAVE("u", "U", 0xFF78909C, 0.0);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** Money movements. [sign]: +1 adds to what the staff member has earned, −1 is money given to them. */
enum class EntryKind(val code: String, val emoji: String, val color: Long, val sign: Int) {
    SALARY("salary", "💰", 0xFF2E7D32, -1),
    ADVANCE("advance", "🤝", 0xFFE4572E, -1),
    BONUS("bonus", "🎁", 0xFF8E24AA, 1),
    OVERTIME("overtime", "⏱️", 0xFF3949AB, 1),
    DEDUCTION("deduction", "➖", 0xFF6D4C41, -1);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Staff(
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val role: String = "",
    val payType: PayType = PayType.MONTHLY,
    val ratePaise: Long,
    val joinDate: LocalDate,
    val leftDate: LocalDate? = null,
    val note: String = "",
) {
    val active: Boolean get() = leftDate == null
}

data class Attendance(val staffId: Long, val date: LocalDate, val mark: Mark)

data class Entry(
    val id: Long = 0,
    val staffId: Long,
    val kind: EntryKind,
    val date: LocalDate,
    val amountPaise: Long,
    val note: String = "",
)

object Validation {
    const val NAME_MAX = 40
    const val ROLE_MAX = 30
    const val NOTE_MAX = 120
    const val PHONE_MAX = 13
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 10..PHONE_MAX
}

/** One staff member's month: day counts, what they earned (to [MonthSummary.upTo]) and money given. */
data class MonthSummary(
    val month: YearMonth,
    val upTo: LocalDate?,              // null = month not started or outside employment
    val workDays: Int,                 // days employed in the month up to upTo
    val present: Int, val half: Int, val absent: Int, val leave: Int, val unpaid: Int, val unmarked: Int,
    val payableDays: Double,
    val earnedPaise: Long,
    val addedPaise: Long,              // bonus + overtime
    val givenPaise: Long,              // salary + advance + deduction
)

object Payroll {
    /** Employment days of [s] inside [month], up to [today]. */
    fun range(s: Staff, month: YearMonth, today: LocalDate): ClosedRange<LocalDate>? {
        val from = maxOf(month.atDay(1), s.joinDate)
        val to = listOfNotNull(month.atEndOfMonth(), today, s.leftDate).min()
        return if (from > to) null else from..to
    }

    fun month(s: Staff, month: YearMonth, attendance: List<Attendance>, entries: List<Entry>, today: LocalDate): MonthSummary {
        val r = range(s, month, today)
        val marks = attendance.filter { it.staffId == s.id && YearMonth.from(it.date) == month && r != null && it.date in r }.associate { it.date to it.mark }
        val days = if (r == null) 0 else (r.endInclusive.toEpochDay() - r.start.toEpochDay() + 1).toInt()
        val count = { m: Mark -> marks.values.count { it == m } }
        val unmarked = days - marks.size
        val paidMarked = marks.values.sumOf { it.paidShare }
        val payable = when (s.payType) {
            PayType.MONTHLY -> paidMarked + unmarked          // unmarked = present
            PayType.DAILY -> paidMarked
        }
        val earned = when (s.payType) {
            PayType.MONTHLY -> Math.round(s.ratePaise * payable / month.lengthOfMonth())
            PayType.DAILY -> Math.round(s.ratePaise * payable)
        }
        val mine = entries.filter { it.staffId == s.id && YearMonth.from(it.date) == month }
        return MonthSummary(
            month, r?.endInclusive, days, count(Mark.PRESENT), count(Mark.HALF), count(Mark.ABSENT), count(Mark.LEAVE), count(Mark.UNPAID_LEAVE), unmarked,
            payable, earned, mine.filter { it.kind.sign > 0 }.sumOf { it.amountPaise }, mine.filter { it.kind.sign < 0 }.sumOf { it.amountPaise },
        )
    }

    /** Owed to the staff member right now (negative = advance not yet recovered). */
    fun balance(s: Staff, attendance: List<Attendance>, entries: List<Entry>, today: LocalDate): Long {
        var m = YearMonth.from(s.joinDate)
        val last = YearMonth.from(listOfNotNull(today, s.leftDate).min())
        var earned = 0L
        var guard = 0
        while (m <= last && guard++ < 1200) { earned += month(s, m, attendance, emptyList(), today).earnedPaise; m = m.plusMonths(1) }
        val mine = entries.filter { it.staffId == s.id }
        return earned + mine.sumOf { it.kind.sign * it.amountPaise }
    }

    /** Daily-wage staff not yet marked for [day] (monthly staff need marking only when absent). */
    fun unmarkedDaily(staff: List<Staff>, attendance: List<Attendance>, day: LocalDate): List<Staff> {
        val marked = attendance.filter { it.date == day }.map { it.staffId }.toSet()
        return staff.filter { it.active && it.payType == PayType.DAILY && it.joinDate <= day && it.id !in marked }
    }
}
