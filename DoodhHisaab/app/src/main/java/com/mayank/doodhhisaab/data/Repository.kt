package com.mayank.doodhhisaab.data

import com.mayank.doodhhisaab.data.db.DayEntity
import com.mayank.doodhhisaab.data.db.HisaabDao
import com.mayank.doodhhisaab.data.db.PaymentEntity
import com.mayank.doodhhisaab.data.db.RateEntity
import com.mayank.doodhhisaab.data.db.ServiceEntity
import com.mayank.doodhhisaab.domain.DayEntry
import com.mayank.doodhhisaab.domain.Kind
import com.mayank.doodhhisaab.domain.Mode
import com.mayank.doodhhisaab.domain.Payment
import com.mayank.doodhhisaab.domain.Rate
import com.mayank.doodhhisaab.domain.Service
import com.mayank.doodhhisaab.domain.Measure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class HisaabRepository(private val dao: HisaabDao) {
    val services: Flow<List<Service>> = dao.observeServices().map { l -> l.mapNotNull { it.toDomain() } }
    val rates: Flow<List<Rate>> = dao.observeRates().map { l -> l.map { it.toDomain() } }
    val days: Flow<List<DayEntry>> = dao.observeDays().map { l -> l.map { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { l -> l.map { it.toDomain() } }
    val serviceCount: Flow<Int> = dao.observeServiceCount()

    suspend fun service(id: Long) = dao.service(id)?.toDomain()
    suspend fun ratesOf(id: Long) = dao.ratesOf(id).map { it.toDomain() }
    suspend fun addService(s: Service, ratePaise: Long): Long = dao.insertService(s.toEntity(), RateEntity(0, 0, s.start.toEpochDay(), ratePaise))
    suspend fun updateService(s: Service, newRate: Rate?) = dao.updateService(s.toEntity(), newRate?.toEntity())
    suspend fun deleteService(id: Long) = dao.deleteService(id)

    /** [qtyMilli] null = back to the usual quantity. */
    suspend fun setDay(serviceId: Long, date: LocalDate, qtyMilli: Int?) =
        if (qtyMilli == null) dao.deleteDay(serviceId, date.toEpochDay()) else dao.upsertDay(DayEntity(serviceId, date.toEpochDay(), qtyMilli))

    suspend fun savePayment(p: Payment) = dao.upsertPayment(p.toEntity())
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)

    data class Snapshot(val services: List<Service>, val rates: List<Rate>, val days: List<DayEntry>, val payments: List<Payment>)

    suspend fun snapshot() = Snapshot(dao.services().mapNotNull { it.toDomain() }, dao.rates().map { it.toDomain() }, dao.days().map { it.toDomain() }, dao.payments().map { it.toDomain() })

    suspend fun replaceAll(s: List<Service>, r: List<Rate>, d: List<DayEntry>, p: List<Payment>) =
        dao.replaceAll(s.map { it.toEntity() }, r.map { it.copy(id = 0).toEntity() }, d.map { it.toEntity() }, p.map { it.copy(id = 0).toEntity() })

    companion object {
        fun ServiceEntity.toDomain(): Service? {
            val k = Kind.fromCode(kind) ?: return null
            val m = Mode.fromCode(mode) ?: return null
            val u = Measure.fromCode(unit) ?: return null
            return Service(id, name, k, m, u, usualMilli, days, deductAbsence, phone, LocalDate.ofEpochDay(startEpochDay), endEpochDay?.let(LocalDate::ofEpochDay))
        }
        fun Service.toEntity() = ServiceEntity(id, name, kind.code, mode.code, unit.code, usualMilli, days, deductAbsence, phone, start.toEpochDay(), end?.toEpochDay())
        fun RateEntity.toDomain() = Rate(id, serviceId, LocalDate.ofEpochDay(fromEpochDay), paise)
        fun Rate.toEntity() = RateEntity(id, serviceId, from.toEpochDay(), paise)
        fun DayEntity.toDomain() = DayEntry(serviceId, LocalDate.ofEpochDay(epochDay), qtyMilli)
        fun DayEntry.toEntity() = DayEntity(serviceId, date.toEpochDay(), qtyMilli)
        fun PaymentEntity.toDomain() = Payment(id, serviceId, LocalDate.ofEpochDay(epochDay), amountPaise, note)
        fun Payment.toEntity() = PaymentEntity(id, serviceId, date.toEpochDay(), amountPaise, note)
    }
}
