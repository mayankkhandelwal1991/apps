package com.mayank.shaadiplanner.data.db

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

/** The event is a single row with id 1. Dates are epoch days; null when not set. */
@Entity(tableName = "event")
data class EventEntity(@PrimaryKey val id: Int = 1, val title: String, val epochDay: Long?, val venue: String, val budgetPaise: Long)

@Entity(tableName = "guests")
data class GuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val side: String, val grp: String, val phone: String, val persons: Int, val rsvp: String, val invited: Boolean, val note: String,
)

@Entity(tableName = "vendors")
data class VendorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val category: String, val phone: String, val agreedPaise: Long, val dueEpochDay: Long?, val note: String,
)

@Entity(tableName = "vendor_payments", indices = [Index("vendorId")])
data class VendorPaymentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val vendorId: Long, val epochDay: Long, val amountPaise: Long, val note: String)

@Entity(tableName = "tasks")
data class TaskEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val dueEpochDay: Long?, val done: Boolean, val note: String)

@Dao
interface PlannerDao {
    @Query("SELECT * FROM event WHERE id = 1") fun observeEvent(): Flow<EventEntity?>
    @Query("SELECT * FROM event WHERE id = 1") suspend fun event(): EventEntity?
    @Upsert suspend fun upsertEvent(e: EventEntity)

    @Query("SELECT * FROM guests ORDER BY name COLLATE NOCASE") fun observeGuests(): Flow<List<GuestEntity>>
    @Query("SELECT * FROM guests ORDER BY id") suspend fun guests(): List<GuestEntity>
    @Upsert suspend fun upsertGuest(g: GuestEntity): Long
    @Query("DELETE FROM guests WHERE id = :id") suspend fun deleteGuest(id: Long)
    @Query("UPDATE guests SET rsvp = :rsvp WHERE id = :id") suspend fun setRsvp(id: Long, rsvp: String)
    @Query("UPDATE guests SET invited = :invited WHERE id = :id") suspend fun setInvited(id: Long, invited: Boolean)

    @Query("SELECT * FROM vendors ORDER BY id") fun observeVendors(): Flow<List<VendorEntity>>
    @Query("SELECT * FROM vendors ORDER BY id") suspend fun vendors(): List<VendorEntity>
    @Upsert suspend fun upsertVendor(v: VendorEntity): Long

    @Query("SELECT * FROM vendor_payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<VendorPaymentEntity>>
    @Query("SELECT * FROM vendor_payments ORDER BY id") suspend fun payments(): List<VendorPaymentEntity>
    @Upsert suspend fun upsertPayment(p: VendorPaymentEntity): Long
    @Query("DELETE FROM vendor_payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT * FROM tasks") fun observeTasks(): Flow<List<TaskEntity>>
    @Query("SELECT * FROM tasks ORDER BY id") suspend fun tasks(): List<TaskEntity>
    @Upsert suspend fun upsertTask(t: TaskEntity): Long
    @Query("DELETE FROM tasks WHERE id = :id") suspend fun deleteTask(id: Long)
    @Query("UPDATE tasks SET done = :done WHERE id = :id") suspend fun setDone(id: Long, done: Boolean)

    @Query("DELETE FROM vendor_payments WHERE vendorId = :id") suspend fun deletePaymentsOf(id: Long)
    @Query("DELETE FROM vendors WHERE id = :id") suspend fun deleteVendorRow(id: Long)
    @Transaction
    suspend fun deleteVendor(id: Long) { deletePaymentsOf(id); deleteVendorRow(id) }

    @Query("DELETE FROM event") suspend fun clearEvent()
    @Query("DELETE FROM guests") suspend fun clearGuests()
    @Query("DELETE FROM vendors") suspend fun clearVendors()
    @Query("DELETE FROM vendor_payments") suspend fun clearPayments()
    @Query("DELETE FROM tasks") suspend fun clearTasks()
    @Insert suspend fun insertGuests(l: List<GuestEntity>)
    @Insert suspend fun insertVendors(l: List<VendorEntity>)
    @Insert suspend fun insertPayments(l: List<VendorPaymentEntity>)
    @Insert suspend fun insertTasks(l: List<TaskEntity>)

    @Transaction
    suspend fun replaceAll(e: EventEntity?, g: List<GuestEntity>, v: List<VendorEntity>, p: List<VendorPaymentEntity>, t: List<TaskEntity>) {
        clearTasks(); clearPayments(); clearVendors(); clearGuests(); clearEvent()
        e?.let { upsertEvent(it) }
        insertGuests(g); insertVendors(v); insertPayments(p); insertTasks(t)
    }

    @Query("SELECT (SELECT COUNT(*) FROM guests) + (SELECT COUNT(*) FROM vendors) + (SELECT COUNT(*) FROM tasks)") fun observeCount(): Flow<Int>
}

@Database(entities = [EventEntity::class, GuestEntity::class, VendorEntity::class, VendorPaymentEntity::class, TaskEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): PlannerDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "shaadiplanner.db").build()
    }
}
