package com.mayank.lenadena.data

import com.mayank.lenadena.data.db.EntryEntity
import com.mayank.lenadena.data.db.LedgerDao
import com.mayank.lenadena.data.db.PersonEntity
import com.mayank.lenadena.domain.Dir
import com.mayank.lenadena.domain.Entry
import com.mayank.lenadena.domain.Person
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class LedgerRepository(private val dao: LedgerDao) {
    val people: Flow<List<Person>> = dao.observePeople().map { l -> l.map { it.toDomain() } }
    val entries: Flow<List<Entry>> = dao.observeEntries().map { l -> l.map { it.toDomain() } }
    val count: Flow<Int> = dao.observeCount()

    suspend fun savePerson(p: Person): Long = dao.upsertPerson(p.toEntity()).let { if (p.id > 0) p.id else it }
    suspend fun deletePerson(id: Long) = dao.deletePerson(id)
    suspend fun saveEntry(e: Entry) = dao.upsertEntry(e.toEntity())
    suspend fun deleteEntry(id: Long) = dao.deleteEntry(id)

    data class Snapshot(val people: List<Person>, val entries: List<Entry>)
    suspend fun snapshot() = Snapshot(dao.people().map { it.toDomain() }, dao.entries().map { it.toDomain() })
    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.people.map { it.toEntity() }, s.entries.map { it.copy(id = 0).toEntity() })

    companion object {
        fun PersonEntity.toDomain() = Person(id, name, phone, note)
        fun Person.toEntity() = PersonEntity(id, name, phone, note)
        fun EntryEntity.toDomain() = Entry(id, personId, Dir.fromCode(dir) ?: Dir.GAVE, amountPaise, LocalDate.ofEpochDay(epochDay), note, dueEpochDay?.let(LocalDate::ofEpochDay))
        fun Entry.toEntity() = EntryEntity(id, personId, dir.code, amountPaise, date.toEpochDay(), note, dueDate?.toEpochDay())
    }
}
