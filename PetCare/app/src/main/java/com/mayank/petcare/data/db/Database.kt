package com.mayank.petcare.data.db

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

/** Dates are epoch days; null when not set. */
@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val species: String, val breed: String, val sex: String, val birthEpochDay: Long?, val vet: String, val vetPhone: String, val note: String, val archived: Boolean,
)

@Entity(tableName = "records", indices = [Index("petId")])
data class RecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long, val kind: String, val title: String, val epochDay: Long, val costPaise: Long, val nextDueEpochDay: Long?, val note: String,
)

@Entity(tableName = "weights", indices = [Index("petId")])
data class WeightEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val petId: Long, val epochDay: Long, val grams: Int)

@Dao
interface PetDao {
    @Query("SELECT * FROM pets ORDER BY archived, id") fun observePets(): Flow<List<PetEntity>>
    @Query("SELECT * FROM pets ORDER BY id") suspend fun pets(): List<PetEntity>
    @Upsert suspend fun upsertPet(p: PetEntity): Long
    @Query("UPDATE pets SET archived = :archived WHERE id = :id") suspend fun setArchived(id: Long, archived: Boolean)

    @Query("SELECT * FROM records ORDER BY epochDay DESC, id DESC") fun observeRecords(): Flow<List<RecordEntity>>
    @Query("SELECT * FROM records ORDER BY id") suspend fun records(): List<RecordEntity>
    @Upsert suspend fun upsertRecord(r: RecordEntity): Long
    @Query("DELETE FROM records WHERE id = :id") suspend fun deleteRecord(id: Long)

    @Query("SELECT * FROM weights ORDER BY epochDay DESC, id DESC") fun observeWeights(): Flow<List<WeightEntity>>
    @Query("SELECT * FROM weights ORDER BY id") suspend fun weights(): List<WeightEntity>
    @Upsert suspend fun upsertWeight(w: WeightEntity): Long
    @Query("DELETE FROM weights WHERE id = :id") suspend fun deleteWeight(id: Long)

    @Query("DELETE FROM records WHERE petId = :id") suspend fun deleteRecordsOf(id: Long)
    @Query("DELETE FROM weights WHERE petId = :id") suspend fun deleteWeightsOf(id: Long)
    @Query("DELETE FROM pets WHERE id = :id") suspend fun deletePetRow(id: Long)
    @Transaction
    suspend fun deletePet(id: Long) { deleteRecordsOf(id); deleteWeightsOf(id); deletePetRow(id) }

    @Query("DELETE FROM pets") suspend fun clearPets()
    @Query("DELETE FROM records") suspend fun clearRecords()
    @Query("DELETE FROM weights") suspend fun clearWeights()
    @Insert suspend fun insertPets(l: List<PetEntity>)
    @Insert suspend fun insertRecords(l: List<RecordEntity>)
    @Insert suspend fun insertWeights(l: List<WeightEntity>)

    @Transaction
    suspend fun replaceAll(p: List<PetEntity>, r: List<RecordEntity>, w: List<WeightEntity>) {
        clearWeights(); clearRecords(); clearPets()
        insertPets(p); insertRecords(r); insertWeights(w)
    }

    @Query("SELECT (SELECT COUNT(*) FROM pets) + (SELECT COUNT(*) FROM records)") fun observeCount(): Flow<Int>
}

@Database(entities = [PetEntity::class, RecordEntity::class, WeightEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): PetDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "petcare.db").build()
    }
}
