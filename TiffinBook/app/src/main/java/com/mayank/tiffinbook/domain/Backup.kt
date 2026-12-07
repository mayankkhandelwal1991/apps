package com.mayank.tiffinbook.domain

/**
 * Backup file:
 *     # TiffinBook backup,1
 *     customer,id,name,phone,note,meals,tiffins,plan,days,deduct_skips,start,end
 *     rate,customer_id,from,amount
 *     meal,customer_id,date,meal,count
 *     payment,customer_id,date,amount,mode,note
 */
object TiffinCsv {
    const val MAGIC = "# TiffinBook backup"
    const val VERSION = 1

    data class Parsed(val customers: List<Customer>, val rates: List<Rate>, val meals: List<MealEntry>, val payments: List<Payment>, val skipped: Int) {
        val count: Int get() = customers.size + rates.size + meals.size + payments.size
    }

    fun write(c: List<Customer>, r: List<Rate>, m: List<MealEntry>, p: List<Payment>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,phone,note,meals,tiffins,plan,days,deduct_skips,start,end\n")
        c.forEach { append(CsvKit.row("customer", it.id.toString(), it.name, it.phone, it.note, it.meals.toString(), it.tiffins.toString(), it.plan.code,
            it.days.toString(), CsvKit.yn(it.deductSkips), it.start.toString(), it.end?.toString().orEmpty())) }
        append("record,customer_id,from,amount\n")
        r.forEach { append(CsvKit.row("rate", it.customerId.toString(), it.from.toString(), Money.toEditable(it.paise))) }
        append("record,customer_id,date,meal,count\n")
        m.forEach { append(CsvKit.row("meal", it.customerId.toString(), it.date.toString(), it.meal.code, it.count.toString())) }
        append("record,customer_id,date,amount,mode,note\n")
        p.forEach { append(CsvKit.row("payment", it.customerId.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.mode.code, it.note)) }
    }

    fun parse(text: String): Parsed {
        val c = LinkedHashMap<Long, Customer>()
        val r = ArrayList<Rate>(); val m = LinkedHashMap<Triple<Long, Long, String>, MealEntry>(); val p = ArrayList<Payment>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "customer" -> row.takeIf { it.size >= 12 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val meals = it[5].trim().toIntOrNull()?.takeIf { v -> v in 1..7 } ?: return@let null
                    val tiffins = it[6].trim().toIntOrNull()?.takeIf { v -> v in 1..Customer.MAX_TIFFINS } ?: return@let null
                    val plan = Plan.fromCode(it[7].trim()) ?: return@let null
                    val days = it[8].trim().toIntOrNull()?.takeIf { v -> v in 1..Customer.ALL_DAYS } ?: return@let null
                    val start = CsvKit.date(it[10]) ?: return@let null
                    val end = it[11].trim().takeIf(String::isNotEmpty)?.let { e -> CsvKit.date(e) ?: return@let null }
                    if (id in c) null else Customer(id, name, Validation.cleanPhone(it[3]), CsvKit.clean(it[4], Validation.NOTE_MAX), meals, tiffins, plan, days,
                        it[9].trim() == "yes", start, end).also { v -> c[id] = v }
                } != null
                "rate" -> row.takeIf { it.size >= 4 }?.let {
                    val cid = it[1].toLongOrNull() ?: return@let null
                    val from = CsvKit.date(it[2]) ?: return@let null
                    val a = Money.parseToPaise(it[3]) ?: return@let null
                    Rate(0, cid, from, a).also { v -> r += v }
                } != null
                "meal" -> row.takeIf { it.size >= 5 }?.let {
                    val cid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val meal = Meal.fromCode(it[3].trim()) ?: return@let null
                    val n = it[4].trim().toIntOrNull()?.takeIf { v -> v in 0..Customer.MAX_TIFFINS } ?: return@let null
                    MealEntry(cid, date, meal, n).also { v -> m[Triple(cid, date.toEpochDay(), meal.code)] = v }
                } != null
                "payment" -> row.takeIf { it.size >= 6 }?.let {
                    val cid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val a = Money.parseToPaise(it[3]) ?: return@let null
                    val mode = PayMode.fromCode(it[4].trim()) ?: return@let null
                    Payment(0, cid, date, a, mode, CsvKit.clean(it[5], Validation.NOTE_MAX)).also { v -> p += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val ids = c.keys
        val rOk = r.filter { it.customerId in ids }; val mOk = m.values.filter { it.customerId in ids }; val pOk = p.filter { it.customerId in ids }
        return Parsed(c.values.toList(), rOk, mOk, pOk, skipped + (r.size - rOk.size) + (m.size - mOk.size) + (p.size - pOk.size))
    }
}
