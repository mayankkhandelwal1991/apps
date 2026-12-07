package com.mayank.shaadiplanner.domain

/**
 * Backup file:
 *     # ShaadiPlanner backup,1
 *     event,title,date,venue,budget
 *     guest,name,side,group,phone,persons,rsvp,invited,note
 *     vendor,id,name,category,phone,agreed,due_date,note
 *     vpay,vendor_id,date,amount,note
 *     task,title,due_date,done,note
 */
object PlannerCsv {
    const val MAGIC = "# ShaadiPlanner backup"
    const val VERSION = 1

    data class Parsed(val event: Event?, val guests: List<Guest>, val vendors: List<Vendor>, val pays: List<VendorPayment>, val tasks: List<Task>, val skipped: Int) {
        val count: Int get() = guests.size + vendors.size + pays.size + tasks.size
    }

    private fun m0(p: Long) = if (p > 0) Money.toEditable(p) else "0"
    private fun money0(s: String): Long? = s.trim().let { if (it == "0" || it.isEmpty()) 0L else Money.parseToPaise(it) }

    fun write(ev: Event?, g: List<Guest>, v: List<Vendor>, p: List<VendorPayment>, t: List<Task>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,title,date,venue,budget\n")
        ev?.let { append(CsvKit.row("event", it.title, it.date?.toString().orEmpty(), it.venue, m0(it.budgetPaise))) }
        append("record,name,side,group,phone,persons,rsvp,invited,note\n")
        g.forEach { append(CsvKit.row("guest", it.name, it.side.code, it.group, it.phone, it.persons.toString(), it.rsvp.code, if (it.invited) "1" else "0", it.note)) }
        append("record,id,name,category,phone,agreed,due_date,note\n")
        v.forEach { append(CsvKit.row("vendor", it.id.toString(), it.name, it.category.code, it.phone, m0(it.agreedPaise), it.dueDate?.toString().orEmpty(), it.note)) }
        append("record,vendor_id,date,amount,note\n")
        p.forEach { append(CsvKit.row("vpay", it.vendorId.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.note)) }
        append("record,title,due_date,done,note\n")
        t.forEach { append(CsvKit.row("task", it.title, it.due?.toString().orEmpty(), if (it.done) "1" else "0", it.note)) }
    }

    fun parse(text: String): Parsed {
        var ev: Event? = null
        val g = ArrayList<Guest>(); val v = LinkedHashMap<Long, Vendor>(); val p = ArrayList<VendorPayment>(); val t = ArrayList<Task>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "event" -> row.takeIf { it.size >= 5 }?.let {
                    val d = it[2].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    val b = money0(it[4]) ?: return@let null
                    Event(CsvKit.clean(it[1], Validation.TITLE_MAX), d, CsvKit.clean(it[3], Validation.NAME_MAX), b).also { x -> ev = x }
                } != null
                "guest" -> row.takeIf { it.size >= 9 }?.let {
                    val name = CsvKit.clean(it[1], Validation.NAME_MAX).ifEmpty { return@let null }
                    val side = Side.fromCode(it[2].trim()) ?: return@let null
                    val n = it[5].trim().toIntOrNull()?.takeIf { x -> x in 1..Validation.PERSONS_MAX } ?: return@let null
                    val r = Rsvp.fromCode(it[6].trim()) ?: return@let null
                    Guest(0, name, side, CsvKit.clean(it[3], Validation.GROUP_MAX), Validation.cleanPhone(it[4]), n, r, it[7].trim() == "1", CsvKit.clean(it[8], Validation.NOTE_MAX)).also { x -> g += x }
                } != null
                "vendor" -> row.takeIf { it.size >= 8 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val c = VendorCat.fromCode(it[3].trim()) ?: return@let null
                    val a = money0(it[5]) ?: return@let null
                    val d = it[6].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    if (id in v) null else Vendor(id, name, c, Validation.cleanPhone(it[4]), a, d, CsvKit.clean(it[7], Validation.NOTE_MAX)).also { x -> v[id] = x }
                } != null
                "vpay" -> row.takeIf { it.size >= 5 }?.let {
                    val vid = it[1].toLongOrNull() ?: return@let null
                    val d = CsvKit.date(it[2]) ?: return@let null
                    val a = Money.parseToPaise(it[3]) ?: return@let null
                    VendorPayment(0, vid, d, a, CsvKit.clean(it[4], Validation.NOTE_MAX)).also { x -> p += x }
                } != null
                "task" -> row.takeIf { it.size >= 5 }?.let {
                    val title = CsvKit.clean(it[1], Validation.TITLE_MAX).ifEmpty { return@let null }
                    val d = it[2].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    Task(0, title, d, it[3].trim() == "1", CsvKit.clean(it[4], Validation.NOTE_MAX)).also { x -> t += x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val pOk = p.filter { it.vendorId in v }
        return Parsed(ev, g, v.values.toList(), pOk, t, skipped + p.size - pOk.size)
    }
}
