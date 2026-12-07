package com.mayank.tuitionfees.data

import com.mayank.tuitionfees.data.db.AttendanceEntity
import com.mayank.tuitionfees.data.db.BatchEntity
import com.mayank.tuitionfees.data.db.FeeEntity
import com.mayank.tuitionfees.data.db.PaymentEntity
import com.mayank.tuitionfees.data.db.StudentEntity
import com.mayank.tuitionfees.data.db.TuitionDao
import com.mayank.tuitionfees.domain.Attendance
import com.mayank.tuitionfees.domain.Batch
import com.mayank.tuitionfees.domain.Fee
import com.mayank.tuitionfees.domain.PayMode
import com.mayank.tuitionfees.domain.Payment
import com.mayank.tuitionfees.domain.Student
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

fun YearMonth.toIndex(): Int = year * 12 + monthValue - 1
fun monthOf(index: Int): YearMonth = YearMonth.of(Math.floorDiv(index, 12), Math.floorMod(index, 12) + 1)

class TuitionRepository(private val dao: TuitionDao) {
    val batches: Flow<List<Batch>> = dao.observeBatches().map { l -> l.map { it.toDomain() } }
    val students: Flow<List<Student>> = dao.observeStudents().map { l -> l.map { it.toDomain() } }
    val fees: Flow<List<Fee>> = dao.observeFees().map { l -> l.map { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { l -> l.mapNotNull { it.toDomain() } }
    val studentCount: Flow<Int> = dao.observeStudentCount()

    fun attendance(from: LocalDate, to: LocalDate): Flow<List<Attendance>> = dao.observeAttendance(from.toEpochDay(), to.toEpochDay()).map { l -> l.map { it.toDomain() } }
    fun attendanceOf(id: Long): Flow<List<Attendance>> = dao.observeAttendanceOf(id).map { l -> l.map { it.toDomain() } }

    suspend fun saveBatch(b: Batch) = dao.upsertBatch(b.toEntity())
    suspend fun deleteBatch(id: Long) = dao.deleteBatch(id)

    suspend fun student(id: Long) = dao.student(id)?.toDomain()
    suspend fun feesOf(id: Long) = dao.feesOf(id).map { it.toDomain() }
    suspend fun addStudent(s: Student, feePaise: Long): Long = dao.insertStudent(s.toEntity(), FeeEntity(0, 0, YearMonth.from(s.joined).toIndex(), feePaise))
    suspend fun updateStudent(s: Student, newFee: Fee?) = dao.updateStudent(s.toEntity(), newFee?.toEntity())
    suspend fun deleteStudent(id: Long) = dao.deleteStudent(id)

    suspend fun savePayment(p: Payment) = dao.upsertPayment(p.toEntity())
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)

    /** [present] null clears the mark. */
    suspend fun mark(studentId: Long, d: LocalDate, present: Boolean?) =
        if (present == null) dao.deleteAttendance(studentId, d.toEpochDay()) else dao.upsertAttendance(AttendanceEntity(studentId, d.toEpochDay(), present))
    suspend fun markAll(ids: List<Long>, d: LocalDate, present: Boolean) = dao.upsertAttendanceList(ids.map { AttendanceEntity(it, d.toEpochDay(), present) })

    data class Snapshot(val batches: List<Batch>, val students: List<Student>, val fees: List<Fee>, val pays: List<Payment>, val att: List<Attendance>)

    suspend fun snapshot() = Snapshot(dao.batches().map { it.toDomain() }, dao.students().map { it.toDomain() }, dao.fees().map { it.toDomain() },
        dao.payments().mapNotNull { it.toDomain() }, dao.attendance().map { it.toDomain() })

    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.batches.map { it.toEntity() }, s.students.map { it.toEntity() }, s.fees.map { it.copy(id = 0).toEntity() },
        s.pays.map { it.copy(id = 0).toEntity() }, s.att.map { it.toEntity() })

    companion object {
        fun BatchEntity.toDomain() = Batch(id, name, days, minuteOfDay?.let { LocalTime.of(it / 60, it % 60) }, feePaise)
        fun Batch.toEntity() = BatchEntity(id, name, days, time?.let { it.hour * 60 + it.minute }, feePaise)
        fun StudentEntity.toDomain() = Student(id, name, parent, phone, batchId, note, LocalDate.ofEpochDay(joinedEpochDay), leftEpochDay?.let(LocalDate::ofEpochDay))
        fun Student.toEntity() = StudentEntity(id, name, parent, phone, batchId, note, joined.toEpochDay(), left?.toEpochDay())
        fun FeeEntity.toDomain() = Fee(id, studentId, monthOf(fromMonth), paise)
        fun Fee.toEntity() = FeeEntity(id, studentId, from.toIndex(), paise)
        fun PaymentEntity.toDomain() = PayMode.fromCode(mode)?.let { Payment(id, studentId, monthOf(month), LocalDate.ofEpochDay(epochDay), amountPaise, it, note) }
        fun Payment.toEntity() = PaymentEntity(id, studentId, month.toIndex(), date.toEpochDay(), amountPaise, mode.code, note)
        fun AttendanceEntity.toDomain() = Attendance(studentId, LocalDate.ofEpochDay(epochDay), present)
        fun Attendance.toEntity() = AttendanceEntity(studentId, date.toEpochDay(), present)
    }
}
