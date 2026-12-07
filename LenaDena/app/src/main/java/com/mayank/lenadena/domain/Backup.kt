package com.mayank.lenadena.domain

/**
 * Backup file:
 *     # LenaDena backup,1
 *     person,id,name,phone,note
 *     entry,person_id,dir,amount,date,note,due_date
 */
object LedgerCsv {
    const val MAGIC = "# LenaDena backup"
    const val VERSION = 1

    data class Parsed(val people: List<Person>, val entries: List<Entry>, val skipped: Int) {
        val count: Int get() = people.size + entries.size
    }

    fun write(people: List<Person>, entries: List<Entry>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,phone,note\n")
        people.forEach { append(CsvKit.row("person", it.id.toString(), it.name, it.phone, it.note)) }
        append("record,person_id,dir,amount,date,note,due_date\n")
        entries.forEach { append(CsvKit.row("entry", it.personId.toString(), it.dir.code, Money.toEditable(it.amountPaise), it.date.toString(), it.note, it.dueDate?.toString().orEmpty())) }
    }

    fun parse(text: String): Parsed {
        val people = LinkedHashMap<Long, Person>(); val entries = ArrayList<Entry>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "person" -> row.takeIf { it.size >= 5 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    if (id in people) null else Person(id, name, Validation.cleanPhone(it[3]), CsvKit.clean(it[4], Validation.NOTE_MAX)).also { x -> people[id] = x }
                } != null
                "entry" -> row.takeIf { it.size >= 7 }?.let {
                    val pid = it[1].toLongOrNull() ?: return@let null
                    val dir = Dir.fromCode(it[2].trim()) ?: return@let null
                    val a = Money.parseToPaise(it[3])?.takeIf { x -> x > 0 } ?: return@let null
                    val d = CsvKit.date(it[4]) ?: return@let null
                    val due = it[6].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    Entry(0, pid, dir, a, d, CsvKit.clean(it[5], Validation.NOTE_MAX), due).also { x -> entries += x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val e = entries.filter { it.personId in people }
        return Parsed(people.values.toList(), e, skipped + entries.size - e.size)
    }
}
