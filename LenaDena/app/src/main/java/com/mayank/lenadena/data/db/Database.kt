package com.mayank.lenadena.data.db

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
data class PersonEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val phone: String, val note: String)

/** Dates are epoch days; dueEpochDay is null when not set. */
@Entity(tableName = "entries", indices = [Index("personId")])
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long, val dir: String, val amountPaise: Long, val epochDay: Long, val note: String, val dueEpochDay: Long?,
)

@Dao
interface LedgerDao {
    @Query("SELECT * FROM people ORDER BY name COLLATE NOCASE") fun observePeople(): Flow<List<PersonEntity>>
    @Query("SELECT * FROM people ORDER BY id") suspend fun people(): List<PersonEntity>
    @Upsert suspend fun upsertPerson(p: PersonEntity): Long

    @Query("SELECT * FROM entries ORDER BY epochDay DESC, id DESC") fun observeEntries(): Flow<List<EntryEntity>>
    @Query("SELECT * FROM entries ORDER BY id") suspend fun entries(): List<EntryEntity>
    @Upsert suspend fun upsertEntry(e: EntryEntity): Long
    @Query("DELETE FROM entries WHERE id = :id") suspend fun deleteEntry(id: Long)

    @Query("DELETE FROM entries WHERE personId = :id") suspend fun deleteEntriesOf(id: Long)
    @Query("DELETE FROM people WHERE id = :id") suspend fun deletePersonRow(id: Long)
    @Transaction
    suspend fun deletePerson(id: Long) { deleteEntriesOf(id); deletePersonRow(id) }

    @Query("DELETE FROM people") suspend fun clearPeople()
    @Query("DELETE FROM entries") suspend fun clearEntries()
    @Insert suspend fun insertPeople(l: List<PersonEntity>)
    @Insert suspend fun insertEntries(l: List<EntryEntity>)

    @Transaction
    suspend fun replaceAll(p: List<PersonEntity>, e: List<EntryEntity>) { clearEntries(); clearPeople(); insertPeople(p); insertEntries(e) }

    @Query("SELECT COUNT(*) FROM entries") fun observeCount(): Flow<Int>
}

@Database(entities = [PersonEntity::class, EntryEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): LedgerDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "lenadena.db").build()
    }
}
