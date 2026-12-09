package com.mayank.solarsystemexplorer

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Solar System Explorer",
        logo = "🪐",
        tagline = "Put every planet in its place!",
        palette = Palette(
            skyTop = Color(0xFF1B1550), skyBottom = Color(0xFF3B2A8C),
            primary = Color(0xFF5B4BDB), secondary = Color(0xFFFF8F3D), accent = Color(0xFF26B5A8),
        ),
        shareText = "Solar System Explorer: kids put the eight planets on their paths around the Sun and learn a fact about each one. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_31_Solar_System_Explorer/web/privacy.html",
        help = listOf(
            "🪐" to "Drag a planet onto its path around the Sun (or tap the planet, then tap the path).",
            "1️⃣" to "Path 1 is closest to the Sun. Mercury lives there!",
            "💡" to "Every planet tells you a fact. Tap the speaker to hear it again.",
            "❓" to "Then answer the space questions.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily mission",
        logoArt = { m -> LogoSolar(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = SolarGame(daily, exit)
}
