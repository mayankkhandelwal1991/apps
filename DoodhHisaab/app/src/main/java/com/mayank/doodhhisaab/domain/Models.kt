package com.mayank.doodhhisaab.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** [code]s are stored in the database and backups: never change them once released. */
enum class Measure(val code: String, val step: Int) {
    LITRE("l", 250), KG("kg", 250), PACKET("packet", 1000), PIECE("piece", 1000), CAN("can", 1000), COPY("copy", 1000), VISIT("visit", 1000);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** PER_UNIT: quantity × rate each day. MONTHLY: a fixed amount a month (maid, cook, cable), absences counted. */
enum class Mode(val code: String) {
    PER_UNIT("unit"), MONTHLY("month");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class Kind(val code: String, val emoji: String, val color: Long, val mode: Mode, val unit: Measure, val usual: Int) {
    MILK("milk", "🥛", 0xFF1E88E5, Mode.PER_UNIT, Measure.LITRE, 1000),
    CURD("curd", "🥣", 0xFF8D6E63, Mode.PER_UNIT, Measure.KG, 500),
    NEWSPAPER("paper", "📰", 0xFF546E7A, Mode.PER_UNIT, Measure.COPY, 1000),
    WATER("water", "💧", 0xFF00ACC1, Mode.PER_UNIT, Measure.CAN, 1000),
    BREAD("bread", "🍞", 0xFFF57C00, Mode.PER_UNIT, Measure.PACKET, 1000),
    MAID("maid", "🧹", 0xFF8E24AA, Mode.MONTHLY, Measure.VISIT, 1000),
    COOK("cook", "🍳", 0xFFE53935, Mode.MONTHLY, Measure.VISIT, 1000),
    OTHER("other", "📦", 0xFF43A047, Mode.PER_UNIT, Measure.PIECE, 1000);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/**
 * Something that comes every day (milk, newspaper, maid). [usualMilli] is the usual quantity in thousandths
 * (1500 = 1.5 L). [days] is a bitmask of weekdays it comes (bit 0 = Monday … bit 6 = Sunday).
 * [end] is the last day for a stopped service.
 */
data class Service(
    val id: Long = 0,
    val name: String,
    val kind: Kind,
    val mode: Mode,
    val unit: Measure,
    val usualMilli: Int,
    val days: Int = ALL_DAYS,
    val deductAbsence: Boolean = false,
    val phone: String = "",
    val start: LocalDate,
    val end: LocalDate? = null,
) {
    fun comesOn(d: DayOfWeek) = days and (1 shl (d.value - 1)) != 0
    fun activeOn(d: LocalDate) = d >= start && (end == null || d <= end)
    val stopped: Boolean get() = end != null

    companion object { const val ALL_DAYS = 0b1111111 }
}

/** Price from [from] onwards: per unit (PER_UNIT) or per month (MONTHLY). */
data class Rate(val id: Long = 0, val serviceId: Long, val from: LocalDate, val paise: Long)

/** A day that differs from usual: [qtyMilli] 0 = not delivered / absent. */
data class DayEntry(val serviceId: Long, val date: LocalDate, val qtyMilli: Int)

data class Payment(val id: Long = 0, val serviceId: Long, val date: LocalDate, val amountPaise: Long, val note: String = "")

/** One service's bill for a month, counted up to [upTo] (today for the running month). */
data class MonthBill(
    val month: YearMonth,
    val deliveredDays: Int,
    val missedDays: Int,
    val totalMilli: Long,
    val amountPaise: Long,
    val rates: List<Long>,
    val missed: List<LocalDate>,
    val extra: List<LocalDate>,
)

data class ServiceCard(val service: Service, val rate: Long, val billed: Long, val paid: Long) {
    val balance: Long get() = billed - paid
}

object Qty {
    /** 1500 -> "1.5", 250 -> "0.25", 2000 -> "2". */
    fun format(milli: Long): String {
        val whole = milli / 1000
        val frac = (milli % 1000).toString().padStart(3, '0').trimEnd('0')
        return if (frac.isEmpty()) whole.toString() else "$whole.$frac"
    }
    fun format(milli: Int) = format(milli.toLong())

    /** "1.5" -> 1500; null when empty, malformed, negative or above 999. */
    fun parse(s: String): Int? {
        val t = s.trim().replace(',', '.')
        if (!Regex("""^\d{1,3}(\.\d{0,3})?$""").matches(t)) return null
        val parts = t.split('.')
        val milli = parts[0].toInt() * 1000 + parts.getOrNull(1).orEmpty().padEnd(3, '0').take(3).ifEmpty { "0" }.toInt()
        return milli
    }
}

object Bills {
    fun rateOn(rates: List<Rate>, d: LocalDate): Long = rates.filter { it.from <= d }.maxByOrNull { it.from }?.paise ?: rates.minByOrNull { it.from }?.paise ?: 0

    /** Quantity on [d]: the changed amount if there is one, else the usual amount on delivery days, else 0. */
    fun qtyOn(s: Service, d: LocalDate, changes: Map<LocalDate, Int>): Int {
        if (!s.activeOn(d)) return 0
        return changes[d] ?: if (s.comesOn(d.dayOfWeek)) s.usualMilli else 0
    }

    fun month(s: Service, rates: List<Rate>, entries: List<DayEntry>, m: YearMonth, today: LocalDate): MonthBill {
        val changes = entries.filter { it.serviceId == s.id }.associate { it.date to it.qtyMilli }
        val last = minOf(m.atEndOfMonth(), today)
        var delivered = 0; var total = 0L; var amount = 0L
        val missed = ArrayList<LocalDate>(); val extra = ArrayList<LocalDate>(); val used = LinkedHashSet<Long>()
        var activeDays = 0
        var d = m.atDay(1)
        while (d <= last) {
            if (s.activeOn(d)) {
                activeDays++
                val q = qtyOn(s, d, changes)
                val usual = if (s.comesOn(d.dayOfWeek)) s.usualMilli else 0
                if (q > 0) delivered++
                if (q == 0 && usual > 0) missed += d
                if (q > usual && s.mode == Mode.PER_UNIT) extra += d
                total += q
                if (s.mode == Mode.PER_UNIT) {
                    val r = rateOn(rates, d)
                    used += r
                    amount += q * r / 1000
                }
            }
            d = d.plusDays(1)
        }
        if (s.mode == Mode.MONTHLY && activeDays > 0) {
            // Whole month's pay once the month is over; while it runs, the part for days so far. Prorated for start / stop.
            val r = rateOn(rates, last)
            used += r
            val len = m.lengthOfMonth()
            val payDays = activeDays - if (s.deductAbsence) missed.size else 0
            amount = r * payDays.coerceAtLeast(0) / len
        }
        return MonthBill(m, delivered, missed.size, total, amount, used.toList(), missed, extra)
    }

    /** Everything billed from the start up to [today]. */
    fun billedTotal(s: Service, rates: List<Rate>, entries: List<DayEntry>, today: LocalDate): Long {
        if (s.start > today) return 0
        var m = YearMonth.from(s.start)
        val end = YearMonth.from(minOf(today, s.end ?: today))
        var sum = 0L
        while (m <= end) { sum += month(s, rates, entries, m, today).amountPaise; m = m.plusMonths(1) }
        return sum
    }

    fun cards(services: List<Service>, rates: List<Rate>, entries: List<DayEntry>, payments: List<Payment>, today: LocalDate): List<ServiceCard> {
        val r = rates.groupBy { it.serviceId }
        val e = entries.groupBy { it.serviceId }
        val p = payments.groupBy { it.serviceId }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        return services.map { s ->
            val sr = r[s.id].orEmpty()
            ServiceCard(s, rateOn(sr, today), billedTotal(s, sr, e[s.id].orEmpty(), today), p[s.id] ?: 0)
        }
    }
}

object Validation {
    const val NAME_MAX = 30
    const val NOTE_MAX = 120
    const val PHONE_MAX = 15
    const val QTY_MAX = 99_000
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
