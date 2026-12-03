package com.mayank.kiraayabook.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tenants")
data class TenantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val phone: String, val unit: String, val rentPaise: Long, val depositPaise: Long,
    val dueDay: Int, val startEpochDay: Long, val endEpochDay: Long?, val note: String,
)

/** [rentMonth] = yyyy*12+month-1 for rent rows (unique per tenant), null for other charges. */
@Entity(tableName = "charges", indices = [Index("tenantId"), Index(value = ["tenantId", "rentMonth"], unique = true)])
data class ChargeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tenantId: Long, val kind: String, val epochDay: Long, val amountPaise: Long, val note: String, val rentMonth: Int?,
)

@Entity(tableName = "payments", indices = [Index("tenantId"), Index("epochDay")])
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tenantId: Long, val epochDay: Long, val amountPaise: Long, val mode: String, val note: String,
)

@Dao
interface RentDao {
    @Query("SELECT * FROM tenants ORDER BY name COLLATE NOCASE") fun observeTenants(): Flow<List<TenantEntity>>
    @Query("SELECT * FROM tenants ORDER BY name COLLATE NOCASE") suspend fun tenants(): List<TenantEntity>
    @Query("SELECT * FROM tenants WHERE id = :id") suspend fun tenant(id: Long): TenantEntity?
    @Upsert suspend fun upsertTenant(t: TenantEntity): Long
    @Query("DELETE FROM tenants WHERE id = :id") suspend fun deleteTenantRow(id: Long)
    @Query("DELETE FROM charges WHERE tenantId = :id") suspend fun deleteChargesOf(id: Long)
    @Query("DELETE FROM payments WHERE tenantId = :id") suspend fun deletePaymentsOf(id: Long)

    @Transaction
    suspend fun deleteTenant(id: Long) { deleteChargesOf(id); deletePaymentsOf(id); deleteTenantRow(id) }

    @Query("SELECT * FROM charges ORDER BY epochDay, id") fun observeCharges(): Flow<List<ChargeEntity>>
    @Query("SELECT * FROM charges ORDER BY epochDay, id") suspend fun charges(): List<ChargeEntity>
    @Query("SELECT rentMonth FROM charges WHERE tenantId = :tenantId AND rentMonth IS NOT NULL") suspend fun rentMonths(tenantId: Long): List<Int>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertChargesIgnore(l: List<ChargeEntity>)
    @Upsert suspend fun upsertCharge(c: ChargeEntity): Long
    @Query("DELETE FROM charges WHERE id = :id") suspend fun deleteCharge(id: Long)

    @Query("SELECT * FROM payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<PaymentEntity>>
    @Query("SELECT * FROM payments ORDER BY epochDay, id") suspend fun payments(): List<PaymentEntity>
    @Upsert suspend fun upsertPayment(p: PaymentEntity): Long
    @Query("DELETE FROM payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT COUNT(*) FROM tenants") fun observeTenantCount(): Flow<Int>

    @Query("DELETE FROM tenants") suspend fun clearTenants()
    @Query("DELETE FROM charges") suspend fun clearCharges()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Insert suspend fun insertTenants(l: List<TenantEntity>)
    @Insert suspend fun insertCharges(l: List<ChargeEntity>)
    @Insert suspend fun insertPayments(l: List<PaymentEntity>)

    @Transaction
    suspend fun replaceAll(t: List<TenantEntity>, c: List<ChargeEntity>, p: List<PaymentEntity>) {
        clearPayments(); clearCharges(); clearTenants()
        insertTenants(t); insertCharges(c); insertPayments(p)
    }
}

@Database(entities = [TenantEntity::class, ChargeEntity::class, PaymentEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): RentDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "kiraayabook.db").build()
    }
}
