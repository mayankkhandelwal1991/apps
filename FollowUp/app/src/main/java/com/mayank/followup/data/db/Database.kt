package com.mayank.followup.data.db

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

@Entity(tableName = "leads", indices = [Index("nextEpochDay")])
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val phone: String, val tag: String, val stage: String, val valuePaise: Long?,
    val nextEpochDay: Long?, val note: String, val createdEpochDay: Long,
)

@Entity(tableName = "touches", indices = [Index("leadId")])
data class TouchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val leadId: Long, val kind: String, val epochDay: Long, val note: String,
)

@Entity(tableName = "templates")
data class TemplateEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val body: String)

@Dao
interface LeadDao {
    @Query("SELECT * FROM leads ORDER BY name COLLATE NOCASE") fun observeLeads(): Flow<List<LeadEntity>>
    @Query("SELECT * FROM leads ORDER BY id") suspend fun leads(): List<LeadEntity>
    @Query("SELECT * FROM leads WHERE id = :id") suspend fun lead(id: Long): LeadEntity?
    @Upsert suspend fun upsertLead(l: LeadEntity): Long
    @Query("UPDATE leads SET nextEpochDay = :day WHERE id = :id") suspend fun setNext(id: Long, day: Long?)
    @Query("UPDATE leads SET stage = :stage WHERE id = :id") suspend fun setStage(id: Long, stage: String)
    @Query("DELETE FROM leads WHERE id = :id") suspend fun deleteLeadRow(id: Long)
    @Query("DELETE FROM touches WHERE leadId = :id") suspend fun deleteTouchesOf(id: Long)

    @Transaction
    suspend fun deleteLead(id: Long) { deleteTouchesOf(id); deleteLeadRow(id) }

    @Query("SELECT * FROM touches ORDER BY epochDay DESC, id DESC") fun observeTouches(): Flow<List<TouchEntity>>
    @Query("SELECT * FROM touches ORDER BY epochDay, id") suspend fun touches(): List<TouchEntity>
    @Upsert suspend fun upsertTouch(t: TouchEntity): Long
    @Query("DELETE FROM touches WHERE id = :id") suspend fun deleteTouch(id: Long)

    @Query("SELECT * FROM templates ORDER BY id") fun observeTemplates(): Flow<List<TemplateEntity>>
    @Query("SELECT * FROM templates ORDER BY id") suspend fun templates(): List<TemplateEntity>
    @Upsert suspend fun upsertTemplate(t: TemplateEntity): Long
    @Query("DELETE FROM templates WHERE id = :id") suspend fun deleteTemplate(id: Long)

    @Query("SELECT COUNT(*) FROM leads") fun observeLeadCount(): Flow<Int>

    @Query("DELETE FROM leads") suspend fun clearLeads()
    @Query("DELETE FROM touches") suspend fun clearTouches()
    @Query("DELETE FROM templates") suspend fun clearTemplates()
    @Insert suspend fun insertLeads(l: List<LeadEntity>)
    @Insert suspend fun insertTouches(l: List<TouchEntity>)
    @Insert suspend fun insertTemplates(l: List<TemplateEntity>)

    @Transaction
    suspend fun replaceAll(l: List<LeadEntity>, t: List<TouchEntity>, m: List<TemplateEntity>) {
        clearTouches(); clearLeads(); clearTemplates()
        insertLeads(l); insertTouches(t); insertTemplates(m)
    }
}

@Database(entities = [LeadEntity::class, TouchEntity::class, TemplateEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): LeadDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "followup.db").build()
    }
}
