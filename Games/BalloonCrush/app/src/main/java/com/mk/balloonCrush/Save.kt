package com.mk.balloonCrush

import android.content.Context
import androidx.core.content.edit

/** High scores and the sound switch. The first launch after updating from version 4 imports its high scores. */
class Save(context: Context) {
    private val p = context.getSharedPreferences("game", Context.MODE_PRIVATE)

    var sound: Boolean
        get() = p.getBoolean("sound", true)
        set(v) = p.edit { putBoolean("sound", v) }

    fun best(t: Theme) = p.getInt("best_${t.ordinal}", 0)

    fun score(t: Theme, score: Int) { if (score > best(t)) p.edit { putInt("best_${t.ordinal}", score) } }

    init {
        if (!p.getBoolean("imported", false)) {
            val old = context.getSharedPreferences("Cocos2dxPrefsFile", Context.MODE_PRIVATE).all
            for (t in Theme.entries) score(t, (old["high_score_key_${t.ordinal}"] as? Number)?.toInt() ?: 0)
            p.edit { putBoolean("imported", true) }
        }
    }
}
