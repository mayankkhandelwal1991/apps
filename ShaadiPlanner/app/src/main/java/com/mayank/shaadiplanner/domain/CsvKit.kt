package com.mayank.shaadiplanner.domain

import java.time.LocalDate

/** Shared CSV helpers for the backup file (RFC 4180, safe to open in Excel / Google Sheets). */
object CsvKit {
    class FormatException(message: String) : Exception(message)

    fun row(vararg fields: String): String = fields.joinToString(",") { escape(it) } + "\n"

    fun escape(s: String): String {
        // Leading = + - @ would run as a formula in spreadsheets: prefix with an apostrophe.
        val safe = if (s.isNotEmpty() && s[0] in "=+-@" && s.toDoubleOrNull() == null) "'$s" else s
        return if (safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }

    /** Checks the "# <App> backup,<version>" first line and returns the remaining rows. */
    fun open(text: String, magic: String, maxVersion: Int): List<List<String>> {
        val rows = splitRows(text.removePrefix("\uFEFF"))
        val first = rows.firstOrNull() ?: throw FormatException("empty file")
        if (first.firstOrNull()?.trim() != magic) throw FormatException("not a backup of this app")
        val version = first.getOrNull(1)?.trim()?.toIntOrNull() ?: throw FormatException("missing version")
        if (version > maxVersion) throw FormatException("backup from a newer app version")
        return rows.drop(1).filter { r -> r.any { it.isNotBlank() } }
    }

    fun date(s: String?): LocalDate? = runCatching { LocalDate.parse(s?.trim().orEmpty()) }.getOrNull()
    fun yn(b: Boolean) = if (b) "yes" else "no"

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

    fun clean(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
}

/** What Settings needs to save and restore a backup; each app implements it for its own data. */
interface BackupSource {
    /** CSV text and the number of records in it. */
    suspend fun export(): Pair<String, Int>
    /** Replaces all data. Returns records restored and lines skipped; throws [CsvKit.FormatException]. */
    suspend fun import(text: String): Pair<Int, Int>
}
