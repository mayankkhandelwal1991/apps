package com.mayank.salonbook.domain

/**
 * Backup file:
 *     # SalonBook backup,1
 *     service,id,name,price,minutes,archived
 *     customer,id,name,phone,note,since
 *     visit,id,customer_id,name,date,minute,minutes,staff,status,discount,paid,mode,note
 *     item,visit_id,name,price
 */
object SalonCsv {
    const val MAGIC = "# SalonBook backup"
    const val VERSION = 1

    data class Parsed(val services: List<Service>, val customers: List<Customer>, val visits: List<Visit>, val skipped: Int) {
        val count: Int get() = services.size + customers.size + visits.size
    }

    private fun m(p: Long) = if (p > 0) Money.toEditable(p) else "0"
    private fun money0(s: String): Long? = s.trim().let { if (it == "0" || it.isEmpty()) 0L else Money.parseToPaise(it) }

    fun write(s: List<Service>, c: List<Customer>, v: List<Visit>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,price,minutes,archived\n")
        s.forEach { append(CsvKit.row("service", it.id.toString(), it.name, m(it.pricePaise), it.minutes.toString(), CsvKit.yn(it.archived))) }
        append("record,id,name,phone,note,since\n")
        c.forEach { append(CsvKit.row("customer", it.id.toString(), it.name, it.phone, it.note, it.since.toString())) }
        append("record,id,customer_id,name,date,minute,minutes,staff,status,discount,paid,mode,note\n")
        v.forEach {
            append(CsvKit.row("visit", it.id.toString(), it.customerId?.toString().orEmpty(), it.name, it.date.toString(), it.minute.toString(), it.minutes.toString(),
                it.staff, it.status.code, m(it.discountPaise), m(it.paidPaise), it.mode.code, it.note))
        }
        append("record,visit_id,name,price\n")
        v.forEach { vi -> vi.items.forEach { append(CsvKit.row("item", vi.id.toString(), it.name, m(it.pricePaise))) } }
    }

    fun parse(text: String): Parsed {
        val s = LinkedHashMap<Long, Service>(); val c = LinkedHashMap<Long, Customer>(); val v = LinkedHashMap<Long, Visit>()
        val items = ArrayList<Pair<Long, Item>>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "service" -> row.takeIf { it.size >= 6 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.SERVICE_MAX).ifEmpty { return@let null }
                    val price = money0(it[3]) ?: return@let null
                    val min = it[4].trim().toIntOrNull()?.takeIf { x -> x in 0..720 } ?: return@let null
                    if (id in s) null else Service(id, name, price, min, it[5].trim() == "yes").also { x -> s[id] = x }
                } != null
                "customer" -> row.takeIf { it.size >= 6 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val since = CsvKit.date(it[5]) ?: return@let null
                    if (id in c) null else Customer(id, name, Validation.cleanPhone(it[3]), CsvKit.clean(it[4], Validation.NOTE_MAX), since).also { x -> c[id] = x }
                } != null
                "visit" -> row.takeIf { it.size >= 13 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val cid = it[2].trim().takeIf(String::isNotEmpty)?.let { x -> x.toLongOrNull() ?: return@let null }
                    val name = CsvKit.clean(it[3], Validation.NAME_MAX)
                    val date = CsvKit.date(it[4]) ?: return@let null
                    val minute = it[5].trim().toIntOrNull()?.takeIf { x -> x in 0 until 1440 } ?: return@let null
                    val mins = it[6].trim().toIntOrNull()?.takeIf { x -> x in 0..720 } ?: return@let null
                    val st = VisitStatus.fromCode(it[8].trim()) ?: return@let null
                    val disc = money0(it[9]) ?: return@let null
                    val paid = money0(it[10]) ?: return@let null
                    val mode = PayMode.fromCode(it[11].trim()) ?: return@let null
                    if (id in v) null else Visit(id, cid, name, date, minute, mins, emptyList(), CsvKit.clean(it[7], Validation.STAFF_MAX), st, disc, paid, mode,
                        CsvKit.clean(it[12], Validation.NOTE_MAX)).also { x -> v[id] = x }
                } != null
                "item" -> row.takeIf { it.size >= 4 }?.let {
                    val vid = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.SERVICE_MAX).ifEmpty { return@let null }
                    val price = money0(it[3]) ?: return@let null
                    (vid to Item(name, price)).also { x -> items += x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val byVisit = items.filter { it.first in v }.groupBy({ it.first }, { it.second })
        val visits = v.values.map { x ->
            x.copy(items = byVisit[x.id].orEmpty(), customerId = x.customerId?.takeIf { it in c },
                name = x.name.ifEmpty { x.customerId?.let { c[it]?.name }.orEmpty() })
        }
        return Parsed(s.values.toList(), c.values.toList(), visits, skipped + items.count { it.first !in v })
    }
}
