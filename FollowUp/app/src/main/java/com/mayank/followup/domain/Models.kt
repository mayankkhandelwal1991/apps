package com.mayank.followup.domain

import java.time.LocalDate

/** [code]s are stored in the database and backups: never change them once released. */
enum class Stage(val code: String, val emoji: String, val color: Long, val open: Boolean) {
    NEW("new", "🆕", 0xFF1E88E5, true),
    TALKING("talking", "💬", 0xFF8E24AA, true),
    INTERESTED("interested", "🔥", 0xFFE4572E, true),
    WON("won", "🏆", 0xFF2E7D32, false),
    LOST("lost", "🚫", 0xFF78909C, false);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class TouchKind(val code: String, val emoji: String, val color: Long) {
    WHATSAPP("whatsapp", "💬", 0xFF1E9E6A),
    CALL("call", "📞", 0xFF1E88E5),
    MEETING("meeting", "🤝", 0xFF8E24AA),
    NOTE("note", "📝", 0xFF6D4C41);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** A person to follow up with: a lead, customer, client or payment to chase. */
data class Lead(
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val tag: String = "",             // free text: source, product, area…
    val stage: Stage = Stage.NEW,
    val valuePaise: Long? = null,     // expected deal / amount, optional
    val next: LocalDate? = null,      // next follow-up date
    val note: String = "",
    val created: LocalDate,
)

/** One contact made with a lead (or a note about them). */
data class Touch(val id: Long = 0, val leadId: Long, val kind: TouchKind, val date: LocalDate, val note: String = "")

/** A reusable message; {name} is replaced by the lead's name. */
data class Template(val id: Long = 0, val title: String, val body: String)

object Validation {
    const val NAME_MAX = 40
    const val TAG_MAX = 30
    const val NOTE_MAX = 300
    const val TITLE_MAX = 30
    const val BODY_MAX = 1000
    const val PHONE_MAX = 15
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    /** Keeps line breaks (for messages and longer notes). */
    fun cleanMultiline(s: String, max: Int): String = s.lines().joinToString("\n") { it.trim() }.trim().take(max)
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 10..PHONE_MAX
}

object Phone {
    /**
     * Number in the international form WhatsApp links need (digits only, with country code), or null.
     * Ten-digit numbers are taken as Indian (+91); a leading 0 is dropped.
     */
    fun international(phone: String): String? {
        val plus = phone.trim().startsWith("+")
        var d = phone.filter(Char::isDigit)
        if (plus) return d.takeIf { it.length in 10..15 }
        if (d.startsWith("00")) return d.drop(2).takeIf { it.length in 10..15 }
        if (d.length == 11 && d.startsWith("0")) d = d.drop(1)
        return when {
            d.length == 10 -> "91$d"
            d.length == 12 && d.startsWith("91") -> d
            else -> null
        }
    }
}

object Templates {
    fun fill(body: String, lead: Lead): String = body.replace("{name}", lead.name.substringBefore(' ').ifBlank { lead.name })
}

object FollowUps {
    /** Days until the next follow-up (negative = late), or null when none is planned. */
    fun daysLeft(l: Lead, today: LocalDate): Int? = l.next?.let { (it.toEpochDay() - today.toEpochDay()).toInt() }

    /** Open leads due today or earlier, latest-overdue first. */
    fun due(leads: List<Lead>, today: LocalDate): List<Lead> =
        leads.filter { it.stage.open && it.next != null && it.next <= today }.sortedWith(compareBy({ it.next }, { it.name.lowercase() }))

    /** Open leads due in the next [days] days (after today). */
    fun upcoming(leads: List<Lead>, today: LocalDate, days: Long = 7): List<Lead> =
        leads.filter { it.stage.open && it.next != null && it.next > today && it.next <= today.plusDays(days) }.sortedWith(compareBy({ it.next }, { it.name.lowercase() }))

    /** Open leads with no follow-up date: easy to forget. */
    fun unplanned(leads: List<Lead>): List<Lead> = leads.filter { it.stage.open && it.next == null }

    /** Quick picks for "next follow-up", in days from today. */
    val QUICK_DAYS = listOf(1L, 3L, 7L, 14L, 30L)
}
