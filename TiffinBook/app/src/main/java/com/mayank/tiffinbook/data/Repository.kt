package com.mayank.tiffinbook.data

import com.mayank.tiffinbook.data.db.CustomerEntity
import com.mayank.tiffinbook.data.db.MealEntity
import com.mayank.tiffinbook.data.db.PaymentEntity
import com.mayank.tiffinbook.data.db.RateEntity
import com.mayank.tiffinbook.data.db.TiffinDao
import com.mayank.tiffinbook.domain.Customer
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.domain.MealEntry
import com.mayank.tiffinbook.domain.PayMode
import com.mayank.tiffinbook.domain.Payment
import com.mayank.tiffinbook.domain.Plan
import com.mayank.tiffinbook.domain.Rate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class TiffinRepository(private val dao: TiffinDao) {
    val customers: Flow<List<Customer>> = dao.observeCustomers().map { l -> l.mapNotNull { it.toDomain() } }
    val rates: Flow<List<Rate>> = dao.observeRates().map { l -> l.map { it.toDomain() } }
    val meals: Flow<List<MealEntry>> = dao.observeMeals().map { l -> l.mapNotNull { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { l -> l.mapNotNull { it.toDomain() } }
    val customerCount: Flow<Int> = dao.observeCustomerCount()

    suspend fun customer(id: Long) = dao.customer(id)?.toDomain()
    suspend fun ratesOf(id: Long) = dao.ratesOf(id).map { it.toDomain() }
    suspend fun addCustomer(c: Customer, ratePaise: Long): Long = dao.insertCustomer(c.toEntity(), RateEntity(0, 0, c.start.toEpochDay(), ratePaise))
    suspend fun updateCustomer(c: Customer, newRate: Rate?) = dao.updateCustomer(c.toEntity(), newRate?.toEntity())
    suspend fun deleteCustomer(id: Long) = dao.deleteCustomer(id)

    /** [count] null = back to the usual count. */
    suspend fun setMeal(customerId: Long, date: LocalDate, meal: Meal, count: Int?) =
        if (count == null) dao.deleteMeal(customerId, date.toEpochDay(), meal.code) else dao.upsertMeal(MealEntity(customerId, date.toEpochDay(), meal.code, count))

    suspend fun savePayment(p: Payment) = dao.upsertPayment(p.toEntity())
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)

    data class Snapshot(val customers: List<Customer>, val rates: List<Rate>, val meals: List<MealEntry>, val payments: List<Payment>)

    suspend fun snapshot() = Snapshot(dao.customers().mapNotNull { it.toDomain() }, dao.rates().map { it.toDomain() }, dao.meals().mapNotNull { it.toDomain() }, dao.payments().mapNotNull { it.toDomain() })

    suspend fun replaceAll(c: List<Customer>, r: List<Rate>, m: List<MealEntry>, p: List<Payment>) =
        dao.replaceAll(c.map { it.toEntity() }, r.map { it.copy(id = 0).toEntity() }, m.map { it.toEntity() }, p.map { it.copy(id = 0).toEntity() })

    companion object {
        fun CustomerEntity.toDomain(): Customer? {
            val pl = Plan.fromCode(plan) ?: return null
            return Customer(id, name, phone, note, meals, tiffins, pl, days, deductSkips, LocalDate.ofEpochDay(startEpochDay), endEpochDay?.let(LocalDate::ofEpochDay))
        }
        fun Customer.toEntity() = CustomerEntity(id, name, phone, note, meals, tiffins, plan.code, days, deductSkips, start.toEpochDay(), end?.toEpochDay())
        fun RateEntity.toDomain() = Rate(id, customerId, LocalDate.ofEpochDay(fromEpochDay), paise)
        fun Rate.toEntity() = RateEntity(id, customerId, from.toEpochDay(), paise)
        fun MealEntity.toDomain() = Meal.fromCode(meal)?.let { MealEntry(customerId, LocalDate.ofEpochDay(epochDay), it, count) }
        fun MealEntry.toEntity() = MealEntity(customerId, date.toEpochDay(), meal.code, count)
        fun PaymentEntity.toDomain() = PayMode.fromCode(mode)?.let { Payment(id, customerId, LocalDate.ofEpochDay(epochDay), amountPaise, it, note) }
        fun Payment.toEntity() = PaymentEntity(id, customerId, date.toEpochDay(), amountPaise, mode.code, note)
    }
}
