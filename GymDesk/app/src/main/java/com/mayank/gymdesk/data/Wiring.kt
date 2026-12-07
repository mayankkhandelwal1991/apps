package com.mayank.gymdesk.data

import android.content.Context
import com.mayank.gymdesk.R
import com.mayank.gymdesk.domain.BackupSource
import com.mayank.gymdesk.domain.GymCsv
import com.mayank.gymdesk.domain.Members
import com.mayank.gymdesk.domain.Money
import com.mayank.gymdesk.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class GymBackup(private val repo: GymRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return GymCsv.write(s.plans, s.members, s.ships, s.pays, s.checks) to (s.plans.size + s.members.size + s.ships.size + s.pays.size + s.checks.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = GymCsv.parse(text)
        repo.replaceAll(GymRepository.Snapshot(p.plans, p.members, p.ships, p.pays, p.checks))
        return p.count to p.skipped
    }
}

/** Memberships ending in the next 3 days or ended in the last 7 days (not renewed), at most 8 names, then total fees due. */
class GymReminders(private val repo: GymRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val cards = Members.cards(repo.members.first(), repo.memberships.first(), repo.payments.first(), emptyList(), today)
        val out = ArrayList<String>()
        cards.filter { (it.daysLeft ?: -99) in -7..3 }.sortedBy { it.daysLeft }.forEach { c ->
            val d = c.daysLeft ?: 0
            val label = when {
                d < 0 -> ctx.resources.getQuantityString(R.plurals.ended_days_ago, -d, -d)
                d == 0 -> ctx.getString(R.string.ends_today)
                else -> ctx.resources.getQuantityString(R.plurals.ends_in_days, d, d)
            }
            out += c.member.name + ": " + label
        }
        val lines = if (out.size > 8) out.take(8) + ctx.getString(R.string.notif_more, out.size - 8) else out
        val due = cards.filter { it.due > 0 }
        return if (due.isEmpty()) lines else lines + ctx.getString(R.string.notif_dues, Money.format(due.sumOf { it.due }), due.size)
    }
}
