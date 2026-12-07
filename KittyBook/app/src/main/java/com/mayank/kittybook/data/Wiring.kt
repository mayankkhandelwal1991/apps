package com.mayank.kittybook.data

import android.content.Context
import com.mayank.kittybook.R
import com.mayank.kittybook.domain.BackupSource
import com.mayank.kittybook.domain.Kitty
import com.mayank.kittybook.domain.KittyCsv
import com.mayank.kittybook.domain.Money
import com.mayank.kittybook.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class KittyBackup(private val repo: KittyRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return KittyCsv.write(s.groups, s.members, s.contrib, s.payouts) to (s.groups.size + s.members.size + s.contrib.size + s.payouts.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = KittyCsv.parse(text)
        repo.replaceAll(KittyRepository.Snapshot(p.groups, p.members, p.contrib, p.payouts))
        return p.count to p.skipped
    }
}

/** For each open group: from 3 days before the due date, who hasn't paid this round; and the pot still to be given. */
class KittyReminders(private val repo: KittyRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val members = repo.members.first().groupBy { it.groupId }
        val contrib = repo.contributions.first(); val payouts = repo.payouts.first()
        val out = ArrayList<String>()
        for (g in repo.groups.first().filter { !it.closed }) {
            val c = Kitty.card(g, members[g.id].orEmpty(), contrib.filter { it.groupId == g.id }, payouts.filter { it.groupId == g.id }, today)
            val r = c.now ?: continue
            if (c.finished) continue
            val days = ChronoUnit.DAYS.between(today, r.dueDate)
            if (days <= 3 && r.unpaid.isNotEmpty()) out += ctx.getString(R.string.notif_unpaid, g.name, r.unpaid.size, r.members.size, Money.format(r.unpaid.sumOf { it.due }))
            if (days <= 0 && r.payout == null && r.unpaid.isEmpty()) out += ctx.getString(R.string.notif_payout, g.name)
        }
        return out
    }
}
