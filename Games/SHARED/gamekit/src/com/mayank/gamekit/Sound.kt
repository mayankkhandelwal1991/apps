package com.mayank.gamekit

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Short sound effects (SoundPool) + one looping background tune. Both follow the Settings switches. */
class Sound(private val context: Context, private val prefs: Prefs, effects: Map<String, Int>, private val musicRes: Int?) {
    private val pool = SoundPool.Builder().setMaxStreams(6)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .build()
    private val ids = effects.mapValues { pool.load(context, it.value, 1) }
    private var player: MediaPlayer? = null
    private var resumed = false

    fun play(name: String, rate: Float = 1f) {
        if (!prefs.sound.value) return
        ids[name]?.let { pool.play(it, 0.9f, 0.9f, 1, 0, rate.coerceIn(0.5f, 2f)) }
    }

    fun buzz(ms: Long = 30) {
        if (!prefs.vibrate.value) return
        val v = if (Build.VERSION.SDK_INT >= 31) (context.getSystemService(VibratorManager::class.java))?.defaultVibrator
        else @Suppress("DEPRECATION") (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
        runCatching { v?.vibrate(VibrationEffect.createOneShot(ms, 60)) }
    }

    /** Call from Activity onResume / onPause. */
    fun onResume() { resumed = true; updateMusic() }
    fun onPause() { resumed = false; player?.pause() }

    fun updateMusic() {
        val res = musicRes ?: return
        if (resumed && prefs.music.value) {
            val p = player ?: MediaPlayer.create(context, res)?.apply { isLooping = true; setVolume(0.35f, 0.35f) }.also { player = it }
            if (p != null && !p.isPlaying) p.start()
        } else player?.pause()
    }

    fun release() { pool.release(); player?.release(); player = null }
}
