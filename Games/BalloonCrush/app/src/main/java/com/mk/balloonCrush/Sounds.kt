package com.mk.balloonCrush

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

/** Background music plus the pop and button sounds. [on] is the player's sound switch. */
class Sounds(context: Context, on: Boolean) {
    private val pool = SoundPool.Builder().setMaxStreams(6).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val pop = pool.load(context, R.raw.pop, 1)
    private val click = pool.load(context, R.raw.click, 1)
    private val music: MediaPlayer? = MediaPlayer.create(context, R.raw.music)?.apply { isLooping = true }
    private var visible = false

    var on = on
        set(v) { field = v; update() }

    fun visible(v: Boolean) { visible = v; update() }
    fun pop() { if (on) pool.play(pop, 1f, 1f, 1, 0, 1f) }
    fun click() { if (on) pool.play(click, 1f, 1f, 1, 0, 1f) }
    fun release() { music?.release(); pool.release() }

    private fun update() {
        val m = music ?: return
        if (on && visible) { if (!m.isPlaying) m.start() } else if (m.isPlaying) m.pause()
    }
}
