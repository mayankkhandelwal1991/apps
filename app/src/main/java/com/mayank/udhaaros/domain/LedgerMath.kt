package com.mayank.udhaaros.domain

/** Running totals of one customer's ledger. */
data class LedgerTotals(
    val totalCreditPaise: Long = 0,
    val totalPaymentPaise: Long = 0,
    val txnCount: Long = 0,
) {
    val balancePaise: Long get() = totalCreditPaise - totalPaymentPaise
}

/** The exact field deltas a ledger entry applies to its customer document. */
data class TotalsDelta(val creditPaise: Long, val paymentPaise: Long) {
    val balancePaise: Long get() = creditPaise - paymentPaise
}

object LedgerMath {
    fun deltaFor(type: TxnType, amountPaise: Long, isReversal: Boolean): TotalsDelta {
        require(amountPaise > 0) { "amount must be positive" }
        val signed = if (isReversal) -amountPaise else amountPaise
        return when (type) {
            TxnType.CREDIT -> TotalsDelta(creditPaise = signed, paymentPaise = 0)
            TxnType.PAYMENT -> TotalsDelta(creditPaise = 0, paymentPaise = signed)
        }
    }

    fun deltaFor(txn: LedgerTxn): TotalsDelta = deltaFor(txn.type, txn.amountPaise, txn.isReversal)

    fun apply(totals: LedgerTotals, txn: LedgerTxn): LedgerTotals {
        val d = deltaFor(txn)
        return LedgerTotals(
            totalCreditPaise = totals.totalCreditPaise + d.creditPaise,
            totalPaymentPaise = totals.totalPaymentPaise + d.paymentPaise,
            txnCount = totals.txnCount + 1,
        )
    }

    /** Recomputes totals from the full history: used to audit stored aggregates. */
    fun replay(txns: Iterable<LedgerTxn>): LedgerTotals =
        txns.fold(LedgerTotals()) { acc, t -> apply(acc, t) }

    /** True when the stored customer aggregates exactly match the transaction history. */
    fun isConsistent(customer: Customer, history: List<LedgerTxn>): Boolean {
        val r = replay(history.filter { it.customerId == customer.id })
        return r.totalCreditPaise == customer.totalCreditPaise &&
            r.totalPaymentPaise == customer.totalPaymentPaise &&
            r.balancePaise == customer.balancePaise &&
            r.txnCount == customer.txnCount
    }

    /**
     * Validates that [original] can be reversed. Returns null when OK, otherwise
     * a reason code.
     */
    fun reversalBlocker(original: LedgerTxn): String? = when {
        original.isReversal -> "IS_REVERSAL"
        original.isReversed -> "ALREADY_REVERSED"
        else -> null
    }
}
