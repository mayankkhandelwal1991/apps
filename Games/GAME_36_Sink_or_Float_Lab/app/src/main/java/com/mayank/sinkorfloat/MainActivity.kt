package com.mayank.sinkorfloat

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Sink or Float Lab",
        logo = "🧪",
        tagline = "Guess, drop, and find out!",
        palette = Palette(
            skyTop = Color(0xFF80DEEA), skyBottom = Color(0xFF00838F),
            primary = Color(0xFF00838F), secondary = Color(0xFFFF7043), accent = Color(0xFF5C6BC0),
        ),
        shareText = "Sink or Float Lab: kids guess whether a key, an apple, a sponge or a spoon will sink or float, then drop it in the water tank to find out why. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_36_Sink_or_Float_Lab/web/privacy.html",
        help = listOf(
            "🤔" to "Look at the thing. Will it sink or float?",
            "👆" to "Tap Float or Sink to make your guess.",
            "💦" to "Watch it splash into the tank and find out why.",
            "⚖️" to "Later: pick which of two things sinks (or floats).",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "drop" to R.raw.sfx_drop, "splash" to R.raw.sfx_splash, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily experiment",
        logoArt = { m -> LogoLab(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = LabGame(daily, exit)
}
