package com.mayank.gaadicare.domain

/**
 * Backup file:
 *     # GaadiCare backup,1
 *     vehicle,id,name,type,reg,odometer_km,note
 *     renewal,vehicle_id,kind,due,due_km,remind_days,note
 *     log,vehicle_id,kind,date,amount,odometer_km,litres,note
 */
object GarageCsv {
    const val MAGIC = "# GaadiCare backup"
    const val VERSION = 1

    data class Parsed(val vehicles: List<Vehicle>, val renewals: List<Renewal>, val logs: List<LogEntry>, val skipped: Int)

    fun write(v: List<Vehicle>, r: List<Renewal>, l: List<LogEntry>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,type,reg,odometer_km,note\n")
        v.forEach { append(CsvKit.row("vehicle", it.id.toString(), it.name, it.type.code, it.regNumber, it.odometerKm?.toString().orEmpty(), it.note)) }
        append("record,vehicle_id,kind,due,due_km,remind_days,note\n")
        r.forEach { append(CsvKit.row("renewal", it.vehicleId.toString(), it.kind.code, it.dueDate.toString(), it.dueKm?.toString().orEmpty(), it.remindDaysBefore.toString(), it.note)) }
        append("record,vehicle_id,kind,date,amount,odometer_km,litres,note\n")
        l.forEach { append(CsvKit.row("log", it.vehicleId.toString(), it.kind.code, it.date.toString(), Money.toEditable(it.amountPaise), it.odometerKm?.toString().orEmpty(), it.litres?.toString().orEmpty(), it.note)) }
    }

    fun parse(text: String): Parsed {
        val v = LinkedHashMap<Long, Vehicle>(); val r = ArrayList<Renewal>(); val l = ArrayList<LogEntry>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "vehicle" -> row.takeIf { it.size >= 7 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val type = VehicleType.fromCode(it[3]) ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    if (id in v) null else Vehicle(id, name, type, Validation.cleanReg(it[4]), Validation.parseKm(it[5]), CsvKit.clean(it[6], Validation.NOTE_MAX)).also { x -> v[id] = x }
                } != null
                "renewal" -> row.takeIf { it.size >= 7 }?.let {
                    val vid = it[1].toLongOrNull() ?: return@let null
                    val kind = RenewalKind.fromCode(it[2]) ?: return@let null
                    val due = CsvKit.date(it[3]) ?: return@let null
                    Renewal(0, vid, kind, due, Validation.parseKm(it[4]), it[5].toIntOrNull() ?: 15, CsvKit.clean(it[6], Validation.NOTE_MAX)).also { x -> r += x }
                } != null
                "log" -> row.takeIf { it.size >= 8 }?.let {
                    val vid = it[1].toLongOrNull() ?: return@let null
                    val kind = LogKind.fromCode(it[2]) ?: return@let null
                    val date = CsvKit.date(it[3]) ?: return@let null
                    val amount = Money.parseToPaise(it[4]) ?: return@let null
                    LogEntry(0, vid, kind, date, amount, Validation.parseKm(it[5]), Validation.parseLitres(it[6]), CsvKit.clean(it.getOrElse(7) { "" }, Validation.NOTE_MAX)).also { x -> l += x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        // Drop rows that point to a vehicle that is not in the file.
        val ids = v.keys
        val rOk = r.filter { it.vehicleId in ids }; val lOk = l.filter { it.vehicleId in ids }
        return Parsed(v.values.toList(), rOk, lOk, skipped + (r.size - rOk.size) + (l.size - lOk.size))
    }
}
