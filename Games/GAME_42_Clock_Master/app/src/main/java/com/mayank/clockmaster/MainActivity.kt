package com.mayank.clockmaster

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Clock Master",
        logo = "⏰",
        tagline = "Learn to tell the time!",
        palette = Palette(
            skyTop = Color(0xFF81D4FA), skyBottom = Color(0xFF3949AB),
            primary = Color(0xFF6D4C41), secondary = Color(0xFF43A047), accent = Color(0xFF1E88E5),
        ),
        shareText = "Clock Master: kids set the hands of a cuckoo clock and read the time through a busy day, from o'clock to five-minute times. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_42_Clock_Master/web/privacy.html",
        help = listOf(
            "🔴" to "The short red hand shows the hour.",
            "🔵" to "The long blue hand shows the minutes.",
            "👆" to "Drag a hand round the clock, or use the buttons, then tap Check.",
            "🐦" to "Get it right and the cuckoo pops out!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tick" to R.raw.sfx_tick, "cuckoo" to R.raw.sfx_cuckoo, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily clock",
        logoArt = { m -> LogoClock(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = ClockGame(daily, exit)
}
