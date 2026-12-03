package com.mayank.staffbook.data

import android.content.Context
import com.mayank.staffbook.R
import com.mayank.staffbook.domain.BackupSource
import com.mayank.staffbook.domain.Money
import com.mayank.staffbook.domain.Payroll
import com.mayank.staffbook.domain.StaffCsv
import com.mayank.staffbook.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class StaffBackup(private val repo: StaffRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val (s, a, e) = repo.snapshot()
        return StaffCsv.write(s, a, e) to (s.size + a.size + e.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = StaffCsv.parse(text)
        repo.replaceAll(p.staff, p.attendance, p.entries)
        return (p.staff.size + p.attendance.size + p.entries.size) to p.skipped
    }
}

/** Daily-wage staff still unmarked today, and — in the first week of a month — salary still owed. */
class StaffReminders(private val repo: StaffRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val staff = repo.staff.first(); val att = repo.attendance.first(); val entries = repo.entries.first()
        val out = ArrayList<String>()
        val unmarked = Payroll.unmarkedDaily(staff, att, today)
        if (unmarked.isNotEmpty()) out += ctx.resources.getQuantityString(R.plurals.notif_mark_attendance, unmarked.size, unmarked.size)
        if (today.dayOfMonth <= 7) staff.filter { it.active }.forEach { s ->
            val owed = Payroll.balance(s, att, entries, today.withDayOfMonth(1).minusDays(1))
            if (owed > 0) out += ctx.getString(R.string.notif_salary_due, s.name, Money.format(owed))
        }
        return out
    }
}
