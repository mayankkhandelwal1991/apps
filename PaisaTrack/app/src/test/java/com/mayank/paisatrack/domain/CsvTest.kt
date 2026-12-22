package com.mayank.paisatrack.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class CsvTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private fun at(s: String) = LocalDateTime.parse(s).atZone(zone).toInstant().toEpochMilli()

    private val txns = listOf(
        Txn(1, TxnType.EXPENSE, 25050, Category.FOOD, "Lunch, office", at("2026-12-01T13:05"), PayMode.UPI, ""),
        Txn(2, TxnType.INCOME, 5000000, Category.SALARY, "", at("2026-12-01T09:00"), PayMode.BANK, "Priya"),
        Txn(3, TxnType.EXPENSE, 99, Category.OTHER_EXPENSE, "He said \"ok\"\nnext line", at("2026-11-30T20:00"), PayMode.CASH, ""),
        Txn(4, TxnType.EXPENSE, 1000, Category.SHOPPING, "=HYPERLINK(\"x\")", at("2026-11-29T10:00"), PayMode.CARD, ""),
    )
    private val budgets = Budgets(1500000, mapOf(Category.FOOD to 400000, Category.RENT to 1200000))

    @Test fun roundTripKeepsEverything() {
        val text = Csv.write(txns, budgets, zone)
        val parsed = Csv.parse(text, zone)
        assertEquals(0, parsed.skippedLines)
        assertEquals(budgets, parsed.budgets)
        val expected = txns.sortedBy { it.dateMillis }.map { it.copy(id = 0, note = Validation.cleanNote(it.note)) }
        assertEquals(expected, parsed.txns)
    }

    @Test fun writesReadableRowsOldestFirst() {
        val lines = Csv.write(txns, budgets, zone).lines()
        assertEquals("# PaisaTrack backup,1", lines[0])
        assertEquals("date,type,amount,category,mode,member,note", lines[1])
        assertEquals("2026-11-29 10:00,EXPENSE,10,shopping,CARD,,\"'=HYPERLINK(\"\"x\"\")\"", lines[2])
        assertTrue(lines.contains("2026-12-01 13:05,EXPENSE,250.50,food,UPI,,\"Lunch, office\""))
        assertTrue(lines.contains("#budget,total,15000"))
        assertTrue(lines.contains("#budget,food,4000"))
    }

    @Test fun formulaPrefixIsRemovedOnRestore() {
        val parsed = Csv.parse(Csv.write(txns, budgets, zone), zone)
        assertEquals("=HYPERLINK(\"x\")", parsed.txns.first { it.category == Category.SHOPPING }.note)
    }

    @Test fun badRowsAreSkippedAndCounted() {
        val text = """
            # PaisaTrack backup,1
            date,type,amount,category,mode,member,note
            2026-12-01 10:00,EXPENSE,100,food,UPI,,ok
            2026-12-01 10:00,EXPENSE,abc,food,UPI,,bad amount
            2026-13-01 10:00,EXPENSE,100,food,UPI,,bad date
            2026-12-01 10:00,INCOME,100,food,UPI,,category of wrong type
            2026-12-01 10:00,EXPENSE,100,nope,UPI,,unknown category
            2026-12-01 10:00,EXPENSE,100,food,PAYTM,,unknown mode becomes cash
            #budget,salary,100
        """.trimIndent()
        val p = Csv.parse(text, zone)
        assertEquals(2, p.txns.size)
        assertEquals(PayMode.CASH, p.txns[1].mode)
        assertEquals(5, p.skippedLines)
    }

    @Test(expected = Csv.FormatException::class)
    fun rejectsOtherFiles() { Csv.parse("name,phone\nA,1", zone) }

    @Test(expected = Csv.FormatException::class)
    fun rejectsNewerVersion() { Csv.parse("# PaisaTrack backup,9\n", zone) }

    @Test fun acceptsWindowsLineEndingsAndBom() {
        val p = Csv.parse("\uFEFF# PaisaTrack backup,1\r\ndate,type,amount,category,mode,member,note\r\n2026-12-01 10:00,EXPENSE,5,grocery,CASH,,milk\r\n", zone)
        assertEquals(listOf("milk"), p.txns.map { it.note })
    }

    @Test fun ownCategoriesTravelWithTheBackup() {
        val tea = Category("c_tea_abc12", TxnType.EXPENSE, "☕", 0xFF1E88E5, "Tea, snacks")
        CustomCategories.list = listOf(tea)
        try {
            val txns = listOf(Txn(0, TxnType.EXPENSE, 2000, tea, "Chai", at("2026-12-01T10:00"), PayMode.CASH))
            val text = Csv.write(txns, Budgets(null, mapOf(tea to 50000)), zone)
            CustomCategories.list = emptyList()   // a new phone: the category is not known yet
            val p = Csv.parse(text, zone)
            assertEquals(listOf(tea), p.categories)
            assertEquals("Tea, snacks", p.categories.single().customName)
            assertEquals(tea, p.txns.single().category)
            assertEquals(mapOf(tea to 50000L), p.budgets.perCategory)
            assertEquals(0, p.skippedLines)
        } finally {
            CustomCategories.list = emptyList()
        }
    }
}
