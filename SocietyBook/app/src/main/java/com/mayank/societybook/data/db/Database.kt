package com.mayank.societybook.data.db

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

/** Months are stored as year * 12 + (month - 1). The society is a single row with id 1. */
@Entity(tableName = "society")
data class SocietyEntity(@PrimaryKey val id: Int = 1, val name: String, val openingPaise: Long, val sinceMonth: Int)

@Entity(tableName = "flats")
data class FlatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String, val owner: String, val phone: String, val occupant: String, val sinceMonth: Int, val untilMonth: Int?, val note: String,
)

@Entity(tableName = "rates", indices = [Index("flatId")])
data class RateEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val flatId: Long, val fromMonth: Int, val paise: Long)

@Entity(tableName = "levies")
data class LevyEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val month: Int, val paise: Long)

@Entity(tableName = "payments", indices = [Index("flatId")])
data class PaymentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val flatId: Long, val month: Int, val epochDay: Long, val amountPaise: Long, val mode: String, val note: String)

@Entity(tableName = "expenses", indices = [Index("epochDay")])
data class ExpenseEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val epochDay: Long, val category: String, val amountPaise: Long, val paidTo: String, val mode: String, val note: String)

@Dao
interface SocietyDao {
    @Query("SELECT * FROM society WHERE id = 1") fun observeSociety(): Flow<SocietyEntity?>
    @Query("SELECT * FROM society WHERE id = 1") suspend fun society(): SocietyEntity?
    @Upsert suspend fun upsertSociety(s: SocietyEntity)

    @Query("SELECT * FROM flats") fun observeFlats(): Flow<List<FlatEntity>>
    @Query("SELECT * FROM flats ORDER BY id") suspend fun flats(): List<FlatEntity>
    @Query("SELECT * FROM flats WHERE id = :id") suspend fun flat(id: Long): FlatEntity?
    @Upsert suspend fun upsertFlat(f: FlatEntity): Long

    @Query("SELECT * FROM rates ORDER BY flatId, fromMonth") fun observeRates(): Flow<List<RateEntity>>
    @Query("SELECT * FROM rates ORDER BY id") suspend fun rates(): List<RateEntity>
    @Query("SELECT * FROM rates WHERE flatId = :fid ORDER BY fromMonth") suspend fun ratesOf(fid: Long): List<RateEntity>
    @Upsert suspend fun upsertRate(r: RateEntity): Long
    @Query("DELETE FROM rates WHERE flatId = :fid AND fromMonth >= :from") suspend fun deleteRatesFrom(fid: Long, from: Int)

    @Query("SELECT * FROM levies ORDER BY month DESC, id DESC") fun observeLevies(): Flow<List<LevyEntity>>
    @Query("SELECT * FROM levies ORDER BY id") suspend fun levies(): List<LevyEntity>
    @Upsert suspend fun upsertLevy(l: LevyEntity): Long
    @Query("DELETE FROM levies WHERE id = :id") suspend fun deleteLevy(id: Long)

    @Query("SELECT * FROM payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<PaymentEntity>>
    @Query("SELECT * FROM payments ORDER BY id") suspend fun payments(): List<PaymentEntity>
    @Upsert suspend fun upsertPayment(p: PaymentEntity): Long
    @Query("DELETE FROM payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT * FROM expenses ORDER BY epochDay DESC, id DESC") fun observeExpenses(): Flow<List<ExpenseEntity>>
    @Query("SELECT * FROM expenses ORDER BY id") suspend fun expenses(): List<ExpenseEntity>
    @Upsert suspend fun upsertExpense(e: ExpenseEntity): Long
    @Query("DELETE FROM expenses WHERE id = :id") suspend fun deleteExpense(id: Long)

    @Transaction
    suspend fun insertFlat(f: FlatEntity, rate: RateEntity): Long {
        val id = upsertFlat(f)
        upsertRate(rate.copy(flatId = id))
        return id
    }

    /** Saves an edited flat; a new rate applies from its month (later rates are replaced). */
    @Transaction
    suspend fun updateFlat(f: FlatEntity, rate: RateEntity?) {
        upsertFlat(f)
        if (rate != null) { deleteRatesFrom(f.id, rate.fromMonth); upsertRate(rate) }
    }

    @Query("DELETE FROM flats WHERE id = :id") suspend fun deleteFlatRow(id: Long)
    @Query("DELETE FROM rates WHERE flatId = :id") suspend fun deleteRatesOf(id: Long)
    @Query("DELETE FROM payments WHERE flatId = :id") suspend fun deletePaymentsOf(id: Long)
    @Transaction
    suspend fun deleteFlat(id: Long) { deletePaymentsOf(id); deleteRatesOf(id); deleteFlatRow(id) }

    @Query("DELETE FROM society") suspend fun clearSociety()
    @Query("DELETE FROM flats") suspend fun clearFlats()
    @Query("DELETE FROM rates") suspend fun clearRates()
    @Query("DELETE FROM levies") suspend fun clearLevies()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Query("DELETE FROM expenses") suspend fun clearExpenses()
    @Insert suspend fun insertFlats(l: List<FlatEntity>)
    @Insert suspend fun insertRates(l: List<RateEntity>)
    @Insert suspend fun insertLevies(l: List<LevyEntity>)
    @Insert suspend fun insertPayments(l: List<PaymentEntity>)
    @Insert suspend fun insertExpenses(l: List<ExpenseEntity>)

    @Transaction
    suspend fun replaceAll(s: SocietyEntity?, f: List<FlatEntity>, r: List<RateEntity>, l: List<LevyEntity>, p: List<PaymentEntity>, e: List<ExpenseEntity>) {
        clearExpenses(); clearPayments(); clearLevies(); clearRates(); clearFlats(); clearSociety()
        s?.let { upsertSociety(it) }
        insertFlats(f); insertRates(r); insertLevies(l); insertPayments(p); insertExpenses(e)
    }

    @Query("SELECT COUNT(*) FROM flats") fun observeFlatCount(): Flow<Int>
}

@Database(
    entities = [SocietyEntity::class, FlatEntity::class, RateEntity::class, LevyEntity::class, PaymentEntity::class, ExpenseEntity::class],
    version = 1, exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): SocietyDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "societybook.db").build()
    }
}
