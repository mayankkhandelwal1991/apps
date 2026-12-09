package com.mayank.gkquiz

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "GK Quiz Adventure",
        logo = "🎲",
        tagline = "Roll, hop and answer!",
        palette = Palette(
            skyTop = Color(0xFFE1BEE7), skyBottom = Color(0xFF6A1B9A),
            primary = Color(0xFF6A1B9A), secondary = Color(0xFFFF8F00), accent = Color(0xFF26A69A),
        ),
        shareText = "GK Quiz Adventure: kids roll the dice on a board game and answer science, nature, space, geography and history questions. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_50_GK_Quiz_Adventure/web/privacy.html",
        help = listOf(
            "🎲" to "Roll the dice and the owl hops along the board.",
            "❓" to "Each coloured square asks a question: science, nature, space, geography or history.",
            "🚀" to "Rocket squares boost you forward.",
            "🏆" to "Reach the trophy! Right answers earn stars.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "roll" to R.raw.sfx_roll, "hop" to R.raw.sfx_hop, "boost" to R.raw.sfx_boost, "pop" to R.raw.sfx_pop,
            "ding" to R.raw.sfx_ding, "error" to R.raw.sfx_error, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily adventure",
        logoArt = { m -> LogoDie(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = QuizGame(daily, exit)
}
