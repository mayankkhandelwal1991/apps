package com.mayank.followup.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.followup.data.LeadRepository
import com.mayank.followup.data.prefs.PreferenceStore
import com.mayank.followup.domain.FollowUps
import com.mayank.followup.domain.Lead
import com.mayank.followup.domain.Money
import com.mayank.followup.domain.Stage
import com.mayank.followup.domain.Template
import com.mayank.followup.domain.Touch
import com.mayank.followup.domain.TouchKind
import com.mayank.followup.domain.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

// ---------------------------------------------------------------- today (home)

data class TodayState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val due: List<Lead> = emptyList(),
    val upcoming: List<Lead> = emptyList(),
    val unplanned: List<Lead> = emptyList(),
    val openCount: Int = 0,
    val openValue: Long = 0,
    val wonThisMonth: Int = 0,
    val remindersOn: Boolean = true,
    val hasLeads: Boolean = false,
) {
    val overdue: Int get() = due.count { it.next!! < today }
}

class TodayViewModel(private val repo: LeadRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    val state: StateFlow<TodayState> = combine(repo.leads, repo.touches, prefs.prefs) { l, t, p ->
        val today = LocalDate.now(clock)
        val open = l.filter { it.stage.open }
        val wonIds = l.filter { it.stage == Stage.WON }.map { it.id }.toSet()
        // "won this month": won leads touched this month (we do not store the date a stage changed)
        val won = t.filter { it.leadId in wonIds && it.date.year == today.year && it.date.month == today.month }.map { it.leadId }.toSet().size
        TodayState(false, today, FollowUps.due(l, today), FollowUps.upcoming(l, today), FollowUps.unplanned(l),
            open.size, open.sumOf { it.valuePaise ?: 0 }, won, p.remindersOn, l.isNotEmpty())
    }.stateIn(viewModelScope, WhileSubscribed, TodayState())

    /** "Done" from the list: logs a contact today and moves the follow-up [days] ahead (null = no date). */
    fun done(l: Lead, kind: TouchKind, days: Long?) = viewModelScope.launch {
        val today = LocalDate.now(clock)
        repo.saveTouch(Touch(0, l.id, kind, today))
        repo.setNext(l.id, days?.let(today::plusDays))
    }
}

// ---------------------------------------------------------------- all leads

/** null filter = all open leads. */
data class LeadsState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val query: String = "", val stage: Stage? = null,
                      val leads: List<Lead> = emptyList(), val counts: Map<Stage, Int> = emptyMap(), val total: Int = 0)

class LeadsViewModel(repo: LeadRepository, private val clock: Clock) : ViewModel() {
    private val query = MutableStateFlow("")
    private val stage = MutableStateFlow<Stage?>(null)

    val state: StateFlow<LeadsState> = combine(repo.leads, query, stage) { l, q, s ->
        val needle = q.trim().lowercase()
        val digits = needle.filter(Char::isDigit)
        val shown = l.filter { if (s == null) it.stage.open else it.stage == s }
            .filter { needle.isEmpty() || it.name.lowercase().contains(needle) || it.tag.lowercase().contains(needle) || (digits.length >= 3 && it.phone.contains(digits)) }
            .sortedWith(compareBy<Lead>({ it.next == null }, { it.next }, { it.name.lowercase() }))
        LeadsState(false, LocalDate.now(clock), q, s, shown, l.groupingBy { it.stage }.eachCount(), l.size)
    }.stateIn(viewModelScope, WhileSubscribed, LeadsState())

    fun setQuery(v: String) { query.value = v.take(40) }
    fun setStage(s: Stage?) { stage.value = s }
}

// ---------------------------------------------------------------- one lead

data class LeadState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val lead: Lead? = null,
    val touches: List<Touch> = emptyList(),
    val templates: List<Template> = emptyList(),
)

class LeadViewModel(private val repo: LeadRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<LeadState> = combine(repo.leads, repo.touches, repo.templates) { l, t, m ->
        LeadState(false, LocalDate.now(clock), l.firstOrNull { it.id == id }, t.filter { it.leadId == id }, m)
    }.stateIn(viewModelScope, WhileSubscribed, LeadState())

    fun setNext(d: LocalDate?) = viewModelScope.launch { repo.setNext(id, d) }

    /** Closing a lead (won / lost) clears its follow-up date. */
    fun setStage(s: Stage) = viewModelScope.launch {
        repo.setStage(id, s)
        if (!s.open) repo.setNext(id, null)
    }

    /** Logs a WhatsApp message or call made just now. */
    fun logContact(kind: TouchKind, note: String = "") = viewModelScope.launch {
        repo.saveTouch(Touch(0, id, kind, LocalDate.now(clock), Validation.cleanMultiline(note, Validation.NOTE_MAX)))
        // first contact moves a new lead on to "talking"
        val l = state.value.lead
        if (l != null && l.stage == Stage.NEW) repo.setStage(id, Stage.TALKING)
    }

    fun saveTouch(existing: Touch?, kind: TouchKind, date: LocalDate, note: String) = viewModelScope.launch {
        if (date > LocalDate.now(clock)) return@launch
        repo.saveTouch(Touch(existing?.id ?: 0, id, kind, date, Validation.cleanMultiline(note, Validation.NOTE_MAX)))
    }

    fun deleteTouch(t: Touch) = viewModelScope.launch { repo.deleteTouch(t.id) }
    fun deleteLead() = viewModelScope.launch { repo.deleteLead(id) }
}

// ---------------------------------------------------------------- lead edit

data class LeadEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val phone: String = "", val tag: String = "", val stage: Stage = Stage.NEW, val value: String = "",
    val hasNext: Boolean = true, val next: LocalDate = LocalDate.MIN, val note: String = "", val created: LocalDate = LocalDate.MIN,
    val nameError: Boolean = false, val phoneError: Boolean = false, val valueError: Boolean = false, val savedId: Long? = null,
)

class LeadEditViewModel(private val repo: LeadRepository, clock: Clock, private val id: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(LeadEditState(next = today.plusDays(1), created = today))
    val state: StateFlow<LeadEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val l = if (id > 0) repo.lead(id) else null
            _s.update {
                if (l == null) it.copy(loading = false)
                else it.copy(loading = false, isEdit = true, name = l.name, phone = l.phone, tag = l.tag, stage = l.stage,
                    value = l.valuePaise?.let(Money::toEditable).orEmpty(), hasNext = l.next != null, next = l.next ?: today.plusDays(1),
                    note = l.note, created = l.created)
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setTag(v: String) = _s.update { it.copy(tag = v.take(Validation.TAG_MAX)) }
    fun setStage(s: Stage) = _s.update { it.copy(stage = s, hasNext = if (!s.open) false else it.hasNext) }
    fun setValue(v: String) = _s.update { it.copy(value = v, valueError = false) }
    fun setHasNext(v: Boolean) = _s.update { it.copy(hasNext = v) }
    fun setNext(d: LocalDate) = _s.update { it.copy(next = d) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val phone = Validation.cleanPhone(s.phone)
        val value = if (s.value.isBlank()) null else Money.parseToPaise(s.value)
        val valueBad = s.value.isNotBlank() && value == null
        if (name.isEmpty() || !Validation.phoneOk(phone) || valueBad) {
            _s.update { it.copy(nameError = name.isEmpty(), phoneError = !Validation.phoneOk(phone), valueError = valueBad) }; return@launch
        }
        val saved = repo.saveLead(Lead(if (id > 0) id else 0, name, phone, Validation.cleanText(s.tag, Validation.TAG_MAX), s.stage, value,
            if (s.hasNext && s.stage.open) s.next else null, Validation.cleanMultiline(s.note, Validation.NOTE_MAX), s.created))
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- message templates

class TemplatesViewModel(private val repo: LeadRepository) : ViewModel() {
    val templates: StateFlow<List<Template>?> = repo.templates.stateIn(viewModelScope, WhileSubscribed, null)

    /** False when the title or text is empty. */
    fun save(existing: Template?, title: String, body: String): Boolean {
        val t = Validation.cleanText(title, Validation.TITLE_MAX); val b = Validation.cleanMultiline(body, Validation.BODY_MAX)
        if (t.isEmpty() || b.isEmpty()) return false
        viewModelScope.launch { repo.saveTemplate(Template(existing?.id ?: 0, t, b)) }
        return true
    }

    fun delete(t: Template) = viewModelScope.launch { repo.deleteTemplate(t.id) }
    fun addSuggested(list: List<Pair<String, String>>) = viewModelScope.launch { list.forEach { (t, b) -> repo.saveTemplate(Template(0, t, b)) } }
}
