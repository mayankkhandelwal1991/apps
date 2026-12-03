package com.mayank.orderbook.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "orders", indices = [Index("dueEpochDay")])
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customer: String, val phone: String, val title: String, val details: String, val amountPaise: Long,
    val dueEpochDay: Long, val minuteOfDay: Int?, val status: String, val createdEpochDay: Long,
)

@Entity(tableName = "payments", indices = [Index("orderId")])
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long, val epochDay: Long, val amountPaise: Long, val mode: String, val note: String,
)

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY dueEpochDay, minuteOfDay IS NULL, minuteOfDay, id") fun observeOrders(): Flow<List<OrderEntity>>
    @Query("SELECT * FROM orders ORDER BY id") suspend fun orders(): List<OrderEntity>
    @Query("SELECT * FROM orders WHERE id = :id") suspend fun order(id: Long): OrderEntity?
    @Upsert suspend fun upsertOrder(o: OrderEntity): Long
    @Query("UPDATE orders SET status = :status WHERE id = :id") suspend fun setStatus(id: Long, status: String)
    @Query("DELETE FROM orders WHERE id = :id") suspend fun deleteOrderRow(id: Long)
    @Query("DELETE FROM payments WHERE orderId = :id") suspend fun deletePaymentsOf(id: Long)

    @Transaction
    suspend fun deleteOrder(id: Long) { deletePaymentsOf(id); deleteOrderRow(id) }

    /** A new order and its advance, together. */
    @Transaction
    suspend fun insertWithAdvance(o: OrderEntity, advance: PaymentEntity?): Long {
        val id = upsertOrder(o)
        if (advance != null) upsertPayment(advance.copy(orderId = id))
        return id
    }

    @Query("SELECT * FROM payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<PaymentEntity>>
    @Query("SELECT * FROM payments ORDER BY id") suspend fun payments(): List<PaymentEntity>
    @Upsert suspend fun upsertPayment(p: PaymentEntity): Long
    @Query("DELETE FROM payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT COUNT(*) FROM orders") fun observeOrderCount(): Flow<Int>

    @Query("DELETE FROM orders") suspend fun clearOrders()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Insert suspend fun insertOrders(l: List<OrderEntity>)
    @Insert suspend fun insertPayments(l: List<PaymentEntity>)

    @Transaction
    suspend fun replaceAll(o: List<OrderEntity>, p: List<PaymentEntity>) { clearPayments(); clearOrders(); insertOrders(o); insertPayments(p) }
}

@Database(entities = [OrderEntity::class, PaymentEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): OrderDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "orderbook.db").build()
    }
}
