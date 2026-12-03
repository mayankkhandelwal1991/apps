package com.mayank.kiraayabook.data

import android.content.Context
import com.mayank.kiraayabook.R
import com.mayank.kiraayabook.domain.BackupSource
import com.mayank.kiraayabook.domain.Money
import com.mayank.kiraayabook.domain.Rent
import com.mayank.kiraayabook.domain.RentCsv
import com.mayank.kiraayabook.domain.RentStatus
import com.mayank.kiraayabook.reminders.Notifier
import com.mayank.kiraayabook.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class RentBackup(private val repo: RentRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val (t, c, p) = repo.snapshot()
        return RentCsv.write(t, c, p) to (t.size + c.size + p.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val x = RentCsv.parse(text)
        repo.replaceAll(x.tenants, x.charges, x.payments)
        return (x.tenants.size + x.charges.size + x.payments.size) to x.skipped
    }
}

/** "Ramesh (Flat 101) · ₹12,000 · Due in 2 days" for every tenant with rent due soon or late. */
class RentReminders(private val repo: RentRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        repo.accrueRent(today)
        val charges = repo.charges.first(); val payments = repo.payments.first()
        return repo.tenants.first().map { Rent.account(it, charges, payments, today) }
            .filter { Rent.needsReminder(it, today) }
            .sortedBy { it.unpaidSince }
            .map { a ->
                val who = a.tenant.name + if (a.tenant.unit.isNotBlank()) " (${a.tenant.unit})" else ""
                val whenText = if (a.status == RentStatus.LATE) ctx.resources.getQuantityString(R.plurals.overdue_days, a.daysLate, a.daysLate)
                else Notifier.dueText(ctx, Rent.daysUntil(a.unpaidSince!!, today))
                "$who · ${Money.format(a.balance)} · $whenText"
            }
    }
}
