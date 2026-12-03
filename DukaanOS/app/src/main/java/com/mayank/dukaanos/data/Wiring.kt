package com.mayank.dukaanos.data

import android.content.Context
import com.mayank.dukaanos.R
import com.mayank.dukaanos.domain.BackupSource
import com.mayank.dukaanos.domain.Qty
import com.mayank.dukaanos.domain.ShopCsv
import com.mayank.dukaanos.reminders.ReminderContent
import com.mayank.dukaanos.ui.unitLabel
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ShopBackup(private val repo: ShopRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val s = repo.snapshot()
        return ShopCsv.write(s) to (s.products.size + s.bills.size + s.items.size + s.moves.size + s.expenses.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = ShopCsv.parse(text)
        repo.replaceAll(p.snapshot)
        val s = p.snapshot
        return (s.products.size + s.bills.size + s.items.size + s.moves.size + s.expenses.size) to p.skipped
    }
}

/** One line per product at or below its low-stock level (at most 8, then "+N more"). */
class LowStockReminders(private val repo: ShopRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val low = repo.products.first().filter { it.isLow }.sortedBy { it.name.lowercase() }
        val lines = low.take(8).map { ctx.getString(R.string.notif_low, it.name, Qty.format(it.stockMilli) + " " + ctx.unitLabel(it.unit)) }
        return if (low.size > 8) lines + ctx.getString(R.string.notif_more, low.size - 8) else lines
    }
}
