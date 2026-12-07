package com.mayank.societybook.data

import com.mayank.societybook.data.db.ExpenseEntity
import com.mayank.societybook.data.db.FlatEntity
import com.mayank.societybook.data.db.LevyEntity
import com.mayank.societybook.data.db.PaymentEntity
import com.mayank.societybook.data.db.RateEntity
import com.mayank.societybook.data.db.SocietyDao
import com.mayank.societybook.data.db.SocietyEntity
import com.mayank.societybook.domain.Category
import com.mayank.societybook.domain.Expense
import com.mayank.societybook.domain.Flat
import com.mayank.societybook.domain.Levy
import com.mayank.societybook.domain.PayMode
import com.mayank.societybook.domain.Payment
import com.mayank.societybook.domain.Rate
import com.mayank.societybook.domain.Society
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

fun YearMonth.toIndex(): Int = year * 12 + monthValue - 1
fun monthOf(index: Int): YearMonth = YearMonth.of(Math.floorDiv(index, 12), Math.floorMod(index, 12) + 1)

class SocietyRepository(private val dao: SocietyDao) {
    /** null until the society is set up. */
    val society: Flow<Society?> = dao.observeSociety().map { it?.toDomain() }
    val flats: Flow<List<Flat>> = dao.observeFlats().map { l -> l.map { it.toDomain() } }
    val rates: Flow<List<Rate>> = dao.observeRates().map { l -> l.map { it.toDomain() } }
    val levies: Flow<List<Levy>> = dao.observeLevies().map { l -> l.map { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { l -> l.map { it.toDomain() } }
    val expenses: Flow<List<Expense>> = dao.observeExpenses().map { l -> l.mapNotNull { it.toDomain() } }
    val flatCount: Flow<Int> = dao.observeFlatCount()

    suspend fun saveSociety(s: Society) = dao.upsertSociety(SocietyEntity(1, s.name, s.opening, s.since.toIndex()))
    suspend fun flat(id: Long) = dao.flat(id)?.toDomain()
    suspend fun ratesOf(id: Long) = dao.ratesOf(id).map { it.toDomain() }
    suspend fun addFlat(f: Flat, paise: Long): Long = dao.insertFlat(f.toEntity(), RateEntity(0, 0, f.since.toIndex(), paise))
    suspend fun updateFlat(f: Flat, rate: Rate?) = dao.updateFlat(f.toEntity(), rate?.toEntity())
    suspend fun deleteFlat(id: Long) = dao.deleteFlat(id)
    suspend fun saveLevy(l: Levy) = dao.upsertLevy(l.toEntity())
    suspend fun deleteLevy(id: Long) = dao.deleteLevy(id)
    suspend fun savePayment(p: Payment) = dao.upsertPayment(p.toEntity())
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)
    suspend fun saveExpense(e: Expense) = dao.upsertExpense(e.toEntity())
    suspend fun deleteExpense(id: Long) = dao.deleteExpense(id)

    data class Snapshot(val society: Society?, val flats: List<Flat>, val rates: List<Rate>, val levies: List<Levy>, val pays: List<Payment>, val expenses: List<Expense>)

    suspend fun snapshot() = Snapshot(dao.society()?.toDomain(), dao.flats().map { it.toDomain() }, dao.rates().map { it.toDomain() }, dao.levies().map { it.toDomain() },
        dao.payments().map { it.toDomain() }, dao.expenses().mapNotNull { it.toDomain() })

    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.society?.let { SocietyEntity(1, it.name, it.opening, it.since.toIndex()) }, s.flats.map { it.toEntity() },
        s.rates.map { it.copy(id = 0).toEntity() }, s.levies.map { it.copy(id = 0).toEntity() }, s.pays.map { it.copy(id = 0).toEntity() }, s.expenses.map { it.copy(id = 0).toEntity() })

    companion object {
        fun SocietyEntity.toDomain() = Society(name, openingPaise, monthOf(sinceMonth))
        fun FlatEntity.toDomain() = Flat(id, number, owner, phone, occupant, monthOf(sinceMonth), untilMonth?.let(::monthOf), note)
        fun Flat.toEntity() = FlatEntity(id, number, owner, phone, occupant, since.toIndex(), until?.toIndex(), note)
        fun RateEntity.toDomain() = Rate(id, flatId, monthOf(fromMonth), paise)
        fun Rate.toEntity() = RateEntity(id, flatId, from.toIndex(), paise)
        fun LevyEntity.toDomain() = Levy(id, name, monthOf(month), paise)
        fun Levy.toEntity() = LevyEntity(id, name, month.toIndex(), paise)
        fun PaymentEntity.toDomain() = Payment(id, flatId, monthOf(month), LocalDate.ofEpochDay(epochDay), amountPaise, PayMode.fromCode(mode) ?: PayMode.CASH, note)
        fun Payment.toEntity() = PaymentEntity(id, flatId, month.toIndex(), date.toEpochDay(), amountPaise, mode.code, note)
        fun ExpenseEntity.toDomain() = Category.fromCode(category)?.let { Expense(id, LocalDate.ofEpochDay(epochDay), it, amountPaise, paidTo, PayMode.fromCode(mode) ?: PayMode.CASH, note) }
        fun Expense.toEntity() = ExpenseEntity(id, date.toEpochDay(), category.code, amountPaise, paidTo, mode.code, note)
    }
}
