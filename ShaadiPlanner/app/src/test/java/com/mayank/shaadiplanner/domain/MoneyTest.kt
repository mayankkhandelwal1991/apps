package com.mayank.shaadiplanner.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test fun parsesWholeRupees() = assertEquals(125000L, Money.parseToPaise("1250"))
    @Test fun parsesPaise() {
        assertEquals(125050L, Money.parseToPaise("1250.50"))
        assertEquals(125050L, Money.parseToPaise("1250.5"))
        assertEquals(1L, Money.parseToPaise("0.01"))
    }
    @Test fun parsesIndianGroupingAndSymbol() = assertEquals(12500075L, Money.parseToPaise("₹ 1,25,000.75"))
    @Test fun rejectsZeroNegativeAndGarbage() {
        listOf("", "0", "0.00", "-5", "abc", "1.234", "1..2", "12a", ".").forEach { assertNull(it, Money.parseToPaise(it)) }
    }
    @Test fun enforcesOneCroreLimit() {
        assertEquals(Money.MAX_ENTRY_PAISE, Money.parseToPaise("10000000"))
        assertNull(Money.parseToPaise("10000000.01"))
        assertNull(Money.parseToPaise("99999999999"))
    }
    @Test fun formatsIndianGrouping() {
        assertEquals("₹0", Money.format(0))
        assertEquals("₹999", Money.format(99900))
        assertEquals("₹1,000", Money.format(100000))
        assertEquals("₹1,25,000", Money.format(12500000))
        assertEquals("₹12,34,56,789.05", Money.format(123456789_05))
        assertEquals("-₹500.50", Money.format(-50050))
        assertEquals("₹10.00", Money.format(1000, alwaysShowPaise = true))
    }
    @Test fun editableRoundTrip() {
        listOf(1L, 99L, 100L, 125050L, 1_000_000_000L).forEach { assertEquals(it, Money.parseToPaise(Money.toEditable(it))) }
    }
}
