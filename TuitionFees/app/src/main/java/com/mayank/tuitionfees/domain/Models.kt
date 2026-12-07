package com.mayank.tuitionfees.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

/** [code]s are stored in the database and backups: never change them once released. */
enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), OTHER("other", "🏦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** A class group, e.g. "Class 10 Maths", meeting on [days] (bit 0 = Monday … bit 6 = Sunday) at [time]. */
data class Batch(val id: Long = 0, val name: String, val days: Int = MON_TO_SAT, val time: LocalTime? = null, val feePaise: Long = 0) {
    fun meetsOn(d: DayOfWeek) = days and (1 shl (d.value - 1)) != 0
    companion object { const val MON_TO_SAT = 0b0111111 }
}

data class Student(
    val id: Long = 0,
    val name: String,
    val parent: String = "",
    val phone: String = "",
    val batchId: Long? = null,
    val note: String = "",
    val joined: LocalDate,
    val left: LocalDate? = null,
) {
    fun activeIn(m: YearMonth) = YearMonth.from(joined) <= m && (left == null || YearMonth.from(left) >= m)
    fun activeOn(d: LocalDate) = d >= joined && (left == null || d <= left)
}

/** Monthly fee from [from] onwards. */
data class Fee(val id: Long = 0, val studentId: Long, val from: YearMonth, val paise: Long)

/** A payment counted towards the fee of [month]. */
data class Payment(val id: Long = 0, val studentId: Long, val month: YearMonth, val date: LocalDate, val amountPaise: Long, val mode: PayMode = PayMode.CASH, val note: String = "")

data class Attendance(val studentId: Long, val date: LocalDate, val present: Boolean)

data class MonthFee(val month: YearMonth, val fee: Long, val paid: Long) {
    val due: Long get() = (fee - paid).coerceAtLeast(0)
    val status: FeeStatus get() = when { fee == 0L && paid == 0L -> FeeStatus.NONE; paid >= fee -> FeeStatus.PAID; paid > 0 -> FeeStatus.PARTIAL; else -> FeeStatus.UNPAID }
}

enum class FeeStatus { PAID, PARTIAL, UNPAID, NONE }

data class StudentCard(val student: Student, val batch: Batch?, val months: List<MonthFee>, val feeNow: Long) {
    val due: Long get() = months.sumOf { it.due }
    val unpaidMonths: List<MonthFee> get() = months.filter { it.due > 0 }
    fun inMonth(m: YearMonth): MonthFee? = months.firstOrNull { it.month == m }
}

object Fees {
    fun feeFor(fees: List<Fee>, m: YearMonth): Long = fees.filter { it.from <= m }.maxByOrNull { it.from }?.paise ?: fees.minByOrNull { it.from }?.paise ?: 0

    /** Each month from joining up to [upTo] (or leaving), with its fee and what was paid for it. */
    fun months(s: Student, fees: List<Fee>, pays: List<Payment>, upTo: YearMonth): List<MonthFee> {
        val paid = pays.groupBy { it.month }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        val out = ArrayList<MonthFee>()
        var m = YearMonth.from(s.joined)
        val last = minOf(upTo, s.left?.let(YearMonth::from) ?: upTo)
        while (m <= last) { out += MonthFee(m, feeFor(fees, m), paid[m] ?: 0); m = m.plusMonths(1) }
        // Payments for months outside the range (e.g. paid ahead) still count.
        paid.filterKeys { k -> out.none { it.month == k } }.forEach { (k, v) -> out += MonthFee(k, 0, v) }
        return out.sortedBy { it.month }
    }

    fun cards(students: List<Student>, batches: List<Batch>, fees: List<Fee>, pays: List<Payment>, today: LocalDate): List<StudentCard> {
        val b = batches.associateBy { it.id }
        val f = fees.groupBy { it.studentId }; val p = pays.groupBy { it.studentId }
        val now = YearMonth.from(today)
        return students.map { s -> StudentCard(s, s.batchId?.let(b::get), months(s, f[s.id].orEmpty(), p[s.id].orEmpty(), now), feeFor(f[s.id].orEmpty(), now)) }
    }

    /** The oldest month still due, else the current month: where a new payment goes by default. */
    fun nextMonthToPay(c: StudentCard, today: LocalDate): YearMonth = c.unpaidMonths.firstOrNull()?.month ?: YearMonth.from(today)
}

object Validation {
    const val NAME_MAX = 40
    const val BATCH_MAX = 30
    const val NOTE_MAX = 120
    const val PHONE_MAX = 15
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 10..PHONE_MAX
}

object Phone {
    /** Digits with country code for a wa.me link, or null. Ten-digit numbers are taken as Indian (+91). */
    fun international(phone: String): String? {
        val plus = phone.trim().startsWith("+")
        var d = phone.filter(Char::isDigit)
        if (plus) return d.takeIf { it.length in 10..15 }
        if (d.length == 11 && d.startsWith("0")) d = d.drop(1)
        return when {
            d.length == 10 -> "91$d"
            d.length == 12 && d.startsWith("91") -> d
            else -> null
        }
    }
}
