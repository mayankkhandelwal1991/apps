package com.mayank.tiffinbook.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** [code]s are stored in the database and backups: never change them once released. */
enum class Meal(val code: String, val emoji: String, val bit: Int) {
    BREAKFAST("b", "☕", 0), LUNCH("l", "🍱", 1), DINNER("d", "🍲", 2);
    companion object {
        fun fromCode(c: String) = entries.firstOrNull { it.code == c }
        fun of(mask: Int) = entries.filter { mask and (1 shl it.bit) != 0 }
    }
}

/** PER_TIFFIN: each tiffin is billed. MONTHLY: a fixed monthly plan (skipped tiffins can be cut). */
enum class Plan(val code: String) {
    PER_TIFFIN("tiffin"), MONTHLY("month");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/**
 * A customer of the tiffin service. [meals] is a bitmask of [Meal.bit]s, [tiffins] the usual count per meal,
 * [days] a bitmask of weekdays (bit 0 = Monday … bit 6 = Sunday). [end] is the last day for a customer who stopped.
 */
data class Customer(
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val note: String = "",
    val meals: Int = 1 shl Meal.LUNCH.bit,
    val tiffins: Int = 1,
    val plan: Plan = Plan.PER_TIFFIN,
    val days: Int = ALL_DAYS,
    val deductSkips: Boolean = false,
    val start: LocalDate,
    val end: LocalDate? = null,
) {
    fun comesOn(d: DayOfWeek) = days and (1 shl (d.value - 1)) != 0
    fun activeOn(d: LocalDate) = d >= start && (end == null || d <= end)
    fun has(m: Meal) = meals and (1 shl m.bit) != 0
    val stopped: Boolean get() = end != null

    companion object {
        const val ALL_DAYS = 0b1111111
        const val MAX_TIFFINS = 20
    }
}

/** Price from [from] onwards: per tiffin (PER_TIFFIN) or per month (MONTHLY). */
data class Rate(val id: Long = 0, val customerId: Long, val from: LocalDate, val paise: Long)

/** A meal that differs from usual: [count] 0 = skipped. */
data class MealEntry(val customerId: Long, val date: LocalDate, val meal: Meal, val count: Int)

data class Payment(val id: Long = 0, val customerId: Long, val date: LocalDate, val amountPaise: Long, val mode: PayMode = PayMode.CASH, val note: String = "")

enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), OTHER("other", "🏦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class MonthBill(val month: YearMonth, val tiffins: Int, val skipped: Int, val extra: Int, val amountPaise: Long, val rates: List<Long>, val skippedDays: List<LocalDate>)

data class CustomerCard(val customer: Customer, val rate: Long, val billed: Long, val paid: Long) {
    val balance: Long get() = billed - paid
}

object Bills {
    fun rateOn(rates: List<Rate>, d: LocalDate): Long = rates.filter { it.from <= d }.maxByOrNull { it.from }?.paise ?: rates.minByOrNull { it.from }?.paise ?: 0

    fun usual(c: Customer, d: LocalDate, m: Meal): Int = if (c.activeOn(d) && c.comesOn(d.dayOfWeek) && c.has(m)) c.tiffins else 0

    fun countOn(c: Customer, d: LocalDate, m: Meal, changes: Map<Pair<LocalDate, Meal>, Int>): Int {
        if (!c.activeOn(d)) return 0
        return changes[d to m] ?: usual(c, d, m)
    }

    fun changesOf(entries: List<MealEntry>, customerId: Long) = entries.filter { it.customerId == customerId }.associate { (it.date to it.meal) to it.count }

    fun month(c: Customer, rates: List<Rate>, entries: List<MealEntry>, m: YearMonth, today: LocalDate): MonthBill {
        val changes = changesOf(entries, c.id)
        val last = minOf(m.atEndOfMonth(), today)
        var tiffins = 0; var skipped = 0; var extra = 0; var amount = 0L; var activeDays = 0
        val used = LinkedHashSet<Long>(); val skippedDays = LinkedHashSet<LocalDate>()
        var d = m.atDay(1)
        while (d <= last) {
            if (c.activeOn(d)) {
                activeDays++
                for (meal in Meal.entries) {
                    val u = usual(c, d, meal)
                    val n = countOn(c, d, meal, changes)
                    tiffins += n
                    if (n < u) { skipped += u - n; skippedDays += d }
                    if (n > u) extra += n - u
                    if (c.plan == Plan.PER_TIFFIN && n > 0) { val r = rateOn(rates, d); used += r; amount += n * r }
                }
            }
            d = d.plusDays(1)
        }
        if (c.plan == Plan.MONTHLY && activeDays > 0) {
            val r = rateOn(rates, last)
            used += r
            val len = m.lengthOfMonth()
            val perDay = (Meal.of(c.meals).size * c.tiffins).coerceAtLeast(1)
            // Prorated for start / stop; each skipped tiffin cut at (monthly ÷ days ÷ tiffins a day); extra tiffins added at the same price.
            var a = r * activeDays / len
            if (c.deductSkips) a -= r * skipped / (len.toLong() * perDay)
            a += r * extra / (len.toLong() * perDay)
            amount = a.coerceAtLeast(0)
        }
        return MonthBill(m, tiffins, skipped, extra, amount, used.toList(), skippedDays.toList())
    }

    fun billedTotal(c: Customer, rates: List<Rate>, entries: List<MealEntry>, today: LocalDate): Long {
        if (c.start > today) return 0
        var m = YearMonth.from(c.start)
        val end = YearMonth.from(minOf(today, c.end ?: today))
        var sum = 0L
        while (m <= end) { sum += month(c, rates, entries, m, today).amountPaise; m = m.plusMonths(1) }
        return sum
    }

    fun cards(customers: List<Customer>, rates: List<Rate>, entries: List<MealEntry>, payments: List<Payment>, today: LocalDate): List<CustomerCard> {
        val r = rates.groupBy { it.customerId }
        val e = entries.groupBy { it.customerId }
        val p = payments.groupBy { it.customerId }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        return customers.map { c ->
            val cr = r[c.id].orEmpty()
            CustomerCard(c, rateOn(cr, today), billedTotal(c, cr, e[c.id].orEmpty(), today), p[c.id] ?: 0)
        }
    }

    /** Tiffins to cook for each meal on [d]. */
    fun kitchen(customers: List<Customer>, entries: List<MealEntry>, d: LocalDate): Map<Meal, Int> {
        val changes = entries.filter { it.date == d }.associate { (it.customerId to it.meal) to it.count }
        return Meal.entries.associateWith { m -> customers.sumOf { c -> if (!c.activeOn(d)) 0 else changes[c.id to m] ?: usual(c, d, m) } }
    }
}

object Validation {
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
