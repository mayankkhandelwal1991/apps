package com.mayank.udhaaros.domain

/** Input validation shared by ViewModels and mirrored in firestore.rules. */
object Validators {
    const val NAME_MAX = 60
    const val ADDRESS_MAX = 200
    const val NOTE_MAX = 200
    const val SHOP_MAX = 80

    enum class Error { REQUIRED, TOO_LONG, INVALID_PHONE, INVALID_AMOUNT, FUTURE_DATE }

    fun name(value: String, max: Int = NAME_MAX): Error? {
        val v = value.trim()
        return when {
            v.isEmpty() -> Error.REQUIRED
            v.length > max -> Error.TOO_LONG
            else -> null
        }
    }

    fun optional(value: String, max: Int): Error? = if (value.trim().length > max) Error.TOO_LONG else null

    /**
     * Normalises an Indian mobile number to 10 digits. Accepts "+91 98765 43210",
     * "098765-43210", "9876543210". Returns null if it is not a valid Indian mobile.
     */
    fun normalizeIndianMobile(input: String): String? {
        var digits = input.filter { it.isDigit() }
        if (digits.length == 12 && digits.startsWith("91")) digits = digits.drop(2)
        if (digits.length == 11 && digits.startsWith("0")) digits = digits.drop(1)
        return if (digits.length == 10 && digits[0] in '6'..'9') digits else null
    }

    /** Customer phone: optional, but if present must be a valid mobile. */
    fun customerPhone(input: String): Error? =
        if (input.isBlank() || normalizeIndianMobile(input) != null) null else Error.INVALID_PHONE

    fun amount(input: String): Error? = if (Money.parseToPaise(input) == null) Error.INVALID_AMOUNT else null

    /** Entries may be back-dated but not placed more than 5 minutes in the future. */
    fun occurredAt(millis: Long, nowMillis: Long): Error? =
        if (millis > nowMillis + 5 * 60_000) Error.FUTURE_DATE else null

    /** E.164 format for Firebase phone auth. */
    fun toE164India(input: String): String? = normalizeIndianMobile(input)?.let { "+91$it" }
}
