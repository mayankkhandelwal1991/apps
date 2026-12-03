package com.mayank.orderbook.domain

import java.time.LocalTime

/**
 * Backup file:
 *     # OrderBook backup,1
 *     order,id,customer,phone,title,details,amount,due,time,status,created
 *     payment,order_id,date,amount,mode,note
 */
object OrderCsv {
    const val MAGIC = "# OrderBook backup"
    const val VERSION = 1

    data class Parsed(val orders: List<Order>, val payments: List<Payment>, val skipped: Int)

    fun write(o: List<Order>, p: List<Payment>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,customer,phone,title,details,amount,due,time,status,created\n")
        o.forEach { append(CsvKit.row("order", it.id.toString(), it.customer, it.phone, it.title, it.details, Money.toEditable(it.amountPaise),
            it.due.toString(), it.time?.toString().orEmpty(), it.status.code, it.created.toString())) }
        append("record,order_id,date,amount,mode,note\n")
        p.forEach { append(CsvKit.row("payment", it.orderId.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.mode.code, it.note)) }
    }

    fun parse(text: String): Parsed {
        val o = LinkedHashMap<Long, Order>(); val p = ArrayList<Payment>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "order" -> row.takeIf { it.size >= 11 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val customer = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val title = CsvKit.clean(it[4], Validation.TITLE_MAX).ifEmpty { return@let null }
                    val amount = it[6].trim().let { a -> if (a == "0" || a.isEmpty()) 0L else Money.parseToPaise(a) } ?: return@let null
                    val due = CsvKit.date(it[7]) ?: return@let null
                    val time = it[8].trim().takeIf(String::isNotEmpty)?.let { t -> runCatching { LocalTime.parse(t) }.getOrNull() ?: return@let null }
                    val status = Status.fromCode(it[9].trim()) ?: return@let null
                    val created = CsvKit.date(it[10]) ?: return@let null
                    if (id in o) null else Order(id, customer, Validation.cleanPhone(it[3]), title, Validation.cleanMultiline(it[5], Validation.DETAILS_MAX), amount,
                        due, time, status, created).also { v -> o[id] = v }
                } != null
                "payment" -> row.takeIf { it.size >= 6 }?.let {
                    val oid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val amount = Money.parseToPaise(it[3]) ?: return@let null
                    val mode = PayMode.fromCode(it[4].trim()) ?: return@let null
                    Payment(0, oid, date, amount, mode, CsvKit.clean(it[5], Validation.NOTE_MAX)).also { v -> p += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val pOk = p.filter { it.orderId in o.keys }
        return Parsed(o.values.toList(), pOk, skipped + (p.size - pOk.size))
    }
}
