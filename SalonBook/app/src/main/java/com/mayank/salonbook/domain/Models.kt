package com.mayank.salonbook.domain

import java.time.LocalDate
import java.time.LocalTime

/** [code]s are stored in the database and backups: never change them once released. */
enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), CARD("card", "💳");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class VisitStatus(val code: String) {
    BOOKED("booked"), DONE("done"), CANCELLED("cancelled"), NO_SHOW("noshow");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Service(val id: Long = 0, val name: String, val pricePaise: Long, val minutes: Int = 30, val archived: Boolean = false)

data class Customer(val id: Long = 0, val name: String, val phone: String = "", val note: String = "", val since: LocalDate)

/** A service on a visit, with the price charged then (service prices can change later). */
data class Item(val name: String, val pricePaise: Long)

/**
 * A booking or walk-in. [customerId] null = walk-in without a saved customer ([name] is shown).
 * [paidPaise] is what was received; [discountPaise] comes off the items' total.
 */
data class Visit(
    val id: Long = 0,
    val customerId: Long?,
    val name: String,
    val date: LocalDate,
    val minute: Int,
    val minutes: Int,
    val items: List<Item>,
    val staff: String = "",
    val status: VisitStatus = VisitStatus.BOOKED,
    val discountPaise: Long = 0,
    val paidPaise: Long = 0,
    val mode: PayMode = PayMode.CASH,
    val note: String = "",
) {
    val time: LocalTime get() = LocalTime.of(minute / 60, minute % 60)
    val subtotal: Long get() = items.sumOf { it.pricePaise }
    val total: Long get() = (subtotal - discountPaise).coerceAtLeast(0)
    val due: Long get() = if (status == VisitStatus.DONE) (total - paidPaise).coerceAtLeast(0) else 0
    val end: LocalTime get() = time.plusMinutes(minutes.toLong())
}

data class CustomerCard(val customer: Customer, val visits: Int, val spent: Long, val due: Long, val last: LocalDate?, val next: Visit?)

object Salon {
    fun cards(customers: List<Customer>, visits: List<Visit>, today: LocalDate): List<CustomerCard> {
        val by = visits.groupBy { it.customerId }
        return customers.map { c ->
            val v = by[c.id].orEmpty()
            val done = v.filter { it.status == VisitStatus.DONE }
            CustomerCard(c, done.size, done.sumOf { it.paidPaise }, done.sumOf { it.due }, done.maxOfOrNull { it.date },
                v.filter { it.status == VisitStatus.BOOKED && it.date >= today }.minWithOrNull(compareBy<Visit> { it.date }.thenBy { it.minute }))
        }
    }

    /** Received in [visits] that are done, by mode. */
    fun byMode(visits: List<Visit>): Map<PayMode, Long> = visits.filter { it.status == VisitStatus.DONE && it.paidPaise > 0 }
        .groupBy { it.mode }.mapValues { (_, l) -> l.sumOf { it.paidPaise } }

    /** Service name → (times, value), most valuable first. */
    fun byService(visits: List<Visit>): List<Triple<String, Int, Long>> = visits.filter { it.status == VisitStatus.DONE }.flatMap { it.items }
        .groupBy { it.name }.map { (n, l) -> Triple(n, l.size, l.sumOf { it.pricePaise }) }.sortedByDescending { it.third }

    fun byStaff(visits: List<Visit>): List<Pair<String, Long>> = visits.filter { it.status == VisitStatus.DONE && it.staff.isNotBlank() }
        .groupBy { it.staff }.map { (n, l) -> n to l.sumOf { it.total } }.sortedByDescending { it.second }
}

object Validation {
    const val NAME_MAX = 40
    const val SERVICE_MAX = 30
    const val STAFF_MAX = 20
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
