package com.mayank.docsafe.data.db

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

@Entity(tableName = "docs", indices = [Index("expiryEpochDay")])
data class DocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String, val category: String, val owner: String, val number: String,
    val expiryEpochDay: Long?, val remindDays: Int, val note: String, val createdEpochDay: Long,
)

@Entity(tableName = "photos", indices = [Index("docId")])
data class PhotoEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val docId: Long, val file: String, val position: Int)

@Dao
interface DocDao {
    @Query("SELECT * FROM docs ORDER BY expiryEpochDay IS NULL, expiryEpochDay, title COLLATE NOCASE") fun observeDocs(): Flow<List<DocEntity>>
    @Query("SELECT * FROM docs ORDER BY id") suspend fun docs(): List<DocEntity>
    @Query("SELECT * FROM docs WHERE id = :id") suspend fun doc(id: Long): DocEntity?
    @Upsert suspend fun upsertDoc(d: DocEntity): Long
    @Query("UPDATE docs SET expiryEpochDay = :day WHERE id = :id") suspend fun setExpiry(id: Long, day: Long?)
    @Query("DELETE FROM docs WHERE id = :id") suspend fun deleteDocRow(id: Long)
    @Query("DELETE FROM photos WHERE docId = :id") suspend fun deletePhotosOf(id: Long)

    @Transaction
    suspend fun deleteDoc(id: Long) { deletePhotosOf(id); deleteDocRow(id) }

    @Query("SELECT * FROM photos ORDER BY docId, position, id") fun observePhotos(): Flow<List<PhotoEntity>>
    @Query("SELECT * FROM photos WHERE docId = :id ORDER BY position, id") suspend fun photosOf(id: Long): List<PhotoEntity>
    @Query("SELECT file FROM photos") suspend fun allPhotoFiles(): List<String>
    @Insert suspend fun insertPhoto(p: PhotoEntity): Long
    @Query("DELETE FROM photos WHERE id = :id") suspend fun deletePhoto(id: Long)

    @Query("SELECT COUNT(*) FROM docs") fun observeDocCount(): Flow<Int>

    @Query("DELETE FROM docs") suspend fun clearDocs()
    @Query("DELETE FROM photos") suspend fun clearPhotos()
    @Insert suspend fun insertDocs(l: List<DocEntity>)

    /** Restore keeps no photos (they are not in the backup file). */
    @Transaction
    suspend fun replaceAll(l: List<DocEntity>) { clearPhotos(); clearDocs(); insertDocs(l) }
}

@Database(entities = [DocEntity::class, PhotoEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): DocDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "docsafe.db").build()
    }
}
