package com.mayank.kiraayabook.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** [code]s are stored in the database and backups: never change them once released. */
enum class ChargeKind(val code: String, val emoji: String, val color: Long) {
    RENT("rent", "🏠", 0xFF5B3FA0),
    ELECTRICITY("electricity", "💡", 0xFFF2A541),
    WATER("water", "💧", 0xFF1E88E5),
    MAINTENANCE("maintenance", "🏢", 0xFF607D8B),
    REPAIR("repair", "🛠️", 0xFF6D4C41),
    LATE_FEE("late_fee", "⏰", 0xFFC62828),
    OTHER("other", "🧾", 0xFF78909C);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), BANK("bank", "🏦"), CHEQUE("cheque", "🧾");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/**
 * A tenant renting [unit]. Rent of [rentPaise] falls due on [dueDay] (1–28) every month from
 * [startDate]'s month until [endDate]'s month (moved out). Changing the rent affects new months only.
 */
data class Tenant(
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val unit: String = "",
    val rentPaise: Long,
    val depositPaise: Long = 0,
    val dueDay: Int = 5,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val note: String = "",
) {
    val active: Boolean get() = endDate == null
}

/** Something the tenant owes. Rent rows carry [rentMonth] (one per month); a waived rent has amount 0. */
data class Charge(
    val id: Long = 0,
    val tenantId: Long,
    val kind: ChargeKind,
    val date: LocalDate,
    val amountPaise: Long,
    val note: String = "",
    val rentMonth: YearMonth? = null,
)

data class Payment(
    val id: Long = 0,
    val tenantId: Long,
    val date: LocalDate,
    val amountPaise: Long,
    val mode: PayMode = PayMode.CASH,
    val note: String = "",
)

enum class RentStatus { CLEAR, DUE, LATE }

/** Where a tenant stands: [unpaidSince] is the date of the oldest charge not covered by payments. */
data class Account(
    val tenant: Tenant,
    val charged: Long,
    val paid: Long,
    val unpaidSince: LocalDate?,
    val status: RentStatus,
    val daysLate: Int,
) {
    val balance: Long get() = charged - paid
}

object Validation {
    const val NAME_MAX = 40
    const val UNIT_MAX = 40
    const val NOTE_MAX = 120
    const val PHONE_MAX = 13
    const val REMIND_BEFORE_DAYS = 3

    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    /** Keeps digits and a leading +; "" when empty. Valid: 10–13 digits. */
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 10..PHONE_MAX
}

object Rent {
    fun dueDate(dueDay: Int, month: YearMonth): LocalDate = month.atDay(dueDay.coerceIn(1, month.lengthOfMonth()))

    /** Months that should carry a rent charge up to [today]'s month (inclusive), until the move-out month. */
    fun months(t: Tenant, today: LocalDate): List<YearMonth> {
        val first = YearMonth.from(t.startDate)
        val last = listOfNotNull(YearMonth.from(today), t.endDate?.let { YearMonth.from(it) }).min()
        val out = ArrayList<YearMonth>()
        var m = first
        while (m <= last && out.size < 1200) { out += m; m = m.plusMonths(1) }
        return out
    }

    /** Rent charges missing for [t] (given the months already charged). */
    fun missing(t: Tenant, charged: Set<YearMonth>, today: LocalDate): List<Charge> =
        months(t, today).filter { it !in charged }.map {
            // The first month's rent falls due on the move-in day when that is after the due day.
            val due = dueDate(t.dueDay, it).let { d -> if (it == YearMonth.from(t.startDate) && d < t.startDate) t.startDate else d }
            Charge(0, t.id, ChargeKind.RENT, due, t.rentPaise, "", it)
        }

    /** Payments cover the oldest charges first. */
    fun account(t: Tenant, charges: List<Charge>, payments: List<Payment>, today: LocalDate): Account {
        val mine = charges.filter { it.tenantId == t.id && it.amountPaise > 0 }.sortedWith(compareBy<Charge> { it.date }.thenBy { it.id })
        val paid = payments.filter { it.tenantId == t.id }.sumOf { it.amountPaise }
        var left = paid
        var unpaidSince: LocalDate? = null
        for (c in mine) {
            if (left >= c.amountPaise) left -= c.amountPaise
            else { unpaidSince = c.date; break }
        }
        val charged = mine.sumOf { it.amountPaise }
        val status = when {
            charged - paid <= 0 || unpaidSince == null -> RentStatus.CLEAR
            unpaidSince < today -> RentStatus.LATE
            else -> RentStatus.DUE
        }
        val late = if (status == RentStatus.LATE) ChronoUnit.DAYS.between(unpaidSince, today).toInt() else 0
        return Account(t, charged, paid, if (status == RentStatus.CLEAR) null else unpaidSince, status, late)
    }

    /** Remind when money is owed and the oldest unpaid charge is due within [Validation.REMIND_BEFORE_DAYS] days or late. */
    fun needsReminder(a: Account, today: LocalDate): Boolean =
        a.balance > 0 && a.unpaidSince != null && !a.unpaidSince.isAfter(today.plusDays(Validation.REMIND_BEFORE_DAYS.toLong()))

    fun daysUntil(d: LocalDate, today: LocalDate) = ChronoUnit.DAYS.between(today, d).toInt()
}
