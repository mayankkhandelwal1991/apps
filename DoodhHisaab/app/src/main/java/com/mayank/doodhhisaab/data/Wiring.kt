package com.mayank.doodhhisaab.data

import android.content.Context
import com.mayank.doodhhisaab.R
import com.mayank.doodhhisaab.domain.BackupSource
import com.mayank.doodhhisaab.domain.Bills
import com.mayank.doodhhisaab.domain.HisaabCsv
import com.mayank.doodhhisaab.domain.Money
import com.mayank.doodhhisaab.reminders.ReminderContent
import com.mayank.doodhhisaab.util.Dates
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth

class HisaabBackup(private val repo: HisaabRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return HisaabCsv.write(s.services, s.rates, s.days, s.payments) to (s.services.size + s.rates.size + s.days.size + s.payments.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = HisaabCsv.parse(text)
        repo.replaceAll(p.services, p.rates, p.days, p.payments)
        return p.count to p.skipped
    }
}

/**
 * In the first five days of a month: last month's bill and the balance for every service that still has money
 * to pay, so bills get settled on time. Nothing on other days (no daily nagging).
 */
class HisaabReminders(private val repo: HisaabRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        if (today.dayOfMonth > 5) return emptyList()
        val services = repo.services.first(); val rates = repo.rates.first(); val days = repo.days.first(); val pays = repo.payments.first()
        val last = YearMonth.from(today).minusMonths(1)
        return Bills.cards(services, rates, days, pays, today).filter { it.balance > 0 }.map { c ->
            val bill = Bills.month(c.service, rates.filter { it.serviceId == c.service.id }, days, last, today)
            ctx.getString(R.string.notif_bill, c.service.name, Dates.month(last), Money.format(bill.amountPaise), Money.format(c.balance))
        }
    }
}
