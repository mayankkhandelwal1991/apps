package com.mayank.medremind.domain

import java.time.LocalDateTime

/**
 * Backup file:
 *     # MedRemind backup,1
 *     person,id,name,emoji
 *     medicine,id,person_id,name,form,dose,times,days,food,start,end,stock,refill_at,note,paused
 *     dose,medicine_id,date,minute,status,at
 * Quantities are plain numbers (1.5); times are minutes of the day separated by spaces.
 */
object MedCsv {
    const val MAGIC = "# MedRemind backup"
    const val VERSION = 1

    data class Parsed(val people: List<Person>, val meds: List<Medicine>, val logs: List<DoseLog>, val skipped: Int) {
        val count: Int get() = people.size + meds.size + logs.size
    }

    fun write(p: List<Person>, m: List<Medicine>, l: List<DoseLog>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,emoji\n")
        p.forEach { append(CsvKit.row("person", it.id.toString(), it.name, it.emoji)) }
        append("record,id,person_id,name,form,dose,times,days,food,start,end,stock,refill_at,note,paused\n")
        m.forEach {
            append(CsvKit.row("medicine", it.id.toString(), it.personId.toString(), it.name, it.form.code, Qty.format(it.dose), it.times.joinToString(" "),
                it.days.toString(), it.food.code, it.start.toString(), it.end?.toString().orEmpty(), it.stock?.let(Qty::format).orEmpty(), Qty.format(it.refillAt),
                it.note, CsvKit.yn(it.paused)))
        }
        append("record,medicine_id,date,minute,status,at\n")
        l.forEach { append(CsvKit.row("dose", it.medicineId.toString(), it.date.toString(), it.minute.toString(), it.status.code, it.at.withNano(0).toString())) }
    }

    fun parse(text: String): Parsed {
        val p = LinkedHashMap<Long, Person>(); val m = LinkedHashMap<Long, Medicine>(); val l = LinkedHashMap<Triple<Long, Long, Int>, DoseLog>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "person" -> row.takeIf { it.size >= 4 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.PERSON_MAX).ifEmpty { return@let null }
                    if (id in p) null else Person(id, name, it[3].trim().take(8).ifEmpty { "🙂" }).also { v -> p[id] = v }
                } != null
                "medicine" -> row.takeIf { it.size >= 15 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val pid = it[2].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[3], Validation.NAME_MAX).ifEmpty { return@let null }
                    val form = Form.fromCode(it[4].trim()) ?: return@let null
                    val dose = Qty.parse(it[5]) ?: return@let null
                    val times = it[6].trim().split(' ').filter(String::isNotEmpty).map { t -> t.toIntOrNull()?.takeIf { x -> x in 0 until 1440 } ?: return@let null }.distinct().sorted()
                    if (times.isEmpty() || times.size > Validation.TIMES_MAX) return@let null
                    val days = it[7].trim().toIntOrNull()?.takeIf { v -> v in 1..Medicine.EVERY_DAY } ?: return@let null
                    val food = Food.fromCode(it[8].trim()) ?: return@let null
                    val start = CsvKit.date(it[9]) ?: return@let null
                    val end = it[10].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    val stock = it[11].trim().takeIf(String::isNotEmpty)?.let { x -> Qty.parse(x) ?: return@let null }
                    val refill = Qty.parse(it[12]) ?: return@let null
                    if (id in m) null else Medicine(id, pid, name, form, dose, times, days, food, start, end, stock, refill,
                        CsvKit.clean(it[13], Validation.NOTE_MAX), it[14].trim() == "yes").also { v -> m[id] = v }
                } != null
                "dose" -> row.takeIf { it.size >= 6 }?.let {
                    val mid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val minute = it[3].trim().toIntOrNull()?.takeIf { x -> x in 0 until 1440 } ?: return@let null
                    val st = DoseStatus.fromCode(it[4].trim()) ?: return@let null
                    val at = runCatching { LocalDateTime.parse(it[5].trim()) }.getOrNull() ?: return@let null
                    DoseLog(mid, date, minute, st, at).also { v -> l[Triple(mid, date.toEpochDay(), minute)] = v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val meds = m.values.filter { it.personId in p }
        val ids = meds.map { it.id }.toSet()
        val logs = l.values.filter { it.medicineId in ids }
        return Parsed(p.values.toList(), meds, logs, skipped + (m.size - meds.size) + (l.size - logs.size))
    }
}
