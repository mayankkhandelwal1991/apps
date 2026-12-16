package com.mk.fourpiconeword

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val levels = parseLevels(assets.open("levels.txt").bufferedReader().use { it.readText() })
        val save = Save(this, levels)
        val ads = Ads(this).apply { start() }
        setContent { App(levels, save, onAd = ads::between, videoReady = ads::videoReady, onVideo = ads::showVideo, onRate = { store("com.mk.fourpiconeword") }, onKidsQuiz = { store("com.mk.kidsquiz") }, onMore = ::moreGames, onExit = ::finish) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun store(id: String) =
        open("market://details?id=$id") || open("https://play.google.com/store/apps/details?id=$id")

    private fun moreGames() = open("https://play.google.com/store/apps/developer?id=Mayank+Logic")

    private fun open(url: String): Boolean = try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
