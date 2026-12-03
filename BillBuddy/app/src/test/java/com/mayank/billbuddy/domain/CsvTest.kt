package com.mayank.billbuddy.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CsvTest {
    private val bills = listOf(
        Bill(3, "Home, light \"main\"", BillKind.ELECTRICITY, null, LocalDate.of(2026, 12, 10), Repeat.MONTHLY, 31, 3, false, null, "CA no. 123", true),
        Bill(7, "Car loan", BillKind.LOAN_EMI, 12_500_00, LocalDate.of(2027, 1, 5), Repeat.MONTHLY, 5, 1, true, 24, "", true),
        Bill(9, "=HYPERLINK(evil)", BillKind.OTHER, 99, LocalDate.of(2026, 1, 1), Repeat.ONCE, 1, 0, false, null, "", false),
    )
    private val payments = listOf(
        Payment(0, 3, "Home, light \"main\"", BillKind.ELECTRICITY, 1240_50, LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 8), "line1\nline2"),
        Payment(0, 99, "Old bill", BillKind.WATER, 300_00, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 2)),
    )

    @Test fun round_trip_keeps_everything() {
        val text = Csv.write(bills, payments)
        assertTrue(text.startsWith("# BillBuddy backup,1\n"))
        assertTrue("formula escaped", text.contains("'=HYPERLINK(evil)"))
        val parsed = Csv.parse(text)
        assertEquals(bills, parsed.bills)
        // Newlines inside a note are collapsed by cleanText on the way back in.
        assertEquals(payments.map { it.copy(note = it.note.replace("\n", " ")) }.sortedBy { it.paidOn }, parsed.payments)
        assertEquals(0, parsed.skippedLines)
    }

    @Test fun bad_rows_are_skipped_and_counted() {
        val text = """
            # BillBuddy backup,1
            record,id,name,kind,amount,due,repeat,anchor,remind,autopay,installments,active,note
            bill,1,Ok,mobile,299,2026-12-01,MONTHLY,1,3,no,,yes,
            bill,1,Duplicate id,mobile,299,2026-12-01,MONTHLY,1,3,no,,yes,
            bill,2,Bad kind,spaceship,1,2026-12-01,MONTHLY,1,3,no,,yes,
            bill,3,Bad date,mobile,1,2026-13-01,MONTHLY,1,3,no,,yes,
            bill,4,Bad amount,mobile,abc,2026-12-01,MONTHLY,1,3,no,,yes,
            payment,1,Ok,mobile,299,2026-11-01,2026-11-01,
            payment,1,Ok,mobile,-5,2026-11-01,2026-11-01,
            something,else
        """.trimIndent()
        val p = Csv.parse("\uFEFF" + text)
        assertEquals(listOf(1L), p.bills.map { it.id })
        assertEquals(1, p.payments.size)
        assertEquals(6, p.skippedLines)
    }

    @Test fun rejects_other_files() {
        assertThrows(Csv.FormatException::class.java) { Csv.parse("date,amount\n1,2") }
        assertThrows(Csv.FormatException::class.java) { Csv.parse("") }
        assertThrows(Csv.FormatException::class.java) { Csv.parse("# BillBuddy backup,2\n") }
    }
}
