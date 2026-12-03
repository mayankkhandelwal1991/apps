package com.mayank.billbuddy.data

import com.mayank.billbuddy.data.db.BillDao
import com.mayank.billbuddy.data.db.BillEntity
import com.mayank.billbuddy.data.db.PaymentEntity
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.Payment
import com.mayank.billbuddy.domain.Repeat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

interface BillRepository {
    fun observeBills(): Flow<List<Bill>>
    fun observeBill(id: Long): Flow<Bill?>
    fun observePayments(from: LocalDate, to: LocalDate): Flow<List<Payment>>
    fun observePaymentsFor(billId: Long): Flow<List<Payment>>
    fun observeBillCount(): Flow<Int>
    suspend fun bills(): List<Bill>
    suspend fun get(id: Long): Bill?
    suspend fun save(b: Bill): Long
    suspend fun delete(id: Long)
    /** Stores the settled bill and, when paid (not skipped), its payment, in one transaction. */
    suspend fun settle(updated: Bill, payment: Payment?)
    suspend fun deletePayment(id: Long)
    suspend fun snapshot(): Pair<List<Bill>, List<Payment>>
    suspend fun replaceAll(bills: List<Bill>, payments: List<Payment>)
}

class RoomBillRepository(private val dao: BillDao) : BillRepository {
    override fun observeBills() = dao.observeBills().map { l -> l.mapNotNull { it.toDomain() } }
    override fun observeBill(id: Long) = dao.observeBill(id).map { it?.toDomain() }
    override fun observePayments(from: LocalDate, to: LocalDate) =
        dao.observePayments(from.toEpochDay(), to.toEpochDay()).map { l -> l.mapNotNull { it.toDomain() } }
    override fun observePaymentsFor(billId: Long) = dao.observePaymentsFor(billId).map { l -> l.mapNotNull { it.toDomain() } }
    override fun observeBillCount() = dao.observeBillCount()
    override suspend fun bills() = dao.bills().mapNotNull { it.toDomain() }
    override suspend fun get(id: Long) = dao.bill(id)?.toDomain()
    override suspend fun save(b: Bill) = dao.upsertBill(b.toEntity()).let { if (it == -1L) b.id else it }
    override suspend fun delete(id: Long) = dao.deleteBill(id)
    override suspend fun settle(updated: Bill, payment: Payment?) = dao.settle(updated.toEntity(), payment?.toEntity())
    override suspend fun deletePayment(id: Long) = dao.deletePayment(id)
    override suspend fun snapshot() = dao.bills().mapNotNull { it.toDomain() } to dao.payments().mapNotNull { it.toDomain() }
    override suspend fun replaceAll(bills: List<Bill>, payments: List<Payment>) =
        dao.replaceAll(bills.map { it.toEntity() }, payments.map { it.copy(id = 0).toEntity() })

    companion object {
        fun BillEntity.toDomain(): Bill? {
            val k = BillKind.fromCode(kind) ?: return null
            val r = runCatching { Repeat.valueOf(repeat) }.getOrNull() ?: return null
            return Bill(id, name, k, amountPaise, LocalDate.ofEpochDay(dueEpochDay), r, anchorDay, remindDaysBefore, autopay, installmentsLeft, note, active)
        }

        fun Bill.toEntity() = BillEntity(
            id, name, kind.code, amountPaise, dueDate.toEpochDay(), repeat.name, anchorDay, remindDaysBefore, autopay, installmentsLeft, note, active,
        )

        fun PaymentEntity.toDomain(): Payment? {
            val k = BillKind.fromCode(kind) ?: return null
            return Payment(id, billId, billName, k, amountPaise, LocalDate.ofEpochDay(dueEpochDay), LocalDate.ofEpochDay(paidEpochDay), note)
        }

        fun Payment.toEntity() = PaymentEntity(id, billId, billName, kind.code, amountPaise, dueDate.toEpochDay(), paidOn.toEpochDay(), note)
    }
}
