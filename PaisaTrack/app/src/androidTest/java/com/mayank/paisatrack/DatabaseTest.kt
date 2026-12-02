package com.mayank.paisatrack

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.paisatrack.data.RoomExpenseRepository
import com.mayank.paisatrack.data.db.AppDatabase
import com.mayank.paisatrack.domain.Budgets
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.PayMode
import com.mayank.paisatrack.domain.Periods
import com.mayank.paisatrack.domain.Txn
import com.mayank.paisatrack.domain.TxnType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private val db = AppDatabase.create(InstrumentationRegistry.getInstrumentation().targetContext, inMemory = true)
    private val repo = RoomExpenseRepository(db.dao())
    private val zone = ZoneId.of("Asia/Kolkata")
    private fun at(s: String) = LocalDateTime.parse(s).atZone(zone).toInstant().toEpochMilli()

    @After fun close() = db.close()

    @Test fun monthRangeIncludesFirstInstantExcludesNextMonth() = runTest {
        repo.save(Txn(0, TxnType.EXPENSE, 100, Category.FOOD, "", at("2026-12-01T00:00"), PayMode.CASH))
        repo.save(Txn(0, TxnType.EXPENSE, 200, Category.FOOD, "", at("2026-12-31T23:59"), PayMode.CASH))
        repo.save(Txn(0, TxnType.EXPENSE, 300, Category.FOOD, "", at("2027-01-01T00:00"), PayMode.CASH))
        repo.save(Txn(0, TxnType.EXPENSE, 400, Category.FOOD, "", at("2026-11-30T23:59"), PayMode.CASH))
        val dec = repo.observeRange(Periods.monthRange(YearMonth.of(2026, 12), zone)).first()
        assertEquals(listOf(200L, 100L), dec.map { it.amountPaise })
    }

    @Test fun saveUpdatesExistingAndDeleteRemoves() = runTest {
        val id = repo.save(Txn(0, TxnType.EXPENSE, 100, Category.FOOD, "a", at("2026-12-01T10:00"), PayMode.UPI, "Priya"))
        val again = repo.save(repo.get(id)!!.copy(amountPaise = 150, note = "b"))
        assertEquals(id, again)
        assertEquals(Txn(id, TxnType.EXPENSE, 150, Category.FOOD, "b", at("2026-12-01T10:00"), PayMode.UPI, "Priya"), repo.get(id))
        assertEquals(1, repo.observeCount().first())
        repo.delete(id)
        assertNull(repo.get(id))
    }

    @Test fun budgetsSetAndRemove() = runTest {
        repo.setBudget(null, 1500000); repo.setBudget(Category.FOOD, 400000); repo.setBudget(Category.RENT, 0)
        assertEquals(Budgets(1500000, mapOf(Category.FOOD to 400000)), repo.observeBudgets().first())
        repo.setBudget(null, null)
        assertEquals(Budgets(null, mapOf(Category.FOOD to 400000)), repo.observeBudgets().first())
    }

    @Test fun replaceAllAndRenameMember() = runTest {
        repo.save(Txn(0, TxnType.EXPENSE, 1, Category.FOOD, "old", at("2026-12-01T10:00")))
        repo.setBudget(Category.FUN, 5)
        repo.replaceAll(
            listOf(
                Txn(77, TxnType.INCOME, 500, Category.SALARY, "", at("2026-12-01T09:00"), PayMode.BANK, "Ravi"),
                Txn(78, TxnType.EXPENSE, 50, Category.GROCERY, "milk", at("2026-12-01T10:00"), PayMode.CASH, "Ravi"),
            ),
            Budgets(1000, emptyMap()),
        )
        val (txns, budgets) = repo.snapshot()
        assertEquals(listOf("", "milk"), txns.map { it.note })
        assertEquals(Budgets(1000, emptyMap()), budgets)
        repo.renameMember("Ravi", "")
        assertEquals(listOf("", ""), repo.snapshot().first.map { it.member })
    }
}
