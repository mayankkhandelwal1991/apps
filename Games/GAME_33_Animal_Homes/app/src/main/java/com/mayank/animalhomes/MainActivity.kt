package com.mayank.animalhomes

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Animal Homes",
        logo = "🎈",
        tagline = "Fly every animal home!",
        palette = Palette(
            skyTop = Color(0xFF8FD3FF), skyBottom = Color(0xFF3FA36B),
            primary = Color(0xFF2E8B57), secondary = Color(0xFFFF6B81), accent = Color(0xFFFFB82E),
        ),
        shareText = "Animal Homes: kids fly a hot-air balloon over the ocean, rainforest, desert, polar ice, savanna and pond, and drop each animal in its real home. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_33_Animal_Homes/web/privacy.html",
        help = listOf(
            "🎈" to "The balloon carries an animal. Where does it live?",
            "👉" to "Swipe the world (or tap the little map) to fly over each home.",
            "⬇️" to "Tap the balloon or Drop! to send the animal down.",
            "🏡" to "In the right home it stays and tells you a fact.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily trip",
        logoArt = { m -> LogoHomes(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = HomesGame(daily, exit)
}
