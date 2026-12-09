package com.mayank.spotthedifference

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Spot the Difference",
        logo = "👀",
        tagline = "Two pictures, little changes!",
        palette = Palette(
            skyTop = Color(0xFF9AE6B4), skyBottom = Color(0xFF1E9E8A),
            primary = Color(0xFF14A38B), secondary = Color(0xFFFF8A3D), accent = Color(0xFF8E6CFF),
        ),
        shareText = "Spot the Difference: kids compare two happy pictures and find what changed. 40 levels, free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_16_Spot_the_Difference/web/privacy.html",
        help = listOf(
            "👀" to "Look at both pictures. Some things are different!",
            "👆" to "Tap a difference in either picture.",
            "🎨" to "A colour changed, something is missing, bigger, turned around or new.",
            "💡" to "Stuck? The light bulb shows one (3 per level).",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily puzzle",
        logoArt = { m -> LogoSpot(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = SpotGame(daily, exit)
}
