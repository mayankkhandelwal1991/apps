package com.mayank.towerstack

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Tower Stack",
        logo = "🧱",
        tagline = "Build it tall!",
        palette = Palette(
            skyTop = Color(0xFF8FD8FF), skyBottom = Color(0xFF5B7BEF),
            primary = Color(0xFF5B6BEF), secondary = Color(0xFFFFB300), accent = Color(0xFFFF6B6B),
        ),
        shareText = "Tower Stack: kids drop smiling blocks from a crane to build towers up to the clouds. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_22_Tower_Stack/web/privacy.html",
        help = listOf(
            "👆" to "Tap anywhere to drop the swinging block.",
            "🎯" to "Line it up with the block below. Bits that stick out fall off.",
            "✨" to "A perfect drop makes the next block a little wider.",
            "🚩" to "Reach the number at the top to finish the tower.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily tower",
        logoArt = { m -> LogoTower(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = TowerGame(daily, exit)
}
