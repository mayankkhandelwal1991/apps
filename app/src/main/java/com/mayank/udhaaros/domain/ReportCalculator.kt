package com.mayank.udhaaros.domain

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class PeriodSummary(
    val creditPaise: Long = 0,
    val paymentPaise: Long = 0,
    val entryCount: Int = 0,
) {
    /** Net change in outstanding during the period. */
    val netPaise: Long get() = creditPaise - paymentPaise
}

data class DayRow(val date: LocalDate, val summary: PeriodSummary)
data class MonthRow(val month: YearMonth, val summary: PeriodSummary)

data class ShopTotals(
    val outstandingPaise: Long,
    val collectedPaise: Long,
    val totalCreditPaise: Long,
    val customerCount: Int,
    val customersWithDues: Int,
    val advancePaise: Long,
)

/** Pure report maths. Reversal entries net out the entry they reverse. */
object ReportCalculator {

    fun summarize(txns: Iterable<LedgerTxn>): PeriodSummary {
        var c = 0L; var p = 0L; var n = 0
        for (t in txns) {
            when (t.type) {
                TxnType.CREDIT -> c += t.signedAmountPaise
                TxnType.PAYMENT -> p += t.signedAmountPaise
            }
            n++
        }
        return PeriodSummary(c, p, n)
    }

    fun localDate(millis: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun filterRange(txns: List<LedgerTxn>, from: LocalDate, toInclusive: LocalDate, zone: ZoneId): List<LedgerTxn> =
        txns.filter { localDate(it.occurredAtMillis, zone).let { d -> !d.isBefore(from) && !d.isAfter(toInclusive) } }

    /** Daily rows, newest first, only days with entries. */
    fun daily(txns: List<LedgerTxn>, zone: ZoneId): List<DayRow> =
        txns.groupBy { localDate(it.occurredAtMillis, zone) }
            .map { (d, list) -> DayRow(d, summarize(list)) }
            .sortedByDescending { it.date }

    /** Monthly rows, newest first. */
    fun monthly(txns: List<LedgerTxn>, zone: ZoneId): List<MonthRow> =
        txns.groupBy { YearMonth.from(localDate(it.occurredAtMillis, zone)) }
            .map { (m, list) -> MonthRow(m, summarize(list)) }
            .sortedByDescending { it.month }

    /** Shop-wide figures from the customer aggregates (archived customers excluded). */
    fun shopTotals(customers: List<Customer>): ShopTotals {
        val active = customers.filterNot { it.archived }
        return ShopTotals(
            outstandingPaise = active.filter { it.balancePaise > 0 }.sumOf { it.balancePaise },
            collectedPaise = active.sumOf { it.totalPaymentPaise },
            totalCreditPaise = active.sumOf { it.totalCreditPaise },
            customerCount = active.size,
            customersWithDues = active.count { it.balancePaise > 0 },
            advancePaise = active.filter { it.balancePaise < 0 }.sumOf { -it.balancePaise },
        )
    }

    fun sortCustomers(list: List<Customer>, sort: CustomerSort): List<Customer> = when (sort) {
        CustomerSort.NAME -> list.sortedBy { it.name.lowercase() }
        CustomerSort.BALANCE -> list.sortedWith(compareByDescending<Customer> { it.balancePaise }.thenBy { it.name.lowercase() })
        CustomerSort.RECENT -> list.sortedByDescending { maxOf(it.lastActivityAtMillis, it.createdAtMillis) }
    }

    fun search(list: List<Customer>, query: String): List<Customer> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return list
        val qDigits = q.filter { it.isDigit() }
        return list.filter {
            it.name.lowercase().contains(q) || (qDigits.length >= 3 && it.phone.contains(qDigits))
        }
    }
}
