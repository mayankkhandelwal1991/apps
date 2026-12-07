package com.mayank.petcare.data

import android.content.Context
import com.mayank.petcare.R
import com.mayank.petcare.domain.BackupSource
import com.mayank.petcare.domain.Care
import com.mayank.petcare.domain.PetCsv
import com.mayank.petcare.reminders.ReminderContent
import com.mayank.petcare.util.Dates
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class PetBackup(private val repo: PetRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return PetCsv.write(s.pets, s.records, s.weights) to (s.pets.size + s.records.size + s.weights.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = PetCsv.parse(text)
        repo.replaceAll(PetRepository.Snapshot(p.pets, p.records, p.weights))
        return p.count to p.skipped
    }
}

/** Vaccines, deworming and other care due within 3 days or overdue. */
class PetReminders(private val repo: PetRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> =
        Care.dues(repo.pets.first(), repo.records.first()).filter { it.date <= today.plusDays(3) }.map { d ->
            val days = d.days(today)
            when {
                days < 0 -> ctx.getString(R.string.notif_overdue, d.pet.name, d.record.title, Dates.shortDate(d.date))
                days == 0 -> ctx.getString(R.string.notif_today, d.pet.name, d.record.title)
                else -> ctx.getString(R.string.notif_soon, d.pet.name, d.record.title, Dates.shortDate(d.date))
            }
        }
}
