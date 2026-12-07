package com.mayank.medremind.data.db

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

@Entity(tableName = "people")
data class PersonEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val emoji: String)

/** [times] are minutes of the day separated by spaces. Quantities in thousandths. */
@Entity(tableName = "medicines", indices = [Index("personId")])
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long, val name: String, val form: String, val dose: Long, val times: String, val days: Int, val food: String,
    val startEpochDay: Long, val endEpochDay: Long?, val stock: Long?, val refillAt: Long, val note: String, val paused: Boolean,
)

@Entity(tableName = "doses", primaryKeys = ["medicineId", "epochDay", "minute"], indices = [Index("epochDay")])
data class DoseEntity(val medicineId: Long, val epochDay: Long, val minute: Int, val status: String, val atMillis: Long)

@Dao
interface MedDao {
    @Query("SELECT * FROM people ORDER BY id") fun observePeople(): Flow<List<PersonEntity>>
    @Query("SELECT * FROM people ORDER BY id") suspend fun people(): List<PersonEntity>
    @Upsert suspend fun upsertPerson(p: PersonEntity): Long

    @Query("SELECT * FROM medicines ORDER BY paused, name COLLATE NOCASE") fun observeMedicines(): Flow<List<MedicineEntity>>
    @Query("SELECT * FROM medicines ORDER BY id") suspend fun medicines(): List<MedicineEntity>
    @Query("SELECT * FROM medicines WHERE id = :id") suspend fun medicine(id: Long): MedicineEntity?
    @Upsert suspend fun upsertMedicine(m: MedicineEntity): Long
    @Query("UPDATE medicines SET stock = stock + :delta WHERE id = :id AND stock IS NOT NULL") suspend fun changeStock(id: Long, delta: Long)
    @Query("UPDATE medicines SET paused = :paused WHERE id = :id") suspend fun setPaused(id: Long, paused: Boolean)

    @Query("SELECT * FROM doses WHERE epochDay BETWEEN :from AND :to") fun observeDoses(from: Long, to: Long): Flow<List<DoseEntity>>
    @Query("SELECT * FROM doses WHERE epochDay BETWEEN :from AND :to") suspend fun doses(from: Long, to: Long): List<DoseEntity>
    @Query("SELECT * FROM doses WHERE medicineId = :mid ORDER BY epochDay DESC, minute DESC LIMIT :limit") fun observeDosesOf(mid: Long, limit: Int): Flow<List<DoseEntity>>
    @Query("SELECT * FROM doses") suspend fun allDoses(): List<DoseEntity>
    @Query("SELECT * FROM doses WHERE medicineId = :mid AND epochDay = :day AND minute = :minute") suspend fun dose(mid: Long, day: Long, minute: Int): DoseEntity?
    @Upsert suspend fun upsertDose(d: DoseEntity)
    @Query("DELETE FROM doses WHERE medicineId = :mid AND epochDay = :day AND minute = :minute") suspend fun deleteDose(mid: Long, day: Long, minute: Int)

    /** Marks a dose; taking it uses one dose from the stock, un-taking puts it back. [status] null clears the mark. */
    @Transaction
    suspend fun markDose(mid: Long, day: Long, minute: Int, status: String?, atMillis: Long, taken: String) {
        val m = medicine(mid) ?: return
        val old = dose(mid, day, minute)
        if (old?.status == taken && status != taken) changeStock(mid, m.dose)
        if (old?.status != taken && status == taken) changeStock(mid, -m.dose)
        if (status == null) deleteDose(mid, day, minute) else upsertDose(DoseEntity(mid, day, minute, status, atMillis))
    }

    @Query("DELETE FROM medicines WHERE id = :id") suspend fun deleteMedicineRow(id: Long)
    @Query("DELETE FROM doses WHERE medicineId = :id") suspend fun deleteDosesOf(id: Long)
    @Transaction
    suspend fun deleteMedicine(id: Long) { deleteDosesOf(id); deleteMedicineRow(id) }

    @Query("SELECT id FROM medicines WHERE personId = :pid") suspend fun medicineIdsOf(pid: Long): List<Long>
    @Query("DELETE FROM people WHERE id = :id") suspend fun deletePersonRow(id: Long)
    @Transaction
    suspend fun deletePerson(id: Long) { medicineIdsOf(id).forEach { deleteMedicine(it) }; deletePersonRow(id) }

    @Query("DELETE FROM people") suspend fun clearPeople()
    @Query("DELETE FROM medicines") suspend fun clearMedicines()
    @Query("DELETE FROM doses") suspend fun clearDoses()
    @Insert suspend fun insertPeople(l: List<PersonEntity>)
    @Insert suspend fun insertMedicines(l: List<MedicineEntity>)
    @Insert suspend fun insertDoses(l: List<DoseEntity>)

    @Transaction
    suspend fun replaceAll(p: List<PersonEntity>, m: List<MedicineEntity>, d: List<DoseEntity>) {
        clearDoses(); clearMedicines(); clearPeople()
        insertPeople(p); insertMedicines(m); insertDoses(d)
    }

    @Query("SELECT COUNT(*) FROM medicines") fun observeMedicineCount(): Flow<Int>
}

@Database(entities = [PersonEntity::class, MedicineEntity::class, DoseEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): MedDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "medremind.db").build()
    }
}
