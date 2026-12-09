package com.mayank.balancescale

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Balance Scale",
        logo = "⚖️",
        tagline = "Make it level!",
        palette = Palette(
            skyTop = Color(0xFFC5CAE9), skyBottom = Color(0xFF3949AB),
            primary = Color(0xFF3949AB), secondary = Color(0xFFFFA000), accent = Color(0xFF43A047),
        ),
        shareText = "Balance Scale: kids add number blocks to balance a scale, find the weight of mystery boxes and guess which real things are heavier. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_46_Balance_Scale/web/privacy.html",
        help = listOf(
            "⚖️" to "The heavier side goes down.",
            "🧱" to "Tap blocks to put them on the right side.",
            "👆" to "Tap a block on the scale to take it off.",
            "🐘" to "Sometimes: which real thing is heavier?",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "clunk" to R.raw.sfx_clunk, "ding" to R.raw.sfx_ding, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily balance",
        logoArt = { m -> LogoScale(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = BalanceGame(daily, exit)
}
