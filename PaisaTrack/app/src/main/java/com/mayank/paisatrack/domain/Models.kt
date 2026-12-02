package com.mayank.paisatrack.domain

enum class TxnType { EXPENSE, INCOME }

enum class PayMode { CASH, UPI, CARD, BANK }

/**
 * Fixed categories. [code] is what is stored in the database and in backup files, so it must
 * never change once released. Labels come from string resources (English / Hindi).
 */
enum class Category(val code: String, val type: TxnType, val emoji: String, val color: Long) {
    FOOD("food", TxnType.EXPENSE, "🍛", 0xFFE4572E),
    GROCERY("grocery", TxnType.EXPENSE, "🛒", 0xFF2E933C),
    TRANSPORT("transport", TxnType.EXPENSE, "⛽", 0xFF3D5A80),
    BILLS("bills", TxnType.EXPENSE, "💡", 0xFFF2A541),
    RENT("rent", TxnType.EXPENSE, "🏠", 0xFF8E5572),
    SHOPPING("shopping", TxnType.EXPENSE, "🛍️", 0xFFD1495B),
    HEALTH("health", TxnType.EXPENSE, "💊", 0xFF00A6A6),
    EDUCATION("education", TxnType.EXPENSE, "📚", 0xFF5C6BC0),
    EMI("emi", TxnType.EXPENSE, "🏦", 0xFF6D4C41),
    FUN("fun", TxnType.EXPENSE, "🎬", 0xFFAB47BC),
    FAMILY("family", TxnType.EXPENSE, "🎁", 0xFFEF6C00),
    OTHER_EXPENSE("other_expense", TxnType.EXPENSE, "📦", 0xFF78909C),
    SALARY("salary", TxnType.INCOME, "💼", 0xFF2E7D32),
    BUSINESS("business", TxnType.INCOME, "🏪", 0xFF00897B),
    INTEREST("interest", TxnType.INCOME, "📈", 0xFF558B2F),
    GIFT_IN("gift_in", TxnType.INCOME, "🎉", 0xFFC0CA33),
    OTHER_INCOME("other_income", TxnType.INCOME, "💰", 0xFF607D8B);

    companion object {
        fun fromCode(code: String): Category? = entries.firstOrNull { it.code == code }
        fun of(type: TxnType): List<Category> = entries.filter { it.type == type }
    }
}

/** One expense or income entry. Amounts are whole paise (always positive). */
data class Txn(
    val id: Long = 0,
    val type: TxnType,
    val amountPaise: Long,
    val category: Category,
    val note: String = "",
    val dateMillis: Long,
    val mode: PayMode = PayMode.CASH,
    /** Family member who spent / earned it; "" means the owner. */
    val member: String = "",
)

/** Monthly spending limits: [total] for everything, [perCategory] optional per expense category. */
data class Budgets(val total: Long? = null, val perCategory: Map<Category, Long> = emptyMap())

object Validation {
    const val NOTE_MAX = 120
    const val MEMBER_MAX = 24
    const val MEMBERS_MAX = 8

    fun cleanNote(s: String): String = s.replace(Regex("\\s+"), " ").trim().take(NOTE_MAX)

    /** Trimmed member name, or null when empty/too long/contains characters that break CSV lines. */
    fun cleanMember(s: String): String? {
        val t = s.replace(Regex("\\s+"), " ").trim()
        if (t.isEmpty() || t.length > MEMBER_MAX) return null
        return t
    }
}
