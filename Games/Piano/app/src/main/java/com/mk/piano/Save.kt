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

    fun stars(song: Song) = p.getInt("stars_${song.title}", 0)
    fun stars(song: Song, n: Int) { if (n > stars(song)) p.edit { putInt("stars_${song.title}", n) } }
}
