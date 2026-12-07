package com.mayank.doodhhisaab.domain

/**
 * Backup file:
 *     # DoodhHisaab backup,1
 *     service,id,name,kind,mode,unit,usual,days,deduct_absence,phone,start,end
 *     rate,service_id,from,amount
 *     day,service_id,date,qty
 *     payment,service_id,date,amount,note
 */
object HisaabCsv {
    const val MAGIC = "# DoodhHisaab backup"
    const val VERSION = 1

    data class Parsed(val services: List<Service>, val rates: List<Rate>, val days: List<DayEntry>, val payments: List<Payment>, val skipped: Int) {
        val count: Int get() = services.size + rates.size + days.size + payments.size
    }

    fun write(s: List<Service>, r: List<Rate>, d: List<DayEntry>, p: List<Payment>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,kind,mode,unit,usual,days,deduct_absence,phone,start,end\n")
        s.forEach { append(CsvKit.row("service", it.id.toString(), it.name, it.kind.code, it.mode.code, it.unit.code, Qty.format(it.usualMilli),
            it.days.toString(), CsvKit.yn(it.deductAbsence), it.phone, it.start.toString(), it.end?.toString().orEmpty())) }
        append("record,service_id,from,amount\n")
        r.forEach { append(CsvKit.row("rate", it.serviceId.toString(), it.from.toString(), Money.toEditable(it.paise))) }
        append("record,service_id,date,qty\n")
        d.forEach { append(CsvKit.row("day", it.serviceId.toString(), it.date.toString(), Qty.format(it.qtyMilli))) }
        append("record,service_id,date,amount,note\n")
        p.forEach { append(CsvKit.row("payment", it.serviceId.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.note)) }
    }

    fun parse(text: String): Parsed {
        val s = LinkedHashMap<Long, Service>()
        val r = ArrayList<Rate>(); val d = LinkedHashMap<Pair<Long, Long>, DayEntry>(); val p = ArrayList<Payment>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "service" -> row.takeIf { it.size >= 12 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val kind = Kind.fromCode(it[3].trim()) ?: return@let null
                    val mode = Mode.fromCode(it[4].trim()) ?: return@let null
                    val unit = Measure.fromCode(it[5].trim()) ?: return@let null
                    val usual = Qty.parse(it[6]) ?: return@let null
                    val days = it[7].trim().toIntOrNull()?.takeIf { v -> v in 0..Service.ALL_DAYS } ?: return@let null
                    val start = CsvKit.date(it[10]) ?: return@let null
                    val end = it[11].trim().takeIf(String::isNotEmpty)?.let { e -> CsvKit.date(e) ?: return@let null }
                    if (id in s) null else Service(id, name, kind, mode, unit, usual, days, it[8].trim() == "yes", Validation.cleanPhone(it[9]), start, end).also { v -> s[id] = v }
                } != null
                "rate" -> row.takeIf { it.size >= 4 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val from = CsvKit.date(it[2]) ?: return@let null
                    val a = Money.parseToPaise(it[3]) ?: return@let null
                    Rate(0, sid, from, a).also { v -> r += v }
                } != null
                "day" -> row.takeIf { it.size >= 4 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val q = Qty.parse(it[3])?.takeIf { q -> q <= Validation.QTY_MAX } ?: return@let null
                    DayEntry(sid, date, q).also { v -> d[sid to date.toEpochDay()] = v }
                } != null
                "payment" -> row.takeIf { it.size >= 5 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val a = Money.parseToPaise(it[3]) ?: return@let null
                    Payment(0, sid, date, a, CsvKit.clean(it[4], Validation.NOTE_MAX)).also { v -> p += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val ids = s.keys
        val rOk = r.filter { it.serviceId in ids }; val dOk = d.values.filter { it.serviceId in ids }; val pOk = p.filter { it.serviceId in ids }
        return Parsed(s.values.toList(), rOk, dOk, pOk, skipped + (r.size - rOk.size) + (d.size - dOk.size) + (p.size - pOk.size))
    }
}
