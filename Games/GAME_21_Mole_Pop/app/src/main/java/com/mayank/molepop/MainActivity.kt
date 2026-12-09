package com.mayank.molepop

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Mole Pop",
        logo = "🐹",
        tagline = "Boop the moles!",
        palette = Palette(
            skyTop = Color(0xFFFFE08A), skyBottom = Color(0xFF7CC46A),
            primary = Color(0xFF8D6E63), secondary = Color(0xFFFF7043), accent = Color(0xFF3D8BFF),
        ),
        shareText = "Mole Pop: kids boop the moles that pop out of their holes, catch golden moles and leave the prickly hedgehogs alone. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_21_Mole_Pop/web/privacy.html",
        help = listOf(
            "🐹" to "Tap a mole when it pops up to boop it.",
            "🌟" to "Golden moles are worth 3 points.",
            "🦔" to "Leave the hedgehogs alone: they are prickly!",
            "⏱️" to "The round ends when the yellow bar runs out.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily round",
        logoArt = { m -> LogoMole(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = MoleGame(daily, exit)
}
