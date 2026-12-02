package com.mayank.paisatrack.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

class ReportsTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private fun at(s: String) = LocalDateTime.parse(s).atZone(zone).toInstant().toEpochMilli()
    private fun e(id: Long, paise: Long, c: Category, date: String, member: String = "") =
        Txn(id, TxnType.EXPENSE, paise, c, "", at(date), PayMode.UPI, member)
    private fun i(id: Long, paise: Long, date: String) = Txn(id, TxnType.INCOME, paise, Category.SALARY, "", at(date), PayMode.BANK)

    private val dec = listOf(
        e(1, 30000, Category.FOOD, "2026-12-01T10:00"),
        e(2, 70000, Category.RENT, "2026-12-02T10:00", "Priya"),
        e(3, 20000, Category.FOOD, "2026-12-02T18:00"),
        i(4, 500000, "2026-12-01T09:00"),
    )

    @Test fun summaryAndBalance() {
        val s = Reports.summary(YearMonth.of(2026, 12), dec)
        assertEquals(120000, s.expense); assertEquals(500000, s.income); assertEquals(380000, s.balance)
    }

    @Test fun categoriesLargestFirstWithFractions() {
        val shares = Reports.byCategory(dec)
        assertEquals(listOf(Category.RENT, Category.FOOD), shares.map { it.category })
        assertEquals(listOf(70000L, 50000L), shares.map { it.amount })
        assertEquals(1f, shares.sumOf { it.fraction.toDouble() }.toFloat(), 0.0001f)
        assertTrue(Reports.byCategory(emptyList()).isEmpty())
    }

    @Test fun byMemberGroupsOwnerAsEmpty() {
        assertEquals(listOf("Priya" to 70000L, "" to 50000L), Reports.byMember(dec))
    }

    @Test fun trendIncludesEmptyMonthsOldestFirst() {
        val t = Reports.trend(YearMonth.of(2026, 12), 3, dec + e(9, 1000, Category.FUN, "2026-10-15T10:00"), zone)
        assertEquals(listOf(YearMonth.of(2026, 10), YearMonth.of(2026, 11), YearMonth.of(2026, 12)), t.map { it.month })
        assertEquals(listOf(1000L, 0L, 120000L), t.map { it.expense })
    }

    @Test fun budgetStatusThresholds() {
        val (total, per) = Reports.budgetStatus(Budgets(100000, mapOf(Category.FOOD to 40000)), dec)
        assertTrue(total!!.over); assertEquals(-20000, total.left)
        val food = per.getValue(Category.FOOD)
        assertTrue(food.over); assertFalse(food.warning)
        assertFalse(per.containsKey(Category.RENT))
        assertEquals(BudgetStatus(10000, 8000).warning, true)
        assertEquals(BudgetStatus(10000, 7999).warning, false)
        assertEquals(BudgetStatus(10000, 10001).over, true)
    }

    @Test fun perDayAllowance() {
        assertEquals(1000, Reports.perDayAllowance(BudgetStatus(40000, 10000), 30))
        assertEquals(0, Reports.perDayAllowance(BudgetStatus(10000, 12000), 5))
        assertEquals(0, Reports.perDayAllowance(BudgetStatus(10000, 0), 0))
    }

    @Test fun daysLeftCountsToday() {
        val m = YearMonth.of(2026, 12)
        assertEquals(30, Periods.daysLeft(m, LocalDate.of(2026, 12, 2)))
        assertEquals(1, Periods.daysLeft(m, LocalDate.of(2026, 12, 31)))
        assertEquals(0, Periods.daysLeft(YearMonth.of(2026, 11), LocalDate.of(2026, 12, 2)))
    }

    @Test fun monthRangeIsHalfOpenInLocalTime() {
        val r = Periods.monthRange(YearMonth.of(2026, 12), zone)
        assertEquals(at("2026-12-01T00:00"), r.first)
        assertEquals(at("2027-01-01T00:00"), r.last + 1)
    }

    @Test fun groupByDayNewestFirstWithTotals() {
        val g = Reports.groupByDay(dec, zone)
        assertEquals(listOf(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 1)), g.map { it.day })
        assertEquals(listOf(3L, 2L), g[0].txns.map { it.id })
        assertEquals(90000, g[0].expense); assertEquals(500000, g[1].income)
    }

    @Test fun searchMatchesNoteMemberLabelAndAmount() {
        val l = dec.mapIndexed { idx, t -> if (idx == 0) t.copy(note = "Dosa at Saravana") else t }
        val label: (Category) -> String = { it.name }
        assertEquals(listOf(1L), Reports.search(l, "dosa", label).map { it.id })
        assertEquals(listOf(2L), Reports.search(l, "priya", label).map { it.id })
        assertEquals(listOf(2L), Reports.search(l, "rent", label).map { it.id })
        assertEquals(listOf(2L), Reports.search(l, "700", label).map { it.id })
        assertEquals(4, Reports.search(l, "  ", label).size)
    }

    @Test fun memberNamesAreCleaned() {
        assertEquals("Priya Sharma", Validation.cleanMember("  Priya   Sharma "))
        assertEquals(null, Validation.cleanMember("   "))
        assertEquals(null, Validation.cleanMember("x".repeat(25)))
    }
}
