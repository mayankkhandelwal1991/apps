package com.mayank.gamekit

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf

/** Local-only storage for progress and settings (no account, nothing leaves the phone). */
class Prefs(context: Context) {
    val sp: SharedPreferences = context.getSharedPreferences("game", Context.MODE_PRIVATE)

    val sound = mutableStateOf(sp.getBoolean("sound", true))
    val music = mutableStateOf(sp.getBoolean("music", true))
    val vibrate = mutableStateOf(sp.getBoolean("vibrate", true))
    val helpSeen = mutableStateOf(sp.getBoolean("help_seen", false))

    fun setSound(v: Boolean) { sound.value = v; sp.edit().putBoolean("sound", v).apply() }
    fun setMusic(v: Boolean) { music.value = v; sp.edit().putBoolean("music", v).apply() }
    fun setVibrate(v: Boolean) { vibrate.value = v; sp.edit().putBoolean("vibrate", v).apply() }
    fun setHelpSeen() { helpSeen.value = true; sp.edit().putBoolean("help_seen", true).apply() }

    fun int(key: String, def: Int = 0) = sp.getInt(key, def)
    fun putInt(key: String, v: Int) = sp.edit().putInt(key, v).apply()
    fun string(key: String, def: String = "") = sp.getString(key, def) ?: def
    fun putString(key: String, v: String) = sp.edit().putString(key, v).apply()
    fun bool(key: String, def: Boolean = false) = sp.getBoolean(key, def)
    fun putBool(key: String, v: Boolean) = sp.edit().putBoolean(key, v).apply()

    /** Stars per level, 0 = not solved. Level 1 is always open; a level opens when the one before has a star. */
    fun stars(level: Int) = sp.getInt("stars_$level", 0)
    fun setStars(level: Int, stars: Int) { if (stars > stars(level)) sp.edit().putInt("stars_$level", stars).apply() }
    fun unlocked(level: Int) = level == 1 || stars(level - 1) > 0
    fun totalStars(levels: Int) = (1..levels).sumOf { stars(it) }
}
