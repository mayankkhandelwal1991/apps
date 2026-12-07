package com.mayank.medremind.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** [code]s are stored in the database and backups: never change them once released. */
enum class Form(val code: String, val emoji: String) {
    TABLET("tablet", "💊"), CAPSULE("capsule", "💊"), SYRUP("syrup", "🧴"), DROPS("drops", "💧"),
    INJECTION("injection", "💉"), INHALER("inhaler", "🌬️"), CREAM("cream", "🧴"), OTHER("other", "➕");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class Food(val code: String) {
    ANY("any"), BEFORE("before"), AFTER("after"), WITH("with"), EMPTY("empty");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class DoseStatus(val code: String) {
    TAKEN("taken"), SKIPPED("skipped");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Person(val id: Long = 0, val name: String, val emoji: String = "🙂")

/**
 * A medicine taken at [times] (minutes of the day) on [days] (bit 0 = Monday … bit 6 = Sunday) from [start] to [end] (null = ongoing).
 * [dose] and [stock] are in thousandths of a unit (1500 = 1.5 tablets or ml); [stock] null = not counted.
 */
data class Medicine(
    val id: Long = 0,
    val personId: Long,
    val name: String,
    val form: Form = Form.TABLET,
    val dose: Long = 1000,
    val times: List<Int> = listOf(8 * 60),
    val days: Int = EVERY_DAY,
    val food: Food = Food.ANY,
    val start: LocalDate,
    val end: LocalDate? = null,
    val stock: Long? = null,
    val refillAt: Long = 0,
    val note: String = "",
    val paused: Boolean = false,
) {
    fun takenOn(d: LocalDate) = !paused && d >= start && (end == null || d <= end) && days and (1 shl (d.dayOfWeek.value - 1)) != 0
    val perDay: Long get() = dose * times.size * Integer.bitCount(days) / 7
    /** Days of stock left at the usual rate, or null when stock is not counted. */
    val daysLeft: Int? get() = stock?.let { s -> if (perDay <= 0) null else (s / perDay).toInt() }
    val lowStock: Boolean get() = stock != null && !paused && (stock <= refillAt || (daysLeft ?: Int.MAX_VALUE) <= LOW_DAYS)
    fun finished(today: LocalDate) = end != null && end < today
    companion object { const val EVERY_DAY = 0b1111111; const val LOW_DAYS = 5 }
}

data class DoseLog(val medicineId: Long, val date: LocalDate, val minute: Int, val status: DoseStatus, val at: LocalDateTime)

/** One scheduled dose: [medicine] at [minute] on [date], with its log if marked. */
data class Dose(val medicine: Medicine, val person: Person?, val date: LocalDate, val minute: Int, val log: DoseLog?) {
    val time: LocalTime get() = LocalTime.of(minute / 60, minute % 60)
    val at: LocalDateTime get() = date.atTime(time)
    fun missed(now: LocalDateTime) = log == null && now.isAfter(at.plusMinutes(MISSED_AFTER_MIN))
    companion object { const val MISSED_AFTER_MIN = 60L }
}

object Schedule {
    fun dosesOn(d: LocalDate, meds: List<Medicine>, people: Map<Long, Person>, logs: List<DoseLog>): List<Dose> {
        val l = logs.filter { it.date == d }.associateBy { it.medicineId to it.minute }
        return meds.filter { it.takenOn(d) }.flatMap { m -> m.times.map { t -> Dose(m, people[m.personId], d, t, l[m.id to t]) } }
            .sortedWith(compareBy<Dose> { it.minute }.thenBy { it.person?.name?.lowercase() }.thenBy { it.medicine.name.lowercase() })
    }

    /** The next dose time strictly after [now], looking a week ahead; null if none. */
    fun nextSlot(meds: List<Medicine>, now: LocalDateTime): LocalDateTime? {
        for (i in 0..7) {
            val d = now.toLocalDate().plusDays(i.toLong())
            val mins = meds.filter { it.takenOn(d) }.flatMap { it.times }.distinct().sorted()
            mins.map { d.atTime(it / 60, it % 60) }.firstOrNull { it.isAfter(now) }?.let { return it }
        }
        return null
    }

    /** Medicines due at [slot] and not yet marked. */
    fun dueAt(slot: LocalDateTime, meds: List<Medicine>, logs: List<DoseLog>): List<Medicine> {
        val m = slot.hour * 60 + slot.minute
        return meds.filter { it.takenOn(slot.toLocalDate()) && m in it.times && logs.none { l -> l.medicineId == it.id && l.date == slot.toLocalDate() && l.minute == m } }
    }
}

object Qty {
    /** 1000 → "1", 1500 → "1.5", 250 → "0.25". */
    fun format(milli: Long): String {
        val whole = milli / 1000; val frac = milli % 1000
        return if (frac == 0L) whole.toString() else "$whole.${frac.toString().padStart(3, '0').trimEnd('0')}"
    }
    fun parse(s: String): Long? {
        val t = s.trim().replace(',', '.')
        if (t.isEmpty() || !Regex("""\d{1,5}(\.\d{1,3})?""").matches(t)) return null
        val parts = t.split('.')
        return parts[0].toLong() * 1000 + (parts.getOrNull(1)?.padEnd(3, '0')?.toLong() ?: 0)
    }
}

object Validation {
    const val NAME_MAX = 40
    const val PERSON_MAX = 24
    const val NOTE_MAX = 120
    const val TIMES_MAX = 6
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
}
