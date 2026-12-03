package com.mayank.billbuddy.domain

import java.time.LocalDate

/**
 * What a bill is for. [code] is stored in the database and in backup files, so it must never
 * change once released. Labels come from string resources (English / Hindi).
 */
enum class BillKind(val code: String, val emoji: String, val color: Long) {
    ELECTRICITY("electricity", "💡", 0xFFF2A541),
    MOBILE("mobile", "📱", 0xFF3D5A80),
    BROADBAND("broadband", "📶", 0xFF00838F),
    DTH("dth", "📺", 0xFF8E5572),
    GAS("gas", "🔥", 0xFFE4572E),
    WATER("water", "💧", 0xFF1E88E5),
    CREDIT_CARD("credit_card", "💳", 0xFF5C6BC0),
    LOAN_EMI("loan_emi", "🏦", 0xFF6D4C41),
    INSURANCE("insurance", "🛡️", 0xFF2E7D32),
    RENT("rent", "🏠", 0xFFAD1457),
    SUBSCRIPTION("subscription", "🎬", 0xFFAB47BC),
    FEES("fees", "🎓", 0xFF3949AB),
    MAINTENANCE("maintenance", "🏢", 0xFF607D8B),
    INVESTMENT("investment", "📈", 0xFF558B2F),
    OTHER("other", "🧾", 0xFF78909C);

    companion object {
        fun fromCode(code: String): BillKind? = entries.firstOrNull { it.code == code }
    }
}

/** How often a bill comes back. [months] = 0 means it is paid once. */
enum class Repeat(val months: Int) {
    ONCE(0), MONTHLY(1), BIMONTHLY(2), QUARTERLY(3), HALF_YEARLY(6), YEARLY(12);
}

/**
 * A bill to pay. [dueDate] is the next unpaid due date. [anchorDay] is the day of month the bill
 * was created for, so a bill due on the 31st comes back on 30 Apr / 28 Feb and again on 31 May.
 * [amountPaise] null means the amount changes every time (electricity, credit card).
 * [installmentsLeft] counts down for EMIs; null = no end. Inactive bills are finished.
 */
data class Bill(
    val id: Long = 0,
    val name: String,
    val kind: BillKind,
    val amountPaise: Long?,
    val dueDate: LocalDate,
    val repeat: Repeat,
    val anchorDay: Int = dueDate.dayOfMonth,
    val remindDaysBefore: Int = 3,
    val autopay: Boolean = false,
    val installmentsLeft: Int? = null,
    val note: String = "",
    val active: Boolean = true,
)

/** One payment. Name and kind are copied so history survives when the bill is deleted. */
data class Payment(
    val id: Long = 0,
    val billId: Long,
    val billName: String,
    val kind: BillKind,
    val amountPaise: Long,
    val dueDate: LocalDate,
    val paidOn: LocalDate,
    val note: String = "",
)

object Validation {
    const val NAME_MAX = 40
    const val NOTE_MAX = 120
    const val INSTALLMENTS_MAX = 600
    val REMIND_CHOICES = listOf(0, 1, 3, 7)

    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
}
