package com.mayank.orderbook.data

import android.content.Context
import com.mayank.orderbook.R
import com.mayank.orderbook.domain.BackupSource
import com.mayank.orderbook.domain.Money
import com.mayank.orderbook.domain.OrderCard
import com.mayank.orderbook.domain.OrderCsv
import com.mayank.orderbook.domain.Orders
import com.mayank.orderbook.domain.Status
import com.mayank.orderbook.reminders.ReminderContent
import com.mayank.orderbook.util.Dates
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class OrderBackup(private val repo: OrderRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> {
        val (o, p) = repo.snapshot()
        return OrderCsv.write(o, p) to (o.size + p.size)
    }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = OrderCsv.parse(text)
        repo.replaceAll(p.orders, p.payments)
        return (p.orders.size + p.payments.size) to p.skipped
    }
}

/** Late orders, today's and tomorrow's orders (at most 8 lines), then money still to collect for delivered orders. */
class OrderReminders(private val repo: OrderRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> {
        val cards = Orders.cards(repo.orders.first(), repo.payments.first())
        fun line(c: OrderCard, label: String) = label + (c.order.time?.let { " " + Dates.time(it) } ?: "") + ": " + c.order.title + " · " + c.order.customer
        val out = ArrayList<String>()
        Orders.late(cards, today).forEach { out += line(it, ctx.getString(R.string.notif_late)) }
        Orders.on(cards, today).forEach { out += line(it, ctx.getString(R.string.date_today)) }
        Orders.on(cards, today.plusDays(1)).forEach { out += line(it, ctx.getString(R.string.date_tomorrow)) }
        val lines = if (out.size > 8) out.take(8) + ctx.getString(R.string.notif_more, out.size - 8) else out
        val dues = Orders.dues(cards).filter { it.order.status == Status.DELIVERED }
        return if (dues.isEmpty()) lines else lines + ctx.getString(R.string.notif_dues, Money.format(dues.sumOf { it.balance }), dues.size)
    }
}
