package com.mayank.padhaiplan.data

import com.mayank.padhaiplan.data.db.SessionEntity
import com.mayank.padhaiplan.data.db.StudyDao
import com.mayank.padhaiplan.data.db.SubjectEntity
import com.mayank.padhaiplan.data.db.TimerEntity
import com.mayank.padhaiplan.data.db.TopicEntity
import com.mayank.padhaiplan.domain.Session
import com.mayank.padhaiplan.domain.Subject
import com.mayank.padhaiplan.domain.Topic
import com.mayank.padhaiplan.domain.Validation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class RunningTimer(val subjectId: Long, val startedAt: Instant)

class StudyRepository(private val dao: StudyDao) {
    val subjects: Flow<List<Subject>> = dao.observeSubjects().map { l -> l.map { it.toDomain() } }
    val topics: Flow<List<Topic>> = dao.observeTopics().map { l -> l.map { it.toDomain() } }
    val sessions: Flow<List<Session>> = dao.observeSessions().map { l -> l.map { it.toDomain() } }
    val timer: Flow<RunningTimer?> = dao.observeTimer().map { t -> t?.let { RunningTimer(it.subjectId, Instant.ofEpochMilli(it.startedAtMillis)) } }
    val subjectCount: Flow<Int> = dao.observeSubjectCount()

    suspend fun subject(id: Long) = dao.subject(id)?.toDomain()
    suspend fun saveSubject(s: Subject): Long = dao.upsertSubject(s.toEntity()).let { if (it == -1L) s.id else it }
    suspend fun deleteSubject(id: Long) = dao.deleteSubject(id)
    suspend fun saveTopic(t: Topic): Long = dao.upsertTopic(t.toEntity()).let { if (it == -1L) t.id else it }
    suspend fun deleteTopic(id: Long) = dao.deleteTopic(id)
    suspend fun saveSession(s: Session): Long = dao.upsertSession(s.toEntity()).let { if (it == -1L) s.id else it }
    suspend fun deleteSession(id: Long) = dao.deleteSession(id)

    suspend fun startTimer(subjectId: Long, now: Instant) = dao.setTimer(TimerEntity(1, subjectId, now.toEpochMilli()))

    /** Stops the timer; a run of at least one minute becomes a session dated the day it started. Returns its minutes. */
    suspend fun stopTimer(t: RunningTimer, now: Instant, zone: ZoneId, save: Boolean = true): Int {
        val minutes = ((now.toEpochMilli() - t.startedAt.toEpochMilli()) / 60_000L).toInt().coerceIn(0, Validation.MINUTES_MAX)
        val day = t.startedAt.atZone(zone).toLocalDate()
        dao.stopTimer(if (save && minutes >= 1) Session(0, t.subjectId, day, minutes).toEntity() else null)
        return minutes
    }

    suspend fun snapshot() = Triple(dao.subjects().map { it.toDomain() }, dao.topics().map { it.toDomain() }, dao.sessions().map { it.toDomain() })
    suspend fun replaceAll(s: List<Subject>, t: List<Topic>, x: List<Session>) =
        dao.replaceAll(s.map { it.toEntity() }, t.map { it.copy(id = 0).toEntity() }, x.map { it.copy(id = 0).toEntity() })

    companion object {
        private fun day(e: Long?) = e?.let(LocalDate::ofEpochDay)
        fun SubjectEntity.toDomain() = Subject(id, name, colorIndex, emojiIndex, day(examEpochDay), weeklyGoalMinutes)
        fun Subject.toEntity() = SubjectEntity(id, name, colorIndex, emojiIndex, examDate?.toEpochDay(), weeklyGoalMinutes)
        fun TopicEntity.toDomain() = Topic(id, subjectId, title, day(dueEpochDay), day(doneEpochDay), revisions)
        fun Topic.toEntity() = TopicEntity(id, subjectId, title, dueDate?.toEpochDay(), doneOn?.toEpochDay(), revisions)
        fun SessionEntity.toDomain() = Session(id, subjectId, LocalDate.ofEpochDay(epochDay), minutes, note)
        fun Session.toEntity() = SessionEntity(id, subjectId, date.toEpochDay(), minutes, note)
    }
}
