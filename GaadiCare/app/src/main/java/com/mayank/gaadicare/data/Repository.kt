package com.mayank.gaadicare.data

import com.mayank.gaadicare.data.db.GarageDao
import com.mayank.gaadicare.data.db.LogEntity
import com.mayank.gaadicare.data.db.RenewalEntity
import com.mayank.gaadicare.data.db.VehicleEntity
import com.mayank.gaadicare.domain.LogEntry
import com.mayank.gaadicare.domain.LogKind
import com.mayank.gaadicare.domain.Renewal
import com.mayank.gaadicare.domain.RenewalKind
import com.mayank.gaadicare.domain.Vehicle
import com.mayank.gaadicare.domain.VehicleType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class GarageRepository(private val dao: GarageDao) {
    val vehicles: Flow<List<Vehicle>> = dao.observeVehicles().map { l -> l.mapNotNull { it.toDomain() } }
    val renewals: Flow<List<Renewal>> = dao.observeRenewals().map { l -> l.mapNotNull { it.toDomain() } }
    val logs: Flow<List<LogEntry>> = dao.observeLogs().map { l -> l.mapNotNull { it.toDomain() } }
    val vehicleCount: Flow<Int> = dao.observeVehicleCount()

    suspend fun vehicle(id: Long) = dao.vehicle(id)?.toDomain()
    suspend fun renewal(id: Long) = dao.renewal(id)?.toDomain()
    suspend fun log(id: Long) = dao.log(id)?.toDomain()
    suspend fun saveVehicle(v: Vehicle): Long = dao.upsertVehicle(v.toEntity()).let { if (it == -1L) v.id else it }
    suspend fun deleteVehicle(id: Long) = dao.deleteVehicle(id)
    suspend fun saveRenewal(r: Renewal): Long = dao.upsertRenewal(r.toEntity()).let { if (it == -1L) r.id else it }
    suspend fun deleteRenewal(id: Long) = dao.deleteRenewal(id)
    suspend fun saveLog(l: LogEntry): Long = dao.upsertLog(l.toEntity()).let { if (it == -1L) l.id else it }
    suspend fun deleteLog(id: Long) = dao.deleteLog(id)
    /** Moves a renewal to its new due date and, when money was paid, records it in the log. */
    suspend fun renew(updated: Renewal, paid: LogEntry?) = dao.renew(updated.toEntity(), paid?.toEntity())

    suspend fun snapshot() = Triple(
        dao.vehicles().mapNotNull { it.toDomain() }, dao.renewals().mapNotNull { it.toDomain() }, dao.logs().mapNotNull { it.toDomain() },
    )

    suspend fun replaceAll(v: List<Vehicle>, r: List<Renewal>, l: List<LogEntry>) =
        dao.replaceAll(v.map { it.toEntity() }, r.map { it.copy(id = 0).toEntity() }, l.map { it.copy(id = 0).toEntity() })

    companion object {
        fun VehicleEntity.toDomain() = VehicleType.fromCode(type)?.let { Vehicle(id, name, it, regNumber, odometerKm, note) }
        fun Vehicle.toEntity() = VehicleEntity(id, name, type.code, regNumber, odometerKm, note)
        fun RenewalEntity.toDomain() = RenewalKind.fromCode(kind)?.let { Renewal(id, vehicleId, it, LocalDate.ofEpochDay(dueEpochDay), dueKm, remindDaysBefore, note) }
        fun Renewal.toEntity() = RenewalEntity(id, vehicleId, kind.code, dueDate.toEpochDay(), dueKm, remindDaysBefore, note)
        fun LogEntity.toDomain() = LogKind.fromCode(kind)?.let { LogEntry(id, vehicleId, it, LocalDate.ofEpochDay(epochDay), amountPaise, odometerKm, litres, note) }
        fun LogEntry.toEntity() = LogEntity(id, vehicleId, kind.code, date.toEpochDay(), amountPaise, odometerKm, litres, note)
    }
}
