package com.mk.balloonCrush

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    private lateinit var ads: Ads
    private lateinit var sounds: Sounds
    private val visible = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val save = Save(this)
        ads = Ads(this).apply { start() }
        sounds = Sounds(this, save.sound)
        setContent {
            App(save, sounds, ads, visible.value, onRate = ::rate, onExit = { Promo.askLeave(this) { finish() } })
            PromoLayer(this)
        }
    }

    override fun onResume() { super.onResume(); visible.value = true; sounds.visible(true) }
    override fun onPause() { sounds.visible(false); visible.value = false; super.onPause() }
    override fun onDestroy() { sounds.release(); super.onDestroy() }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun rate() {
        val id = "com.mk.balloonCrush"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$id".toUri()))
        } catch (_: ActivityNotFoundException) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$id".toUri()))
            } catch (_: ActivityNotFoundException) {
            }
        }
    }
}
