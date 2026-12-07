package com.mayank.salonbook.data

import com.mayank.salonbook.data.db.CustomerEntity
import com.mayank.salonbook.data.db.ItemEntity
import com.mayank.salonbook.data.db.SalonDao
import com.mayank.salonbook.data.db.ServiceEntity
import com.mayank.salonbook.data.db.VisitEntity
import com.mayank.salonbook.domain.Customer
import com.mayank.salonbook.domain.Item
import com.mayank.salonbook.domain.PayMode
import com.mayank.salonbook.domain.Service
import com.mayank.salonbook.domain.Visit
import com.mayank.salonbook.domain.VisitStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class SalonRepository(private val dao: SalonDao) {
    val services: Flow<List<Service>> = dao.observeServices().map { l -> l.map { it.toDomain() } }
    val customers: Flow<List<Customer>> = dao.observeCustomers().map { l -> l.map { it.toDomain() } }
    val visits: Flow<List<Visit>> = combine(dao.observeVisits(), dao.observeItems()) { v, i ->
        val by = i.groupBy { it.visitId }
        v.mapNotNull { it.toDomain(by[it.id].orEmpty()) }
    }
    val visitCount: Flow<Int> = dao.observeVisitCount()

    suspend fun saveService(s: Service) = dao.upsertService(s.toEntity())
    suspend fun deleteService(id: Long) = dao.deleteService(id)

    suspend fun customer(id: Long) = dao.customer(id)?.toDomain()
    suspend fun saveCustomer(c: Customer) = dao.upsertCustomer(c.toEntity())
    suspend fun deleteCustomer(id: Long) = dao.deleteCustomer(id)

    suspend fun visit(id: Long): Visit? = dao.visit(id)?.toDomain(dao.itemsOf(id))
    suspend fun visitsBetween(from: LocalDate, to: LocalDate): List<Visit> =
        dao.visitsBetween(from.toEpochDay(), to.toEpochDay()).mapNotNull { it.toDomain(dao.itemsOf(it.id)) }
    suspend fun saveVisit(v: Visit): Long = dao.saveVisit(v.toEntity(), v.items.map { ItemEntity(0, 0, it.name, it.pricePaise) })
    suspend fun setStatus(id: Long, s: VisitStatus, paid: Long, mode: PayMode, discount: Long) = dao.setStatus(id, s.code, paid, mode.code, discount)
    suspend fun deleteVisit(id: Long) = dao.deleteVisit(id)

    data class Snapshot(val services: List<Service>, val customers: List<Customer>, val visits: List<Visit>)

    suspend fun snapshot(): Snapshot {
        val items = dao.items().groupBy { it.visitId }
        return Snapshot(dao.services().map { it.toDomain() }, dao.customers().map { it.toDomain() }, dao.visits().mapNotNull { it.toDomain(items[it.id].orEmpty()) })
    }

    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.services.map { it.toEntity() }, s.customers.map { it.toEntity() }, s.visits.map { it.toEntity() },
        s.visits.flatMap { v -> v.items.map { ItemEntity(0, v.id, it.name, it.pricePaise) } })

    companion object {
        fun ServiceEntity.toDomain() = Service(id, name, pricePaise, minutes, archived)
        fun Service.toEntity() = ServiceEntity(id, name, pricePaise, minutes, archived)
        fun CustomerEntity.toDomain() = Customer(id, name, phone, note, LocalDate.ofEpochDay(sinceEpochDay))
        fun Customer.toEntity() = CustomerEntity(id, name, phone, note, since.toEpochDay())
        fun VisitEntity.toDomain(items: List<ItemEntity>): Visit? {
            val st = VisitStatus.fromCode(status) ?: return null
            return Visit(id, customerId, name, LocalDate.ofEpochDay(epochDay), minute, minutes, items.map { Item(it.name, it.pricePaise) }, staff, st,
                discountPaise, paidPaise, PayMode.fromCode(mode) ?: PayMode.CASH, note)
        }
        fun Visit.toEntity() = VisitEntity(id, customerId, name, date.toEpochDay(), minute, minutes, staff, status.code, discountPaise, paidPaise, mode.code, note)
    }
}
