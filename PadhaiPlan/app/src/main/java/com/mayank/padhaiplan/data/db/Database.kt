package com.mayank.padhaiplan.data.db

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

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val colorIndex: Int, val emojiIndex: Int, val examEpochDay: Long?, val weeklyGoalMinutes: Int,
)

@Entity(tableName = "topics", indices = [Index("subjectId")])
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long, val title: String, val dueEpochDay: Long?, val doneEpochDay: Long?, val revisions: Int,
)

@Entity(tableName = "sessions", indices = [Index("subjectId"), Index("epochDay")])
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long, val epochDay: Long, val minutes: Int, val note: String,
)

/** The running study timer (at most one row, id 1). */
@Entity(tableName = "timer")
data class TimerEntity(@PrimaryKey val id: Int = 1, val subjectId: Long, val startedAtMillis: Long)

@Dao
interface StudyDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE") fun observeSubjects(): Flow<List<SubjectEntity>>
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE") suspend fun subjects(): List<SubjectEntity>
    @Query("SELECT * FROM subjects WHERE id = :id") suspend fun subject(id: Long): SubjectEntity?
    @Upsert suspend fun upsertSubject(s: SubjectEntity): Long
    @Query("DELETE FROM subjects WHERE id = :id") suspend fun deleteSubjectRow(id: Long)
    @Query("DELETE FROM topics WHERE subjectId = :id") suspend fun deleteTopicsOf(id: Long)
    @Query("DELETE FROM sessions WHERE subjectId = :id") suspend fun deleteSessionsOf(id: Long)
    @Query("DELETE FROM timer WHERE subjectId = :id") suspend fun deleteTimerOf(id: Long)

    @Transaction
    suspend fun deleteSubject(id: Long) { deleteTopicsOf(id); deleteSessionsOf(id); deleteTimerOf(id); deleteSubjectRow(id) }

    @Query("SELECT * FROM topics ORDER BY doneEpochDay IS NOT NULL, dueEpochDay IS NULL, dueEpochDay, id") fun observeTopics(): Flow<List<TopicEntity>>
    @Query("SELECT * FROM topics ORDER BY id") suspend fun topics(): List<TopicEntity>
    @Upsert suspend fun upsertTopic(t: TopicEntity): Long
    @Query("DELETE FROM topics WHERE id = :id") suspend fun deleteTopic(id: Long)

    @Query("SELECT * FROM sessions ORDER BY epochDay DESC, id DESC") fun observeSessions(): Flow<List<SessionEntity>>
    @Query("SELECT * FROM sessions ORDER BY epochDay, id") suspend fun sessions(): List<SessionEntity>
    @Upsert suspend fun upsertSession(s: SessionEntity): Long
    @Query("DELETE FROM sessions WHERE id = :id") suspend fun deleteSession(id: Long)

    @Query("SELECT * FROM timer WHERE id = 1") fun observeTimer(): Flow<TimerEntity?>
    @Upsert suspend fun setTimer(t: TimerEntity)
    @Query("DELETE FROM timer") suspend fun clearTimer()

    @Transaction
    suspend fun stopTimer(session: SessionEntity?) { clearTimer(); session?.let { upsertSession(it) } }

    @Query("SELECT COUNT(*) FROM subjects") fun observeSubjectCount(): Flow<Int>

    @Query("DELETE FROM subjects") suspend fun clearSubjects()
    @Query("DELETE FROM topics") suspend fun clearTopics()
    @Query("DELETE FROM sessions") suspend fun clearSessions()
    @Insert suspend fun insertSubjects(l: List<SubjectEntity>)
    @Insert suspend fun insertTopics(l: List<TopicEntity>)
    @Insert suspend fun insertSessions(l: List<SessionEntity>)

    @Transaction
    suspend fun replaceAll(s: List<SubjectEntity>, t: List<TopicEntity>, x: List<SessionEntity>) {
        clearTimer(); clearSessions(); clearTopics(); clearSubjects()
        insertSubjects(s); insertTopics(t); insertSessions(x)
    }
}

@Database(entities = [SubjectEntity::class, TopicEntity::class, SessionEntity::class, TimerEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): StudyDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "padhaiplan.db").build()
    }
}
