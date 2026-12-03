package com.mayank.orderbook.data

import com.mayank.orderbook.data.db.OrderDao
import com.mayank.orderbook.data.db.OrderEntity
import com.mayank.orderbook.data.db.PaymentEntity
import com.mayank.orderbook.domain.Order
import com.mayank.orderbook.domain.PayMode
import com.mayank.orderbook.domain.Payment
import com.mayank.orderbook.domain.Status
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

class OrderRepository(private val dao: OrderDao) {
    val orders: Flow<List<Order>> = dao.observeOrders().map { l -> l.mapNotNull { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { l -> l.mapNotNull { it.toDomain() } }
    val orderCount: Flow<Int> = dao.observeOrderCount()

    suspend fun order(id: Long) = dao.order(id)?.toDomain()
    suspend fun saveOrder(o: Order): Long = dao.upsertOrder(o.toEntity()).let { if (it == -1L) o.id else it }
    suspend fun addOrder(o: Order, advance: Payment?): Long = dao.insertWithAdvance(o.toEntity(), advance?.toEntity())
    suspend fun setStatus(id: Long, s: Status) = dao.setStatus(id, s.code)
    suspend fun deleteOrder(id: Long) = dao.deleteOrder(id)
    suspend fun savePayment(p: Payment) = dao.upsertPayment(p.toEntity())
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)

    suspend fun snapshot() = dao.orders().mapNotNull { it.toDomain() } to dao.payments().mapNotNull { it.toDomain() }
    suspend fun replaceAll(o: List<Order>, p: List<Payment>) = dao.replaceAll(o.map { it.toEntity() }, p.map { it.copy(id = 0).toEntity() })

    companion object {
        fun OrderEntity.toDomain() = Status.fromCode(status)?.let {
            Order(id, customer, phone, title, details, amountPaise, LocalDate.ofEpochDay(dueEpochDay), minuteOfDay?.let { m -> LocalTime.of(m / 60, m % 60) }, it,
                LocalDate.ofEpochDay(createdEpochDay))
        }
        fun Order.toEntity() = OrderEntity(id, customer, phone, title, details, amountPaise, due.toEpochDay(), time?.let { it.hour * 60 + it.minute }, status.code, created.toEpochDay())
        fun PaymentEntity.toDomain() = PayMode.fromCode(mode)?.let { Payment(id, orderId, LocalDate.ofEpochDay(epochDay), amountPaise, it, note) }
        fun Payment.toEntity() = PaymentEntity(id, orderId, date.toEpochDay(), amountPaise, mode.code, note)
    }
}
