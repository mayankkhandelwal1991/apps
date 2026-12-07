package com.mayank.tiffinbook.data

import android.content.Context
import com.mayank.tiffinbook.R
import com.mayank.tiffinbook.domain.BackupSource
import com.mayank.tiffinbook.domain.Bills
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.domain.Money
import com.mayank.tiffinbook.domain.TiffinCsv
import com.mayank.tiffinbook.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class TiffinBackup(private val repo: TiffinRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return TiffinCsv.write(s.customers, s.rates, s.meals, s.payments) to (s.customers.size + s.rates.size + s.meals.size + s.payments.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = TiffinCsv.parse(text)
        repo.replaceAll(p.customers, p.rates, p.meals, p.payments)
        return p.count to p.skipped
    }
}

/** Today's tiffin count for each meal (the kitchen plan); in the first five days of a month also the money to collect. */
class TiffinReminders(private val repo: TiffinRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val customers = repo.customers.first()
        val meals = repo.meals.first()
        val count = Bills.kitchen(customers, meals, today)
        val out = ArrayList<String>()
        val parts = Meal.entries.filter { (count[it] ?: 0) > 0 }.map { it.emoji + " " + ctx.getString(mealLabel(it)) + " " + count[it] }
        if (parts.isNotEmpty()) out += ctx.getString(R.string.notif_kitchen, parts.joinToString(" · "))
        if (today.dayOfMonth <= 5) {
            val dues = Bills.cards(customers, repo.rates.first(), meals, repo.payments.first(), today).filter { it.balance > 0 }
            if (dues.isNotEmpty()) out += ctx.getString(R.string.notif_dues, Money.format(dues.sumOf { it.balance }), dues.size)
        }
        return out
    }

    private fun mealLabel(m: Meal) = when (m) { Meal.BREAKFAST -> R.string.meal_breakfast; Meal.LUNCH -> R.string.meal_lunch; Meal.DINNER -> R.string.meal_dinner }
}
