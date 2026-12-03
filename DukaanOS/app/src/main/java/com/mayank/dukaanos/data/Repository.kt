package com.mayank.dukaanos.data

import com.mayank.dukaanos.data.db.BillEntity
import com.mayank.dukaanos.data.db.BillItemEntity
import com.mayank.dukaanos.data.db.ExpenseEntity
import com.mayank.dukaanos.data.db.MoveEntity
import com.mayank.dukaanos.data.db.ProductEntity
import com.mayank.dukaanos.data.db.ShopDao
import com.mayank.dukaanos.domain.Bill
import com.mayank.dukaanos.domain.BillItem
import com.mayank.dukaanos.domain.BillWithItems
import com.mayank.dukaanos.domain.Expense
import com.mayank.dukaanos.domain.ExpenseKind
import com.mayank.dukaanos.domain.MoveKind
import com.mayank.dukaanos.domain.PayMode
import com.mayank.dukaanos.domain.Product
import com.mayank.dukaanos.domain.QtyUnit
import com.mayank.dukaanos.domain.StockMove
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class ShopRepository(private val dao: ShopDao) {
    val products: Flow<List<Product>> = dao.observeProducts().map { l -> l.mapNotNull { it.toDomain() } }
    val bills: Flow<List<BillWithItems>> = combine(dao.observeBills(), dao.observeItems()) { b, i ->
        val byBill = i.mapNotNull { it.toDomain() }.groupBy { it.billId }
        b.mapNotNull { it.toDomain() }.map { BillWithItems(it, byBill[it.id].orEmpty()) }
    }
    val moves: Flow<List<StockMove>> = dao.observeMoves().map { l -> l.mapNotNull { it.toDomain() } }
    val expenses: Flow<List<Expense>> = dao.observeExpenses().map { l -> l.mapNotNull { it.toDomain() } }
    val recordCount: Flow<Int> = dao.observeRecordCount()

    suspend fun product(id: Long) = dao.product(id)?.toDomain()
    suspend fun saveProduct(p: Product): Long = dao.upsertProduct(p.toEntity()).let { if (it == -1L) p.id else it }
    suspend fun deleteProduct(id: Long) = dao.deleteProduct(id)
    /** Number is assigned when saved (last + 1). */
    suspend fun saveBill(b: Bill, items: List<BillItem>): Long = dao.saveBill(b.toEntity(), items.map { it.toEntity() })
    suspend fun deleteBill(id: Long) = dao.deleteBill(id)
    suspend fun saveMove(m: StockMove) = dao.saveMove(m.toEntity())
    suspend fun deleteMove(id: Long) = dao.deleteMove(id)
    suspend fun saveExpense(e: Expense) = dao.upsertExpense(e.toEntity())
    suspend fun deleteExpense(id: Long) = dao.deleteExpense(id)

    data class Snapshot(val products: List<Product>, val bills: List<Bill>, val items: List<BillItem>, val moves: List<StockMove>, val expenses: List<Expense>)

    suspend fun snapshot() = Snapshot(
        dao.products().mapNotNull { it.toDomain() }, dao.bills().mapNotNull { it.toDomain() }, dao.items().mapNotNull { it.toDomain() },
        dao.moves().mapNotNull { it.toDomain() }, dao.expenses().mapNotNull { it.toDomain() },
    )

    /** Product and bill ids are kept (items and moves point at them); the rest get new ids. */
    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(
        s.products.map { it.toEntity() }, s.bills.map { it.toEntity() }, s.items.map { it.copy(id = 0).toEntity() },
        s.moves.map { it.copy(id = 0).toEntity() }, s.expenses.map { it.copy(id = 0).toEntity() },
    )

    companion object {
        private fun day(e: Long) = LocalDate.ofEpochDay(e)
        fun ProductEntity.toDomain() = QtyUnit.fromCode(unit)?.let { Product(id, name, it, pricePaise, costPaise, trackStock, stockMilli, lowMilli, active) }
        fun Product.toEntity() = ProductEntity(id, name, unit.code, pricePaise, costPaise, trackStock, stockMilli, lowMilli, active)
        fun BillEntity.toDomain() = PayMode.fromCode(mode)?.let { Bill(id, number, day(epochDay), createdAt, customer, phone, discountPaise, it, note) }
        fun Bill.toEntity() = BillEntity(id, number, date.toEpochDay(), createdAt, customer, phone, discountPaise, mode.code, note)
        fun BillItemEntity.toDomain() = QtyUnit.fromCode(unit)?.let { BillItem(id, billId, productId, name, it, qtyMilli, pricePaise, costPaise) }
        fun BillItem.toEntity() = BillItemEntity(id, billId, productId, name, unit.code, qtyMilli, pricePaise, costPaise)
        fun MoveEntity.toDomain() = MoveKind.fromCode(kind)?.let { StockMove(id, productId, it, day(epochDay), qtyMilli, costPaise, note) }
        fun StockMove.toEntity() = MoveEntity(id, productId, kind.code, date.toEpochDay(), qtyMilli, costPaise, note)
        fun ExpenseEntity.toDomain() = ExpenseKind.fromCode(kind)?.let { Expense(id, it, day(epochDay), amountPaise, note) }
        fun Expense.toEntity() = ExpenseEntity(id, kind.code, date.toEpochDay(), amountPaise, note)
    }
}
