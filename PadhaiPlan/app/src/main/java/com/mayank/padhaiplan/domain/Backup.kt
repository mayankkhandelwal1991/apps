package com.mayank.padhaiplan.domain

/**
 * Backup file:
 *     # PadhaiPlan backup,1
 *     subject,id,name,color,emoji,exam,weekly_goal_min
 *     topic,subject_id,title,due,done_on,revisions
 *     session,subject_id,date,minutes,note
 */
object StudyCsv {
    const val MAGIC = "# PadhaiPlan backup"
    const val VERSION = 1

    data class Parsed(val subjects: List<Subject>, val topics: List<Topic>, val sessions: List<Session>, val skipped: Int)

    fun write(s: List<Subject>, t: List<Topic>, x: List<Session>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,color,emoji,exam,weekly_goal_min\n")
        s.forEach { append(CsvKit.row("subject", it.id.toString(), it.name, it.colorIndex.toString(), it.emojiIndex.toString(), it.examDate?.toString().orEmpty(), it.weeklyGoalMinutes.toString())) }
        append("record,subject_id,title,due,done_on,revisions\n")
        t.forEach { append(CsvKit.row("topic", it.subjectId.toString(), it.title, it.dueDate?.toString().orEmpty(), it.doneOn?.toString().orEmpty(), it.revisions.toString())) }
        append("record,subject_id,date,minutes,note\n")
        x.forEach { append(CsvKit.row("session", it.subjectId.toString(), it.date.toString(), it.minutes.toString(), it.note)) }
    }

    fun parse(text: String): Parsed {
        val s = LinkedHashMap<Long, Subject>(); val t = ArrayList<Topic>(); val x = ArrayList<Session>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "subject" -> row.takeIf { it.size >= 7 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    if (id in s) null else Subject(id, name, it[3].toIntOrNull() ?: 0, it[4].toIntOrNull() ?: 0, CsvKit.date(it[5]),
                        (it[6].toIntOrNull() ?: 0).coerceIn(0, 7 * Validation.MINUTES_MAX)).also { v -> s[id] = v }
                } != null
                "topic" -> row.takeIf { it.size >= 6 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val title = CsvKit.clean(it[2], Validation.TOPIC_MAX).ifEmpty { return@let null }
                    Topic(0, sid, title, CsvKit.date(it[3]), CsvKit.date(it[4]), (it[5].toIntOrNull() ?: 0).coerceAtLeast(0)).also { v -> t += v }
                } != null
                "session" -> row.takeIf { it.size >= 5 }?.let {
                    val sid = it[1].toLongOrNull() ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val min = it[3].toIntOrNull()?.takeIf { m -> m in 1..Validation.MINUTES_MAX } ?: return@let null
                    Session(0, sid, date, min, CsvKit.clean(it[4], Validation.NOTE_MAX)).also { v -> x += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val ids = s.keys
        val tOk = t.filter { it.subjectId in ids }; val xOk = x.filter { it.subjectId in ids }
        return Parsed(s.values.toList(), tOk, xOk, skipped + (t.size - tOk.size) + (x.size - xOk.size))
    }
}
