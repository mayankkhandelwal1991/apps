package com.mayank.shaadiplanner.data

import android.content.Context
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.domain.BackupSource
import com.mayank.shaadiplanner.domain.Money
import com.mayank.shaadiplanner.domain.Plan
import com.mayank.shaadiplanner.domain.PlannerCsv
import com.mayank.shaadiplanner.reminders.ReminderContent
import com.mayank.shaadiplanner.util.Dates
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class PlannerBackup(private val repo: PlannerRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return PlannerCsv.write(s.event, s.guests, s.vendors, s.pays, s.tasks) to (s.guests.size + s.vendors.size + s.pays.size + s.tasks.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = PlannerCsv.parse(text)
        repo.replaceAll(PlannerRepository.Snapshot(p.event, p.guests, p.vendors, p.pays, p.tasks))
        return p.count to p.skipped
    }
}

/** Tasks due today or overdue, and vendor balances due within 3 days. */
class PlannerReminders(private val repo: PlannerRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val out = ArrayList<String>()
        val due = repo.tasks.first().filter { !it.done && it.due != null && it.due <= today }.sortedBy { it.due }
        if (due.isNotEmpty()) out += ctx.resources.getQuantityString(R.plurals.notif_tasks, due.size, due.size, due.take(3).joinToString(", ") { it.title })
        Plan.cards(repo.vendors.first(), repo.payments.first())
            .filter { it.balance > 0 && it.vendor.dueDate != null && it.vendor.dueDate <= today.plusDays(3) }
            .sortedBy { it.vendor.dueDate }
            .forEach { out += ctx.getString(R.string.notif_vendor, it.vendor.name, Money.format(it.balance), Dates.shortDate(it.vendor.dueDate!!)) }
        return out
    }
}
