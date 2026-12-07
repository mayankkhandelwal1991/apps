package com.mayank.salonbook.data

import android.content.Context
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.BackupSource
import com.mayank.salonbook.domain.SalonCsv
import com.mayank.salonbook.domain.VisitStatus
import com.mayank.salonbook.reminders.ReminderContent
import com.mayank.salonbook.util.Dates
import java.time.LocalDate

class SalonBackup(private val repo: SalonRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return SalonCsv.write(s.services, s.customers, s.visits) to (s.services.size + s.customers.size + s.visits.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = SalonCsv.parse(text)
        repo.replaceAll(SalonRepository.Snapshot(p.services, p.customers, p.visits))
        return p.count to p.skipped
    }
}

/** Today's bookings (first one's time) and tomorrow's bookings to confirm. */
class SalonReminders(private val repo: SalonRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val v = repo.visitsBetween(today, today.plusDays(1)).filter { it.status == VisitStatus.BOOKED }.sortedBy { it.minute }
        val out = ArrayList<String>()
        val t = v.filter { it.date == today }
        if (t.isNotEmpty()) out += ctx.resources.getQuantityString(R.plurals.notif_today, t.size, t.size, Dates.time(t.first().time), t.first().name)
        val tm = v.filter { it.date == today.plusDays(1) }
        if (tm.isNotEmpty()) out += ctx.resources.getQuantityString(R.plurals.notif_tomorrow, tm.size, tm.size)
        return out
    }
}
