package com.mayank.doodhhisaab.data.db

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

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val kind: String, val mode: String, val unit: String, val usualMilli: Int, val days: Int,
    val deductAbsence: Boolean, val phone: String, val startEpochDay: Long, val endEpochDay: Long?,
)

@Entity(tableName = "rates", indices = [Index("serviceId")])
data class RateEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val serviceId: Long, val fromEpochDay: Long, val paise: Long)

@Entity(tableName = "days", primaryKeys = ["serviceId", "epochDay"])
data class DayEntity(val serviceId: Long, val epochDay: Long, val qtyMilli: Int)

@Entity(tableName = "payments", indices = [Index("serviceId")])
data class PaymentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val serviceId: Long, val epochDay: Long, val amountPaise: Long, val note: String)

@Dao
interface HisaabDao {
    @Query("SELECT * FROM services ORDER BY endEpochDay IS NOT NULL, id") fun observeServices(): Flow<List<ServiceEntity>>
    @Query("SELECT * FROM services ORDER BY id") suspend fun services(): List<ServiceEntity>
    @Query("SELECT * FROM services WHERE id = :id") suspend fun service(id: Long): ServiceEntity?
    @Upsert suspend fun upsertService(s: ServiceEntity): Long

    @Query("SELECT * FROM rates ORDER BY serviceId, fromEpochDay") fun observeRates(): Flow<List<RateEntity>>
    @Query("SELECT * FROM rates ORDER BY id") suspend fun rates(): List<RateEntity>
    @Query("SELECT * FROM rates WHERE serviceId = :sid ORDER BY fromEpochDay") suspend fun ratesOf(sid: Long): List<RateEntity>
    @Upsert suspend fun upsertRate(r: RateEntity): Long
    @Query("DELETE FROM rates WHERE serviceId = :sid AND fromEpochDay >= :fromEpochDay") suspend fun deleteRatesFrom(sid: Long, fromEpochDay: Long)

    @Query("SELECT * FROM days") fun observeDays(): Flow<List<DayEntity>>
    @Query("SELECT * FROM days") suspend fun days(): List<DayEntity>
    @Upsert suspend fun upsertDay(d: DayEntity)
    @Query("DELETE FROM days WHERE serviceId = :sid AND epochDay = :epochDay") suspend fun deleteDay(sid: Long, epochDay: Long)

    @Query("SELECT * FROM payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<PaymentEntity>>
    @Query("SELECT * FROM payments ORDER BY id") suspend fun payments(): List<PaymentEntity>
    @Upsert suspend fun upsertPayment(p: PaymentEntity): Long
    @Query("DELETE FROM payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT COUNT(*) FROM services") fun observeServiceCount(): Flow<Int>

    /** A service and its first rate, together. */
    @Transaction
    suspend fun insertService(s: ServiceEntity, rate: RateEntity): Long {
        val id = upsertService(s)
        upsertRate(rate.copy(serviceId = id))
        return id
    }

    /** Saves an edited service; a new price applies from [rate]'s date (later prices are replaced). */
    @Transaction
    suspend fun updateService(s: ServiceEntity, rate: RateEntity?) {
        upsertService(s)
        if (rate != null) { deleteRatesFrom(s.id, rate.fromEpochDay); upsertRate(rate) }
    }

    @Query("DELETE FROM services WHERE id = :id") suspend fun deleteServiceRow(id: Long)
    @Query("DELETE FROM rates WHERE serviceId = :id") suspend fun deleteRatesOf(id: Long)
    @Query("DELETE FROM days WHERE serviceId = :id") suspend fun deleteDaysOf(id: Long)
    @Query("DELETE FROM payments WHERE serviceId = :id") suspend fun deletePaymentsOf(id: Long)

    @Transaction
    suspend fun deleteService(id: Long) { deletePaymentsOf(id); deleteDaysOf(id); deleteRatesOf(id); deleteServiceRow(id) }

    @Query("DELETE FROM services") suspend fun clearServices()
    @Query("DELETE FROM rates") suspend fun clearRates()
    @Query("DELETE FROM days") suspend fun clearDays()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Insert suspend fun insertServices(l: List<ServiceEntity>)
    @Insert suspend fun insertRates(l: List<RateEntity>)
    @Insert suspend fun insertDays(l: List<DayEntity>)
    @Insert suspend fun insertPayments(l: List<PaymentEntity>)

    @Transaction
    suspend fun replaceAll(s: List<ServiceEntity>, r: List<RateEntity>, d: List<DayEntity>, p: List<PaymentEntity>) {
        clearPayments(); clearDays(); clearRates(); clearServices()
        insertServices(s); insertRates(r); insertDays(d); insertPayments(p)
    }
}

@Database(entities = [ServiceEntity::class, RateEntity::class, DayEntity::class, PaymentEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): HisaabDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "doodhhisaab.db").build()
    }
}
