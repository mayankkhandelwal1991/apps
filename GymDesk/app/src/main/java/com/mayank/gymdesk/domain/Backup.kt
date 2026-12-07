package com.mayank.gymdesk.domain

/**
 * Backup file:
 *     # GymDesk backup,1
 *     plan,id,name,months,days,price,archived
 *     member,id,name,phone,batch,note,joined
 *     membership,member_id,plan,start,end,price
 *     payment,member_id,date,amount,mode,note
 *     checkin,member_id,date
 */
object GymCsv {
    const val MAGIC = "# GymDesk backup"
    const val VERSION = 1

    data class Parsed(val plans: List<Plan>, val members: List<Member>, val ships: List<Membership>, val pays: List<Payment>, val checks: List<CheckIn>, val skipped: Int) {
        val count: Int get() = plans.size + members.size + ships.size + pays.size + checks.size
    }

    fun write(pl: List<Plan>, m: List<Member>, s: List<Membership>, p: List<Payment>, c: List<CheckIn>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,months,days,price,archived\n")
        pl.forEach { append(CsvKit.row("plan", it.id.toString(), it.name, it.months.toString(), it.days.toString(), Money.toEditable(it.pricePaise), CsvKit.yn(it.archived))) }
        append("record,id,name,phone,batch,note,joined\n")
        m.forEach { append(CsvKit.row("member", it.id.toString(), it.name, it.phone, it.batch, it.note, it.joined.toString())) }
        append("record,member_id,plan,start,end,price\n")
        s.forEach { append(CsvKit.row("membership", it.memberId.toString(), it.planName, it.start.toString(), it.end.toString(), Money.toEditable(it.pricePaise))) }
        append("record,member_id,date,amount,mode,note\n")
        p.forEach { append(CsvKit.row("payment", it.memberId.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.mode.code, it.note)) }
        append("record,member_id,date\n")
        c.forEach { append(CsvKit.row("checkin", it.memberId.toString(), it.date.toString())) }
    }

    private fun money0(s: String): Long? = s.trim().let { if (it == "0" || it.isEmpty()) 0L else Money.parseToPaise(it) }

    fun parse(text: String): Parsed {
        val pl = LinkedHashMap<Long, Plan>(); val m = LinkedHashMap<Long, Member>()
        val s = ArrayList<Membership>(); val p = ArrayList<Payment>(); val c = LinkedHashSet<CheckIn>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "plan" -> row.takeIf { it.size >= 7 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.PLAN_MAX).ifEmpty { return@let null }
                    val months = it[3].trim().toIntOrNull()?.takeIf { v -> v in 0..60 } ?: return@let null
                    val days = it[4].trim().toIntOrNull()?.takeIf { v -> v in 0..3660 } ?: return@let null
                    if (months == 0 && days == 0) return@let null
                    val price = money0(it[5]) ?: return@let null
                    if (id in pl) null else Plan(id, name, months, days, price, it[6].trim() == "yes").also { v -> pl[id] = v }
                } != null
                "member" -> row.takeIf { it.size >= 7 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val joined = CsvKit.date(it[6]) ?: return@let null
                    if (id in m) null else Member(id, name, Validation.cleanPhone(it[3]), CsvKit.clean(it[4], Validation.BATCH_MAX), CsvKit.clean(it[5], Validation.NOTE_MAX), joined).also { v -> m[id] = v }
                } != null
                "membership" -> row.takeIf { it.size >= 6 }?.let {
                    val mid = it[1].toLongOrNull() ?: return@let null
                    val plan = CsvKit.clean(it[2], Validation.PLAN_MAX).ifEmpty { return@let null }
                    val start = CsvKit.date(it[3]) ?: return@let null
                    val end = CsvKit.date(it[4])?.takeIf { e -> e >= start } ?: return@let null
                    val price = money0(it[5]) ?: return@let null
                    Membership(0, mid, plan, start, end, price).also { v -> s += v }
                } != null
                "payment" -> row.takeIf { it.size >= 6 }?.let {
                    val mid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val a = Money.parseToPaise(it[3]) ?: return@let null
                    val mode = PayMode.fromCode(it[4].trim()) ?: return@let null
                    Payment(0, mid, date, a, mode, CsvKit.clean(it[5], Validation.NOTE_MAX)).also { v -> p += v }
                } != null
                "checkin" -> row.takeIf { it.size >= 3 }?.let {
                    val mid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    CheckIn(mid, date).also { v -> c += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val ids = m.keys
        val sOk = s.filter { it.memberId in ids }; val pOk = p.filter { it.memberId in ids }; val cOk = c.filter { it.memberId in ids }
        return Parsed(pl.values.toList(), m.values.toList(), sOk, pOk, cOk, skipped + (s.size - sOk.size) + (p.size - pOk.size) + (c.size - cOk.size))
    }
}
