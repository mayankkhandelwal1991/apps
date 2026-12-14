package com.mk.piano

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    private lateinit var sounds: Sounds
    private lateinit var ads: Ads

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        sounds = Sounds(this)
        val save = Save(this)
        ads = Ads(this).apply { start() }
        setContent { App(save, sounds, ads, ::store, onMore = { open("https://play.google.com/store/apps/developer?id=Mayank+Logic") }) }
    }

    override fun onResume() { super.onResume(); sounds.resume(); ads.resume() }
    override fun onPause() { sounds.pause(); ads.pause(); super.onPause() }
    override fun onDestroy() { sounds.close(); ads.destroy(); super.onDestroy() }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun store(id: String) {
        if (!open("market://details?id=$id")) open("https://play.google.com/store/apps/details?id=$id")
    }

    private fun open(url: String): Boolean = try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
