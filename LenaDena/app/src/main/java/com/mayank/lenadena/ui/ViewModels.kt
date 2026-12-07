package com.mayank.lenadena.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.lenadena.data.LedgerRepository
import com.mayank.lenadena.data.prefs.PreferenceStore
import com.mayank.lenadena.domain.Dir
import com.mayank.lenadena.domain.Entry
import com.mayank.lenadena.domain.Ledger
import com.mayank.lenadena.domain.Money
import com.mayank.lenadena.domain.Person
import com.mayank.lenadena.domain.PersonCard
import com.mayank.lenadena.domain.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

/** Saves a person; false if the name or phone is not valid. [onSaved] gets the id. */
private fun savePersonIn(vm: ViewModel, repo: LedgerRepository, existing: Person?, name: String, phone: String, note: String, onSaved: (Long) -> Unit = {}): Boolean {
    val n = Validation.cleanText(name, Validation.NAME_MAX)
    val ph = Validation.cleanPhone(phone)
    if (n.isEmpty() || !Validation.phoneOk(ph)) return false
    vm.viewModelScope.launch { onSaved(repo.savePerson(Person(existing?.id ?: 0, n, ph, Validation.cleanText(note, Validation.NOTE_MAX)))) }
    return true
}

enum class PeopleFilter { OPEN, GET, GIVE, SETTLED }

data class PeopleState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val toGet: Long = 0, val toGive: Long = 0,
    val list: List<PersonCard> = emptyList(), val all: Int = 0, val filter: PeopleFilter = PeopleFilter.OPEN, val query: String = "",
    val remindersOn: Boolean = true,
)

class PeopleViewModel(private val repo: LedgerRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val filter = MutableStateFlow(PeopleFilter.OPEN)
    private val query = MutableStateFlow("")

    val state: StateFlow<PeopleState> = combine(repo.people, repo.entries, filter, query, prefs.prefs) { p, e, f, q, pr ->
        val cards = Ledger.cards(p, e)
        val needle = q.trim().lowercase()
        val list = cards.filter {
            when (f) { PeopleFilter.OPEN -> it.balance != 0L || it.count == 0; PeopleFilter.GET -> it.balance > 0; PeopleFilter.GIVE -> it.balance < 0; PeopleFilter.SETTLED -> it.balance == 0L && it.count > 0 }
        }.filter { needle.isEmpty() || it.person.name.lowercase().contains(needle) || it.person.phone.contains(needle) }
            .sortedWith(compareBy<PersonCard>({ it.dueDate == null }, { it.dueDate }).thenByDescending { kotlin.math.abs(it.balance) })
        PeopleState(false, LocalDate.now(clock), cards.filter { it.balance > 0 }.sumOf { it.balance }, -cards.filter { it.balance < 0 }.sumOf { it.balance },
            list, p.size, f, q, pr.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, PeopleState())

    fun setFilter(f: PeopleFilter) { filter.value = f }
    fun setQuery(q: String) { query.value = q.take(40) }
    fun add(name: String, phone: String, note: String, onSaved: (Long) -> Unit) = savePersonIn(this, repo, null, name, phone, note, onSaved)
}

data class PersonState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val card: PersonCard? = null,
    /** Newest first, with the balance after each. */
    val rows: List<Pair<Entry, Long>> = emptyList(),
)

class PersonViewModel(private val repo: LedgerRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<PersonState> = combine(repo.people, repo.entries) { p, e ->
        val me = p.firstOrNull { it.id == id } ?: return@combine PersonState(false, LocalDate.now(clock))
        val mine = e.filter { it.personId == id }
        PersonState(false, LocalDate.now(clock), Ledger.cards(listOf(me), mine).first(), Ledger.running(mine).reversed())
    }.stateIn(viewModelScope, WhileSubscribed, PersonState())

    fun savePerson(name: String, phone: String, note: String) = savePersonIn(this, repo, state.value.card?.person, name, phone, note)

    /** False if the amount or date is not valid. */
    fun saveEntry(existing: Entry?, dir: Dir, amount: String, date: LocalDate, note: String, due: LocalDate?): Boolean {
        val a = Money.parseToPaise(amount)?.takeIf { it > 0 } ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.saveEntry(Entry(existing?.id ?: 0, id, dir, a, date, Validation.cleanText(note, Validation.NOTE_MAX), due?.takeIf { it >= date })) }
        return true
    }

    /** Records one entry that brings the balance to zero. */
    fun settle(date: LocalDate) = viewModelScope.launch {
        val b = state.value.card?.balance ?: return@launch
        if (b != 0L) repo.saveEntry(Entry(0, id, if (b > 0) Dir.GOT else Dir.GAVE, kotlin.math.abs(b), date, ""))
    }

    fun deleteEntry(e: Entry) = viewModelScope.launch { repo.deleteEntry(e.id) }
    fun delete() = viewModelScope.launch { repo.deletePerson(id) }
}
