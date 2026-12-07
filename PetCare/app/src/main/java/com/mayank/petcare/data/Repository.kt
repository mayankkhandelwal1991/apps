package com.mayank.petcare.data

import com.mayank.petcare.data.db.PetDao
import com.mayank.petcare.data.db.PetEntity
import com.mayank.petcare.data.db.RecordEntity
import com.mayank.petcare.data.db.WeightEntity
import com.mayank.petcare.domain.Kind
import com.mayank.petcare.domain.Pet
import com.mayank.petcare.domain.Record
import com.mayank.petcare.domain.Sex
import com.mayank.petcare.domain.Species
import com.mayank.petcare.domain.Weight
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class PetRepository(private val dao: PetDao) {
    val pets: Flow<List<Pet>> = dao.observePets().map { l -> l.map { it.toDomain() } }
    val records: Flow<List<Record>> = dao.observeRecords().map { l -> l.map { it.toDomain() } }
    val weights: Flow<List<Weight>> = dao.observeWeights().map { l -> l.map { it.toDomain() } }
    val count: Flow<Int> = dao.observeCount()

    suspend fun savePet(p: Pet): Long = dao.upsertPet(p.toEntity()).let { if (p.id > 0) p.id else it }
    suspend fun setArchived(id: Long, v: Boolean) = dao.setArchived(id, v)
    suspend fun deletePet(id: Long) = dao.deletePet(id)
    suspend fun saveRecord(r: Record) = dao.upsertRecord(r.toEntity())
    suspend fun deleteRecord(id: Long) = dao.deleteRecord(id)
    suspend fun saveWeight(w: Weight) = dao.upsertWeight(w.toEntity())
    suspend fun deleteWeight(id: Long) = dao.deleteWeight(id)

    data class Snapshot(val pets: List<Pet>, val records: List<Record>, val weights: List<Weight>)

    suspend fun snapshot() = Snapshot(dao.pets().map { it.toDomain() }, dao.records().map { it.toDomain() }, dao.weights().map { it.toDomain() })

    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.pets.map { it.toEntity() }, s.records.map { it.copy(id = 0).toEntity() }, s.weights.map { it.copy(id = 0).toEntity() })

    companion object {
        fun PetEntity.toDomain() = Pet(id, name, Species.fromCode(species) ?: Species.OTHER, breed, Sex.fromCode(sex) ?: Sex.UNKNOWN,
            birthEpochDay?.let(LocalDate::ofEpochDay), vet, vetPhone, note, archived)
        fun Pet.toEntity() = PetEntity(id, name, species.code, breed, sex.code, birth?.toEpochDay(), vet, vetPhone, note, archived)
        fun RecordEntity.toDomain() = Record(id, petId, Kind.fromCode(kind) ?: Kind.OTHER, title, LocalDate.ofEpochDay(epochDay), costPaise, nextDueEpochDay?.let(LocalDate::ofEpochDay), note)
        fun Record.toEntity() = RecordEntity(id, petId, kind.code, title, date.toEpochDay(), costPaise, nextDue?.toEpochDay(), note)
        fun WeightEntity.toDomain() = Weight(id, petId, LocalDate.ofEpochDay(epochDay), grams)
        fun Weight.toEntity() = WeightEntity(id, petId, date.toEpochDay(), grams)
    }
}
