package com.mayank.staffbook.domain

/**
 * Backup file:
 *     # StaffBook backup,1
 *     staff,id,name,phone,role,pay_type,rate,joined,left,note
 *     attendance,staff_id,date,mark
 *     entry,staff_id,kind,date,amount,note
 */
object StaffCsv {
    const val MAGIC = "# StaffBook backup"
    const val VERSION = 1

    data class Parsed(val staff: List<Staff>, val attendance: List<Attendance>, val entries: List<Entry>, val skipped: Int)

    fun write(s: List<Staff>, a: List<Attendance>, e: List<Entry>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,phone,role,pay_type,rate,joined,left,note\n")
        s.forEach { append(CsvKit.row("staff", it.id.toString(), it.name, it.phone, it.role, it.payType.code, Money.toEditable(it.ratePaise), it.joinDate.toString(), it.leftDate?.toString().orEmpty(), it.note)) }
        append("record,staff_id,date,mark\n")
        a.forEach { append(CsvKit.row("attendance", it.staffId.toString(), it.date.toString(), it.mark.code)) }
        append("record,staff_id,kind,date,amount,note\n")
        e.forEach { append(CsvKit.row("entry", it.staffId.toString(), it.kind.code, it.date.toString(), Money.toEditable(it.amountPaise), it.note)) }
    }

    fun parse(text: String): Parsed {
        val s = LinkedHashMap<Long, Staff>(); val a = LinkedHashMap<String, Attendance>(); val e = ArrayList<Entry>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "staff" -> row.takeIf { it.size >= 10 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val type = PayType.fromCode(it[5]) ?: return@let null
                    val rate = Money.parseToPaise(it[6]) ?: return@let null
                    val joined = CsvKit.date(it[7]) ?: return@let null
                    if (id in s) null else Staff(id, name, Validation.cleanPhone(it[3]), CsvKit.clean(it[4], Validation.ROLE_MAX), type, rate, joined, CsvKit.date(it[8]), CsvKit.clean(it[9], Validation.NOTE_MAX)).also { v -> s[id] = v }
                } != null
                "attendance" -> row.takeIf { it.size >= 4 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val mark = Mark.fromCode(it[3].trim()) ?: return@let null
                    Attendance(sid, date, mark).also { v -> a["$sid-$date"] = v }
                } != null
                "entry" -> row.takeIf { it.size >= 6 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val kind = EntryKind.fromCode(it[2]) ?: return@let null
                    val date = CsvKit.date(it[3]) ?: return@let null
                    val amount = Money.parseToPaise(it[4]) ?: return@let null
                    Entry(0, sid, kind, date, amount, CsvKit.clean(it[5], Validation.NOTE_MAX)).also { v -> e += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val ids = s.keys
        val aOk = a.values.filter { it.staffId in ids }; val eOk = e.filter { it.staffId in ids }
        return Parsed(s.values.toList(), aOk, eOk, skipped + (a.size - aOk.size) + (e.size - eOk.size))
    }
}
