package com.mayank.paisatrack.data

import com.mayank.paisatrack.data.db.BudgetEntity
import com.mayank.paisatrack.data.db.TxnDao
import com.mayank.paisatrack.data.db.TxnEntity
import com.mayank.paisatrack.domain.Budgets
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.PayMode
import com.mayank.paisatrack.domain.Txn
import com.mayank.paisatrack.domain.TxnType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** An item name typed before, for suggestions. */
data class ItemName(val name: String, val category: Category?, val uses: Int)

interface ExpenseRepository {
    fun observeRange(range: LongRange): Flow<List<Txn>>
    fun observeRecent(limit: Int): Flow<List<Txn>>
    fun observeBudgets(): Flow<Budgets>
    fun observeCount(): Flow<Int>
    suspend fun get(id: Long): Txn?
    suspend fun save(t: Txn): Long
    suspend fun delete(id: Long)
    suspend fun setBudget(category: Category?, limitPaise: Long?)
    suspend fun renameMember(from: String, to: String)
    /** Moves every entry of category [from] to [to] (used when a custom category is deleted). */
    suspend fun recategorize(from: Category, to: Category)
    /** Item names used before for [type], most used first. */
    suspend fun itemNames(type: TxnType): List<ItemName>
    suspend fun snapshot(): Pair<List<Txn>, Budgets>
    suspend fun replaceAll(txns: List<Txn>, budgets: Budgets)
}

class RoomExpenseRepository(private val dao: TxnDao) : ExpenseRepository {
    override fun observeRange(range: LongRange) = dao.observeRange(range.first, range.last + 1).map { l -> l.mapNotNull { it.toDomain() } }
    override fun observeRecent(limit: Int) = dao.observeRecent(limit).map { l -> l.mapNotNull { it.toDomain() } }
    override fun observeBudgets() = dao.observeBudgets().map { it.toBudgets() }
    override fun observeCount() = dao.observeCount()
    override suspend fun get(id: Long) = dao.get(id)?.toDomain()
    override suspend fun save(t: Txn) = dao.upsert(t.toEntity()).let { if (it == -1L) t.id else it }
    override suspend fun delete(id: Long) = dao.delete(id)
    override suspend fun setBudget(category: Category?, limitPaise: Long?) {
        val key = category?.code ?: TOTAL
        if (limitPaise == null || limitPaise <= 0) dao.removeBudget(key) else dao.putBudget(BudgetEntity(key, limitPaise))
    }
    override suspend fun renameMember(from: String, to: String) = dao.renameMember(from, to)
    override suspend fun recategorize(from: Category, to: Category) {
        dao.recategorize(from.code, to.code)
        dao.removeBudget(from.code)
    }
    override suspend fun itemNames(type: TxnType) =
        dao.itemNames(type.name).map { ItemName(it.note, Category.fromCode(it.category)?.takeIf { c -> c.type == type }, it.uses) }
    override suspend fun snapshot() = dao.all().mapNotNull { it.toDomain() } to dao.budgets().toBudgets()
    override suspend fun replaceAll(txns: List<Txn>, budgets: Budgets) {
        val b = buildList {
            budgets.total?.let { add(BudgetEntity(TOTAL, it)) }
            budgets.perCategory.forEach { (c, v) -> add(BudgetEntity(c.code, v)) }
        }
        dao.replaceAll(txns.map { it.copy(id = 0).toEntity() }, b)
    }

    companion object {
        const val TOTAL = "total"

        fun TxnEntity.toDomain(): Txn? {
            val t = runCatching { TxnType.valueOf(type) }.getOrNull() ?: return null
            // A category that no longer exists (for example a deleted custom one) shows as "Other".
            val c = Category.fromCode(category)?.takeIf { it.type == t } ?: Category.other(t)
            val m = runCatching { PayMode.valueOf(mode) }.getOrDefault(PayMode.CASH)
            return Txn(id, t, amountPaise, c, note, dateMillis, m, member)
        }

        fun Txn.toEntity() = TxnEntity(id, type.name, amountPaise, category.code, note, dateMillis, mode.name, member)

        fun List<BudgetEntity>.toBudgets(): Budgets {
            var total: Long? = null
            val per = LinkedHashMap<Category, Long>()
            forEach { b ->
                if (b.key == TOTAL) total = b.limitPaise
                else Category.fromCode(b.key)?.let { per[it] = b.limitPaise }
            }
            return Budgets(total, per)
        }
    }
}
