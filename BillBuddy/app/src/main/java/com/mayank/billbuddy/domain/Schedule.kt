package com.mayank.billbuddy.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

enum class DueStatus { OVERDUE, TODAY, SOON, LATER, DONE }

/** A bill falling due on a given day (used by the calendar and month totals). */
data class Occurrence(val bill: Bill, val date: LocalDate)

/** Bills split the way the home screen shows them. */
data class BillGroups(val overdue: List<Bill>, val thisWeek: List<Bill>, val later: List<Bill>, val finished: List<Bill>)

/** Pure date rules for recurring bills, all with an explicit [today] so tests are deterministic. */
object Schedule {
    const val SOON_DAYS = 7

    /** Due date [steps] repeats after [from], on [anchorDay] or the month's last day when shorter. */
    fun advance(from: LocalDate, repeat: Repeat, anchorDay: Int, steps: Int = 1): LocalDate {
        if (repeat == Repeat.ONCE) return from
        val ym = YearMonth.from(from).plusMonths(repeat.months.toLong() * steps)
        return ym.atDay(anchorDay.coerceIn(1, ym.lengthOfMonth()))
    }

    fun daysUntil(bill: Bill, today: LocalDate): Long = ChronoUnit.DAYS.between(today, bill.dueDate)

    fun status(bill: Bill, today: LocalDate): DueStatus {
        if (!bill.active) return DueStatus.DONE
        val d = daysUntil(bill, today)
        return when {
            d < 0 -> DueStatus.OVERDUE
            d == 0L -> DueStatus.TODAY
            d <= SOON_DAYS -> DueStatus.SOON
            else -> DueStatus.LATER
        }
    }

    /** The bill after one due date is settled (paid or skipped): next date, one EMI fewer, or finished. */
    fun settle(bill: Bill): Bill {
        val left = bill.installmentsLeft?.minus(1)
        val done = bill.repeat == Repeat.ONCE || (left != null && left <= 0)
        return if (done) bill.copy(active = false, installmentsLeft = left?.coerceAtLeast(0))
        else bill.copy(dueDate = advance(bill.dueDate, bill.repeat, bill.anchorDay), installmentsLeft = left)
    }

    /** Settles [bill] with a payment of [amountPaise] made on [paidOn]. */
    fun pay(bill: Bill, amountPaise: Long, paidOn: LocalDate, note: String = ""): Pair<Bill, Payment> =
        settle(bill) to Payment(0, bill.id, bill.name, bill.kind, amountPaise, bill.dueDate, paidOn, Validation.cleanText(note, Validation.NOTE_MAX))

    fun group(bills: List<Bill>, today: LocalDate): BillGroups {
        val active = bills.filter { it.active }.sortedWith(compareBy<Bill> { it.dueDate }.thenBy { it.name.lowercase() })
        return BillGroups(
            overdue = active.filter { it.dueDate < today },
            thisWeek = active.filter { it.dueDate >= today && daysUntil(it, today) <= SOON_DAYS },
            later = active.filter { daysUntil(it, today) > SOON_DAYS },
            finished = bills.filter { !it.active }.sortedBy { it.name.lowercase() },
        )
    }

    /**
     * Every due date of active bills inside [month], counting forward from each bill's next due date
     * (and the overdue date itself when it falls in the month). EMIs stop after their last installment.
     */
    fun occurrences(bills: List<Bill>, month: YearMonth): List<Occurrence> {
        val first = month.atDay(1)
        val last = month.atEndOfMonth()
        val out = ArrayList<Occurrence>()
        for (b in bills) {
            if (!b.active) continue
            var date = b.dueDate
            var n = 0
            val max = b.installmentsLeft ?: Int.MAX_VALUE
            while (date <= last && n < max) {
                if (date >= first) out += Occurrence(b, date)
                if (b.repeat == Repeat.ONCE) break
                n++
                date = advance(b.dueDate, b.repeat, b.anchorDay, n)
            }
        }
        return out.sortedWith(compareBy<Occurrence> { it.date }.thenBy { it.bill.name.lowercase() })
    }

    /** Known amount still to pay in [month] (bills with a varying amount count as 0), plus overdue amounts. */
    fun dueInMonth(bills: List<Bill>, month: YearMonth, today: LocalDate): Long {
        val inMonth = occurrences(bills, month).sumOf { it.bill.amountPaise ?: 0 }
        val overdueBefore = if (YearMonth.from(today) == month)
            bills.filter { it.active && it.dueDate < month.atDay(1) }.sumOf { it.amountPaise ?: 0 } else 0
        return inMonth + overdueBefore
    }

    /**
     * Bills to remind about [today]: active, not on autopay unless due today, and either overdue
     * or within their reminder window.
     */
    fun toRemind(bills: List<Bill>, today: LocalDate): List<Bill> = bills.filter { b ->
        if (!b.active) return@filter false
        val d = daysUntil(b, today)
        when {
            d < 0 -> !b.autopay
            d == 0L -> true
            else -> !b.autopay && d <= b.remindDaysBefore
        }
    }.sortedBy { it.dueDate }
}
