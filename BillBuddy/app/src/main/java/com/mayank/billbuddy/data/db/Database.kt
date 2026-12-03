package com.mayank.billbuddy.data.db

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

/** Dates are stored as epoch days (LocalDate.toEpochDay). */
@Entity(tableName = "bills", indices = [Index("dueEpochDay")])
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: String,
    val amountPaise: Long?,
    val dueEpochDay: Long,
    val repeat: String,
    val anchorDay: Int,
    val remindDaysBefore: Int,
    val autopay: Boolean,
    val installmentsLeft: Int?,
    val note: String,
    val active: Boolean,
)

@Entity(tableName = "payments", indices = [Index("billId"), Index("paidEpochDay")])
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long,
    val billName: String,
    val kind: String,
    val amountPaise: Long,
    val dueEpochDay: Long,
    val paidEpochDay: Long,
    val note: String,
)

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY dueEpochDay, name")
    fun observeBills(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills ORDER BY dueEpochDay, name")
    suspend fun bills(): List<BillEntity>

    @Query("SELECT * FROM bills WHERE id = :id")
    fun observeBill(id: Long): Flow<BillEntity?>

    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun bill(id: Long): BillEntity?

    @Upsert
    suspend fun upsertBill(b: BillEntity): Long

    @Query("DELETE FROM bills WHERE id = :id")
    suspend fun deleteBill(id: Long)

    @Query("SELECT * FROM payments WHERE paidEpochDay >= :from AND paidEpochDay <= :to ORDER BY paidEpochDay DESC, id DESC")
    fun observePayments(from: Long, to: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE billId = :billId ORDER BY paidEpochDay DESC, id DESC")
    fun observePaymentsFor(billId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY paidEpochDay, id")
    suspend fun payments(): List<PaymentEntity>

    @Query("SELECT COUNT(*) FROM bills")
    fun observeBillCount(): Flow<Int>

    @Insert
    suspend fun insertPayment(p: PaymentEntity): Long

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deletePayment(id: Long)

    @Transaction
    suspend fun settle(bill: BillEntity, payment: PaymentEntity?) {
        upsertBill(bill)
        payment?.let { insertPayment(it) }
    }

    @Query("DELETE FROM bills")
    suspend fun deleteAllBills()

    @Query("DELETE FROM payments")
    suspend fun deleteAllPayments()

    @Insert
    suspend fun insertBills(list: List<BillEntity>)

    @Insert
    suspend fun insertPayments(list: List<PaymentEntity>)

    @Transaction
    suspend fun replaceAll(bills: List<BillEntity>, payments: List<PaymentEntity>) {
        deleteAllBills(); deleteAllPayments()
        insertBills(bills); insertPayments(payments)
    }
}

@Database(entities = [BillEntity::class, PaymentEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): BillDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "billbuddy.db").build()
    }
}
