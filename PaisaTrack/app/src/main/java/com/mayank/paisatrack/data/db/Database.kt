package com.mayank.paisatrack.data.db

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

@Entity(tableName = "txns", indices = [Index("dateMillis")])
data class TxnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountPaise: Long,
    val category: String,
    val note: String,
    val dateMillis: Long,
    val mode: String,
    val member: String,
)

/** key = "total" or an expense category code. */
@Entity(tableName = "budgets")
data class BudgetEntity(@PrimaryKey val key: String, val limitPaise: Long)

@Dao
interface TxnDao {
    @Query("SELECT * FROM txns WHERE dateMillis >= :from AND dateMillis < :to ORDER BY dateMillis DESC, id DESC")
    fun observeRange(from: Long, to: Long): Flow<List<TxnEntity>>

    @Query("SELECT * FROM txns ORDER BY dateMillis DESC, id DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<TxnEntity>>

    @Query("SELECT * FROM txns WHERE id = :id")
    suspend fun get(id: Long): TxnEntity?

    @Query("SELECT * FROM txns ORDER BY dateMillis, id")
    suspend fun all(): List<TxnEntity>

    @Query("SELECT COUNT(*) FROM txns")
    fun observeCount(): Flow<Int>

    @Upsert
    suspend fun upsert(t: TxnEntity): Long

    @Query("DELETE FROM txns WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE txns SET member = :to WHERE member = :from")
    suspend fun renameMember(from: String, to: String)

    @Query("DELETE FROM txns")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(list: List<TxnEntity>)

    @Query("SELECT * FROM budgets")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets")
    suspend fun budgets(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putBudget(b: BudgetEntity)

    @Query("DELETE FROM budgets WHERE `key` = :key")
    suspend fun removeBudget(key: String)

    @Query("DELETE FROM budgets")
    suspend fun deleteAllBudgets()

    @Transaction
    suspend fun replaceAll(txns: List<TxnEntity>, budgets: List<BudgetEntity>) {
        deleteAll(); deleteAllBudgets()
        insertAll(txns)
        budgets.forEach { putBudget(it) }
    }
}

@Database(entities = [TxnEntity::class, BudgetEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): TxnDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "paisatrack.db").build()
    }
}
