package com.mayank.tiffinbook.data.db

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

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val phone: String, val note: String, val meals: Int, val tiffins: Int, val plan: String, val days: Int,
    val deductSkips: Boolean, val startEpochDay: Long, val endEpochDay: Long?,
)

@Entity(tableName = "rates", indices = [Index("customerId")])
data class RateEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val customerId: Long, val fromEpochDay: Long, val paise: Long)

@Entity(tableName = "meals", primaryKeys = ["customerId", "epochDay", "meal"], indices = [Index("epochDay")])
data class MealEntity(val customerId: Long, val epochDay: Long, val meal: String, val count: Int)

@Entity(tableName = "payments", indices = [Index("customerId")])
data class PaymentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val customerId: Long, val epochDay: Long, val amountPaise: Long, val mode: String, val note: String)

@Dao
interface TiffinDao {
    @Query("SELECT * FROM customers ORDER BY endEpochDay IS NOT NULL, name COLLATE NOCASE") fun observeCustomers(): Flow<List<CustomerEntity>>
    @Query("SELECT * FROM customers ORDER BY id") suspend fun customers(): List<CustomerEntity>
    @Query("SELECT * FROM customers WHERE id = :id") suspend fun customer(id: Long): CustomerEntity?
    @Upsert suspend fun upsertCustomer(c: CustomerEntity): Long

    @Query("SELECT * FROM rates ORDER BY customerId, fromEpochDay") fun observeRates(): Flow<List<RateEntity>>
    @Query("SELECT * FROM rates ORDER BY id") suspend fun rates(): List<RateEntity>
    @Query("SELECT * FROM rates WHERE customerId = :cid ORDER BY fromEpochDay") suspend fun ratesOf(cid: Long): List<RateEntity>
    @Upsert suspend fun upsertRate(r: RateEntity): Long
    @Query("DELETE FROM rates WHERE customerId = :cid AND fromEpochDay >= :fromEpochDay") suspend fun deleteRatesFrom(cid: Long, fromEpochDay: Long)

    @Query("SELECT * FROM meals") fun observeMeals(): Flow<List<MealEntity>>
    @Query("SELECT * FROM meals") suspend fun meals(): List<MealEntity>
    @Upsert suspend fun upsertMeal(m: MealEntity)
    @Query("DELETE FROM meals WHERE customerId = :cid AND epochDay = :epochDay AND meal = :meal") suspend fun deleteMeal(cid: Long, epochDay: Long, meal: String)

    @Query("SELECT * FROM payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<PaymentEntity>>
    @Query("SELECT * FROM payments ORDER BY id") suspend fun payments(): List<PaymentEntity>
    @Upsert suspend fun upsertPayment(p: PaymentEntity): Long
    @Query("DELETE FROM payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT COUNT(*) FROM customers") fun observeCustomerCount(): Flow<Int>

    @Transaction
    suspend fun insertCustomer(c: CustomerEntity, rate: RateEntity): Long {
        val id = upsertCustomer(c)
        upsertRate(rate.copy(customerId = id))
        return id
    }

    /** Saves an edited customer; a new price applies from [rate]'s date (later prices are replaced). */
    @Transaction
    suspend fun updateCustomer(c: CustomerEntity, rate: RateEntity?) {
        upsertCustomer(c)
        if (rate != null) { deleteRatesFrom(c.id, rate.fromEpochDay); upsertRate(rate) }
    }

    @Query("DELETE FROM customers WHERE id = :id") suspend fun deleteCustomerRow(id: Long)
    @Query("DELETE FROM rates WHERE customerId = :id") suspend fun deleteRatesOf(id: Long)
    @Query("DELETE FROM meals WHERE customerId = :id") suspend fun deleteMealsOf(id: Long)
    @Query("DELETE FROM payments WHERE customerId = :id") suspend fun deletePaymentsOf(id: Long)

    @Transaction
    suspend fun deleteCustomer(id: Long) { deletePaymentsOf(id); deleteMealsOf(id); deleteRatesOf(id); deleteCustomerRow(id) }

    @Query("DELETE FROM customers") suspend fun clearCustomers()
    @Query("DELETE FROM rates") suspend fun clearRates()
    @Query("DELETE FROM meals") suspend fun clearMeals()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Insert suspend fun insertCustomers(l: List<CustomerEntity>)
    @Insert suspend fun insertRates(l: List<RateEntity>)
    @Insert suspend fun insertMeals(l: List<MealEntity>)
    @Insert suspend fun insertPayments(l: List<PaymentEntity>)

    @Transaction
    suspend fun replaceAll(c: List<CustomerEntity>, r: List<RateEntity>, m: List<MealEntity>, p: List<PaymentEntity>) {
        clearPayments(); clearMeals(); clearRates(); clearCustomers()
        insertCustomers(c); insertRates(r); insertMeals(m); insertPayments(p)
    }
}

@Database(entities = [CustomerEntity::class, RateEntity::class, MealEntity::class, PaymentEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): TiffinDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "tiffinbook.db").build()
    }
}
