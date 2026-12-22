package com.mayank.paisatrack.domain

enum class TxnType { EXPENSE, INCOME }

enum class PayMode { CASH, UPI, CARD, BANK }

/**
 * A category. The built-in ones ([FOOD] ... [OTHER_INCOME]) have fixed [code]s, stored in the database and
 * in backup files, so they must never change; their labels come from string resources (English / Hindi).
 * Users can add their own ([isCustom]): code "c_..." and the [customName] they typed. The custom list lives in
 * [CustomCategories] and is loaded when the app starts, before any entry is read.
 */
class Category(
    val code: String, val type: TxnType, val emoji: String, val color: Long,
    val customName: String? = null, val ordinal: Int = 1000,
) {
    val isCustom: Boolean get() = customName != null
    /** Same as the old enum names for built-in ones (FOOD, OTHER_EXPENSE...). */
    val name: String get() = code.uppercase()

    override fun equals(other: Any?) = other is Category && other.code == code
    override fun hashCode() = code.hashCode()
    override fun toString() = code

    companion object {
        private var n = 0
        private fun b(code: String, type: TxnType, emoji: String, color: Long) = Category(code, type, emoji, color, null, n++)

        val FOOD = b("food", TxnType.EXPENSE, "🍛", 0xFFE4572E)
        val GROCERY = b("grocery", TxnType.EXPENSE, "🛒", 0xFF2E933C)
        val TRANSPORT = b("transport", TxnType.EXPENSE, "⛽", 0xFF3D5A80)
        val BILLS = b("bills", TxnType.EXPENSE, "💡", 0xFFF2A541)
        val RENT = b("rent", TxnType.EXPENSE, "🏠", 0xFF8E5572)
        val SHOPPING = b("shopping", TxnType.EXPENSE, "🛍️", 0xFFD1495B)
        val HEALTH = b("health", TxnType.EXPENSE, "💊", 0xFF00A6A6)
        val EDUCATION = b("education", TxnType.EXPENSE, "📚", 0xFF5C6BC0)
        val EMI = b("emi", TxnType.EXPENSE, "🏦", 0xFF6D4C41)
        val FUN = b("fun", TxnType.EXPENSE, "🎬", 0xFFAB47BC)
        val FAMILY = b("family", TxnType.EXPENSE, "🎁", 0xFFEF6C00)
        val OTHER_EXPENSE = b("other_expense", TxnType.EXPENSE, "📦", 0xFF78909C)
        val SALARY = b("salary", TxnType.INCOME, "💼", 0xFF2E7D32)
        val BUSINESS = b("business", TxnType.INCOME, "🏪", 0xFF00897B)
        val INTEREST = b("interest", TxnType.INCOME, "📈", 0xFF558B2F)
        val GIFT_IN = b("gift_in", TxnType.INCOME, "🎉", 0xFFC0CA33)
        val OTHER_INCOME = b("other_income", TxnType.INCOME, "💰", 0xFF607D8B)

        val builtIn: List<Category> = listOf(
            FOOD, GROCERY, TRANSPORT, BILLS, RENT, SHOPPING, HEALTH, EDUCATION, EMI, FUN, FAMILY, OTHER_EXPENSE,
            SALARY, BUSINESS, INTEREST, GIFT_IN, OTHER_INCOME,
        )

        /** Built-in categories, then the user's own. */
        val entries: List<Category> get() = builtIn + CustomCategories.list

        fun fromCode(code: String): Category? = entries.firstOrNull { it.code == code }

        /** Built-in categories of [type] with the user's own ones before "Other". */
        fun of(type: TxnType): List<Category> {
            val b = builtIn.filter { it.type == type }
            return b.dropLast(1) + CustomCategories.list.filter { it.type == type } + b.last()
        }

        fun other(type: TxnType) = if (type == TxnType.EXPENSE) OTHER_EXPENSE else OTHER_INCOME
    }
}

/**
 * The user's own categories, kept in memory for [Category.fromCode]. [list] is set from the saved file when
 * the app starts and each time the user adds, edits or deletes one (see CategoryStore).
 */
object CustomCategories {
    const val NAME_MAX = 24
    const val MAX = 30
    val EMOJIS = listOf("🧾", "☕", "🍔", "🥛", "🍿", "🎂", "💇", "👕", "👶", "🐶", "🎮", "📱", "🌐", "🔧", "🚗", "✈️", "🏋️", "💄", "🙏", "🎓", "🧹", "🪴", "💸", "🪙")
    val COLORS = listOf(0xFF1E88E5, 0xFF43A047, 0xFFF4511E, 0xFF8E24AA, 0xFF00ACC1, 0xFFFDD835, 0xFF6D4C41, 0xFFD81B60, 0xFF3949AB, 0xFF7CB342)

    @Volatile var list: List<Category> = emptyList()

    fun cleanName(s: String): String? = s.replace(Regex("\\s+"), " ").trim().takeIf { it.isNotEmpty() && it.length <= NAME_MAX && '|' !in it && '\n' !in it }

    /** One line per category: code|TYPE|emoji|color|name. */
    fun encode(l: List<Category>): String = l.joinToString("\n") { "${it.code}|${it.type.name}|${it.emoji}|${it.color}|${it.customName}" }

    fun decode(text: String): List<Category> = text.lines().mapNotNull { line ->
        val p = line.split('|', limit = 5)
        if (p.size < 5 || !p[0].startsWith("c_")) return@mapNotNull null
        val type = runCatching { TxnType.valueOf(p[1]) }.getOrNull() ?: return@mapNotNull null
        val name = cleanName(p[4]) ?: return@mapNotNull null
        Category(p[0], type, p[2].ifBlank { "🧾" }.take(8), p[3].toLongOrNull() ?: 0xFF607D8B, name)
    }.distinctBy { it.code }

    fun newCode(name: String): String =
        "c_" + name.lowercase().filter { it.isLetterOrDigit() }.take(12).ifEmpty { "cat" } + "_" + System.currentTimeMillis().toString(36).takeLast(5)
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
