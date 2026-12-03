package com.mayank.billbuddy

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.billbuddy.data.RoomBillRepository
import com.mayank.billbuddy.data.db.AppDatabase
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.Payment
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.domain.Schedule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private val db = AppDatabase.create(InstrumentationRegistry.getInstrumentation().targetContext, inMemory = true)
    private val repo = RoomBillRepository(db.dao())
    private val day = LocalDate.of(2026, 12, 3)

    @After fun close() = db.close()

    @Test fun save_update_get_all_fields() = runBlocking {
        val b = Bill(0, "Car loan", BillKind.LOAN_EMI, 12_450_00, day, Repeat.MONTHLY, 31, 1, true, 18, "Loan no. 42", true)
        val id = repo.save(b)
        assertEquals(b.copy(id = id), repo.get(id))
        assertEquals(id, repo.save(b.copy(id = id, amountPaise = null)))
        assertNull(repo.get(id)?.amountPaise)
        assertEquals(1, repo.observeBillCount().first())
    }

    @Test fun settle_pays_and_moves_due_date_in_one_go() = runBlocking {
        val id = repo.save(Bill(0, "Power", BillKind.ELECTRICITY, null, day, Repeat.MONTHLY))
        val (next, p) = Schedule.pay(repo.get(id)!!, 1840_00, day)
        repo.settle(next, p)
        assertEquals(LocalDate.of(2027, 1, 3), repo.get(id)?.dueDate)
        val pays = repo.observePaymentsFor(id).first()
        assertEquals(listOf(1840_00L), pays.map { it.amountPaise })
        assertEquals(pays, repo.observePayments(day, day).first())
        assertTrue(repo.observePayments(day.plusDays(1), day.plusDays(30)).first().isEmpty())
    }

    @Test fun deleting_bill_keeps_its_payments() = runBlocking {
        val id = repo.save(Bill(0, "Rent", BillKind.RENT, 18_000_00, day, Repeat.MONTHLY))
        repo.settle(repo.get(id)!!, Payment(0, id, "Rent", BillKind.RENT, 18_000_00, day, day))
        repo.delete(id)
        assertNull(repo.get(id))
        assertEquals("Rent", repo.observePayments(day, day).first().single().billName)
    }

    @Test fun replace_all_keeps_bill_ids() = runBlocking {
        repo.save(Bill(0, "Old", BillKind.OTHER, 1, day, Repeat.ONCE))
        repo.replaceAll(
            listOf(Bill(40, "Wi-Fi", BillKind.BROADBAND, 589_00, day, Repeat.MONTHLY)),
            listOf(Payment(7, 40, "Wi-Fi", BillKind.BROADBAND, 589_00, day, day)),
        )
        assertEquals(listOf(40L), repo.bills().map { it.id })
        assertEquals(1, repo.observePaymentsFor(40).first().size)
    }
}
