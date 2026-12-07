package com.mayank.shaadiplanner.data

import com.mayank.shaadiplanner.data.db.EventEntity
import com.mayank.shaadiplanner.data.db.GuestEntity
import com.mayank.shaadiplanner.data.db.PlannerDao
import com.mayank.shaadiplanner.data.db.TaskEntity
import com.mayank.shaadiplanner.data.db.VendorEntity
import com.mayank.shaadiplanner.data.db.VendorPaymentEntity
import com.mayank.shaadiplanner.domain.Event
import com.mayank.shaadiplanner.domain.Guest
import com.mayank.shaadiplanner.domain.Rsvp
import com.mayank.shaadiplanner.domain.Side
import com.mayank.shaadiplanner.domain.Task
import com.mayank.shaadiplanner.domain.Vendor
import com.mayank.shaadiplanner.domain.VendorCat
import com.mayank.shaadiplanner.domain.VendorPayment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class PlannerRepository(private val dao: PlannerDao) {
    /** null until the event is set up. */
    val event: Flow<Event?> = dao.observeEvent().map { it?.toDomain() }
    val guests: Flow<List<Guest>> = dao.observeGuests().map { l -> l.map { it.toDomain() } }
    val vendors: Flow<List<Vendor>> = dao.observeVendors().map { l -> l.map { it.toDomain() } }
    val payments: Flow<List<VendorPayment>> = dao.observePayments().map { l -> l.map { it.toDomain() } }
    val tasks: Flow<List<Task>> = dao.observeTasks().map { l -> l.map { it.toDomain() } }
    val count: Flow<Int> = dao.observeCount()

    suspend fun saveEvent(e: Event) = dao.upsertEvent(e.toEntity())
    suspend fun saveGuest(g: Guest) = dao.upsertGuest(g.toEntity())
    suspend fun deleteGuest(id: Long) = dao.deleteGuest(id)
    suspend fun setRsvp(id: Long, r: Rsvp) = dao.setRsvp(id, r.code)
    suspend fun setInvited(id: Long, v: Boolean) = dao.setInvited(id, v)
    suspend fun saveVendor(v: Vendor): Long = dao.upsertVendor(v.toEntity()).let { if (v.id > 0) v.id else it }
    suspend fun deleteVendor(id: Long) = dao.deleteVendor(id)
    suspend fun savePayment(p: VendorPayment) = dao.upsertPayment(p.toEntity())
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)
    suspend fun saveTask(t: Task) = dao.upsertTask(t.toEntity())
    suspend fun addTasks(l: List<Task>) = dao.insertTasks(l.map { it.toEntity() })
    suspend fun deleteTask(id: Long) = dao.deleteTask(id)
    suspend fun setDone(id: Long, done: Boolean) = dao.setDone(id, done)

    data class Snapshot(val event: Event?, val guests: List<Guest>, val vendors: List<Vendor>, val pays: List<VendorPayment>, val tasks: List<Task>)

    suspend fun snapshot() = Snapshot(dao.event()?.toDomain(), dao.guests().map { it.toDomain() }, dao.vendors().map { it.toDomain() },
        dao.payments().map { it.toDomain() }, dao.tasks().map { it.toDomain() })

    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.event?.toEntity(), s.guests.map { it.copy(id = 0).toEntity() }, s.vendors.map { it.toEntity() },
        s.pays.map { it.copy(id = 0).toEntity() }, s.tasks.map { it.copy(id = 0).toEntity() })

    companion object {
        fun EventEntity.toDomain() = Event(title, epochDay?.let(LocalDate::ofEpochDay), venue, budgetPaise)
        fun Event.toEntity() = EventEntity(1, title, date?.toEpochDay(), venue, budgetPaise)
        fun GuestEntity.toDomain() = Guest(id, name, Side.fromCode(side) ?: Side.BOTH, grp, phone, persons, Rsvp.fromCode(rsvp) ?: Rsvp.PENDING, invited, note)
        fun Guest.toEntity() = GuestEntity(id, name, side.code, group, phone, persons, rsvp.code, invited, note)
        fun VendorEntity.toDomain() = Vendor(id, name, VendorCat.fromCode(category) ?: VendorCat.OTHER, phone, agreedPaise, dueEpochDay?.let(LocalDate::ofEpochDay), note)
        fun Vendor.toEntity() = VendorEntity(id, name, category.code, phone, agreedPaise, dueDate?.toEpochDay(), note)
        fun VendorPaymentEntity.toDomain() = VendorPayment(id, vendorId, LocalDate.ofEpochDay(epochDay), amountPaise, note)
        fun VendorPayment.toEntity() = VendorPaymentEntity(id, vendorId, date.toEpochDay(), amountPaise, note)
        fun TaskEntity.toDomain() = Task(id, title, dueEpochDay?.let(LocalDate::ofEpochDay), done, note)
        fun Task.toEntity() = TaskEntity(id, title, due?.toEpochDay(), done, note)
    }
}
