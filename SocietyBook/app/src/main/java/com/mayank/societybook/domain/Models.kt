package com.mayank.societybook.domain

import java.time.LocalDate
import java.time.YearMonth

/** [code]s are stored in the database and backups: never change them once released. */
enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), CHEQUE("cheque", "🧾"), BANK("bank", "🏦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class Category(val code: String, val emoji: String) {
    SECURITY("security", "💂"), CLEANING("cleaning", "🧹"), ELECTRICITY("electricity", "💡"), WATER("water", "🚰"), LIFT("lift", "🛗"),
    REPAIRS("repairs", "🛠️"), GARDEN("garden", "🌳"), SALARY("salary", "👷"), EVENTS("events", "🎉"), OTHER("other", "📦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** The society itself: name and the fund's opening balance on [since]. */
data class Society(val name: String = "", val opening: Long = 0, val since: YearMonth)

/** A flat or shop. Maintenance is billed every month from [since] (until [until] if it left the list). */
data class Flat(
    val id: Long = 0, val number: String, val owner: String = "", val phone: String = "", val occupant: String = "",
    val since: YearMonth, val until: YearMonth? = null, val note: String = "",
) {
    fun billedIn(m: YearMonth) = since <= m && (until == null || m <= until)
}

/** Monthly maintenance of a flat from [from] on. */
data class Rate(val id: Long = 0, val flatId: Long, val from: YearMonth, val paise: Long)

/** A one-off charge on every flat billed in [month], e.g. "Painting fund ₹2,000". */
data class Levy(val id: Long = 0, val name: String, val month: YearMonth, val paise: Long)

data class Payment(val id: Long = 0, val flatId: Long, val month: YearMonth, val date: LocalDate, val amountPaise: Long, val mode: PayMode = PayMode.UPI, val note: String = "")

data class Expense(val id: Long = 0, val date: LocalDate, val category: Category, val amountPaise: Long, val paidTo: String = "", val mode: PayMode = PayMode.CASH, val note: String = "")

data class MonthBill(val month: YearMonth, val maintenance: Long, val levies: Long, val paid: Long) {
    val charge: Long get() = maintenance + levies
    val due: Long get() = (charge - paid).coerceAtLeast(0)
    val status: BillStatus get() = when { charge == 0L && paid == 0L -> BillStatus.NONE; paid >= charge -> BillStatus.PAID; paid > 0 -> BillStatus.PARTIAL; else -> BillStatus.UNPAID }
}

enum class BillStatus { PAID, PARTIAL, UNPAID, NONE }

data class FlatCard(val flat: Flat, val months: List<MonthBill>, val rateNow: Long) {
    val due: Long get() = months.sumOf { it.due }
    val unpaid: List<MonthBill> get() = months.filter { it.due > 0 }
    fun inMonth(m: YearMonth) = months.firstOrNull { it.month == m }
}

object Bills {
    fun rateFor(rates: List<Rate>, m: YearMonth): Long = rates.filter { it.from <= m }.maxByOrNull { it.from }?.paise ?: rates.minByOrNull { it.from }?.paise ?: 0

    fun months(f: Flat, rates: List<Rate>, levies: List<Levy>, pays: List<Payment>, upTo: YearMonth): List<MonthBill> {
        val paid = pays.groupBy { it.month }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        val lev = levies.groupBy { it.month }.mapValues { (_, l) -> l.sumOf { it.paise } }
        val out = ArrayList<MonthBill>()
        var m = f.since
        val last = minOf(upTo, f.until ?: upTo)
        while (m <= last) { out += MonthBill(m, rateFor(rates, m), lev[m] ?: 0, paid[m] ?: 0); m = m.plusMonths(1) }
        paid.filterKeys { k -> out.none { it.month == k } }.forEach { (k, v) -> out += MonthBill(k, 0, 0, v) }
        return out.sortedBy { it.month }
    }

    fun cards(flats: List<Flat>, rates: List<Rate>, levies: List<Levy>, pays: List<Payment>, upTo: YearMonth): List<FlatCard> {
        val r = rates.groupBy { it.flatId }; val p = pays.groupBy { it.flatId }
        return flats.map { f -> FlatCard(f, months(f, r[f.id].orEmpty(), levies, p[f.id].orEmpty(), upTo), rateFor(r[f.id].orEmpty(), upTo)) }
    }

    fun nextMonthToPay(c: FlatCard, today: LocalDate): YearMonth = c.unpaid.firstOrNull()?.month ?: YearMonth.from(today)

    /** "A-101" before "A-102" before "B-1", numbers compared as numbers. */
    val flatOrder: Comparator<Flat> = Comparator { a, b -> natural(a.number, b.number) }

    private fun natural(a: String, b: String): Int {
        val ra = Regex("\\d+|\\D+").findAll(a.lowercase()).map { it.value }.toList()
        val rb = Regex("\\d+|\\D+").findAll(b.lowercase()).map { it.value }.toList()
        for (i in 0 until minOf(ra.size, rb.size)) {
            val x = ra[i]; val y = rb[i]
            val c = if (x[0].isDigit() && y[0].isDigit()) (x.toBigInteger().compareTo(y.toBigInteger())) else x.compareTo(y)
            if (c != 0) return c
        }
        return ra.size - rb.size
    }
}

object Validation {
    const val NUMBER_MAX = 12
    const val NAME_MAX = 40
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
