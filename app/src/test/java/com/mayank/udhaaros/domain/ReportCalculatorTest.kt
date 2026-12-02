package com.mayank.udhaaros.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ReportCalculatorTest {
    private val ist = ZoneId.of("Asia/Kolkata")
    private fun at(y: Int, m: Int, d: Int, h: Int = 10) = LocalDate.of(y, m, d).atTime(h, 0).atZone(ist).toInstant().toEpochMilli()
    private fun t(id: String, type: TxnType, amt: Long, ms: Long, rev: String? = null) =
        LedgerTxn(id, "c", "C", type, amt, occurredAtMillis = ms, reversalOf = rev)

    private val txns = listOf(
        t("1", TxnType.CREDIT, 10000, at(2026, 11, 30)),
        t("2", TxnType.PAYMENT, 4000, at(2026, 12, 1)),
        t("3", TxnType.CREDIT, 2500, at(2026, 12, 1, 23)),
        t("4", TxnType.CREDIT, 2500, at(2026, 12, 2), rev = "3"),
    )

    @Test fun summaryNetsReversals() {
        val s = ReportCalculator.summarize(txns)
        assertEquals(10000, s.creditPaise)
        assertEquals(4000, s.paymentPaise)
        assertEquals(6000, s.netPaise)
        assertEquals(4, s.entryCount)
    }

    @Test fun dailyGroupsInLocalTimeNewestFirst() {
        val d = ReportCalculator.daily(txns, ist)
        assertEquals(listOf(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 30)), d.map { it.date })
        assertEquals(2500, d[1].summary.creditPaise) // 23:00 IST stays on 1 Dec
        assertEquals(4000, d[1].summary.paymentPaise)
    }

    @Test fun monthly() {
        val m = ReportCalculator.monthly(txns, ist)
        assertEquals(2, m.size)
        assertEquals(0, m[0].summary.creditPaise) // Dec: 2500 credit - 2500 reversal
        assertEquals(10000, m[1].summary.creditPaise)
    }

    @Test fun rangeFilterInclusive() {
        val r = ReportCalculator.filterRange(txns, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1), ist)
        assertEquals(setOf("2", "3"), r.map { it.id }.toSet())
    }

    @Test fun shopTotalsIgnoreArchivedAndSeparateAdvances() {
        val cs = listOf(
            Customer("a", "A", "", totalCreditPaise = 5000, totalPaymentPaise = 1000, balancePaise = 4000),
            Customer("b", "B", "", totalCreditPaise = 1000, totalPaymentPaise = 1500, balancePaise = -500),
            Customer("c", "C", "", totalCreditPaise = 3000, totalPaymentPaise = 3000, balancePaise = 0),
            Customer("d", "D", "", totalCreditPaise = 9000, balancePaise = 9000, archived = true),
        )
        val s = ReportCalculator.shopTotals(cs)
        assertEquals(4000, s.outstandingPaise)
        assertEquals(5500, s.collectedPaise)
        assertEquals(9000, s.totalCreditPaise)
        assertEquals(3, s.customerCount)
        assertEquals(1, s.customersWithDues)
        assertEquals(500, s.advancePaise)
    }

    @Test fun searchAndSort() {
        val cs = listOf(
            Customer("1", "zara", "9000000001", balancePaise = 10, lastActivityAtMillis = 3),
            Customer("2", "Amit", "9876500002", balancePaise = 500, lastActivityAtMillis = 1),
            Customer("3", "mohan", "", balancePaise = 500, lastActivityAtMillis = 2),
        )
        assertEquals(listOf("2", "3", "1"), ReportCalculator.sortCustomers(cs, CustomerSort.NAME).map { it.id })
        assertEquals(listOf("2", "3", "1"), ReportCalculator.sortCustomers(cs, CustomerSort.BALANCE).map { it.id })
        assertEquals(listOf("1", "3", "2"), ReportCalculator.sortCustomers(cs, CustomerSort.RECENT).map { it.id })
        assertEquals(listOf("2"), ReportCalculator.search(cs, "AMI").map { it.id })
        assertEquals(listOf("2"), ReportCalculator.search(cs, "98765").map { it.id })
        assertEquals(3, ReportCalculator.search(cs, " ").size)
    }
}
