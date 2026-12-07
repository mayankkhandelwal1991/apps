package com.mayank.shaadiplanner.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** [code]s are stored in the database and backups: never change them once released. */
enum class Side(val code: String, val emoji: String) {
    BRIDE("bride", "👰"), GROOM("groom", "🤵"), BOTH("both", "👪");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class Rsvp(val code: String, val emoji: String, val color: Long) {
    PENDING("pending", "⏳", 0xFF78909C), YES("yes", "✅", 0xFF2E7D32), MAYBE("maybe", "🤔", 0xFFEF6C00), NO("no", "❌", 0xFFC62828);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class VendorCat(val code: String, val emoji: String) {
    VENUE("venue", "🏛️"), CATERING("catering", "🍽️"), DECOR("decor", "💐"), PHOTO("photo", "📸"), MUSIC("music", "🎶"),
    MAKEUP("makeup", "💄"), CLOTHES("clothes", "👗"), JEWELLERY("jewellery", "💍"), INVITES("invites", "💌"),
    TRANSPORT("transport", "🚗"), PANDIT("pandit", "🪔"), GIFTS("gifts", "🎁"), OTHER("other", "📦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** The wedding or event being planned (one per app). */
data class Event(val title: String, val date: LocalDate?, val venue: String = "", val budgetPaise: Long = 0)

data class Guest(
    val id: Long = 0, val name: String, val side: Side = Side.BOTH, val group: String = "", val phone: String = "",
    val persons: Int = 1, val rsvp: Rsvp = Rsvp.PENDING, val invited: Boolean = false, val note: String = "",
)

data class Vendor(
    val id: Long = 0, val name: String, val category: VendorCat, val phone: String = "", val agreedPaise: Long = 0,
    val dueDate: LocalDate? = null, val note: String = "",
)

data class VendorPayment(val id: Long = 0, val vendorId: Long, val date: LocalDate, val amountPaise: Long, val note: String = "")

data class Task(val id: Long = 0, val title: String, val due: LocalDate? = null, val done: Boolean = false, val note: String = "")

data class VendorCard(val vendor: Vendor, val paid: Long) {
    val balance: Long get() = (vendor.agreedPaise - paid).coerceAtLeast(0)
}

data class GuestStats(val families: Int, val persons: Int, val yes: Int, val maybe: Int, val no: Int, val pending: Int, val invited: Int, val bride: Int, val groom: Int)

object Plan {
    fun daysLeft(e: Event?, today: LocalDate): Int? = e?.date?.let { ChronoUnit.DAYS.between(today, it).toInt() }

    fun cards(v: List<Vendor>, p: List<VendorPayment>): List<VendorCard> {
        val paid = p.groupBy { it.vendorId }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        return v.map { VendorCard(it, paid[it.id] ?: 0) }
    }

    /** Counts are in persons (a family of 4 counts 4), except [families] and [invited]. */
    fun stats(g: List<Guest>) = GuestStats(
        g.size, g.sumOf { it.persons }, g.filter { it.rsvp == Rsvp.YES }.sumOf { it.persons }, g.filter { it.rsvp == Rsvp.MAYBE }.sumOf { it.persons },
        g.filter { it.rsvp == Rsvp.NO }.sumOf { it.persons }, g.filter { it.rsvp == Rsvp.PENDING }.sumOf { it.persons }, g.count { it.invited },
        g.filter { it.side == Side.BRIDE }.sumOf { it.persons }, g.filter { it.side == Side.GROOM }.sumOf { it.persons },
    )

    /** Undone tasks: overdue and dated first, then undated. */
    val taskOrder: Comparator<Task> = compareBy<Task>({ it.done }, { it.due == null }, { it.due }, { it.id })

    /** "120|Book the venue" → a task due 120 days before the event. */
    fun starter(lines: List<String>, eventDate: LocalDate?, today: LocalDate): List<Task> = lines.mapNotNull { l ->
        val parts = l.split('|', limit = 2)
        val days = parts.getOrNull(0)?.trim()?.toLongOrNull() ?: return@mapNotNull null
        val title = parts.getOrNull(1)?.trim()?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
        Task(0, title, eventDate?.minusDays(days)?.let { maxOf(it, today) })
    }
}

object Validation {
    const val NAME_MAX = 50
    const val TITLE_MAX = 80
    const val NOTE_MAX = 200
    const val GROUP_MAX = 30
    const val PHONE_MAX = 15
    const val PERSONS_MAX = 50
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 10..PHONE_MAX
}

object Phone {
    /** Digits with country code for a wa.me link, or null. Ten-digit numbers are taken as Indian (+91). */
    fun international(phone: String): String? {
        val plus = phone.trim().startsWith("+")
        var d = phone.filter(Char::isDigit)
        if (plus) return d.takeIf { it.length in 10..15 }
        if (d.length == 11 && d.startsWith("0")) d = d.drop(1)
        return when {
            d.length == 10 -> "91$d"
            d.length == 12 && d.startsWith("91") -> d
            else -> null
        }
    }
}
