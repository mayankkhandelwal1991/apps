package com.mayank.petcare.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.petcare.data.PetRepository
import com.mayank.petcare.data.prefs.PreferenceStore
import com.mayank.petcare.domain.Care
import com.mayank.petcare.domain.Due
import com.mayank.petcare.domain.Kind
import com.mayank.petcare.domain.Money
import com.mayank.petcare.domain.Pet
import com.mayank.petcare.domain.PetCard
import com.mayank.petcare.domain.Record
import com.mayank.petcare.domain.Sex
import com.mayank.petcare.domain.Species
import com.mayank.petcare.domain.Validation
import com.mayank.petcare.domain.Weight
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

/** Saves a pet; false if not valid. [onSaved] gets the pet's id. */
fun savePetIn(
    vm: ViewModel, repo: PetRepository, existing: Pet?, name: String, species: Species, breed: String, sex: Sex, birth: LocalDate?,
    vet: String, vetPhone: String, note: String, onSaved: (Long) -> Unit = {},
): Boolean {
    val n = Validation.cleanText(name, Validation.NAME_MAX)
    val ph = Validation.cleanPhone(vetPhone)
    if (n.isEmpty() || !Validation.phoneOk(ph)) return false
    vm.viewModelScope.launch {
        onSaved(repo.savePet(Pet(existing?.id ?: 0, n, species, Validation.cleanText(breed, Validation.NAME_MAX), sex, birth,
            Validation.cleanText(vet, Validation.NAME_MAX), ph, Validation.cleanText(note, Validation.NOTE_MAX), existing?.archived ?: false)))
    }
    return true
}

/** Saves a care record; false if the title, cost or date is not valid. */
fun saveRecordIn(
    vm: ViewModel, repo: PetRepository, clock: Clock, existing: Record?, petId: Long, kind: Kind, title: String, date: LocalDate, cost: String, next: LocalDate?, note: String,
): Boolean {
    val t = Validation.cleanText(title, Validation.TITLE_MAX)
    val c = if (cost.isBlank()) 0L else Money.parseToPaise(cost)
    if (t.isEmpty() || c == null || date > LocalDate.now(clock)) return false
    vm.viewModelScope.launch { repo.saveRecord(Record(existing?.id ?: 0, petId, kind, t, date, c, next?.takeIf { it > date }, Validation.cleanText(note, Validation.NOTE_MAX))) }
    return true
}

/** Titles used before for each kind, most used first. */
private fun usedTitles(records: List<Record>): Map<Kind, List<String>> =
    records.groupBy { it.kind }.mapValues { (_, l) -> l.groupingBy { it.title }.eachCount().entries.sortedByDescending { it.value }.map { it.key }.take(6) }

// ---------------------------------------------------------------- pets (home)

data class PetsState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val cards: List<PetCard> = emptyList(), val archived: List<PetCard> = emptyList(),
    val soon: List<Due> = emptyList(), val remindersOn: Boolean = true,
)

class PetsViewModel(private val repo: PetRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    val state: StateFlow<PetsState> = combine(repo.pets, repo.records, repo.weights, prefs.prefs) { p, r, w, pr ->
        val today = LocalDate.now(clock)
        val dues = Care.dues(p, r)
        val cards = Care.cards(p, dues, w, today)
        PetsState(false, today, cards.filter { !it.pet.archived }, cards.filter { it.pet.archived }, dues.filter { it.date <= today.plusDays(14) }.take(5), pr.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, PetsState())

    fun add(name: String, species: Species, breed: String, sex: Sex, birth: LocalDate?, vet: String, vetPhone: String, note: String, onSaved: (Long) -> Unit) =
        savePetIn(this, repo, null, name, species, breed, sex, birth, vet, vetPhone, note, onSaved)
}

// ---------------------------------------------------------------- upcoming

data class UpcomingState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val dues: List<Due> = emptyList(), val titles: Map<Kind, List<String>> = emptyMap(),
    val spentMonth: Long = 0, val spentYear: Long = 0, val hasPets: Boolean = false,
)

class UpcomingViewModel(private val repo: PetRepository, private val clock: Clock) : ViewModel() {
    val state: StateFlow<UpcomingState> = combine(repo.pets, repo.records) { p, r ->
        val today = LocalDate.now(clock)
        val active = p.filter { !it.archived }.map { it.id }.toSet()
        UpcomingState(false, today, Care.dues(p, r), usedTitles(r),
            r.filter { YearMonth.from(it.date) == YearMonth.from(today) && it.petId in active }.sumOf { it.costPaise },
            r.filter { it.date.year == today.year && it.petId in active }.sumOf { it.costPaise }, p.any { !it.archived })
    }.stateIn(viewModelScope, WhileSubscribed, UpcomingState())

    fun saveRecord(petId: Long, kind: Kind, title: String, date: LocalDate, cost: String, next: LocalDate?, note: String) =
        saveRecordIn(this, repo, clock, null, petId, kind, title, date, cost, next, note)
}

// ---------------------------------------------------------------- one pet

data class PetState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val pet: Pet? = null, val dues: List<Due> = emptyList(),
    val records: List<Record> = emptyList(), val kind: Kind? = null, val kinds: List<Kind> = emptyList(), val weights: List<Weight> = emptyList(),
    val spentYear: Long = 0, val spentAll: Long = 0, val titles: Map<Kind, List<String>> = emptyMap(),
)

class PetViewModel(private val repo: PetRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val kind = MutableStateFlow<Kind?>(null)
    val state: StateFlow<PetState> = combine(repo.pets, repo.records, repo.weights, kind) { p, r, w, k ->
        val today = LocalDate.now(clock)
        val me = p.firstOrNull { it.id == id } ?: return@combine PetState(false, today)
        val mine = r.filter { it.petId == id }
        PetState(false, today, me, Care.dues(listOf(me.copy(archived = false)), mine), mine.filter { k == null || it.kind == k }, k,
            Kind.entries.filter { x -> mine.any { it.kind == x } }, w.filter { it.petId == id },
            mine.filter { it.date.year == today.year }.sumOf { it.costPaise }, mine.sumOf { it.costPaise }, usedTitles(r))
    }.stateIn(viewModelScope, WhileSubscribed, PetState())

    fun setKind(k: Kind?) { kind.value = k }

    fun save(name: String, species: Species, breed: String, sex: Sex, birth: LocalDate?, vet: String, vetPhone: String, note: String) =
        savePetIn(this, repo, state.value.pet, name, species, breed, sex, birth, vet, vetPhone, note)

    fun saveRecord(existing: Record?, kind: Kind, title: String, date: LocalDate, cost: String, next: LocalDate?, note: String) =
        saveRecordIn(this, repo, clock, existing, id, kind, title, date, cost, next, note)

    fun deleteRecord(r: Record) = viewModelScope.launch { repo.deleteRecord(r.id) }

    /** False if not a valid weight. */
    fun saveWeight(kg: String, date: LocalDate): Boolean {
        val g = Care.parseKg(kg) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.saveWeight(Weight(0, id, date, g)) }
        return true
    }

    fun deleteWeight(w: Weight) = viewModelScope.launch { repo.deleteWeight(w.id) }
    fun setArchived(v: Boolean) = viewModelScope.launch { repo.setArchived(id, v) }
    fun delete() = viewModelScope.launch { repo.deletePet(id) }
}
