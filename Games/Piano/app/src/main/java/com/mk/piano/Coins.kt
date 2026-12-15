package com.mk.piano

/**
 * Coins buy colours for the keys and nothing else: every song and sound stays free. They cannot be
 * bought with money. Playing songs earns enough for every colour, so the video is only ever a choice.
 * No Android in this file, so it can be unit tested.
 */
const val COINS_PER_STAR = 5
const val COINS_PER_VIDEO = 20
const val VIDEOS_A_DAY = 3

/** Colours are 0xAARRGGBB. Saved by name: never rename one. */
enum class KeyColors(val label: String, val price: Int, val white: Long, val black: Long) {
    CLASSIC("Classic", 0, 0xFFFFFFFF, 0xFF14181C),
    ROSE("Pink", 40, 0xFFFFD3E2, 0xFF8A2C58),
    MINT("Mint", 60, 0xFFCFF3DF, 0xFF1D6145),
    SKY("Sky", 80, 0xFFD2E7FF, 0xFF24498A),
    LILAC("Lilac", 100, 0xFFE5D8FF, 0xFF4D2F86),
    COCOA("Cocoa", 120, 0xFFF6E3CE, 0xFF5A3420),
}

data class Wallet(val coins: Int = 0, val owned: Set<KeyColors> = setOf(KeyColors.CLASSIC)) {
    fun earn(n: Int) = copy(coins = coins + n)
    fun canBuy(c: KeyColors) = c !in owned && coins >= c.price
    fun buy(c: KeyColors) = if (canBuy(c)) Wallet(coins - c.price, owned + c) else this
}

/** Videos already watched on one day; a new day starts again from none. */
data class Watched(val day: Long = 0, val count: Int = 0) {
    fun left(today: Long) = if (day == today) (VIDEOS_A_DAY - count).coerceAtLeast(0) else VIDEOS_A_DAY
    fun plusOne(today: Long) = Watched(today, if (day == today) count + 1 else 1)
}
