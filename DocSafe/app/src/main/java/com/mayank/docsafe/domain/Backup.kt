package com.mayank.docsafe.domain

/**
 * Backup file (document details only; photos stay on the phone):
 *     # DocSafe backup,1
 *     doc,title,category,owner,number,expiry,remind_days,note,created
 */
object DocCsv {
    const val MAGIC = "# DocSafe backup"
    const val VERSION = 1

    data class Parsed(val docs: List<Doc>, val skipped: Int)

    fun write(l: List<Doc>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,title,category,owner,number,expiry,remind_days,note,created\n")
        l.forEach { append(CsvKit.row("doc", it.title, it.category.code, it.owner, it.number, it.expiry?.toString().orEmpty(), it.remindDays.toString(), it.note, it.created.toString())) }
    }

    fun parse(text: String): Parsed {
        val out = ArrayList<Doc>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "doc" -> row.takeIf { it.size >= 9 }?.let {
                    val title = CsvKit.clean(it[1], Validation.TITLE_MAX).ifEmpty { return@let null }
                    val cat = Category.fromCode(it[2].trim()) ?: return@let null
                    val expiry = it[5].trim().takeIf(String::isNotEmpty)?.let { v -> CsvKit.date(v) ?: return@let null }
                    val remind = it[6].trim().toIntOrNull()?.coerceIn(0, 365) ?: return@let null
                    val created = CsvKit.date(it[8]) ?: return@let null
                    Doc(0, title, cat, CsvKit.clean(it[3], Validation.OWNER_MAX), CsvKit.clean(it[4], Validation.NUMBER_MAX), expiry, remind,
                        Validation.cleanMultiline(it[7], Validation.NOTE_MAX), created).also { d -> out += d }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        return Parsed(out, skipped)
    }
}
