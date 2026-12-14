package com.mk.piano

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper

class Sounds(context: Context) {
    private val assets = context.assets
    private val pool = SoundPool.Builder().setMaxStreams(16).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).build()
    private val ids = HashMap<Pair<Instrument, Int>, Int>()
    private val handler = Handler(Looper.getMainLooper())

    var instrument = Instrument.PIANO
        set(v) { field = v; load(v) }

    init { load(instrument) }

    private fun load(i: Instrument) {
        for (n in LOW..87 step 3) ids.getOrPut(i to n) { assets.openFd("sounds/${i.file}_$n.ogg").use { pool.load(it, 1) } }
    }

    /** Starts a note; the result goes to [release]. */
    fun play(note: Int): Int =
        ids[instrument to sampleFor(note)]?.let { pool.play(it, VOLUME, VOLUME, 1, 0, rateFor(note)) } ?: 0

    /** The finger left the key: piano and organ notes fade out, plucked ones ring on. */
    fun release(stream: Int) {
        if (stream == 0 || instrument.ringsOn) return
        for (i in 1..8) handler.postDelayed({
            if (i < 8) (VOLUME * (8 - i) / 8).let { pool.setVolume(stream, it, it) } else pool.stop(stream)
        }, i * 30L)
    }

    fun pause() = pool.autoPause()
    fun resume() = pool.autoResume()
    fun close() { handler.removeCallbacksAndMessages(null); pool.release() }

    private companion object { const val VOLUME = 0.8f }
}
