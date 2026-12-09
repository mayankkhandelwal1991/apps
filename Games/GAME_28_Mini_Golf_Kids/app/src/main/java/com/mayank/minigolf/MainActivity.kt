package com.mayank.minigolf

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Mini Golf Kids",
        logo = "⛳",
        tagline = "Pull back, let go, plop!",
        palette = Palette(
            skyTop = Color(0xFF9EE6FF), skyBottom = Color(0xFF3FA9E8),
            primary = Color(0xFF2F8FD8), secondary = Color(0xFFFF8A3D), accent = Color(0xFF2ECC71),
        ),
        shareText = "Mini Golf Kids: pull back to aim, let go to putt. Bumpers, sand traps and bouncy walls. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_28_Mini_Golf_Kids/web/privacy.html",
        help = listOf(
            "✋" to "Put your finger anywhere on the course and pull back.",
            "➡️" to "The arrow shows where the ball will go. Pull further to hit harder.",
            "👋" to "Let go to putt! Walls bounce, bumpers boost, sand slows.",
            "💡" to "After two putts the light bulb can show a good shot.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily hole",
        logoArt = { m -> LogoGolf(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = GolfGame(daily, exit)
}
