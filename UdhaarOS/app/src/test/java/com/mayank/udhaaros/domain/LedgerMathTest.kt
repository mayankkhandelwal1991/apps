package com.mayank.udhaaros.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerMathTest {
    private fun t(id: String, type: TxnType, amt: Long, rev: String? = null, revBy: String? = null) =
        LedgerTxn(id, "c1", "Sita", type, amt, occurredAtMillis = 0, reversalOf = rev, reversedBy = revBy)

    @Test fun creditAndPaymentDeltas() {
        assertEquals(TotalsDelta(500, 0), LedgerMath.deltaFor(TxnType.CREDIT, 500, false))
        assertEquals(TotalsDelta(0, 300), LedgerMath.deltaFor(TxnType.PAYMENT, 300, false))
        assertEquals(TotalsDelta(-500, 0), LedgerMath.deltaFor(TxnType.CREDIT, 500, true))
        assertEquals(TotalsDelta(0, -300), LedgerMath.deltaFor(TxnType.PAYMENT, 300, true))
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroAmountRejected() { LedgerMath.deltaFor(TxnType.CREDIT, 0, false) }

    @Test(expected = IllegalArgumentException::class)
    fun negativeAmountRejected() { LedgerMath.deltaFor(TxnType.PAYMENT, -1, false) }

    @Test fun replayComputesBalance() {
        val h = listOf(t("1", TxnType.CREDIT, 125050), t("2", TxnType.PAYMENT, 50000), t("3", TxnType.CREDIT, 999))
        val r = LedgerMath.replay(h)
        assertEquals(126049, r.totalCreditPaise)
        assertEquals(50000, r.totalPaymentPaise)
        assertEquals(76049, r.balancePaise)
        assertEquals(3, r.txnCount)
    }

    @Test fun reversalCancelsOriginalButKeepsHistory() {
        val h = listOf(t("1", TxnType.CREDIT, 1000, revBy = "2"), t("2", TxnType.CREDIT, 1000, rev = "1"))
        val r = LedgerMath.replay(h)
        assertEquals(0, r.balancePaise)
        assertEquals(2, r.txnCount)
    }

    @Test fun overpaymentGivesNegativeBalance() {
        val r = LedgerMath.replay(listOf(t("1", TxnType.CREDIT, 1000), t("2", TxnType.PAYMENT, 1500)))
        assertEquals(-500, r.balancePaise)
    }

    @Test fun consistencyAudit() {
        val h = listOf(t("1", TxnType.CREDIT, 1000), t("2", TxnType.PAYMENT, 400))
        val good = Customer("c1", "Sita", "", totalCreditPaise = 1000, totalPaymentPaise = 400, balancePaise = 600, txnCount = 2)
        assertTrue(LedgerMath.isConsistent(good, h))
        assertFalse(LedgerMath.isConsistent(good.copy(balancePaise = 601), h))
        assertFalse(LedgerMath.isConsistent(good.copy(txnCount = 3), h))
    }

    @Test fun reversalBlockers() {
        assertNull(LedgerMath.reversalBlocker(t("1", TxnType.CREDIT, 10)))
        assertEquals("ALREADY_REVERSED", LedgerMath.reversalBlocker(t("1", TxnType.CREDIT, 10, revBy = "2")))
        assertEquals("IS_REVERSAL", LedgerMath.reversalBlocker(t("2", TxnType.CREDIT, 10, rev = "1")))
    }

    @Test fun largeVolumeStaysExact() {
        // 10,000 entries of ₹0.01..₹99.99: integer paise never drift (no floating point).
        var expected = 0L
        val h = (1..10_000).map { i ->
            val amt = (i % 9999 + 1).toLong()
            val type = if (i % 3 == 0) TxnType.PAYMENT else TxnType.CREDIT
            expected += if (type == TxnType.CREDIT) amt else -amt
            t(i.toString(), type, amt)
        }
        assertEquals(expected, LedgerMath.replay(h).balancePaise)
    }
}
