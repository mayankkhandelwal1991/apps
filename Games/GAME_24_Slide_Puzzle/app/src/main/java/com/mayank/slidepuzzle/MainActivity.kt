package com.mayank.slidepuzzle

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Slide Puzzle",
        logo = "🧩",
        tagline = "Slide the picture back!",
        palette = Palette(
            skyTop = Color(0xFFC9B8FF), skyBottom = Color(0xFF6B5BD6),
            primary = Color(0xFF6B5BD6), secondary = Color(0xFFFF8A3D), accent = Color(0xFF1EC8C8),
        ),
        shareText = "Slide Puzzle: kids slide picture pieces to rebuild a lion, a rocket, a castle and more. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_24_Slide_Puzzle/web/privacy.html",
        help = listOf(
            "👆" to "Tap a piece next to the gap to slide it in.",
            "↔️" to "Tap further along the same row or column to slide several at once.",
            "👀" to "Peek shows the whole picture for a moment.",
            "🔢" to "Numbers show where each piece belongs.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily puzzle",
        logoArt = { m -> LogoSlide(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = SlideGame(daily, exit)
}
