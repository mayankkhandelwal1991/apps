package com.mayank.kiraayabook.domain

import java.time.YearMonth

/**
 * Backup file:
 *     # KiraayaBook backup,1
 *     tenant,id,name,phone,unit,rent,deposit,due_day,start,end,note
 *     charge,tenant_id,kind,date,amount,rent_month,note
 *     payment,tenant_id,date,amount,mode,note
 */
object RentCsv {
    const val MAGIC = "# KiraayaBook backup"
    const val VERSION = 1

    data class Parsed(val tenants: List<Tenant>, val charges: List<Charge>, val payments: List<Payment>, val skipped: Int)

    fun write(t: List<Tenant>, c: List<Charge>, p: List<Payment>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,phone,unit,rent,deposit,due_day,start,end,note\n")
        t.forEach { append(CsvKit.row("tenant", it.id.toString(), it.name, it.phone, it.unit, Money.toEditable(it.rentPaise), Money.toEditable(it.depositPaise), it.dueDay.toString(), it.startDate.toString(), it.endDate?.toString().orEmpty(), it.note)) }
        append("record,tenant_id,kind,date,amount,rent_month,note\n")
        c.forEach { append(CsvKit.row("charge", it.tenantId.toString(), it.kind.code, it.date.toString(), Money.toEditable(it.amountPaise), it.rentMonth?.toString().orEmpty(), it.note)) }
        append("record,tenant_id,date,amount,mode,note\n")
        p.forEach { append(CsvKit.row("payment", it.tenantId.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.mode.code, it.note)) }
    }

    private fun amountOrZero(s: String): Long? = if (s.trim().let { it == "0" || it == "0.00" || it.isEmpty() }) 0L else Money.parseToPaise(s)

    fun parse(text: String): Parsed {
        val t = LinkedHashMap<Long, Tenant>(); val c = ArrayList<Charge>(); val p = ArrayList<Payment>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "tenant" -> row.takeIf { it.size >= 11 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val rent = amountOrZero(it[5]) ?: return@let null
                    val start = CsvKit.date(it[8]) ?: return@let null
                    if (id in t) null else Tenant(
                        id, name, Validation.cleanPhone(it[3]), CsvKit.clean(it[4], Validation.UNIT_MAX), rent, amountOrZero(it[6]) ?: 0,
                        (it[7].toIntOrNull() ?: 5).coerceIn(1, 28), start, CsvKit.date(it[9]), CsvKit.clean(it[10], Validation.NOTE_MAX),
                    ).also { x -> t[id] = x }
                } != null
                "charge" -> row.takeIf { it.size >= 7 }?.let {
                    val tid = it[1].toLongOrNull() ?: return@let null
                    val kind = ChargeKind.fromCode(it[2]) ?: return@let null
                    val date = CsvKit.date(it[3]) ?: return@let null
                    val amount = amountOrZero(it[4]) ?: return@let null
                    val month = it[5].trim().takeIf { s -> s.isNotEmpty() }?.let { s -> runCatching { YearMonth.parse(s) }.getOrNull() ?: return@let null }
                    Charge(0, tid, kind, date, amount, CsvKit.clean(it[6], Validation.NOTE_MAX), if (kind == ChargeKind.RENT) month else null).also { x -> c += x }
                } != null
                "payment" -> row.takeIf { it.size >= 6 }?.let {
                    val tid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val amount = Money.parseToPaise(it[3]) ?: return@let null
                    Payment(0, tid, date, amount, PayMode.fromCode(it[4]) ?: PayMode.CASH, CsvKit.clean(it[5], Validation.NOTE_MAX)).also { x -> p += x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val ids = t.keys
        // One rent row per tenant and month.
        val seen = HashSet<String>()
        val cOk = c.filter { it.tenantId in ids && (it.rentMonth == null || seen.add("${it.tenantId}-${it.rentMonth}")) }
        val pOk = p.filter { it.tenantId in ids }
        return Parsed(t.values.toList(), cOk, pOk, skipped + (c.size - cOk.size) + (p.size - pOk.size))
    }
}
