package com.mayank.gymdesk.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** [code]s are stored in the database and backups: never change them once released. */
enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), OTHER("other", "🏦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** A plan members can buy, e.g. "Monthly" 1 month ₹1,000, "Quarterly" 3 months ₹2,700. [days] used when [months] is 0. */
data class Plan(val id: Long = 0, val name: String, val months: Int, val days: Int = 0, val pricePaise: Long, val archived: Boolean = false) {
    /** Last day of a membership on this plan starting on [start]. */
    fun endFor(start: LocalDate): LocalDate = (if (months > 0) start.plusMonths(months.toLong()) else start.plusDays(days.toLong())).minusDays(1)
}

data class Member(
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val batch: String = "",       // e.g. "Morning 6 am", "Zumba"
    val note: String = "",
    val joined: LocalDate,
)

/** One period a member has paid (or owes) for. [planName] is copied so renaming a plan keeps history. */
data class Membership(val id: Long = 0, val memberId: Long, val planName: String, val start: LocalDate, val end: LocalDate, val pricePaise: Long)

data class Payment(val id: Long = 0, val memberId: Long, val date: LocalDate, val amountPaise: Long, val mode: PayMode = PayMode.CASH, val note: String = "")

data class CheckIn(val memberId: Long, val date: LocalDate)

enum class Status { ACTIVE, ENDING, EXPIRED, NONE }

data class MemberCard(val member: Member, val current: Membership?, val latest: Membership?, val charged: Long, val paid: Long, val checkedInToday: Boolean, val today: LocalDate) {
    val due: Long get() = (charged - paid).coerceAtLeast(0)
    val advance: Long get() = (paid - charged).coerceAtLeast(0)
    /** Days left including today (0 = ends today); negative = days since it ended. */
    val daysLeft: Int? get() = latest?.let { ChronoUnit.DAYS.between(today, it.end).toInt() }
    val status: Status get() = when {
        latest == null -> Status.NONE
        latest.end < today -> Status.EXPIRED
        current == null -> Status.ACTIVE   // next period starts later; still a member
        (daysLeft ?: 0) <= Members.ENDING_DAYS -> Status.ENDING
        else -> Status.ACTIVE
    }
}

object Members {
    const val ENDING_DAYS = 7

    fun cards(members: List<Member>, ships: List<Membership>, pays: List<Payment>, checks: List<CheckIn>, today: LocalDate): List<MemberCard> {
        val byMember = ships.groupBy { it.memberId }
        val paid = pays.groupBy { it.memberId }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        val inToday = checks.filter { it.date == today }.map { it.memberId }.toSet()
        return members.map { m ->
            val l = byMember[m.id].orEmpty()
            MemberCard(m, l.firstOrNull { today in it.start..it.end }, l.maxByOrNull { it.end }, l.sumOf { it.pricePaise }, paid[m.id] ?: 0, m.id in inToday, today)
        }
    }

    /** Where a renewal starts: the day after the latest period, or today if that has already passed. */
    fun renewStart(latest: Membership?, today: LocalDate): LocalDate = latest?.end?.plusDays(1)?.takeIf { it > today } ?: today
}

object Validation {
    const val NAME_MAX = 40
    const val BATCH_MAX = 30
    const val NOTE_MAX = 200
    const val PLAN_MAX = 30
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
