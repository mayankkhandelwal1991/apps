package com.mayank.medremind.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.medremind.data.MedRepository
import com.mayank.medremind.data.prefs.PreferenceStore
import com.mayank.medremind.domain.Dose
import com.mayank.medremind.domain.DoseLog
import com.mayank.medremind.domain.DoseStatus
import com.mayank.medremind.domain.Food
import com.mayank.medremind.domain.Form
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.domain.Person
import com.mayank.medremind.domain.Qty
import com.mayank.medremind.domain.Schedule
import com.mayank.medremind.domain.Validation
import com.mayank.medremind.reminders.DoseAlarms
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

// ---------------------------------------------------------------- today

data class TodayState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val now: LocalDateTime = LocalDateTime.MIN, val date: LocalDate = LocalDate.MIN,
    val people: List<Person> = emptyList(), val person: Long? = null, val slots: List<Pair<Int, List<Dose>>> = emptyList(),
    val taken: Int = 0, val total: Int = 0, val low: List<Medicine> = emptyList(), val hasMeds: Boolean = false,
    val remindersOn: Boolean = true, val exactOk: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(private val repo: MedRepository, prefs: PreferenceStore, private val alarms: DoseAlarms, private val clock: Clock) : ViewModel() {
    private val date = MutableStateFlow(LocalDate.now(clock))
    private val person = MutableStateFlow<Long?>(null)
    private val exact = MutableStateFlow(alarms.canExact())
    private val logs = date.flatMapLatest { d -> repo.doses(d, d) }
    /** Ticks every minute so "missed" and "now" stay current. */
    private val tick = flow { while (true) { emit(LocalDateTime.now(clock)); delay(60_000) } }

    val state: StateFlow<TodayState> = combine(
        combine(repo.medicines, repo.people, logs) { m, p, l -> Triple(m, p, l) }, prefs.prefs, combine(date, person, exact) { d, pe, e -> Triple(d, pe, e) }, tick,
    ) { (m, p, l), pr, (d, pe, ex), now ->
        val byId = p.associateBy { it.id }
        val all = Schedule.dosesOn(d, m, byId, l).filter { pe == null || it.medicine.personId == pe }
        TodayState(
            false, now.toLocalDate(), now, d, p, pe?.takeIf { it in byId }, all.groupBy { it.minute }.toList(),
            all.count { it.log?.status == DoseStatus.TAKEN }, all.size,
            m.filter { it.lowStock && !it.finished(now.toLocalDate()) && (pe == null || it.personId == pe) }, m.isNotEmpty(), pr.remindersOn, ex,
        )
    }.stateIn(viewModelScope, WhileSubscribed, TodayState())

    fun setDate(d: LocalDate) { if (d <= LocalDate.now(clock).plusDays(7)) date.value = d }
    fun setPerson(id: Long?) { person.value = id }
    fun refreshExact() { exact.value = alarms.canExact() }

    fun mark(d: Dose, status: DoseStatus?) = viewModelScope.launch {
        repo.mark(d.medicine.id, d.date, d.minute, status, LocalDateTime.now(clock))
        clearIfDone(d)
    }

    fun markAll(list: List<Dose>, status: DoseStatus) = viewModelScope.launch {
        val now = LocalDateTime.now(clock)
        list.filter { it.log == null }.forEach { repo.mark(it.medicine.id, it.date, it.minute, status, now) }
        list.firstOrNull()?.let { clearIfDone(it) }
    }

    private suspend fun clearIfDone(d: Dose) {
        if (Schedule.dueAt(d.at, repo.allMedicines(), repo.dosesBetween(d.date, d.date)).isEmpty()) alarms.cancelShown(d.at)
    }
}

// ---------------------------------------------------------------- medicines list

data class MedsState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN,
    val groups: List<Pair<Person, List<Medicine>>> = emptyList(), val hasPeople: Boolean = false, val lowCount: Int = 0,
)

class MedsViewModel(repo: MedRepository, private val clock: Clock) : ViewModel() {
    val state: StateFlow<MedsState> = combine(repo.medicines, repo.people) { m, p ->
        val today = LocalDate.now(clock)
        val groups = p.map { pe ->
            pe to m.filter { it.personId == pe.id }.sortedWith(compareBy<Medicine> { it.paused || it.finished(today) }.thenBy { it.name.lowercase() })
        }.filter { it.second.isNotEmpty() }
        MedsState(false, today, groups, p.isNotEmpty(), m.count { it.lowStock && !it.finished(today) })
    }.stateIn(viewModelScope, WhileSubscribed, MedsState())
}

// ---------------------------------------------------------------- one medicine

/** [days]: the last 14 days, newest first: (date, doses taken, doses scheduled). */
data class MedicineState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val medicine: Medicine? = null, val person: Person? = null,
    val logs: List<DoseLog> = emptyList(), val days: List<Triple<LocalDate, Int, Int>> = emptyList(),
) {
    val adherence: Int? get() = days.sumOf { it.third }.takeIf { it > 0 }?.let { total -> days.sumOf { it.second } * 100 / total }
}

class MedicineViewModel(private val repo: MedRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<MedicineState> = combine(repo.medicines, repo.people, repo.dosesOf(id, 200)) { m, p, l ->
        val today = LocalDate.now(clock)
        val med = m.firstOrNull { it.id == id } ?: return@combine MedicineState(false, today)
        val days = (0L..13L).map { today.minusDays(it) }.filter { med.takenOn(it) || l.any { x -> x.date == it } }.map { d ->
            val planned = if (med.takenOn(d)) med.times.count { t -> d < today || t <= LocalDateTime.now(clock).let { n -> n.hour * 60 + n.minute } } else 0
            Triple(d, l.count { it.date == d && it.status == DoseStatus.TAKEN }, planned)
        }.filter { it.third > 0 || it.second > 0 }
        MedicineState(false, today, med, p.firstOrNull { it.id == med.personId }, l, days)
    }.stateIn(viewModelScope, WhileSubscribed, MedicineState())

    /** False if the quantity is not valid. */
    fun addStock(qty: String): Boolean {
        val q = Qty.parse(qty)?.takeIf { it > 0 } ?: return false
        viewModelScope.launch { repo.addStock(id, q) }
        return true
    }

    fun setPaused(p: Boolean) = viewModelScope.launch { repo.setPaused(id, p) }
    fun finishCourse() = viewModelScope.launch { repo.medicine(id)?.let { repo.saveMedicine(it.copy(end = LocalDate.now(clock).minusDays(1).coerceAtLeast(it.start))) } }
    fun delete() = viewModelScope.launch { repo.deleteMedicine(id) }
}

private fun LocalDate.coerceAtLeast(o: LocalDate) = if (this < o) o else this

// ---------------------------------------------------------------- add / edit medicine

data class MedEditState(
    val loading: Boolean = true, val isEdit: Boolean = false, val people: List<Person> = emptyList(),
    val personId: Long? = null, val newPerson: String = "",
    val name: String = "", val form: Form = Form.TABLET, val dose: String = "1", val times: List<Int> = listOf(8 * 60), val days: Int = Medicine.EVERY_DAY,
    val food: Food = Food.ANY, val start: LocalDate = LocalDate.MIN, val courseDays: String = "", val end: LocalDate? = null,
    val trackStock: Boolean = false, val stock: String = "", val loadedStock: Long? = null, val refillAt: String = "", val note: String = "",
    val nameError: Boolean = false, val doseError: Boolean = false, val personError: Boolean = false, val timesError: Boolean = false,
    val daysError: Boolean = false, val stockError: Boolean = false, val courseError: Boolean = false,
    val saved: Boolean = false, val savedId: Long = 0,
)

class MedEditViewModel(private val repo: MedRepository, private val clock: Clock, private val id: Long, private val personHint: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(MedEditState(start = today))
    val state: StateFlow<MedEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val people = repo.allPeople()
            val m = if (id > 0) repo.medicine(id) else null
            if (m == null) {
                _s.update { it.copy(loading = false, people = people, personId = people.firstOrNull { p -> p.id == personHint }?.id ?: people.singleOrNull()?.id) }
                return@launch
            }
            _s.update {
                it.copy(loading = false, isEdit = true, people = people, personId = m.personId, name = m.name, form = m.form, dose = Qty.format(m.dose), times = m.times,
                    days = m.days, food = m.food, start = m.start, end = m.end, trackStock = m.stock != null, stock = m.stock?.let(Qty::format).orEmpty(), loadedStock = m.stock,
                    refillAt = if (m.refillAt > 0) Qty.format(m.refillAt) else "", note = m.note)
            }
        }
    }

    fun setPerson(id: Long?) = _s.update { it.copy(personId = id, personError = false) }
    fun setNewPerson(v: String) = _s.update { it.copy(newPerson = v.take(Validation.PERSON_MAX), personId = null, personError = false) }
    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setForm(f: Form) = _s.update { it.copy(form = f, dose = if (it.form != f && (f == Form.SYRUP) != (it.form == Form.SYRUP)) (if (f == Form.SYRUP) "5" else "1") else it.dose) }
    fun setDose(v: String) = _s.update { it.copy(dose = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(8), doseError = false) }
    fun addTime(minute: Int) = _s.update { if (it.times.size >= Validation.TIMES_MAX) it else it.copy(times = (it.times + minute).distinct().sorted(), timesError = false) }
    fun removeTime(minute: Int) = _s.update { it.copy(times = it.times - minute) }
    fun setTimesPreset(list: List<Int>) = _s.update { it.copy(times = list.sorted(), timesError = false) }
    fun toggleDay(i: Int) = _s.update { it.copy(days = it.days xor (1 shl i), daysError = false) }
    fun setEveryDay() = _s.update { it.copy(days = Medicine.EVERY_DAY, daysError = false) }
    fun setFood(f: Food) = _s.update { it.copy(food = f) }
    fun setStart(d: LocalDate) = _s.update { it.copy(start = d) }
    fun setOngoing() = _s.update { it.copy(end = null, courseDays = "", courseError = false) }
    fun setCourseDays(v: String) = _s.update {
        val n = v.filter(Char::isDigit).take(3)
        it.copy(courseDays = n, end = n.toIntOrNull()?.takeIf { d -> d > 0 }?.let { d -> it.start.plusDays(d - 1L) } ?: it.end, courseError = false)
    }
    fun setEnd(d: LocalDate) = _s.update { it.copy(end = d, courseDays = "", courseError = false) }
    fun setTrackStock(v: Boolean) = _s.update { it.copy(trackStock = v, stockError = false) }
    fun setStock(v: String) = _s.update { it.copy(stock = v.filter { c -> c.isDigit() || c == '.' }.take(8), stockError = false) }
    fun setRefillAt(v: String) = _s.update { it.copy(refillAt = v.filter { c -> c.isDigit() || c == '.' }.take(8), stockError = false) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val dose = Qty.parse(s.dose)?.takeIf { it > 0 }
        val newPerson = Validation.cleanText(s.newPerson, Validation.PERSON_MAX)
        val stock = if (s.trackStock) Qty.parse(s.stock) else null
        val refill = if (s.trackStock && s.refillAt.isNotBlank()) Qty.parse(s.refillAt) else 0L
        val errors = s.copy(
            nameError = name.isEmpty(), doseError = dose == null, personError = s.personId == null && newPerson.isEmpty(), timesError = s.times.isEmpty(),
            daysError = s.days == 0, stockError = s.trackStock && (stock == null || refill == null), courseError = s.end != null && s.end < s.start,
        )
        if (errors.nameError || errors.doseError || errors.personError || errors.timesError || errors.daysError || errors.stockError || errors.courseError) {
            _s.value = errors; return@launch
        }
        val pid = s.personId ?: repo.savePerson(Person(0, newPerson, "🙂"))
        val old = if (id > 0) repo.medicine(id) else null
        val m = Medicine(if (id > 0) id else 0, pid, name, s.form, dose!!, s.times, s.days, s.food, s.start, s.end,
            // Keep the live count (doses taken meanwhile) unless the user typed a new number.
            if (old != null && stock != null && stock == s.loadedStock) old.stock ?: stock else stock, refill ?: 0, Validation.cleanText(s.note, Validation.NOTE_MAX), old?.paused ?: false)
        val saved = repo.saveMedicine(m)
        _s.update { it.copy(saved = true, savedId = if (id > 0) id else saved) }
    }
}

// ---------------------------------------------------------------- family

data class FamilyRow(val person: Person, val active: Int)

class FamilyViewModel(private val repo: MedRepository, private val clock: Clock) : ViewModel() {
    val rows: StateFlow<List<FamilyRow>?> = combine(repo.people, repo.medicines) { p, m ->
        val today = LocalDate.now(clock)
        p.map { pe -> FamilyRow(pe, m.count { it.personId == pe.id && !it.paused && !it.finished(today) }) }
    }.stateIn(viewModelScope, WhileSubscribed, null)

    /** False if the name is empty. */
    fun save(existing: Person?, name: String, emoji: String): Boolean {
        val n = Validation.cleanText(name, Validation.PERSON_MAX)
        if (n.isEmpty()) return false
        viewModelScope.launch { repo.savePerson(Person(existing?.id ?: 0, n, emoji)) }
        return true
    }

    fun delete(p: Person) = viewModelScope.launch { repo.deletePerson(p.id) }

    suspend fun medicinesOf(p: Person): List<Medicine> = repo.medicines.first().filter { it.personId == p.id }
}
