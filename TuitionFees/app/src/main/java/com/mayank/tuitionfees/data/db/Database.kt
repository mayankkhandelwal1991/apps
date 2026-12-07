package com.mayank.tuitionfees.data.db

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

/** Months are stored as year * 12 + (month - 1). */
@Entity(tableName = "batches")
data class BatchEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val days: Int, val minuteOfDay: Int?, val feePaise: Long)

@Entity(tableName = "students", indices = [Index("batchId")])
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val parent: String, val phone: String, val batchId: Long?, val note: String, val joinedEpochDay: Long, val leftEpochDay: Long?,
)

@Entity(tableName = "fees", indices = [Index("studentId")])
data class FeeEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val studentId: Long, val fromMonth: Int, val paise: Long)

@Entity(tableName = "payments", indices = [Index("studentId")])
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long, val month: Int, val epochDay: Long, val amountPaise: Long, val mode: String, val note: String,
)

@Entity(tableName = "attendance", primaryKeys = ["studentId", "epochDay"], indices = [Index("epochDay")])
data class AttendanceEntity(val studentId: Long, val epochDay: Long, val present: Boolean)

@Dao
interface TuitionDao {
    @Query("SELECT * FROM batches ORDER BY minuteOfDay IS NULL, minuteOfDay, name COLLATE NOCASE") fun observeBatches(): Flow<List<BatchEntity>>
    @Query("SELECT * FROM batches ORDER BY id") suspend fun batches(): List<BatchEntity>
    @Upsert suspend fun upsertBatch(b: BatchEntity): Long
    @Query("UPDATE students SET batchId = NULL WHERE batchId = :id") suspend fun unlinkBatch(id: Long)
    @Query("DELETE FROM batches WHERE id = :id") suspend fun deleteBatchRow(id: Long)

    @Transaction
    suspend fun deleteBatch(id: Long) { unlinkBatch(id); deleteBatchRow(id) }

    @Query("SELECT * FROM students ORDER BY leftEpochDay IS NOT NULL, name COLLATE NOCASE") fun observeStudents(): Flow<List<StudentEntity>>
    @Query("SELECT * FROM students ORDER BY id") suspend fun students(): List<StudentEntity>
    @Query("SELECT * FROM students WHERE id = :id") suspend fun student(id: Long): StudentEntity?
    @Upsert suspend fun upsertStudent(s: StudentEntity): Long

    @Query("SELECT * FROM fees ORDER BY studentId, fromMonth") fun observeFees(): Flow<List<FeeEntity>>
    @Query("SELECT * FROM fees ORDER BY id") suspend fun fees(): List<FeeEntity>
    @Query("SELECT * FROM fees WHERE studentId = :sid ORDER BY fromMonth") suspend fun feesOf(sid: Long): List<FeeEntity>
    @Upsert suspend fun upsertFee(f: FeeEntity): Long
    @Query("DELETE FROM fees WHERE studentId = :sid AND fromMonth >= :fromMonth") suspend fun deleteFeesFrom(sid: Long, fromMonth: Int)

    @Query("SELECT * FROM payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<PaymentEntity>>
    @Query("SELECT * FROM payments ORDER BY id") suspend fun payments(): List<PaymentEntity>
    @Upsert suspend fun upsertPayment(p: PaymentEntity): Long
    @Query("DELETE FROM payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT * FROM attendance WHERE epochDay BETWEEN :from AND :to") fun observeAttendance(from: Long, to: Long): Flow<List<AttendanceEntity>>
    @Query("SELECT * FROM attendance WHERE studentId = :sid") fun observeAttendanceOf(sid: Long): Flow<List<AttendanceEntity>>
    @Query("SELECT * FROM attendance") suspend fun attendance(): List<AttendanceEntity>
    @Upsert suspend fun upsertAttendance(a: AttendanceEntity)
    @Upsert suspend fun upsertAttendanceList(a: List<AttendanceEntity>)
    @Query("DELETE FROM attendance WHERE studentId = :sid AND epochDay = :epochDay") suspend fun deleteAttendance(sid: Long, epochDay: Long)

    @Query("SELECT COUNT(*) FROM students") fun observeStudentCount(): Flow<Int>

    @Transaction
    suspend fun insertStudent(s: StudentEntity, fee: FeeEntity): Long {
        val id = upsertStudent(s)
        upsertFee(fee.copy(studentId = id))
        return id
    }

    /** Saves an edited student; a new fee applies from [fee]'s month (later fees are replaced). */
    @Transaction
    suspend fun updateStudent(s: StudentEntity, fee: FeeEntity?) {
        upsertStudent(s)
        if (fee != null) { deleteFeesFrom(s.id, fee.fromMonth); upsertFee(fee) }
    }

    @Query("DELETE FROM students WHERE id = :id") suspend fun deleteStudentRow(id: Long)
    @Query("DELETE FROM fees WHERE studentId = :id") suspend fun deleteFeesOf(id: Long)
    @Query("DELETE FROM payments WHERE studentId = :id") suspend fun deletePaymentsOf(id: Long)
    @Query("DELETE FROM attendance WHERE studentId = :id") suspend fun deleteAttendanceOf(id: Long)

    @Transaction
    suspend fun deleteStudent(id: Long) { deleteAttendanceOf(id); deletePaymentsOf(id); deleteFeesOf(id); deleteStudentRow(id) }

    @Query("DELETE FROM batches") suspend fun clearBatches()
    @Query("DELETE FROM students") suspend fun clearStudents()
    @Query("DELETE FROM fees") suspend fun clearFees()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Query("DELETE FROM attendance") suspend fun clearAttendance()
    @Insert suspend fun insertBatches(l: List<BatchEntity>)
    @Insert suspend fun insertStudents(l: List<StudentEntity>)
    @Insert suspend fun insertFees(l: List<FeeEntity>)
    @Insert suspend fun insertPayments(l: List<PaymentEntity>)
    @Insert suspend fun insertAttendance(l: List<AttendanceEntity>)

    @Transaction
    suspend fun replaceAll(b: List<BatchEntity>, s: List<StudentEntity>, f: List<FeeEntity>, p: List<PaymentEntity>, a: List<AttendanceEntity>) {
        clearAttendance(); clearPayments(); clearFees(); clearStudents(); clearBatches()
        insertBatches(b); insertStudents(s); insertFees(f); insertPayments(p); insertAttendance(a)
    }
}

@Database(entities = [BatchEntity::class, StudentEntity::class, FeeEntity::class, PaymentEntity::class, AttendanceEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): TuitionDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "tuitionfees.db").build()
    }
}
