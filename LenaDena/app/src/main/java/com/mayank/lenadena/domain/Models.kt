package com.mayank.lenadena.domain

import java.time.LocalDate

/** [code]s are stored in the database and backups: never change them once released. */
enum class Dir(val code: String) {
    /** I gave money (or paid for them): they owe me more. */
    GAVE("gave"),
    /** I got money (a loan to me, or they paid back): they owe me less. */
    GOT("got");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Person(val id: Long = 0, val name: String, val phone: String = "", val note: String = "")

data class Entry(
    val id: Long = 0, val personId: Long, val dir: Dir, val amountPaise: Long, val date: LocalDate,
    val note: String = "", val dueDate: LocalDate? = null,
)

/** [balance] > 0: they owe me; < 0: I owe them. */
data class PersonCard(val person: Person, val balance: Long, val lastDate: LocalDate?, val dueDate: LocalDate?, val count: Int)

object Ledger {
    fun signed(e: Entry): Long = if (e.dir == Dir.GAVE) e.amountPaise else -e.amountPaise

    /** The latest due date on an entry in the direction of the open balance. */
    private fun due(entries: List<Entry>, balance: Long): LocalDate? = when {
        balance > 0 -> entries.filter { it.dir == Dir.GAVE }.mapNotNull { it.dueDate }.maxOrNull()
        balance < 0 -> entries.filter { it.dir == Dir.GOT }.mapNotNull { it.dueDate }.maxOrNull()
        else -> null
    }

    fun cards(people: List<Person>, entries: List<Entry>): List<PersonCard> {
        val by = entries.groupBy { it.personId }
        return people.map { p ->
            val l = by[p.id].orEmpty()
            val b = l.sumOf(::signed)
            PersonCard(p, b, l.maxOfOrNull { it.date }, due(l, b), l.size)
        }
    }

    /** Running balance after each entry, oldest first. */
    fun running(entries: List<Entry>): List<Pair<Entry, Long>> {
        var b = 0L
        return entries.sortedWith(compareBy<Entry>({ it.date }, { it.id })).map { e -> b += signed(e); e to b }
    }
}

object Validation {
    const val NAME_MAX = 40
    const val NOTE_MAX = 120
    const val PHONE_MAX = 15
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
