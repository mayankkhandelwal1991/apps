package com.mayank.lenadena.data

import android.content.Context
import com.mayank.lenadena.R
import com.mayank.lenadena.domain.BackupSource
import com.mayank.lenadena.domain.Ledger
import com.mayank.lenadena.domain.LedgerCsv
import com.mayank.lenadena.domain.Money
import com.mayank.lenadena.reminders.ReminderContent
import com.mayank.lenadena.util.Dates
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class LedgerBackup(private val repo: LedgerRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return LedgerCsv.write(s.people, s.entries) to (s.people.size + s.entries.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = LedgerCsv.parse(text)
        repo.replaceAll(LedgerRepository.Snapshot(p.people, p.entries))
        return p.count to p.skipped
    }
}

/** Open balances whose due date is within 2 days or past: money to get back, and money I promised to return. */
class LedgerReminders(private val repo: LedgerRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> =
        Ledger.cards(repo.people.first(), repo.entries.first())
            .filter { it.balance != 0L && it.dueDate != null && it.dueDate <= today.plusDays(2) }
            .sortedBy { it.dueDate }
            .map {
                val amt = Money.format(kotlin.math.abs(it.balance)); val d = Dates.shortDate(it.dueDate!!)
                if (it.balance > 0) ctx.getString(R.string.notif_get, it.person.name, amt, d) else ctx.getString(R.string.notif_give, it.person.name, amt, d)
            }
}
