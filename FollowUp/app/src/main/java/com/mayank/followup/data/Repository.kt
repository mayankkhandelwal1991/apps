package com.mayank.followup.data

import com.mayank.followup.data.db.LeadDao
import com.mayank.followup.data.db.LeadEntity
import com.mayank.followup.data.db.TemplateEntity
import com.mayank.followup.data.db.TouchEntity
import com.mayank.followup.domain.Lead
import com.mayank.followup.domain.Stage
import com.mayank.followup.domain.Template
import com.mayank.followup.domain.Touch
import com.mayank.followup.domain.TouchKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class LeadRepository(private val dao: LeadDao) {
    val leads: Flow<List<Lead>> = dao.observeLeads().map { l -> l.mapNotNull { it.toDomain() } }
    val touches: Flow<List<Touch>> = dao.observeTouches().map { l -> l.mapNotNull { it.toDomain() } }
    val templates: Flow<List<Template>> = dao.observeTemplates().map { l -> l.map { it.toDomain() } }
    val leadCount: Flow<Int> = dao.observeLeadCount()

    suspend fun lead(id: Long) = dao.lead(id)?.toDomain()
    suspend fun saveLead(l: Lead): Long = dao.upsertLead(l.toEntity()).let { if (it == -1L) l.id else it }
    suspend fun deleteLead(id: Long) = dao.deleteLead(id)
    suspend fun setNext(id: Long, day: LocalDate?) = dao.setNext(id, day?.toEpochDay())
    suspend fun setStage(id: Long, s: Stage) = dao.setStage(id, s.code)
    suspend fun saveTouch(t: Touch): Long = dao.upsertTouch(t.toEntity()).let { if (it == -1L) t.id else it }
    suspend fun deleteTouch(id: Long) = dao.deleteTouch(id)
    suspend fun saveTemplate(t: Template): Long = dao.upsertTemplate(t.toEntity()).let { if (it == -1L) t.id else it }
    suspend fun deleteTemplate(id: Long) = dao.deleteTemplate(id)

    suspend fun snapshot() = Triple(dao.leads().mapNotNull { it.toDomain() }, dao.touches().mapNotNull { it.toDomain() }, dao.templates().map { it.toDomain() })
    suspend fun replaceAll(l: List<Lead>, t: List<Touch>, m: List<Template>) =
        dao.replaceAll(l.map { it.toEntity() }, t.map { it.copy(id = 0).toEntity() }, m.map { it.copy(id = 0).toEntity() })

    companion object {
        private fun day(e: Long?) = e?.let(LocalDate::ofEpochDay)
        fun LeadEntity.toDomain() = Stage.fromCode(stage)?.let { Lead(id, name, phone, tag, it, valuePaise, day(nextEpochDay), note, LocalDate.ofEpochDay(createdEpochDay)) }
        fun Lead.toEntity() = LeadEntity(id, name, phone, tag, stage.code, valuePaise, next?.toEpochDay(), note, created.toEpochDay())
        fun TouchEntity.toDomain() = TouchKind.fromCode(kind)?.let { Touch(id, leadId, it, LocalDate.ofEpochDay(epochDay), note) }
        fun Touch.toEntity() = TouchEntity(id, leadId, kind.code, date.toEpochDay(), note)
        fun TemplateEntity.toDomain() = Template(id, title, body)
        fun Template.toEntity() = TemplateEntity(id, title, body)
    }
}
