package com.mayank.gaadicare.data

import android.content.Context
import com.mayank.gaadicare.R
import com.mayank.gaadicare.domain.BackupSource
import com.mayank.gaadicare.domain.GarageCsv
import com.mayank.gaadicare.domain.Rules
import com.mayank.gaadicare.reminders.Notifier
import com.mayank.gaadicare.reminders.ReminderContent
import com.mayank.gaadicare.ui.labelRes
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class GarageBackup(private val repo: GarageRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val (v, r, l) = repo.snapshot()
        return GarageCsv.write(v, r, l) to (v.size + r.size + l.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = GarageCsv.parse(text)
        repo.replaceAll(p.vehicles, p.renewals, p.logs)
        return (p.vehicles.size + p.renewals.size + p.logs.size) to p.skipped
    }
}

/** "Swift · Insurance · Due in 5 days" for each renewal inside its reminder window. */
class GarageReminders(private val repo: GarageRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> =
        Rules.dueItems(repo.vehicles.first(), repo.renewals.first(), today).filter { Rules.needsReminder(it) }.map { d ->
            val kmText = d.kmLeft?.takeIf { it <= Rules.KM_WARNING }?.let { " · " + ctx.getString(R.string.km_left, it) }.orEmpty()
            "${d.vehicle.name} · ${ctx.getString(d.renewal.kind.labelRes())} · ${Notifier.dueText(ctx, d.days)}$kmText"
        }
}
