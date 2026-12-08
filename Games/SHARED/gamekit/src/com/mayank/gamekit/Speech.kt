package com.mayank.gamekit

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** The phone's own text to speech (on device, nothing is sent anywhere). Silent when the Sound switch is off
 *  or no voice is installed. */
class Speaker(context: Context, private val prefs: Prefs) {
    private var ready = false
    private lateinit var tts: TextToSpeech
    init {
        tts = TextToSpeech(context.applicationContext) { ok ->
            ready = ok == TextToSpeech.SUCCESS
            if (ready) runCatching { tts.language = Locale.US; tts.setSpeechRate(.9f); tts.setPitch(1.15f) }
        }
    }
    fun say(text: String) { if (ready && prefs.sound.value) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "say") }
    fun close() { runCatching { tts.stop(); tts.shutdown() } }
}

/** A [Speaker] that lives as long as the calling screen. */
@Composable
fun rememberSpeaker(): Speaker {
    val kit = LocalKit.current
    val context = LocalContext.current
    val s = remember { Speaker(context, kit.prefs) }
    DisposableEffect(Unit) { onDispose { s.close() } }
    return s
}
