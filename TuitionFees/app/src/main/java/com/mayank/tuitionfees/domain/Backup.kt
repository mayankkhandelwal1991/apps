package com.mayank.tuitionfees.domain

import java.time.LocalTime
import java.time.YearMonth

/**
 * Backup file:
 *     # TuitionFees backup,1
 *     batch,id,name,days,time,fee
 *     student,id,name,parent,phone,batch_id,note,joined,left
 *     fee,student_id,from_month,amount
 *     payment,student_id,month,date,amount,mode,note
 *     attendance,student_id,date,present
 */
object TuitionCsv {
    const val MAGIC = "# TuitionFees backup"
    const val VERSION = 1

    data class Parsed(val batches: List<Batch>, val students: List<Student>, val fees: List<Fee>, val pays: List<Payment>, val att: List<Attendance>, val skipped: Int) {
        val count: Int get() = batches.size + students.size + fees.size + pays.size + att.size
    }

    fun write(b: List<Batch>, s: List<Student>, f: List<Fee>, p: List<Payment>, a: List<Attendance>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,days,time,fee\n")
        b.forEach { append(CsvKit.row("batch", it.id.toString(), it.name, it.days.toString(), it.time?.toString().orEmpty(), if (it.feePaise > 0) Money.toEditable(it.feePaise) else "0")) }
        append("record,id,name,parent,phone,batch_id,note,joined,left\n")
        s.forEach { append(CsvKit.row("student", it.id.toString(), it.name, it.parent, it.phone, it.batchId?.toString().orEmpty(), it.note, it.joined.toString(), it.left?.toString().orEmpty())) }
        append("record,student_id,from_month,amount\n")
        f.forEach { append(CsvKit.row("fee", it.studentId.toString(), it.from.toString(), if (it.paise > 0) Money.toEditable(it.paise) else "0")) }
        append("record,student_id,month,date,amount,mode,note\n")
        p.forEach { append(CsvKit.row("payment", it.studentId.toString(), it.month.toString(), it.date.toString(), Money.toEditable(it.amountPaise), it.mode.code, it.note)) }
        append("record,student_id,date,present\n")
        a.forEach { append(CsvKit.row("attendance", it.studentId.toString(), it.date.toString(), CsvKit.yn(it.present))) }
    }

    private fun money0(s: String): Long? = s.trim().let { if (it == "0" || it.isEmpty()) 0L else Money.parseToPaise(it) }
    private fun month(s: String): YearMonth? = runCatching { YearMonth.parse(s.trim()) }.getOrNull()

    fun parse(text: String): Parsed {
        val b = LinkedHashMap<Long, Batch>(); val s = LinkedHashMap<Long, Student>()
        val f = ArrayList<Fee>(); val p = ArrayList<Payment>(); val a = LinkedHashMap<Pair<Long, Long>, Attendance>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "batch" -> row.takeIf { it.size >= 6 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.BATCH_MAX).ifEmpty { return@let null }
                    val days = it[3].trim().toIntOrNull()?.takeIf { v -> v in 0..0b1111111 } ?: return@let null
                    val time = it[4].trim().takeIf(String::isNotEmpty)?.let { t -> runCatching { LocalTime.parse(t) }.getOrNull() ?: return@let null }
                    val fee = money0(it[5]) ?: return@let null
                    if (id in b) null else Batch(id, name, days, time, fee).also { v -> b[id] = v }
                } != null
                "student" -> row.takeIf { it.size >= 9 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val batch = it[5].trim().takeIf(String::isNotEmpty)?.let { x -> x.toLongOrNull() ?: return@let null }
                    val joined = CsvKit.date(it[7]) ?: return@let null
                    val left = it[8].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    if (id in s) null else Student(id, name, CsvKit.clean(it[3], Validation.NAME_MAX), Validation.cleanPhone(it[4]), batch,
                        CsvKit.clean(it[6], Validation.NOTE_MAX), joined, left).also { v -> s[id] = v }
                } != null
                "fee" -> row.takeIf { it.size >= 4 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val from = month(it[2]) ?: return@let null
                    val amt = money0(it[3]) ?: return@let null
                    Fee(0, sid, from, amt).also { v -> f += v }
                } != null
                "payment" -> row.takeIf { it.size >= 7 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val m = month(it[2]) ?: return@let null
                    val date = CsvKit.date(it[3]) ?: return@let null
                    val amt = Money.parseToPaise(it[4]) ?: return@let null
                    val mode = PayMode.fromCode(it[5].trim()) ?: return@let null
                    Payment(0, sid, m, date, amt, mode, CsvKit.clean(it[6], Validation.NOTE_MAX)).also { v -> p += v }
                } != null
                "attendance" -> row.takeIf { it.size >= 4 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    Attendance(sid, date, it[3].trim() == "yes").also { v -> a[sid to date.toEpochDay()] = v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val ids = s.keys
        val students = s.values.map { if (it.batchId != null && it.batchId !in b) it.copy(batchId = null) else it }
        val fOk = f.filter { it.studentId in ids }; val pOk = p.filter { it.studentId in ids }; val aOk = a.values.filter { it.studentId in ids }
        return Parsed(b.values.toList(), students, fOk, pOk, aOk, skipped + (f.size - fOk.size) + (p.size - pOk.size) + (a.size - aOk.size))
    }
}
