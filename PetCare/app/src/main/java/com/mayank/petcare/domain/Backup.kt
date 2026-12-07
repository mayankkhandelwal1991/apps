package com.mayank.petcare.domain

/**
 * Backup file:
 *     # PetCare backup,1
 *     pet,id,name,species,breed,sex,birth,vet,vet_phone,note,archived
 *     record,pet_id,kind,title,date,cost,next_due,note
 *     weight,pet_id,date,kg
 */
object PetCsv {
    const val MAGIC = "# PetCare backup"
    const val VERSION = 1

    data class Parsed(val pets: List<Pet>, val records: List<Record>, val weights: List<Weight>, val skipped: Int) {
        val count: Int get() = pets.size + records.size + weights.size
    }

    private fun m0(p: Long) = if (p > 0) Money.toEditable(p) else "0"
    private fun money0(s: String): Long? = s.trim().let { if (it == "0" || it.isEmpty()) 0L else Money.parseToPaise(it) }

    fun write(pets: List<Pet>, records: List<Record>, weights: List<Weight>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("type,id,name,species,breed,sex,birth,vet,vet_phone,note,archived\n")
        pets.forEach { append(CsvKit.row("pet", it.id.toString(), it.name, it.species.code, it.breed, it.sex.code, it.birth?.toString().orEmpty(), it.vet, it.vetPhone, it.note, if (it.archived) "1" else "0")) }
        append("type,pet_id,kind,title,date,cost,next_due,note\n")
        records.forEach { append(CsvKit.row("record", it.petId.toString(), it.kind.code, it.title, it.date.toString(), m0(it.costPaise), it.nextDue?.toString().orEmpty(), it.note)) }
        append("type,pet_id,date,kg\n")
        weights.forEach { append(CsvKit.row("weight", it.petId.toString(), it.date.toString(), Care.kg(it.grams))) }
    }

    fun parse(text: String): Parsed {
        val pets = LinkedHashMap<Long, Pet>(); val recs = ArrayList<Record>(); val ws = ArrayList<Weight>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "type" -> true
                "pet" -> row.takeIf { it.size >= 11 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val sp = Species.fromCode(it[3].trim()) ?: return@let null
                    val sex = Sex.fromCode(it[5].trim()) ?: return@let null
                    val b = it[6].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    if (id in pets) null else Pet(id, name, sp, CsvKit.clean(it[4], Validation.NAME_MAX), sex, b, CsvKit.clean(it[7], Validation.NAME_MAX),
                        Validation.cleanPhone(it[8]), CsvKit.clean(it[9], Validation.NOTE_MAX), it[10].trim() == "1").also { x -> pets[id] = x }
                } != null
                "record" -> row.takeIf { it.size >= 8 }?.let {
                    val pid = it[1].toLongOrNull() ?: return@let null
                    val k = Kind.fromCode(it[2].trim()) ?: return@let null
                    val t = CsvKit.clean(it[3], Validation.TITLE_MAX).ifEmpty { return@let null }
                    val d = CsvKit.date(it[4]) ?: return@let null
                    val c = money0(it[5]) ?: return@let null
                    val n = it[6].trim().takeIf(String::isNotEmpty)?.let { x -> CsvKit.date(x) ?: return@let null }
                    Record(0, pid, k, t, d, c, n, CsvKit.clean(it[7], Validation.NOTE_MAX)).also { x -> recs += x }
                } != null
                "weight" -> row.takeIf { it.size >= 4 }?.let {
                    val pid = it[1].toLongOrNull() ?: return@let null
                    val d = CsvKit.date(it[2]) ?: return@let null
                    val g = Care.parseKg(it[3]) ?: return@let null
                    Weight(0, pid, d, g).also { x -> ws += x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val r = recs.filter { it.petId in pets }; val w = ws.filter { it.petId in pets }
        return Parsed(pets.values.toList(), r, w, skipped + recs.size - r.size + ws.size - w.size)
    }
}
