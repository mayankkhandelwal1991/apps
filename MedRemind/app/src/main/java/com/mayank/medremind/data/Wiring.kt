package com.mayank.medremind.data

import android.content.Context
import com.mayank.medremind.R
import com.mayank.medremind.domain.BackupSource
import com.mayank.medremind.domain.MedCsv
import com.mayank.medremind.domain.Schedule
import com.mayank.medremind.reminders.ReminderContent
import com.mayank.medremind.ui.qtyText
import java.time.LocalDate

class MedBackup(private val repo: MedRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return MedCsv.write(s.people, s.meds, s.logs) to (s.people.size + s.meds.size + s.logs.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = MedCsv.parse(text)
        repo.replaceAll(MedRepository.Snapshot(p.people, p.meds, p.logs))
        return p.count to p.skipped
    }
}

/** Daily summary: medicines running low, courses ending, and doses not marked yesterday. Dose-time alerts are separate (DoseAlarms). */
class MedReminders(private val repo: MedRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val meds = repo.allMedicines()
        val people = repo.allPeople().associateBy { it.id }
        val out = ArrayList<String>()
        fun who(pid: Long) = people[pid]?.let { "${it.emoji} ${it.name}: " }.orEmpty()
        meds.filter { it.lowStock && !it.finished(today) }.sortedBy { it.daysLeft ?: 0 }.take(5).forEach { m ->
            out += ctx.getString(R.string.notif_refill, who(m.personId) + m.name, qtyText(ctx, m.form, m.stock ?: 0))
        }
        meds.filter { !it.paused && it.end != null && (it.end == today || it.end == today.plusDays(1)) }.forEach { m ->
            out += ctx.getString(if (m.end == today) R.string.notif_course_today else R.string.notif_course_tomorrow, who(m.personId) + m.name)
        }
        val y = today.minusDays(1)
        val missed = Schedule.dosesOn(y, meds, people, repo.dosesBetween(y, y)).count { it.log == null }
        if (missed > 0) out += ctx.resources.getQuantityString(R.plurals.notif_missed, missed, missed)
        return out
    }
}
