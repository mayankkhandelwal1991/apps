package com.mayank.followup.data

import android.content.Context
import com.mayank.followup.R
import com.mayank.followup.domain.BackupSource
import com.mayank.followup.domain.FollowUpCsv
import com.mayank.followup.domain.FollowUps
import com.mayank.followup.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class FollowUpBackup(private val repo: LeadRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val (l, t, m) = repo.snapshot()
        return FollowUpCsv.write(l, t, m) to (l.size + t.size + m.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = FollowUpCsv.parse(text)
        repo.replaceAll(p.leads, p.touches, p.templates)
        return (p.leads.size + p.touches.size + p.templates.size) to p.skipped
    }
}

/** One line per follow-up due today or overdue (oldest first), at most [MAX] names. */
class FollowUpReminders(private val repo: LeadRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val due = FollowUps.due(repo.leads.first(), today)
        val lines = due.take(MAX).map { l ->
            val late = (today.toEpochDay() - l.next!!.toEpochDay()).toInt()
            if (late == 0) ctx.getString(R.string.notif_due_today, l.name)
            else ctx.resources.getQuantityString(R.plurals.notif_overdue, late, l.name, late)
        }
        return if (due.size > MAX) lines + ctx.getString(R.string.notif_more, due.size - MAX) else lines
    }

    private companion object { const val MAX = 8 }
}
