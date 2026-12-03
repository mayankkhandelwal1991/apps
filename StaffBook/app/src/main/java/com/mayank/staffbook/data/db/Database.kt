package com.mayank.staffbook.data.db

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

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val phone: String, val role: String, val payType: String, val ratePaise: Long,
    val joinEpochDay: Long, val leftEpochDay: Long?, val note: String,
)

@Entity(tableName = "attendance", primaryKeys = ["staffId", "epochDay"], indices = [Index("epochDay")])
data class AttendanceEntity(val staffId: Long, val epochDay: Long, val mark: String)

@Entity(tableName = "entries", indices = [Index("staffId"), Index("epochDay")])
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val staffId: Long, val kind: String, val epochDay: Long, val amountPaise: Long, val note: String,
)

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff ORDER BY leftEpochDay IS NOT NULL, name COLLATE NOCASE") fun observeStaff(): Flow<List<StaffEntity>>
    @Query("SELECT * FROM staff ORDER BY id") suspend fun staff(): List<StaffEntity>
    @Query("SELECT * FROM staff WHERE id = :id") suspend fun staff(id: Long): StaffEntity?
    @Upsert suspend fun upsertStaff(s: StaffEntity): Long
    @Query("DELETE FROM staff WHERE id = :id") suspend fun deleteStaffRow(id: Long)
    @Query("DELETE FROM attendance WHERE staffId = :id") suspend fun deleteAttendanceOf(id: Long)
    @Query("DELETE FROM entries WHERE staffId = :id") suspend fun deleteEntriesOf(id: Long)

    @Transaction
    suspend fun deleteStaff(id: Long) { deleteAttendanceOf(id); deleteEntriesOf(id); deleteStaffRow(id) }

    @Query("SELECT * FROM attendance") fun observeAttendance(): Flow<List<AttendanceEntity>>
    @Query("SELECT * FROM attendance ORDER BY epochDay") suspend fun attendance(): List<AttendanceEntity>
    @Upsert suspend fun upsertAttendance(a: AttendanceEntity)
    @Query("DELETE FROM attendance WHERE staffId = :staffId AND epochDay = :day") suspend fun clearAttendance(staffId: Long, day: Long)

    @Query("SELECT * FROM entries ORDER BY epochDay DESC, id DESC") fun observeEntries(): Flow<List<EntryEntity>>
    @Query("SELECT * FROM entries ORDER BY epochDay, id") suspend fun entries(): List<EntryEntity>
    @Upsert suspend fun upsertEntry(e: EntryEntity): Long
    @Query("DELETE FROM entries WHERE id = :id") suspend fun deleteEntry(id: Long)

    @Query("SELECT COUNT(*) FROM staff") fun observeStaffCount(): Flow<Int>

    @Query("DELETE FROM staff") suspend fun clearStaff()
    @Query("DELETE FROM attendance") suspend fun clearAllAttendance()
    @Query("DELETE FROM entries") suspend fun clearEntries()
    @Insert suspend fun insertStaff(l: List<StaffEntity>)
    @Insert suspend fun insertAttendance(l: List<AttendanceEntity>)
    @Insert suspend fun insertEntries(l: List<EntryEntity>)

    @Transaction
    suspend fun replaceAll(s: List<StaffEntity>, a: List<AttendanceEntity>, e: List<EntryEntity>) {
        clearEntries(); clearAllAttendance(); clearStaff()
        insertStaff(s); insertAttendance(a); insertEntries(e)
    }
}

@Database(entities = [StaffEntity::class, AttendanceEntity::class, EntryEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): StaffDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "staffbook.db").build()
    }
}
