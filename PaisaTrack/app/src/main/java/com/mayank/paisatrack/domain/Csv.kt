package com.mayank.paisatrack.domain

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Backup / export file: plain CSV that opens in Excel or Google Sheets and can be restored.
 *
 *     # PaisaTrack backup,1
 *     date,type,amount,category,mode,member,note
 *     2026-12-01 10:30,EXPENSE,250.50,food,UPI,,"Lunch, office"
 *     #budget,total,15000
 *     #budget,food,4000
 *     #category,c_tea_k3x9a,EXPENSE,☕,4280731957,Tea & snacks
 *
 * Dates are local time of the phone that wrote the file.
 */
object Csv {
    const val MAGIC = "# PaisaTrack backup"
    const val VERSION = 1
    private const val HEADER = "date,type,amount,category,mode,member,note"
    private const val BUDGET = "#budget"
    private const val CATEGORY = "#category"
    private const val TOTAL = "total"
    private val DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    /** [categories] = the user's own categories found in the file (none in older backups). */
    data class Parsed(val txns: List<Txn>, val budgets: Budgets, val skippedLines: Int, val categories: List<Category> = emptyList())

    class FormatException(message: String) : Exception(message)

    fun write(txns: List<Txn>, budgets: Budgets, zone: ZoneId): String = buildString {
        append(MAGIC).append(',').append(VERSION).append('\n')
        append(HEADER).append('\n')
        // The user's own categories first, so a restore knows them before reading the entries.
        // (Older app versions skip # lines, and the entries of these categories.)
        val used = (txns.map { it.category } + budgets.perCategory.keys).filter { it.isCustom }
        (CustomCategories.list + used).distinctBy { it.code }.forEach { c ->
            append(listOf(CATEGORY, c.code, c.type.name, c.emoji, c.color.toString(), c.customName.orEmpty()).joinToString(",") { escape(it) }).append('\n')
        }
        txns.sortedWith(compareBy<Txn> { it.dateMillis }.thenBy { it.id }).forEach { t ->
            val date = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(t.dateMillis), zone).format(DATE)
            append(listOf(date, t.type.name, Money.toEditable(t.amountPaise), t.category.code, t.mode.name, t.member, t.note)
                .joinToString(",") { escape(it) }).append('\n')
        }
        budgets.total?.let { append("$BUDGET,$TOTAL,${Money.toEditable(it)}\n") }
        budgets.perCategory.entries.sortedBy { it.key.ordinal }.forEach { (c, v) ->
            append("$BUDGET,${c.code},${Money.toEditable(v)}\n")
        }
    }

    /** Throws [FormatException] when the text is not a PaisaTrack backup. Bad rows are skipped and counted. */
    fun parse(text: String, zone: ZoneId): Parsed {
        val rows = splitRows(text.removePrefix("\uFEFF"))
        val first = rows.firstOrNull() ?: throw FormatException("empty file")
        if (first.firstOrNull()?.trim() != MAGIC) throw FormatException("not a PaisaTrack backup")
        val version = first.getOrNull(1)?.trim()?.toIntOrNull() ?: throw FormatException("missing version")
        if (version > VERSION) throw FormatException("backup from a newer app version")
        val txns = ArrayList<Txn>()
        var total: Long? = null
        val per = LinkedHashMap<Category, Long>()
        val custom = LinkedHashMap<String, Category>()
        fun cat(code: String) = custom[code] ?: Category.fromCode(code)
        var skipped = 0
        for (row in rows.drop(1)) {
            if (row.all { it.isBlank() }) continue
            if (row[0] == HEADER.substringBefore(',')) continue
            if (row[0] == CATEGORY) {
                val c = CustomCategories.decode(row.drop(1).take(5).joinToString("|")).firstOrNull()
                if (c == null) skipped++ else custom[c.code] = c
                continue
            }
            if (row[0] == BUDGET) {
                val amount = row.getOrNull(2)?.let { Money.parseToPaise(it) }
                val key = row.getOrNull(1)
                when {
                    amount == null -> skipped++
                    key == TOTAL -> total = amount
                    else -> cat(key.orEmpty())?.takeIf { it.type == TxnType.EXPENSE }
                        ?.let { per[it] = amount } ?: skipped++
                }
                continue
            }
            if (row[0].startsWith("#")) continue
            val t = parseTxn(row, zone, ::cat)
            if (t == null) skipped++ else txns += t
        }
        return Parsed(txns, Budgets(total, per), skipped, custom.values.toList())
    }

    private fun parseTxn(r: List<String>, zone: ZoneId, cat: (String) -> Category?): Txn? {
        if (r.size < 5) return null
        val date = runCatching { LocalDateTime.parse(r[0].trim(), DATE) }.getOrNull() ?: return null
        val type = runCatching { TxnType.valueOf(r[1].trim()) }.getOrNull() ?: return null
        val amount = Money.parseToPaise(r[2]) ?: return null
        val category = cat(r[3].trim())?.takeIf { it.type == type } ?: return null
        val mode = runCatching { PayMode.valueOf(r[4].trim()) }.getOrDefault(PayMode.CASH)
        val member = r.getOrNull(5)?.let { Validation.cleanMember(it) }.orEmpty()
        val note = Validation.cleanNote(r.getOrNull(6).orEmpty())
        return Txn(0, type, amount, category, note, date.atZone(zone).toInstant().toEpochMilli(), mode, member)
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
