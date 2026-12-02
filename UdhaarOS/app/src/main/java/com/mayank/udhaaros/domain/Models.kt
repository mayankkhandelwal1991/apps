package com.mayank.udhaaros.domain

/** Credit (udhaar given to the customer) or payment received from the customer. */
enum class TxnType { CREDIT, PAYMENT }

/** A shop owner's profile. One Firebase user = one shop. */
data class ShopProfile(
    val uid: String,
    val ownerName: String,
    val shopName: String,
    val phone: String,
    val language: String = "en",
)

/**
 * A customer of the shop with running ledger totals.
 * All money is held as whole paise ([Long]) to keep arithmetic exact.
 */
data class Customer(
    val id: String,
    val name: String,
    val phone: String,
    val address: String = "",
    val totalCreditPaise: Long = 0,
    val totalPaymentPaise: Long = 0,
    val balancePaise: Long = 0,
    val txnCount: Long = 0,
    val lastActivityAtMillis: Long = 0,
    val createdAtMillis: Long = 0,
    val archived: Boolean = false,
) {
    /** Positive: customer owes the shop. Negative: shop holds an advance. */
    val hasOutstanding: Boolean get() = balancePaise > 0
}

/**
 * An immutable ledger entry. Corrections never edit or delete an entry: a
 * reversal entry with [reversalOf] = original id cancels it, and the original
 * is stamped with [reversedBy].
 */
data class LedgerTxn(
    val id: String,
    val customerId: String,
    val customerName: String,
    val type: TxnType,
    val amountPaise: Long,
    val note: String = "",
    val occurredAtMillis: Long,
    val createdAtMillis: Long = occurredAtMillis,
    val reversalOf: String? = null,
    val reversedBy: String? = null,
) {
    val isReversal: Boolean get() = reversalOf != null
    val isReversed: Boolean get() = reversedBy != null

    /** Signed effect on the bucket (credit or payment) named by [type]. */
    val signedAmountPaise: Long get() = if (isReversal) -amountPaise else amountPaise
}

enum class CustomerSort { NAME, BALANCE, RECENT }
