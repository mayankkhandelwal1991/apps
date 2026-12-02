package com.mayank.paisatrack.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class MonthSummary(val month: YearMonth, val expense: Long, val income: Long) {
    val balance: Long get() = income - expense
}

data class CategoryShare(val category: Category, val amount: Long, val fraction: Float)

data class BudgetStatus(
    val limit: Long,
    val spent: Long,
) {
    val left: Long get() = limit - spent
    val fraction: Float get() = if (limit <= 0) 0f else (spent.toFloat() / limit).coerceAtLeast(0f)
    val over: Boolean get() = spent > limit
    /** 80% or more used. */
    val warning: Boolean get() = !over && limit > 0 && spent * 10 >= limit * 8
}

data class DayGroup(val day: LocalDate, val txns: List<Txn>, val expense: Long, val income: Long)

object Reports {
    fun summary(month: YearMonth, txns: List<Txn>): MonthSummary = MonthSummary(
        month,
        expense = txns.filter { it.type == TxnType.EXPENSE }.sumOf { it.amountPaise },
        income = txns.filter { it.type == TxnType.INCOME }.sumOf { it.amountPaise },
    )

    /** Totals per category of [type], largest first; fractions of the type's total. */
    fun byCategory(txns: List<Txn>, type: TxnType = TxnType.EXPENSE): List<CategoryShare> {
        val ofType = txns.filter { it.type == type }
        val total = ofType.sumOf { it.amountPaise }
        if (total == 0L) return emptyList()
        return ofType.groupBy { it.category }
            .map { (c, l) -> l.sumOf { it.amountPaise }.let { CategoryShare(c, it, it.toFloat() / total) } }
            .sortedWith(compareByDescending<CategoryShare> { it.amount }.thenBy { it.category.ordinal })
    }

    /** Expense per family member ("" = owner), largest first. */
    fun byMember(txns: List<Txn>): List<Pair<String, Long>> =
        txns.filter { it.type == TxnType.EXPENSE }.groupBy { it.member }
            .map { (m, l) -> m to l.sumOf { it.amountPaise } }
            .sortedByDescending { it.second }

    /** One summary per month for the [count] months ending with [last], oldest first (empty months included). */
    fun trend(last: YearMonth, count: Int, txns: List<Txn>, zone: ZoneId): List<MonthSummary> {
        val byMonth = txns.groupBy { Periods.monthOf(it.dateMillis, zone) }
        return (count - 1 downTo 0).map { back ->
            val m = last.minusMonths(back.toLong())
            summary(m, byMonth[m].orEmpty())
        }
    }

    fun budgetStatus(budgets: Budgets, monthTxns: List<Txn>): Pair<BudgetStatus?, Map<Category, BudgetStatus>> {
        val expenses = monthTxns.filter { it.type == TxnType.EXPENSE }
        val total = budgets.total?.let { BudgetStatus(it, expenses.sumOf { t -> t.amountPaise }) }
        val per = budgets.perCategory.mapValues { (c, limit) ->
            BudgetStatus(limit, expenses.filter { it.category == c }.sumOf { it.amountPaise })
        }
        return total to per
    }

    /** What can still be spent per day to stay within [status] with [daysLeft] days to go (0 when over or none left). */
    fun perDayAllowance(status: BudgetStatus, daysLeft: Int): Long =
        if (daysLeft <= 0 || status.left <= 0) 0 else status.left / daysLeft

    /** Newest day first; inside a day newest entry first. */
    fun groupByDay(txns: List<Txn>, zone: ZoneId): List<DayGroup> =
        txns.groupBy { Periods.dayOf(it.dateMillis, zone) }
            .toSortedMap(compareByDescending { it })
            .map { (day, l) ->
                DayGroup(
                    day,
                    l.sortedWith(compareByDescending<Txn> { it.dateMillis }.thenByDescending { it.id }),
                    l.filter { it.type == TxnType.EXPENSE }.sumOf { it.amountPaise },
                    l.filter { it.type == TxnType.INCOME }.sumOf { it.amountPaise },
                )
            }

    /** Case-insensitive search over the note, member and category code / English label passed in [labelOf]. */
    fun search(txns: List<Txn>, query: String, labelOf: (Category) -> String): List<Txn> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return txns
        return txns.filter {
            it.note.lowercase().contains(q) || it.member.lowercase().contains(q) ||
                labelOf(it.category).lowercase().contains(q) || Money.toEditable(it.amountPaise).startsWith(q)
        }
    }
}
