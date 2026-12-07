package com.mayank.tuitionfees.data

import android.content.Context
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.domain.BackupSource
import com.mayank.tuitionfees.domain.Fees
import com.mayank.tuitionfees.domain.Money
import com.mayank.tuitionfees.domain.TuitionCsv
import com.mayank.tuitionfees.reminders.ReminderContent
import com.mayank.tuitionfees.util.Dates
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth

class TuitionBackup(private val repo: TuitionRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return TuitionCsv.write(s.batches, s.students, s.fees, s.pays, s.att) to (s.batches.size + s.students.size + s.fees.size + s.pays.size + s.att.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = TuitionCsv.parse(text)
        repo.replaceAll(TuitionRepository.Snapshot(p.batches, p.students, p.fees, p.pays, p.att))
        return p.count to p.skipped
    }
}

/** Today's batches with their time; from the 1st to the 10th, fees still due for the month. */
class TuitionReminders(private val repo: TuitionRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val batches = repo.batches.first()
        val students = repo.students.first()
        val out = ArrayList<String>()
        val todays = batches.filter { b -> b.meetsOn(today.dayOfWeek) && students.any { it.batchId == b.id && it.activeOn(today) } }
        if (todays.isNotEmpty()) out += ctx.getString(R.string.notif_classes, todays.joinToString(" · ") { b -> b.name + (b.time?.let { " " + Dates.time(it) } ?: "") })
        if (today.dayOfMonth <= 10) {
            val m = YearMonth.from(today)
            val due = Fees.cards(students.filter { it.left == null }, batches, repo.fees.first(), repo.payments.first(), today).mapNotNull { it.inMonth(m) }.filter { it.due > 0 }
            if (due.isNotEmpty()) out += ctx.getString(R.string.notif_fees, Money.format(due.sumOf { it.due }), due.size, Dates.month(m))
        }
        return out
    }
}
