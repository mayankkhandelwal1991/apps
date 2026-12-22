package com.mayank.paisatrack.fakes

import com.mayank.paisatrack.data.ExpenseRepository
import com.mayank.paisatrack.data.prefs.PreferenceStore
import com.mayank.paisatrack.data.prefs.Prefs
import com.mayank.paisatrack.domain.Budgets
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.Txn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeRepository : ExpenseRepository {
    val txns = MutableStateFlow<List<Txn>>(emptyList())
    val budgets = MutableStateFlow(Budgets())
    private var nextId = 1L

    private fun sorted(l: List<Txn>) = l.sortedWith(compareByDescending<Txn> { it.dateMillis }.thenByDescending { it.id })
    override fun observeRange(range: LongRange): Flow<List<Txn>> = txns.map { l -> sorted(l.filter { it.dateMillis in range }) }
    override fun observeRecent(limit: Int) = txns.map { sorted(it).take(limit) }
    override fun observeBudgets(): Flow<Budgets> = budgets
    override fun observeCount() = txns.map { it.size }
    override suspend fun get(id: Long) = txns.value.firstOrNull { it.id == id }
    override suspend fun save(t: Txn): Long {
        val id = if (t.id == 0L) nextId++ else t.id
        txns.update { l -> l.filter { it.id != id } + t.copy(id = id) }
        return id
    }
    override suspend fun delete(id: Long) = txns.update { l -> l.filter { it.id != id } }
    override suspend fun setBudget(category: Category?, limitPaise: Long?) = budgets.update { b ->
        val v = limitPaise?.takeIf { it > 0 }
        if (category == null) b.copy(total = v)
        else b.copy(perCategory = if (v == null) b.perCategory - category else b.perCategory + (category to v))
    }
    override suspend fun renameMember(from: String, to: String) = txns.update { l -> l.map { if (it.member == from) it.copy(member = to) else it } }
    override suspend fun recategorize(from: Category, to: Category) = txns.update { l -> l.map { if (it.category == from) it.copy(category = to) else it } }
    override suspend fun itemNames(type: com.mayank.paisatrack.domain.TxnType) = txns.value.filter { it.type == type && it.note.isNotEmpty() }
        .groupBy { it.note.lowercase() }.values.sortedByDescending { it.size }
        .map { g -> com.mayank.paisatrack.data.ItemName(g.first().note, g.maxBy { it.dateMillis }.category, g.size) }
    override suspend fun snapshot() = txns.value to budgets.value
    override suspend fun replaceAll(txns: List<Txn>, budgets: Budgets) {
        this.txns.value = txns.map { it.copy(id = nextId++) }
        this.budgets.value = budgets
    }
}

class FakePreferences(members: List<String> = emptyList()) : PreferenceStore {
    val state = MutableStateFlow(Prefs(onboarded = false, members = members))
    override val prefs: Flow<Prefs> = state
    override suspend fun setOnboarded() = state.update { it.copy(onboarded = true) }
    override suspend fun setMembers(members: List<String>) = state.update { it.copy(members = members) }
}
