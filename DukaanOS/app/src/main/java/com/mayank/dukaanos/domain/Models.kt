package com.mayank.dukaanos.domain

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToLong

/** [code]s are stored in the database and backups: never change them once released. */
enum class QtyUnit(val code: String) {
    PCS("pcs"), KG("kg"), GRAM("g"), LITRE("l"), ML("ml"), PACK("pack"), BOX("box"), DOZEN("dozen"), METRE("m"), PAIR("pair");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class PayMode(val code: String, val emoji: String, val color: Long) {
    CASH("cash", "💵", 0xFF2E7D32), UPI("upi", "📱", 0xFF5E35B1), CARD("card", "💳", 0xFF1E88E5), CREDIT("credit", "📒", 0xFFE4572E);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class MoveKind(val code: String) {
    PURCHASE("purchase"),   // stock bought: adds qty
    CORRECTION("correction"); // counted stock: qty is the change (can be negative)
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class ExpenseKind(val code: String, val emoji: String, val color: Long) {
    RENT("rent", "🏠", 0xFF8D6E63), SALARY("salary", "👷", 0xFF00897B), ELECTRICITY("electricity", "💡", 0xFFF2A541),
    TRANSPORT("transport", "🚚", 0xFF3949AB), PACKING("packing", "🛍️", 0xFF8E24AA), REPAIR("repair", "🔧", 0xFF546E7A),
    OTHER("other", "📌", 0xFF78909C);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** Quantities are stored in thousandths ("milli") so 0.25 kg or 1.5 litres are exact. */
object Qty {
    const val ONE = 1000L
    const val MAX = 10_000_000L * ONE

    fun parse(input: String): Long? {
        val s = input.trim().replace(",", "")
        if (s.isEmpty() || s.count { it == '.' } > 1 || s.any { !it.isDigit() && it != '.' }) return null
        val parts = s.split('.')
        val whole = parts[0].ifEmpty { "0" }.toLongOrNull() ?: return null
        val frac = parts.getOrNull(1).orEmpty()
        if (frac.length > 3) return null
        val v = whole * ONE + frac.padEnd(3, '0').ifEmpty { "0" }.toLong()
        return v.takeIf { it in 1..MAX }
    }

    /** Like parse, but 0 is allowed (stock counts). */
    fun parseCount(input: String): Long? = if (input.trim().let { it == "0" || it == "0.0" || it == "0.00" || it == "0.000" }) 0L else parse(input)

    fun format(milli: Long): String {
        val sign = if (milli < 0) "-" else ""
        val a = kotlin.math.abs(milli)
        val whole = a / ONE; val frac = a % ONE
        return sign + Money.groupIndian(whole) + if (frac == 0L) "" else "." + frac.toString().padStart(3, '0').trimEnd('0')
    }

    fun toEditable(milli: Long): String = (milli / ONE).toString() + (milli % ONE).let { if (it == 0L) "" else "." + it.toString().padStart(3, '0').trimEnd('0') }

    /** Price of [milli] units at [unitPaise] each, rounded to the paisa. */
    fun amount(milli: Long, unitPaise: Long): Long = (milli.toDouble() * unitPaise / ONE).roundToLong()
}

data class Product(
    val id: Long = 0,
    val name: String,
    val unit: QtyUnit = QtyUnit.PCS,
    val pricePaise: Long,          // selling price per unit
    val costPaise: Long = 0,       // buying price per unit (0 = not known)
    val trackStock: Boolean = true,
    val stockMilli: Long = 0,
    val lowMilli: Long = 0,        // alert when stock is at or below this (0 = no alert)
    val active: Boolean = true,
) {
    val isLow: Boolean get() = trackStock && active && lowMilli > 0 && stockMilli <= lowMilli
}

data class Bill(
    val id: Long = 0,
    val number: Int,
    val date: LocalDate,
    val createdAt: Long,           // epoch millis, for ordering and the bill time
    val customer: String = "",
    val phone: String = "",
    val discountPaise: Long = 0,
    val mode: PayMode = PayMode.CASH,
    val note: String = "",
)

data class BillItem(
    val id: Long = 0,
    val billId: Long = 0,
    val productId: Long?,          // null for an item typed in at the counter
    val name: String,
    val unit: QtyUnit,
    val qtyMilli: Long,
    val pricePaise: Long,
    val costPaise: Long,
) {
    val amount: Long get() = Qty.amount(qtyMilli, pricePaise)
    val cost: Long get() = Qty.amount(qtyMilli, costPaise)
}

data class BillWithItems(val bill: Bill, val items: List<BillItem>) {
    val subtotal: Long get() = items.sumOf { it.amount }
    val total: Long get() = (subtotal - bill.discountPaise).coerceAtLeast(0)
    val cost: Long get() = items.sumOf { it.cost }
}

data class StockMove(val id: Long = 0, val productId: Long, val kind: MoveKind, val date: LocalDate, val qtyMilli: Long, val costPaise: Long = 0, val note: String = "")

data class Expense(val id: Long = 0, val kind: ExpenseKind, val date: LocalDate, val amountPaise: Long, val note: String = "")

object Validation {
    const val NAME_MAX = 40
    const val NOTE_MAX = 120
    const val PHONE_MAX = 15
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 10..PHONE_MAX
}

/** Sales, cost and profit for a set of bills and expenses. */
data class Period(
    val bills: Int, val sales: Long, val cost: Long, val discounts: Long, val expenses: Long,
    val byMode: Map<PayMode, Long>, val top: List<Pair<String, Long>>, val unknownCost: Boolean,
) {
    val gross: Long get() = sales - cost
    val net: Long get() = gross - expenses
}

object Reports {
    fun period(bills: List<BillWithItems>, expenses: List<Expense>): Period = Period(
        bills.size, bills.sumOf { it.total }, bills.sumOf { it.cost }, bills.sumOf { minOf(it.bill.discountPaise, it.subtotal) },
        expenses.sumOf { it.amountPaise },
        bills.groupBy { it.bill.mode }.mapValues { (_, l) -> l.sumOf { it.total } },
        bills.flatMap { it.items }.groupBy { it.name.lowercase() }.map { (_, l) -> l.first().name to l.sumOf { it.amount } }.sortedByDescending { it.second }.take(5),
        bills.any { b -> b.items.any { it.costPaise == 0L } },
    )

    fun month(bills: List<BillWithItems>, expenses: List<Expense>, m: YearMonth): Period =
        period(bills.filter { YearMonth.from(it.bill.date) == m }, expenses.filter { YearMonth.from(it.date) == m })

    fun day(bills: List<BillWithItems>, expenses: List<Expense>, d: LocalDate): Period =
        period(bills.filter { it.bill.date == d }, expenses.filter { it.date == d })

    /** Value of stock on hand at cost price (only products that track stock and have a cost). */
    fun stockValue(products: List<Product>): Long = products.filter { it.trackStock && it.active && it.stockMilli > 0 }.sumOf { Qty.amount(it.stockMilli, it.costPaise) }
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
