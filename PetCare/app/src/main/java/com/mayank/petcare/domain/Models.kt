package com.mayank.petcare.domain

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

/** [code]s are stored in the database and backups: never change them once released. */
enum class Species(val code: String, val emoji: String) {
    DOG("dog", "🐶"), CAT("cat", "🐱"), BIRD("bird", "🐦"), FISH("fish", "🐟"), RABBIT("rabbit", "🐰"), COW("cow", "🐄"), OTHER("other", "🐾");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class Sex(val code: String) {
    MALE("m"), FEMALE("f"), UNKNOWN("u");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** What a care record is. [months] is the usual gap to the next one (0: none suggested). */
enum class Kind(val code: String, val emoji: String, val color: Long, val months: Long) {
    VACCINE("vaccine", "💉", 0xFF1565C0, 12), DEWORM("deworm", "🪱", 0xFF6A1B9A, 3), TICK("tick", "🕷️", 0xFF5D4037, 1),
    VET("vet", "🩺", 0xFF00796B, 0), MEDICINE("medicine", "💊", 0xFFC62828, 0), GROOMING("grooming", "✂️", 0xFFAD1457, 1),
    FOOD("food", "🍖", 0xFFEF6C00, 0), OTHER("other", "📦", 0xFF546E7A, 0);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Pet(
    val id: Long = 0, val name: String, val species: Species, val breed: String = "", val sex: Sex = Sex.UNKNOWN,
    val birth: LocalDate? = null, val vet: String = "", val vetPhone: String = "", val note: String = "", val archived: Boolean = false,
)

/** A vaccine, deworming, vet visit, purchase… on [date], with an optional [nextDue]. */
data class Record(
    val id: Long = 0, val petId: Long, val kind: Kind, val title: String, val date: LocalDate, val costPaise: Long = 0,
    val nextDue: LocalDate? = null, val note: String = "",
)

data class Weight(val id: Long = 0, val petId: Long, val date: LocalDate, val grams: Int)

/** A next-due date still open: no later record of the same pet, kind and title. */
data class Due(val pet: Pet, val record: Record) {
    val date: LocalDate get() = record.nextDue!!
    fun days(today: LocalDate): Int = ChronoUnit.DAYS.between(today, date).toInt()
}

data class PetCard(val pet: Pet, val nextDue: Due?, val overdue: Int, val lastWeight: Weight?)

object Care {
    private fun key(r: Record) = Triple(r.petId, r.kind, r.title.trim().lowercase())

    /** Open dues, soonest first. A due is closed by any later record with the same pet, kind and title. */
    fun dues(pets: List<Pet>, records: List<Record>): List<Due> {
        val byId = pets.filter { !it.archived }.associateBy { it.id }
        val latest = records.groupBy(::key).mapValues { (_, l) -> l.maxWith(compareBy<Record>({ it.date }, { it.id })) }
        return latest.values.filter { it.nextDue != null }.mapNotNull { r -> byId[r.petId]?.let { Due(it, r) } }.sortedBy { it.date }
    }

    fun cards(pets: List<Pet>, dues: List<Due>, weights: List<Weight>, today: LocalDate): List<PetCard> {
        val d = dues.groupBy { it.pet.id }
        val w = weights.groupBy { it.petId }.mapValues { (_, l) -> l.maxWith(compareBy<Weight>({ it.date }, { it.id })) }
        return pets.map { p -> PetCard(p, d[p.id]?.firstOrNull(), d[p.id].orEmpty().count { it.date < today }, w[p.id]) }
    }

    fun suggestedNext(kind: Kind, date: LocalDate): LocalDate? = if (kind.months > 0) date.plusMonths(kind.months) else null

    fun age(birth: LocalDate, today: LocalDate): Period = Period.between(birth, today).let { if (it.isNegative) Period.ZERO else it }

    fun kg(grams: Int): String = if (grams % 1000 == 0) (grams / 1000).toString() else "%.1f".format(java.util.Locale.ROOT, grams / 1000.0).removeSuffix(".0")

    /** "12.5" → 12500 grams; null if not a weight between 10 g and 200 kg. */
    fun parseKg(s: String): Int? = s.trim().replace(',', '.').toBigDecimalOrNull()?.multiply(1000.toBigDecimal())?.toInt()?.takeIf { it in 10..200_000 }
}

object Validation {
    const val NAME_MAX = 30
    const val TITLE_MAX = 50
    const val NOTE_MAX = 200
    const val PHONE_MAX = 15
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 6..PHONE_MAX
}
