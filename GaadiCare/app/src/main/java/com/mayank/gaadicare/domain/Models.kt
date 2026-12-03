package com.mayank.gaadicare.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** [code]s are stored in the database and backups: never change them once released. */
enum class VehicleType(val code: String, val emoji: String) {
    CAR("car", "🚗"), BIKE("bike", "🏍️"), SCOOTER("scooter", "🛵"), AUTO("auto", "🛺"),
    TRUCK("truck", "🚚"), EV("ev", "🔌"), OTHER("other", "🚙");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/** Things that expire or fall due. [months] is the usual renewal interval (0 = none). */
enum class RenewalKind(val code: String, val emoji: String, val color: Long, val months: Int) {
    INSURANCE("insurance", "🛡️", 0xFF2E7D32, 12),
    PUC("puc", "💨", 0xFF00838F, 6),
    SERVICE("service", "🔧", 0xFF1F4E9C, 6),
    ROAD_TAX("road_tax", "🧾", 0xFF6D4C41, 12),
    FITNESS("fitness", "✅", 0xFF5C6BC0, 24),
    PERMIT("permit", "📄", 0xFF8E5572, 12),
    BATTERY("battery", "🔋", 0xFFF2A541, 0),
    TYRES("tyres", "🛞", 0xFF455A64, 0),
    LICENCE("licence", "🪪", 0xFFAD1457, 0),
    OTHER("other", "📌", 0xFF78909C, 0);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

enum class LogKind(val code: String, val emoji: String, val color: Long) {
    FUEL("fuel", "⛽", 0xFFE4572E),
    SERVICE("service", "🔧", 0xFF1F4E9C),
    REPAIR("repair", "🛠️", 0xFF6D4C41),
    INSURANCE("insurance", "🛡️", 0xFF2E7D32),
    PUC("puc", "💨", 0xFF00838F),
    TAX("tax", "🧾", 0xFF5D4037),
    PARTS("parts", "⚙️", 0xFF455A64),
    WASH("wash", "🧽", 0xFF1E88E5),
    PARKING("parking", "🅿️", 0xFF3949AB),
    FINE("fine", "🚨", 0xFFC62828),
    OTHER("other", "📦", 0xFF78909C);
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

data class Vehicle(
    val id: Long = 0,
    val name: String,
    val type: VehicleType,
    val regNumber: String = "",
    val odometerKm: Long? = null,
    val note: String = "",
)

/** Something that expires on [dueDate] (or at [dueKm] on the odometer, for service). */
data class Renewal(
    val id: Long = 0,
    val vehicleId: Long,
    val kind: RenewalKind,
    val dueDate: LocalDate,
    val dueKm: Long? = null,
    val remindDaysBefore: Int = 15,
    val note: String = "",
)

/** A cost or fuel fill. [litres] only for fuel; [odometerKm] optional. */
data class LogEntry(
    val id: Long = 0,
    val vehicleId: Long,
    val kind: LogKind,
    val date: LocalDate,
    val amountPaise: Long,
    val odometerKm: Long? = null,
    val litres: Double? = null,
    val note: String = "",
)

object Validation {
    const val NAME_MAX = 30
    const val REG_MAX = 14
    const val NOTE_MAX = 120
    const val KM_MAX = 9_999_999L
    val REMIND_CHOICES = listOf(1, 7, 15, 30)

    /** "mh 12 ab 1234" → "MH12AB1234" (spaces and dashes removed). */
    fun cleanReg(s: String): String = s.uppercase().filter { it.isLetterOrDigit() }.take(REG_MAX)
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun parseKm(s: String): Long? = s.trim().toLongOrNull()?.takeIf { it in 0..KM_MAX }
    fun parseLitres(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it < 1000 }
}

data class DueItem(val renewal: Renewal, val vehicle: Vehicle, val days: Int, val kmLeft: Long?)

data class Mileage(val kmPerLitre: Double, val km: Long, val litres: Double)

object Rules {
    fun daysUntil(date: LocalDate, today: LocalDate) = ChronoUnit.DAYS.between(today, date).toInt()

    /** Default next due date when renewing: one interval after the old due date (or after today if it lapsed long ago). */
    fun nextDue(r: Renewal, today: LocalDate): LocalDate {
        val months = r.kind.months.takeIf { it > 0 } ?: 12
        val base = if (r.dueDate.isBefore(today.minusMonths(months.toLong()))) today else r.dueDate
        return base.plusMonths(months.toLong())
    }

    /** All renewals with their vehicle, soonest first. km-based service counts as due when the odometer is close. */
    fun dueItems(vehicles: List<Vehicle>, renewals: List<Renewal>, today: LocalDate): List<DueItem> {
        val byId = vehicles.associateBy { it.id }
        return renewals.mapNotNull { r ->
            val v = byId[r.vehicleId] ?: return@mapNotNull null
            val kmLeft = if (r.dueKm != null && v.odometerKm != null) r.dueKm - v.odometerKm else null
            DueItem(r, v, daysUntil(r.dueDate, today), kmLeft)
        }.sortedWith(compareBy<DueItem> { urgency(it) }.thenBy { it.renewal.dueDate })
    }

    /** Lower is more urgent: overdue by date or km first, then by days left. */
    fun urgency(d: DueItem): Int {
        val kmOver = d.kmLeft != null && d.kmLeft <= 0
        return if (kmOver) minOf(d.days, -1) else d.days
    }

    fun needsReminder(d: DueItem): Boolean =
        d.days <= d.renewal.remindDaysBefore || (d.kmLeft != null && d.kmLeft <= KM_WARNING)

    const val KM_WARNING = 300L

    /**
     * Average mileage from fuel fills that have odometer readings: distance between the first and last
     * reading divided by the litres filled after the first one (a full-tank-to-full-tank estimate).
     */
    fun mileage(logs: List<LogEntry>): Mileage? {
        val fills = logs.filter { it.kind == LogKind.FUEL && it.odometerKm != null && it.litres != null }
            .sortedWith(compareBy<LogEntry> { it.odometerKm }.thenBy { it.date })
        if (fills.size < 2) return null
        val km = fills.last().odometerKm!! - fills.first().odometerKm!!
        val litres = fills.drop(1).sumOf { it.litres!! }
        if (km <= 0 || litres <= 0) return null
        return Mileage(km / litres, km, litres)
    }

    /** Highest odometer reading known for a vehicle (its own field or any log). */
    fun latestKm(v: Vehicle, logs: List<LogEntry>): Long? =
        (listOfNotNull(v.odometerKm) + logs.filter { it.vehicleId == v.id }.mapNotNull { it.odometerKm }).maxOrNull()
}
