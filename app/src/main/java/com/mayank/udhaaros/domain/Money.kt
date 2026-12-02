package com.mayank.udhaaros.domain

import kotlin.math.abs

/**
 * Indian Rupee helpers. Money is always whole paise (1 ₹ = 100 paise).
 * Formatting uses Indian digit grouping (1,23,45,678) independent of device locale.
 */
object Money {
    /** Largest single entry accepted: ₹1,00,00,000 (one crore). Mirrors firestore.rules. */
    const val MAX_ENTRY_PAISE: Long = 1_000_000_000L

    /**
     * Parses user input like "1,250", "1250.5", "₹ 1,25,000.75" into paise.
     * Returns null for empty, malformed, more than 2 decimals, or out of range.
     */
    fun parseToPaise(input: String): Long? {
        val cleaned = input.trim().replace("₹", "").replace(",", "").replace(" ", "")
        if (cleaned.isEmpty()) return null
        if (!Regex("""^\d{1,10}(\.\d{0,2})?$""").matches(cleaned)) return null
        val parts = cleaned.split('.')
        val rupees = parts[0].toLongOrNull() ?: return null
        val paiseStr = parts.getOrNull(1).orEmpty().padEnd(2, '0')
        val paise = if (paiseStr.isEmpty()) 0L else paiseStr.toLong()
        val total = rupees * 100 + paise
        return if (total in 1..MAX_ENTRY_PAISE) total else null
    }

    /** "₹1,25,000" or "₹1,25,000.50"; negative values as "-₹500". */
    fun format(paise: Long, alwaysShowPaise: Boolean = false): String {
        val sign = if (paise < 0) "-" else ""
        val absVal = abs(paise)
        val rupees = absVal / 100
        val p = absVal % 100
        val grouped = groupIndian(rupees)
        val decimals = if (p != 0L || alwaysShowPaise) "." + p.toString().padStart(2, '0') else ""
        return "$sign₹$grouped$decimals"
    }

    /** Groups digits Indian-style: last 3, then pairs. */
    fun groupIndian(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val pairs = ArrayList<String>()
        while (rest.length > 2) {
            pairs.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) pairs.add(0, rest)
        return pairs.joinToString(",") + "," + last3
    }

    /** Plain number for editing, e.g. 125050 -> "1250.50", 125000 -> "1250". */
    fun toEditable(paise: Long): String {
        val r = paise / 100
        val p = paise % 100
        return if (p == 0L) r.toString() else "$r.${p.toString().padStart(2, '0')}"
    }
}
