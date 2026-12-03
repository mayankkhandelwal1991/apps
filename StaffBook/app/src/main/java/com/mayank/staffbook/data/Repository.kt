package com.mayank.staffbook.data

import com.mayank.staffbook.data.db.AttendanceEntity
import com.mayank.staffbook.data.db.EntryEntity
import com.mayank.staffbook.data.db.StaffDao
import com.mayank.staffbook.data.db.StaffEntity
import com.mayank.staffbook.domain.Attendance
import com.mayank.staffbook.domain.Entry
import com.mayank.staffbook.domain.EntryKind
import com.mayank.staffbook.domain.Mark
import com.mayank.staffbook.domain.PayType
import com.mayank.staffbook.domain.Staff
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class StaffRepository(private val dao: StaffDao) {
    val staff: Flow<List<Staff>> = dao.observeStaff().map { l -> l.mapNotNull { it.toDomain() } }
    val attendance: Flow<List<Attendance>> = dao.observeAttendance().map { l -> l.mapNotNull { it.toDomain() } }
    val entries: Flow<List<Entry>> = dao.observeEntries().map { l -> l.mapNotNull { it.toDomain() } }
    val staffCount: Flow<Int> = dao.observeStaffCount()

    suspend fun staff(id: Long) = dao.staff(id)?.toDomain()
    suspend fun saveStaff(s: Staff): Long = dao.upsertStaff(s.toEntity()).let { if (it == -1L) s.id else it }
    suspend fun deleteStaff(id: Long) = dao.deleteStaff(id)
    /** [mark] null clears the day. */
    suspend fun mark(staffId: Long, day: LocalDate, mark: Mark?) =
        if (mark == null) dao.clearAttendance(staffId, day.toEpochDay()) else dao.upsertAttendance(AttendanceEntity(staffId, day.toEpochDay(), mark.code))
    suspend fun saveEntry(e: Entry): Long = dao.upsertEntry(e.toEntity()).let { if (it == -1L) e.id else it }
    suspend fun deleteEntry(id: Long) = dao.deleteEntry(id)

    suspend fun snapshot() = Triple(dao.staff().mapNotNull { it.toDomain() }, dao.attendance().mapNotNull { it.toDomain() }, dao.entries().mapNotNull { it.toDomain() })
    suspend fun replaceAll(s: List<Staff>, a: List<Attendance>, e: List<Entry>) =
        dao.replaceAll(s.map { it.toEntity() }, a.map { it.toEntity() }, e.map { it.copy(id = 0).toEntity() })

    companion object {
        private fun day(e: Long?) = e?.let(LocalDate::ofEpochDay)
        fun StaffEntity.toDomain() = PayType.fromCode(payType)?.let { Staff(id, name, phone, role, it, ratePaise, LocalDate.ofEpochDay(joinEpochDay), day(leftEpochDay), note) }
        fun Staff.toEntity() = StaffEntity(id, name, phone, role, payType.code, ratePaise, joinDate.toEpochDay(), leftDate?.toEpochDay(), note)
        fun AttendanceEntity.toDomain() = Mark.fromCode(mark)?.let { Attendance(staffId, LocalDate.ofEpochDay(epochDay), it) }
        fun Attendance.toEntity() = AttendanceEntity(staffId, date.toEpochDay(), mark.code)
        fun EntryEntity.toDomain() = EntryKind.fromCode(kind)?.let { Entry(id, staffId, it, LocalDate.ofEpochDay(epochDay), amountPaise, note) }
        fun Entry.toEntity() = EntryEntity(id, staffId, kind.code, date.toEpochDay(), amountPaise, note)
    }
}
