package com.mayank.kiraayabook.data

import com.mayank.kiraayabook.data.db.ChargeEntity
import com.mayank.kiraayabook.data.db.PaymentEntity
import com.mayank.kiraayabook.data.db.RentDao
import com.mayank.kiraayabook.data.db.TenantEntity
import com.mayank.kiraayabook.domain.Charge
import com.mayank.kiraayabook.domain.ChargeKind
import com.mayank.kiraayabook.domain.PayMode
import com.mayank.kiraayabook.domain.Payment
import com.mayank.kiraayabook.domain.Rent
import com.mayank.kiraayabook.domain.Tenant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.YearMonth

class RentRepository(private val dao: RentDao) {
    val tenants: Flow<List<Tenant>> = dao.observeTenants().map { l -> l.map { it.toDomain() } }
    val charges: Flow<List<Charge>> = dao.observeCharges().map { l -> l.mapNotNull { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { l -> l.mapNotNull { it.toDomain() } }
    val tenantCount: Flow<Int> = dao.observeTenantCount()
    private val accrual = Mutex()

    /** Adds the monthly rent rows that are due by [today] and not there yet. Safe to call often. */
    suspend fun accrueRent(today: LocalDate) = accrual.withLock {
        for (t in dao.tenants().map { it.toDomain() }) {
            val have = dao.rentMonths(t.id).map { fromKey(it) }.toSet()
            val add = Rent.missing(t, have, today)
            if (add.isNotEmpty()) dao.insertChargesIgnore(add.map { it.toEntity() })
        }
    }

    suspend fun tenant(id: Long) = dao.tenant(id)?.toDomain()
    suspend fun saveTenant(t: Tenant): Long = dao.upsertTenant(t.toEntity()).let { if (it == -1L) t.id else it }
    suspend fun deleteTenant(id: Long) = dao.deleteTenant(id)
    suspend fun saveCharge(c: Charge): Long = dao.upsertCharge(c.toEntity()).let { if (it == -1L) c.id else it }
    /** Rent rows are waived (amount 0) instead of deleted, so they are not added again. */
    suspend fun deleteCharge(c: Charge) = if (c.rentMonth != null) { dao.upsertCharge(c.copy(amountPaise = 0).toEntity()); Unit } else dao.deleteCharge(c.id)
    suspend fun savePayment(p: Payment): Long = dao.upsertPayment(p.toEntity()).let { if (it == -1L) p.id else it }
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)

    suspend fun snapshot() = Triple(dao.tenants().map { it.toDomain() }, dao.charges().mapNotNull { it.toDomain() }, dao.payments().mapNotNull { it.toDomain() })
    suspend fun replaceAll(t: List<Tenant>, c: List<Charge>, p: List<Payment>) =
        dao.replaceAll(t.map { it.toEntity() }, c.map { it.copy(id = 0).toEntity() }, p.map { it.copy(id = 0).toEntity() })

    companion object {
        fun key(m: YearMonth) = m.year * 12 + m.monthValue - 1
        fun fromKey(k: Int): YearMonth = YearMonth.of(k / 12, k % 12 + 1)
        fun TenantEntity.toDomain() = Tenant(id, name, phone, unit, rentPaise, depositPaise, dueDay, LocalDate.ofEpochDay(startEpochDay), endEpochDay?.let(LocalDate::ofEpochDay), note)
        fun Tenant.toEntity() = TenantEntity(id, name, phone, unit, rentPaise, depositPaise, dueDay, startDate.toEpochDay(), endDate?.toEpochDay(), note)
        fun ChargeEntity.toDomain() = ChargeKind.fromCode(kind)?.let { Charge(id, tenantId, it, LocalDate.ofEpochDay(epochDay), amountPaise, note, rentMonth?.let(::fromKey)) }
        fun Charge.toEntity() = ChargeEntity(id, tenantId, kind.code, date.toEpochDay(), amountPaise, note, rentMonth?.let(::key))
        fun PaymentEntity.toDomain() = PayMode.fromCode(mode)?.let { Payment(id, tenantId, LocalDate.ofEpochDay(epochDay), amountPaise, it, note) }
        fun Payment.toEntity() = PaymentEntity(id, tenantId, date.toEpochDay(), amountPaise, mode.code, note)
    }
}
