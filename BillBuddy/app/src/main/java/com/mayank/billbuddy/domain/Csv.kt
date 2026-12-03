package com.mayank.billbuddy.domain

import java.time.LocalDate

/**
 * Backup file: plain CSV that opens in Excel or Google Sheets and can be restored.
 *
 *     # BillBuddy backup,1
 *     record,id,name,kind,amount,due,repeat,anchor,remind,autopay,installments,active,note
 *     bill,3,Electricity,electricity,,2026-12-10,MONTHLY,10,3,no,,yes,
 *     record,bill_id,name,kind,amount,due,paid_on,note
 *     payment,3,Electricity,electricity,1240.00,2026-11-10,2026-11-08,
 *
 * Bill ids are kept so restored payments stay linked to their bill.
 */
object Csv {
    const val MAGIC = "# BillBuddy backup"
    const val VERSION = 1
    private const val BILL_HEADER = "record,id,name,kind,amount,due,repeat,anchor,remind,autopay,installments,active,note"
    private const val PAYMENT_HEADER = "record,bill_id,name,kind,amount,due,paid_on,note"

    data class Parsed(val bills: List<Bill>, val payments: List<Payment>, val skippedLines: Int)

    class FormatException(message: String) : Exception(message)

    fun write(bills: List<Bill>, payments: List<Payment>): String = buildString {
        append(MAGIC).append(',').append(VERSION).append('\n')
        append(BILL_HEADER).append('\n')
        bills.sortedBy { it.id }.forEach { b ->
            row(
                "bill", b.id.toString(), b.name, b.kind.code, b.amountPaise?.let { Money.toEditable(it) }.orEmpty(),
                b.dueDate.toString(), b.repeat.name, b.anchorDay.toString(), b.remindDaysBefore.toString(),
                yn(b.autopay), b.installmentsLeft?.toString().orEmpty(), yn(b.active), b.note,
            )
        }
        append(PAYMENT_HEADER).append('\n')
        payments.sortedWith(compareBy<Payment> { it.paidOn }.thenBy { it.id }).forEach { p ->
            row("payment", p.billId.toString(), p.billName, p.kind.code, Money.toEditable(p.amountPaise), p.dueDate.toString(), p.paidOn.toString(), p.note)
        }
    }

    private fun StringBuilder.row(vararg fields: String) { append(fields.joinToString(",") { escape(it) }).append('\n') }
    private fun yn(b: Boolean) = if (b) "yes" else "no"

    /** Throws [FormatException] when the text is not a BillBuddy backup. Bad rows are skipped and counted. */
    fun parse(text: String): Parsed {
        val rows = splitRows(text.removePrefix("\uFEFF"))
        val first = rows.firstOrNull() ?: throw FormatException("empty file")
        if (first.firstOrNull()?.trim() != MAGIC) throw FormatException("not a BillBuddy backup")
        val version = first.getOrNull(1)?.trim()?.toIntOrNull() ?: throw FormatException("missing version")
        if (version > VERSION) throw FormatException("backup from a newer app version")
        val bills = LinkedHashMap<Long, Bill>()
        val payments = ArrayList<Payment>()
        var skipped = 0
        for (row in rows.drop(1)) {
            if (row.all { it.isBlank() }) continue
            when (row[0].trim()) {
                "record" -> {}
                "bill" -> parseBill(row)?.takeIf { it.id !in bills }?.let { bills[it.id] = it } ?: skipped++
                "payment" -> parsePayment(row)?.let { payments += it } ?: skipped++
                else -> if (!row[0].startsWith("#")) skipped++
            }
        }
        return Parsed(bills.values.toList(), payments, skipped)
    }

    private fun date(s: String?): LocalDate? = runCatching { LocalDate.parse(s?.trim().orEmpty()) }.getOrNull()

    private fun parseBill(r: List<String>): Bill? {
        if (r.size < 12) return null
        val id = r[1].trim().toLongOrNull()?.takeIf { it > 0 } ?: return null
        val name = Validation.cleanText(r[2], Validation.NAME_MAX).ifEmpty { return null }
        val kind = BillKind.fromCode(r[3].trim()) ?: return null
        val amount = r[4].trim().let { if (it.isEmpty()) null else Money.parseToPaise(it) ?: return null }
        val due = date(r[5]) ?: return null
        val repeat = runCatching { Repeat.valueOf(r[6].trim()) }.getOrNull() ?: return null
        val anchor = r[7].trim().toIntOrNull()?.takeIf { it in 1..31 } ?: due.dayOfMonth
        val remind = r[8].trim().toIntOrNull()?.takeIf { it in 0..30 } ?: 3
        val installments = r[10].trim().let { if (it.isEmpty()) null else it.toIntOrNull()?.takeIf { n -> n in 0..Validation.INSTALLMENTS_MAX } ?: return null }
        return Bill(
            id, name, kind, amount, due, repeat, anchor, remind,
            autopay = r[9].trim() == "yes", installmentsLeft = installments, active = r[11].trim() != "no",
            note = Validation.cleanText(r.getOrNull(12).orEmpty(), Validation.NOTE_MAX),
        )
    }

    private fun parsePayment(r: List<String>): Payment? {
        if (r.size < 7) return null
        val billId = r[1].trim().toLongOrNull() ?: return null
        val name = Validation.cleanText(r[2], Validation.NAME_MAX).ifEmpty { return null }
        val kind = BillKind.fromCode(r[3].trim()) ?: return null
        val amount = Money.parseToPaise(r[4]) ?: return null
        val due = date(r[5]) ?: return null
        val paid = date(r[6]) ?: return null
        return Payment(0, billId, name, kind, amount, due, paid, Validation.cleanText(r.getOrNull(7).orEmpty(), Validation.NOTE_MAX))
    }

    private fun escape(s: String): String {
        // Leading = + - @ would run as a formula in spreadsheets: prefix with an apostrophe.
        val safe = if (s.isNotEmpty() && s[0] in "=+-@" && s.toDoubleOrNull() == null) "'$s" else s
        return if (safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }

    /** RFC 4180 rows: quoted fields may contain commas, quotes ("") and newlines. */
    fun splitRows(text: String): List<List<String>> {
        val rows = ArrayList<List<String>>()
        var row = ArrayList<String>()
        val field = StringBuilder()
        var quoted = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') { field.append('"'); i++ } else quoted = false
                } else field.append(c)
            } else when (c) {
                '"' -> quoted = true
                ',' -> { row += field.toString(); field.clear() }
                '\r' -> {}
                '\n' -> { row += field.toString(); field.clear(); rows += row; row = ArrayList() }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) { row += field.toString(); rows += row }
        return rows.map { r -> r.map { if (it.startsWith("'") && it.length > 1 && it[1] in "=+-@") it.drop(1) else it } }
    }
}
