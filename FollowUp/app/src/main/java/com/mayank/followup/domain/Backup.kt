package com.mayank.followup.domain

/**
 * Backup file:
 *     # FollowUp backup,1
 *     lead,id,name,phone,tag,stage,value,next,note,created
 *     touch,lead_id,kind,date,note
 *     template,title,body
 */
object FollowUpCsv {
    const val MAGIC = "# FollowUp backup"
    const val VERSION = 1

    data class Parsed(val leads: List<Lead>, val touches: List<Touch>, val templates: List<Template>, val skipped: Int)

    fun write(l: List<Lead>, t: List<Touch>, m: List<Template>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,phone,tag,stage,value,next,note,created\n")
        l.forEach { append(CsvKit.row("lead", it.id.toString(), it.name, it.phone, it.tag, it.stage.code, it.valuePaise?.let(Money::toEditable).orEmpty(), it.next?.toString().orEmpty(), it.note, it.created.toString())) }
        append("record,lead_id,kind,date,note\n")
        t.forEach { append(CsvKit.row("touch", it.leadId.toString(), it.kind.code, it.date.toString(), it.note)) }
        append("record,title,body\n")
        m.forEach { append(CsvKit.row("template", it.title, it.body)) }
    }

    fun parse(text: String): Parsed {
        val l = LinkedHashMap<Long, Lead>(); val t = ArrayList<Touch>(); val m = ArrayList<Template>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "lead" -> row.takeIf { it.size >= 10 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val stage = Stage.fromCode(it[5].trim()) ?: return@let null
                    val value = it[6].trim().takeIf(String::isNotEmpty)?.let { v -> Money.parseToPaise(v) ?: return@let null }
                    val created = CsvKit.date(it[9]) ?: return@let null
                    if (id in l) null else Lead(id, name, Validation.cleanPhone(it[3]), CsvKit.clean(it[4], Validation.TAG_MAX), stage, value,
                        CsvKit.date(it[7]), Validation.cleanMultiline(it[8], Validation.NOTE_MAX), created).also { v -> l[id] = v }
                } != null
                "touch" -> row.takeIf { it.size >= 5 }?.let {
                    val lid = it[1].toLongOrNull() ?: return@let null
                    val kind = TouchKind.fromCode(it[2].trim()) ?: return@let null
                    val date = CsvKit.date(it[3]) ?: return@let null
                    Touch(0, lid, kind, date, Validation.cleanMultiline(it[4], Validation.NOTE_MAX)).also { v -> t += v }
                } != null
                "template" -> row.takeIf { it.size >= 3 }?.let {
                    val title = CsvKit.clean(it[1], Validation.TITLE_MAX).ifEmpty { return@let null }
                    val body = Validation.cleanMultiline(it[2], Validation.BODY_MAX).ifEmpty { return@let null }
                    Template(0, title, body).also { v -> m += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val tOk = t.filter { it.leadId in l.keys }
        return Parsed(l.values.toList(), tOk, m, skipped + (t.size - tOk.size))
    }
}
