package com.mayank.orderbook.domain

import java.time.LocalDate
import java.time.LocalTime

/** [code]s are stored in the database and backups: never change them once released. */
enum class Status(val code: String, val emoji: String, val color: Long, val open: Boolean) {
    NEW("new", "🆕", 0xFF1E88E5, true),
    MAKING("making", "👩‍🍳", 0xFF8E24AA, true),
    READY("ready", "✅", 0xFF00897B, true),
    DELIVERED("delivered", "📦", 0xFF2E7D32, false),
    CANCELLED("cancelled", "🚫", 0xFF78909C, false);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), OTHER("other", "🏦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Order(
    val id: Long = 0,
    val customer: String,
    val phone: String = "",
    val title: String,                // what: "Chocolate cake 1 kg", "2 blouses"
    val details: String = "",         // design, size, address, instructions
    val amountPaise: Long = 0,        // total price (0 = not decided yet)
    val due: LocalDate,
    val time: LocalTime? = null,
    val status: Status = Status.NEW,
    val created: LocalDate,
)

data class Payment(val id: Long = 0, val orderId: Long, val date: LocalDate, val amountPaise: Long, val mode: PayMode = PayMode.CASH, val note: String = "")

data class OrderCard(val order: Order, val paid: Long) {
    val balance: Long get() = (order.amountPaise - paid).coerceAtLeast(0)
    val overpaid: Long get() = (paid - order.amountPaise).coerceAtLeast(0)
}

object Validation {
    const val NAME_MAX = 40
    const val TITLE_MAX = 60
    const val DETAILS_MAX = 500
    const val NOTE_MAX = 120
    const val PHONE_MAX = 15
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanMultiline(s: String, max: Int): String = s.lines().joinToString("\n") { it.trim() }.trim().take(max)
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

object Orders {
    fun cards(orders: List<Order>, payments: List<Payment>): List<OrderCard> {
        val paid = payments.groupBy { it.orderId }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        return orders.map { OrderCard(it, paid[it.id] ?: 0) }
    }

    /** Open orders soonest first (by date, then time; no time = end of day). */
    val bySchedule: Comparator<OrderCard> = compareBy({ it.order.due }, { it.order.time ?: LocalTime.MAX }, { it.order.id })

    /** Orders not yet delivered or cancelled whose date has passed. */
    fun late(c: List<OrderCard>, today: LocalDate) = c.filter { it.order.status.open && it.order.due < today }.sortedWith(bySchedule)
    fun on(c: List<OrderCard>, day: LocalDate) = c.filter { it.order.status.open && it.order.due == day }.sortedWith(bySchedule)
    fun after(c: List<OrderCard>, day: LocalDate) = c.filter { it.order.status.open && it.order.due > day }.sortedWith(bySchedule)

    /** Money still to collect: delivered orders first, then open ones. */
    fun dues(c: List<OrderCard>) = c.filter { it.order.status != Status.CANCELLED && it.balance > 0 }
        .sortedWith(compareBy({ it.order.status != Status.DELIVERED }, { it.order.due }))
}
