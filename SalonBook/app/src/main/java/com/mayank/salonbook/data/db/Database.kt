package com.mayank.salonbook.data.db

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
data class ServiceEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val pricePaise: Long, val minutes: Int, val archived: Boolean)

@Entity(tableName = "customers")
data class CustomerEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val phone: String, val note: String, val sinceEpochDay: Long)

@Entity(tableName = "visits", indices = [Index("customerId"), Index("epochDay")])
data class VisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long?, val name: String, val epochDay: Long, val minute: Int, val minutes: Int, val staff: String, val status: String,
    val discountPaise: Long, val paidPaise: Long, val mode: String, val note: String,
)

@Entity(tableName = "items", indices = [Index("visitId")])
data class ItemEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val visitId: Long, val name: String, val pricePaise: Long)

@Dao
interface SalonDao {
    @Query("SELECT * FROM services ORDER BY archived, name COLLATE NOCASE") fun observeServices(): Flow<List<ServiceEntity>>
    @Query("SELECT * FROM services ORDER BY id") suspend fun services(): List<ServiceEntity>
    @Upsert suspend fun upsertService(s: ServiceEntity): Long
    @Query("DELETE FROM services WHERE id = :id") suspend fun deleteService(id: Long)

    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE") fun observeCustomers(): Flow<List<CustomerEntity>>
    @Query("SELECT * FROM customers ORDER BY id") suspend fun customers(): List<CustomerEntity>
    @Query("SELECT * FROM customers WHERE id = :id") suspend fun customer(id: Long): CustomerEntity?
    @Upsert suspend fun upsertCustomer(c: CustomerEntity): Long

    @Query("SELECT * FROM visits ORDER BY epochDay DESC, minute DESC") fun observeVisits(): Flow<List<VisitEntity>>
    @Query("SELECT * FROM visits ORDER BY id") suspend fun visits(): List<VisitEntity>
    @Query("SELECT * FROM visits WHERE epochDay BETWEEN :from AND :to") suspend fun visitsBetween(from: Long, to: Long): List<VisitEntity>
    @Query("SELECT * FROM visits WHERE id = :id") suspend fun visit(id: Long): VisitEntity?
    @Upsert suspend fun upsertVisit(v: VisitEntity): Long
    @Query("SELECT * FROM items ORDER BY id") fun observeItems(): Flow<List<ItemEntity>>
    @Query("SELECT * FROM items ORDER BY id") suspend fun items(): List<ItemEntity>
    @Query("SELECT * FROM items WHERE visitId = :id ORDER BY id") suspend fun itemsOf(id: Long): List<ItemEntity>
    @Query("DELETE FROM items WHERE visitId = :id") suspend fun deleteItemsOf(id: Long)
    @Insert suspend fun insertItems(l: List<ItemEntity>)
    @Query("UPDATE visits SET status = :status, paidPaise = :paid, mode = :mode, discountPaise = :discount WHERE id = :id")
    suspend fun setStatus(id: Long, status: String, paid: Long, mode: String, discount: Long)

    @Transaction
    suspend fun saveVisit(v: VisitEntity, items: List<ItemEntity>): Long {
        val id = upsertVisit(v).let { if (v.id > 0) v.id else it }
        deleteItemsOf(id); insertItems(items.map { it.copy(id = 0, visitId = id) })
        return id
    }

    @Query("DELETE FROM visits WHERE id = :id") suspend fun deleteVisitRow(id: Long)
    @Transaction
    suspend fun deleteVisit(id: Long) { deleteItemsOf(id); deleteVisitRow(id) }

    /** Visits stay (as walk-ins with the name) when a customer is deleted. */
    @Query("UPDATE visits SET customerId = NULL WHERE customerId = :id") suspend fun unlinkCustomer(id: Long)
    @Query("DELETE FROM customers WHERE id = :id") suspend fun deleteCustomerRow(id: Long)
    @Transaction
    suspend fun deleteCustomer(id: Long) { unlinkCustomer(id); deleteCustomerRow(id) }

    @Query("DELETE FROM services") suspend fun clearServices()
    @Query("DELETE FROM customers") suspend fun clearCustomers()
    @Query("DELETE FROM visits") suspend fun clearVisits()
    @Query("DELETE FROM items") suspend fun clearItems()
    @Insert suspend fun insertServices(l: List<ServiceEntity>)
    @Insert suspend fun insertCustomers(l: List<CustomerEntity>)
    @Insert suspend fun insertVisits(l: List<VisitEntity>)

    @Transaction
    suspend fun replaceAll(s: List<ServiceEntity>, c: List<CustomerEntity>, v: List<VisitEntity>, i: List<ItemEntity>) {
        clearItems(); clearVisits(); clearCustomers(); clearServices()
        insertServices(s); insertCustomers(c); insertVisits(v); insertItems(i)
    }

    @Query("SELECT COUNT(*) FROM visits") fun observeVisitCount(): Flow<Int>
}

@Database(entities = [ServiceEntity::class, CustomerEntity::class, VisitEntity::class, ItemEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): SalonDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "salonbook.db").build()
    }
}
