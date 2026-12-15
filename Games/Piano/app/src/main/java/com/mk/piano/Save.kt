package com.mk.piano

import android.content.Context
import androidx.core.content.edit

class Save(context: Context) {
    private val p = context.getSharedPreferences("piano", Context.MODE_PRIVATE)

    var instrument: Instrument
        get() = Instrument.entries.getOrElse(p.getInt("instrument", 0)) { Instrument.PIANO }
        set(v) = p.edit { putInt("instrument", v.ordinal) }
    var names: Names
        get() = Names.entries.getOrElse(p.getInt("names", 0)) { Names.ABC }
        set(v) = p.edit { putInt("names", v.ordinal) }
    var recording: Recording
        get() = Recording.parse(p.getString("recording", "").orEmpty())
        set(v) = p.edit { putString("recording", v.toString()) }

    var wallet: Wallet
        get() = Wallet(p.getInt("coins", 0), p.getStringSet("colors", null).orEmpty().mapNotNull(::color).toSet() + KeyColors.CLASSIC)
        set(v) = p.edit { putInt("coins", v.coins); putStringSet("colors", v.owned.map { it.name }.toSet()) }
    var colors: KeyColors
        get() = color(p.getString("color", null)) ?: KeyColors.CLASSIC
        set(v) = p.edit { putString("color", v.name) }
    var watched: Watched
        get() = Watched(p.getLong("video_day", 0), p.getInt("video_count", 0))
        set(v) = p.edit { putLong("video_day", v.day); putInt("video_count", v.count) }

    private fun color(name: String?) = KeyColors.entries.firstOrNull { it.name == name }

    fun stars(song: Song) = p.getInt("stars_${song.title}", 0)
    fun stars(song: Song, n: Int) { if (n > stars(song)) p.edit { putInt("stars_${song.title}", n) } }
}
