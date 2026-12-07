package com.mayank.societybook.data

import android.content.Context
import com.mayank.societybook.R
import com.mayank.societybook.domain.BackupSource
import com.mayank.societybook.domain.Bills
import com.mayank.societybook.domain.Money
import com.mayank.societybook.domain.SocietyCsv
import com.mayank.societybook.domain.Society
import com.mayank.societybook.reminders.ReminderContent
import com.mayank.societybook.util.Dates
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth

class SocietyBackup(private val repo: SocietyRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        val soc = s.society ?: Society("", 0, YearMonth.now())
        return SocietyCsv.write(soc, s.flats, s.rates, s.levies, s.pays, s.expenses) to (s.flats.size + s.rates.size + s.levies.size + s.pays.size + s.expenses.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = SocietyCsv.parse(text)
        repo.replaceAll(SocietyRepository.Snapshot(p.society, p.flats, p.rates, p.levies, p.pays, p.expenses))
        return p.count to p.skipped
    }
}

/** From the 1st to the 15th: flats that haven't paid this month's maintenance. */
class SocietyReminders(private val repo: SocietyRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        if (today.dayOfMonth > 15) return emptyList()
        val m = YearMonth.from(today)
        val cards = Bills.cards(repo.flats.first(), repo.rates.first(), repo.levies.first(), repo.payments.first(), m)
        val due = cards.mapNotNull { it.inMonth(m) }.filter { it.due > 0 }
        if (due.isEmpty()) return emptyList()
        return listOf(ctx.getString(R.string.notif_unpaid, due.size, cards.count { it.flat.billedIn(m) }, Dates.month(m), Money.format(due.sumOf { it.due })))
    }
}
