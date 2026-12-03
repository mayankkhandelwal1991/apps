package com.mayank.docsafe.domain

import java.time.LocalDate

/** [code]s are stored in the database and backups: never change them once released. */
enum class Category(val code: String, val emoji: String, val color: Long, val remindDays: Int) {
    ID("id", "🪪", 0xFF5C6BC0, 30),
    PASSPORT("passport", "🛂", 0xFF1E3A8A, 180),
    LICENCE("licence", "🚗", 0xFF00897B, 60),
    VEHICLE("vehicle", "🚙", 0xFF3949AB, 30),
    INSURANCE("insurance", "🛡️", 0xFF2E7D32, 30),
    PROPERTY("property", "🏠", 0xFF8D6E63, 30),
    BUSINESS("business", "🏪", 0xFFE4572E, 60),
    EDUCATION("education", "🎓", 0xFF8E24AA, 30),
    WARRANTY("warranty", "🧾", 0xFFF2A541, 15),
    MEDICAL("medical", "💊", 0xFFD81B60, 15),
    OTHER("other", "📄", 0xFF78909C, 30);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Doc(
    val id: Long = 0,
    val title: String,
    val category: Category,
    val owner: String = "",          // whose document: "Me", "Papa", shop name…
    val number: String = "",
    val expiry: LocalDate? = null,
    val remindDays: Int = 30,
    val note: String = "",
    val created: LocalDate,
)

data class Photo(val id: Long = 0, val docId: Long, val file: String, val position: Int)

enum class Status { NONE, VALID, SOON, EXPIRED }

object Expiry {
    val REMIND_OPTIONS = listOf(7, 15, 30, 60, 90, 180)
    /** Reminders keep coming for this many days after a document expired. */
    const val NAG_AFTER_DAYS = 30

    fun daysLeft(d: Doc, today: LocalDate): Int? = d.expiry?.let { (it.toEpochDay() - today.toEpochDay()).toInt() }

    fun status(d: Doc, today: LocalDate): Status {
        val left = daysLeft(d, today) ?: return Status.NONE
        return when {
            left < 0 -> Status.EXPIRED
            left <= d.remindDays -> Status.SOON
            else -> Status.VALID
        }
    }

    /** Expired or expiring within the reminder window: soonest first. */
    fun attention(docs: List<Doc>, today: LocalDate): List<Doc> =
        docs.filter { status(it, today).let { s -> s == Status.SOON || s == Status.EXPIRED } }.sortedBy { it.expiry }

    /** What the daily reminder lists: expiring soon, or expired in the last [NAG_AFTER_DAYS] days. */
    fun toRemind(docs: List<Doc>, today: LocalDate): List<Doc> =
        attention(docs, today).filter { (daysLeft(it, today) ?: 0) >= -NAG_AFTER_DAYS }

    /** Suggested new expiry when renewing: one year after the old one (or after today if long expired). */
    fun suggestRenewal(d: Doc, today: LocalDate): LocalDate = maxOf(d.expiry ?: today, today).plusYears(1)
}

object Validation {
    const val TITLE_MAX = 40
    const val OWNER_MAX = 25
    const val NUMBER_MAX = 40
    const val NOTE_MAX = 300
    const val PHOTOS_MAX = 4
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanMultiline(s: String, max: Int): String = s.lines().joinToString("\n") { it.trim() }.trim().take(max)

    /** "XXXX XXXX 1234": hides all but the last 4 letters / digits. */
    fun mask(number: String): String {
        val keep = 4
        var seen = 0
        val total = number.count(Char::isLetterOrDigit)
        return buildString {
            for (c in number) {
                if (c.isLetterOrDigit()) { append(if (seen < total - keep) '•' else c); seen++ } else append(c)
            }
        }
    }
}
