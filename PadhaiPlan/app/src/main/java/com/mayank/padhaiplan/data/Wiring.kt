package com.mayank.padhaiplan.data

import android.content.Context
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.domain.BackupSource
import com.mayank.padhaiplan.domain.Study
import com.mayank.padhaiplan.domain.StudyCsv
import com.mayank.padhaiplan.reminders.Notifier
import com.mayank.padhaiplan.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class StudyBackup(private val repo: StudyRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val (s, t, x) = repo.snapshot()
        return StudyCsv.write(s, t, x) to (s.size + t.size + x.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = StudyCsv.parse(text)
        repo.replaceAll(p.subjects, p.topics, p.sessions)
        return (p.subjects.size + p.topics.size + p.sessions.size) to p.skipped
    }
}

/**
 * Daily study nudge: topics due today or overdue, exams within 7 days, and — when nothing is due —
 * a plain "time to study" line if the student has subjects but has not studied today.
 */
class StudyReminders(private val repo: StudyRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val subjects = repo.subjects.first().associateBy { it.id }
        val out = ArrayList<String>()
        Study.dueTopics(repo.topics.first(), today).forEach { t ->
            val s = subjects[t.subjectId] ?: return@forEach
            out += "${s.name} · ${t.title} · ${Notifier.dueText(ctx, Study.daysUntil(t.dueDate!!, today))}"
        }
        subjects.values.forEach { s ->
            val d = s.examDate?.let { Study.daysUntil(it, today) } ?: return@forEach
            if (d in 0..7) out += ctx.resources.getQuantityString(R.plurals.exam_in_days, d, s.name, d)
        }
        if (out.isEmpty() && subjects.isNotEmpty() && Study.minutesOn(repo.sessions.first(), today) == 0) out += ctx.getString(R.string.notif_study_today)
        return out
    }
}
