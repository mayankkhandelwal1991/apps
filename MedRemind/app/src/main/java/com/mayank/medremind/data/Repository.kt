package com.mayank.medremind.data

import com.mayank.medremind.data.db.DoseEntity
import com.mayank.medremind.data.db.MedDao
import com.mayank.medremind.data.db.MedicineEntity
import com.mayank.medremind.data.db.PersonEntity
import com.mayank.medremind.domain.DoseLog
import com.mayank.medremind.domain.DoseStatus
import com.mayank.medremind.domain.Food
import com.mayank.medremind.domain.Form
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.domain.Person
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class MedRepository(private val dao: MedDao) {
    val people: Flow<List<Person>> = dao.observePeople().map { l -> l.map { it.toDomain() } }
    val medicines: Flow<List<Medicine>> = dao.observeMedicines().map { l -> l.mapNotNull { it.toDomain() } }
    val medicineCount: Flow<Int> = dao.observeMedicineCount()

    fun doses(from: LocalDate, to: LocalDate): Flow<List<DoseLog>> = dao.observeDoses(from.toEpochDay(), to.toEpochDay()).map { l -> l.mapNotNull { it.toDomain() } }
    fun dosesOf(id: Long, limit: Int = 60): Flow<List<DoseLog>> = dao.observeDosesOf(id, limit).map { l -> l.mapNotNull { it.toDomain() } }
    suspend fun dosesBetween(from: LocalDate, to: LocalDate) = dao.doses(from.toEpochDay(), to.toEpochDay()).mapNotNull { it.toDomain() }
    suspend fun allPeople() = dao.people().map { it.toDomain() }
    suspend fun allMedicines() = dao.medicines().mapNotNull { it.toDomain() }

    suspend fun savePerson(p: Person) = dao.upsertPerson(p.toEntity())
    suspend fun deletePerson(id: Long) = dao.deletePerson(id)

    suspend fun medicine(id: Long) = dao.medicine(id)?.toDomain()
    suspend fun saveMedicine(m: Medicine) = dao.upsertMedicine(m.toEntity())
    suspend fun deleteMedicine(id: Long) = dao.deleteMedicine(id)
    suspend fun setPaused(id: Long, paused: Boolean) = dao.setPaused(id, paused)
    suspend fun addStock(id: Long, milli: Long) = dao.changeStock(id, milli)

    /** [status] null clears the mark. */
    suspend fun mark(id: Long, d: LocalDate, minute: Int, status: DoseStatus?, at: LocalDateTime) =
        dao.markDose(id, d.toEpochDay(), minute, status?.code, at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), DoseStatus.TAKEN.code)

    data class Snapshot(val people: List<Person>, val meds: List<Medicine>, val logs: List<DoseLog>)

    suspend fun snapshot() = Snapshot(allPeople(), allMedicines(), dao.allDoses().mapNotNull { it.toDomain() })
    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.people.map { it.toEntity() }, s.meds.map { it.toEntity() }, s.logs.map { it.toEntity() })

    companion object {
        fun PersonEntity.toDomain() = Person(id, name, emoji)
        fun Person.toEntity() = PersonEntity(id, name, emoji)
        fun MedicineEntity.toDomain(): Medicine? {
            val f = Form.fromCode(form) ?: return null
            val fd = Food.fromCode(food) ?: Food.ANY
            val t = times.split(' ').mapNotNull { it.toIntOrNull() }.filter { it in 0 until 1440 }.distinct().sorted()
            return Medicine(id, personId, name, f, dose, t, days, fd, LocalDate.ofEpochDay(startEpochDay), endEpochDay?.let(LocalDate::ofEpochDay), stock, refillAt, note, paused)
        }
        fun Medicine.toEntity() = MedicineEntity(id, personId, name, form.code, dose, times.joinToString(" "), days, food.code, start.toEpochDay(), end?.toEpochDay(), stock, refillAt, note, paused)
        fun DoseEntity.toDomain() = DoseStatus.fromCode(status)?.let {
            DoseLog(medicineId, LocalDate.ofEpochDay(epochDay), minute, it, LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(atMillis), ZoneId.systemDefault()))
        }
        fun DoseLog.toEntity() = DoseEntity(medicineId, date.toEpochDay(), minute, status.code, at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
    }
}
