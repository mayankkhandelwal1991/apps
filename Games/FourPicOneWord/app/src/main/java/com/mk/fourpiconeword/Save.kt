package com.mk.fourpiconeword

import android.content.Context
import androidx.core.content.edit

/** Progress on the device. The first launch after updating from version 34 imports the old level and coins. */
class Save(context: Context, levels: List<Level>) {
    private val p = context.getSharedPreferences("game", Context.MODE_PRIVATE)

    var level: Int
        get() = p.getInt("level", 0)
        set(v) = p.edit { putInt("level", v); putInt("hints", 0) }
    var coins: Int
        get() = p.getInt("coins", 0)
        set(v) = p.edit { putInt("coins", v) }

    /** Hints already bought for the current level: 0, 1 or 2. */
    var hints: Int
        get() = p.getInt("hints", 0)
        set(v) = p.edit { putInt("hints", v) }

    /** The last level whose start was paid for, so leaving and coming back costs nothing. */
    var started: Int
        get() = p.getInt("started", 0)
        set(v) = p.edit { putInt("started", v) }

    /** The player has tapped "rate": never ask again. */
    var rated: Boolean
        get() = p.getBoolean("rated", false)
        set(v) = p.edit { putBoolean("rated", v) }

    init {
        if (!p.contains("level")) {
            val old = context.getSharedPreferences("Cocos2dxPrefsFile", Context.MODE_PRIVATE).all
            fun oldInt(key: String) = when (val v = old[key]) {
                is Number -> v.toInt()
                is String -> v.toIntOrNull()
                else -> null
            } ?: 0
            level = migratedIndex(levels, oldInt("THEME_1_LEVEL_NUMBER").coerceAtLeast(1))
            coins = oldInt("gold_coin_value").coerceAtLeast(0)
        }
        if (!p.contains("started")) started = level // the first level, or the one being played before version 40, is free
    }
}
