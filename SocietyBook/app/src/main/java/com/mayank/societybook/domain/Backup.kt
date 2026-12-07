package com.mayank.societybook.domain

import java.time.YearMonth

/**
 * Backup file:
 *     # SocietyBook backup,1
 *     society,name,opening,since_month
 *     flat,id,number,owner,phone,occupant,since_month,until_month,note
 *     rate,flat_id,from_month,amount
 *     levy,name,month,amount
 *     payment,flat_id,month,date,amount,mode,note
 *     expense,date,category,amount,paid_to,mode,note
 */
object SocietyCsv {
    const val MAGIC = "# SocietyBook backup"
    const val VERSION = 1

    data class Parsed(val society: Society?, val flats: List<Flat>, val rates: List<Rate>, val levies: List<Levy>, val pays: List<Payment>, val expenses: List<Expense>, val skipped: Int) {
        val count: Int get() = flats.size + rates.size + levies.size + pays.size + expenses.size
    }

    private fun m0(p: Long) = if (p > 0) Money.toEditable(p) else "0"
    private fun money0(s: String): Long? = s.trim().let { if (it == "0" || it.isEmpty()) 0L else Money.parseToPaise(it) }
    private fun month(s: String): YearMonth? = runCatching { YearMonth.parse(s.trim()) }.getOrNull()

    fun write(s: Society, f: List<Flat>, r: List<Rate>, l: List<Levy>, p: List<Payment>, e: List<Expense>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,name,opening,since_month\n")
        append(CsvKit.row("society", s.name, m0(s.opening), s.since.toString()))
        append("record,id,number,owner,phone,occupant,since_month,until_month,note\n")
        f.forEach { append(CsvKit.row("flat", it.id.toString(), it.number, it.owner, it.phone, it.occupant, it.since.toString(), it.until?.toString().orEmpty(), it.note)) }
        append("record,flat_id,from_month,amount\n")
        r.forEach { append(CsvKit.row("rate", it.flatId.toString(), it.from.toString(), m0(it.paise))) }
        append("record,name,month,amount\n")
        l.forEach { append(CsvKit.row("levy", it.name, it.month.toString(), m0(it.paise))) }
        append("record,flat_id,month,date,amount,mode,note\n")
        p.forEach { append(CsvKit.row("payment", it.flatId.toString(), it.month.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.mode.code, it.note)) }
        append("record,date,category,amount,paid_to,mode,note\n")
        e.forEach { append(CsvKit.row("expense", it.date.toString(), it.category.code, Money.toEditable(it.amountPaise), it.paidTo, it.mode.code, it.note)) }
    }

    fun parse(text: String): Parsed {
        var soc: Society? = null
        val f = LinkedHashMap<Long, Flat>(); val r = ArrayList<Rate>(); val l = ArrayList<Levy>(); val p = ArrayList<Payment>(); val e = ArrayList<Expense>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "society" -> row.takeIf { it.size >= 4 }?.let {
                    val o = money0(it[2]) ?: return@let null
                    val since = month(it[3]) ?: return@let null
                    Society(CsvKit.clean(it[1], Validation.NAME_MAX), o, since).also { x -> soc = x }
                } != null
                "flat" -> row.takeIf { it.size >= 9 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val num = CsvKit.clean(it[2], Validation.NUMBER_MAX).ifEmpty { return@let null }
                    val since = month(it[6]) ?: return@let null
                    val until = it[7].trim().takeIf(String::isNotEmpty)?.let { x -> month(x) ?: return@let null }
                    if (id in f) null else Flat(id, num, CsvKit.clean(it[3], Validation.NAME_MAX), Validation.cleanPhone(it[4]), CsvKit.clean(it[5], Validation.NAME_MAX),
                        since, until, CsvKit.clean(it[8], Validation.NOTE_MAX)).also { x -> f[id] = x }
                } != null
                "rate" -> row.takeIf { it.size >= 4 }?.let {
                    val fid = it[1].toLongOrNull() ?: return@let null
                    val from = month(it[2]) ?: return@let null
                    val a = money0(it[3]) ?: return@let null
                    Rate(0, fid, from, a).also { x -> r += x }
                } != null
                "levy" -> row.takeIf { it.size >= 4 }?.let {
                    val name = CsvKit.clean(it[1], Validation.NAME_MAX).ifEmpty { return@let null }
                    val m = month(it[2]) ?: return@let null
                    val a = money0(it[3]) ?: return@let null
                    Levy(0, name, m, a).also { x -> l += x }
                } != null
                "payment" -> row.takeIf { it.size >= 7 }?.let {
                    val fid = it[1].toLongOrNull() ?: return@let null
                    val m = month(it[2]) ?: return@let null
                    val d = CsvKit.date(it[3]) ?: return@let null
                    val a = Money.parseToPaise(it[4]) ?: return@let null
                    val mode = PayMode.fromCode(it[5].trim()) ?: return@let null
                    Payment(0, fid, m, d, a, mode, CsvKit.clean(it[6], Validation.NOTE_MAX)).also { x -> p += x }
                } != null
                "expense" -> row.takeIf { it.size >= 7 }?.let {
                    val d = CsvKit.date(it[1]) ?: return@let null
                    val c = Category.fromCode(it[2].trim()) ?: return@let null
                    val a = Money.parseToPaise(it[3]) ?: return@let null
                    val mode = PayMode.fromCode(it[5].trim()) ?: return@let null
                    Expense(0, d, c, a, CsvKit.clean(it[4], Validation.NAME_MAX), mode, CsvKit.clean(it[6], Validation.NOTE_MAX)).also { x -> e += x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val rOk = r.filter { it.flatId in f }; val pOk = p.filter { it.flatId in f }
        return Parsed(soc, f.values.toList(), rOk, l, pOk, e, skipped + (r.size - rOk.size) + (p.size - pOk.size))
    }
}
