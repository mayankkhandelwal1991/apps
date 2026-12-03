package com.mayank.gaadicare.data.db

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

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val type: String, val regNumber: String, val odometerKm: Long?, val note: String,
)

@Entity(tableName = "renewals", indices = [Index("vehicleId")])
data class RenewalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long, val kind: String, val dueEpochDay: Long, val dueKm: Long?, val remindDaysBefore: Int, val note: String,
)

@Entity(tableName = "logs", indices = [Index("vehicleId"), Index("epochDay")])
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long, val kind: String, val epochDay: Long, val amountPaise: Long, val odometerKm: Long?, val litres: Double?, val note: String,
)

@Dao
interface GarageDao {
    @Query("SELECT * FROM vehicles ORDER BY name") fun observeVehicles(): Flow<List<VehicleEntity>>
    @Query("SELECT * FROM vehicles ORDER BY name") suspend fun vehicles(): List<VehicleEntity>
    @Query("SELECT * FROM vehicles WHERE id = :id") suspend fun vehicle(id: Long): VehicleEntity?
    @Upsert suspend fun upsertVehicle(v: VehicleEntity): Long
    @Query("DELETE FROM vehicles WHERE id = :id") suspend fun deleteVehicleRow(id: Long)
    @Query("DELETE FROM renewals WHERE vehicleId = :id") suspend fun deleteRenewalsOf(id: Long)
    @Query("DELETE FROM logs WHERE vehicleId = :id") suspend fun deleteLogsOf(id: Long)

    @Transaction
    suspend fun deleteVehicle(id: Long) { deleteRenewalsOf(id); deleteLogsOf(id); deleteVehicleRow(id) }

    @Query("SELECT * FROM renewals ORDER BY dueEpochDay") fun observeRenewals(): Flow<List<RenewalEntity>>
    @Query("SELECT * FROM renewals ORDER BY dueEpochDay") suspend fun renewals(): List<RenewalEntity>
    @Query("SELECT * FROM renewals WHERE id = :id") suspend fun renewal(id: Long): RenewalEntity?
    @Upsert suspend fun upsertRenewal(r: RenewalEntity): Long
    @Query("DELETE FROM renewals WHERE id = :id") suspend fun deleteRenewal(id: Long)

    @Query("SELECT * FROM logs ORDER BY epochDay DESC, id DESC") fun observeLogs(): Flow<List<LogEntity>>
    @Query("SELECT * FROM logs ORDER BY epochDay, id") suspend fun logs(): List<LogEntity>
    @Query("SELECT * FROM logs WHERE id = :id") suspend fun log(id: Long): LogEntity?
    @Upsert suspend fun upsertLog(l: LogEntity): Long
    @Query("DELETE FROM logs WHERE id = :id") suspend fun deleteLog(id: Long)

    @Query("SELECT COUNT(*) FROM vehicles") fun observeVehicleCount(): Flow<Int>

    @Transaction
    suspend fun renew(r: RenewalEntity, log: LogEntity?) { upsertRenewal(r); log?.let { upsertLog(it) } }

    @Query("DELETE FROM vehicles") suspend fun clearVehicles()
    @Query("DELETE FROM renewals") suspend fun clearRenewals()
    @Query("DELETE FROM logs") suspend fun clearLogs()
    @Insert suspend fun insertVehicles(l: List<VehicleEntity>)
    @Insert suspend fun insertRenewals(l: List<RenewalEntity>)
    @Insert suspend fun insertLogs(l: List<LogEntity>)

    @Transaction
    suspend fun replaceAll(v: List<VehicleEntity>, r: List<RenewalEntity>, l: List<LogEntity>) {
        clearLogs(); clearRenewals(); clearVehicles()
        insertVehicles(v); insertRenewals(r); insertLogs(l)
    }
}

@Database(entities = [VehicleEntity::class, RenewalEntity::class, LogEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): GarageDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "gaadicare.db").build()
    }
}
