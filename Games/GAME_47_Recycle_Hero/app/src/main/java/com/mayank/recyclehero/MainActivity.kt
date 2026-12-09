package com.mayank.recyclehero

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Recycle Hero",
        logo = "♻️",
        tagline = "Flick it in the right bin!",
        palette = Palette(
            skyTop = Color(0xFFC8E6C9), skyBottom = Color(0xFF2E7D32),
            primary = Color(0xFF2E7D32), secondary = Color(0xFF1E88E5), accent = Color(0xFFFFA000),
        ),
        shareText = "Recycle Hero: kids flick rubbish off a conveyor belt into paper, plastic, glass, metal and compost bins, and learn recycling facts. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_47_Recycle_Hero/web/privacy.html",
        help = listOf(
            "👆" to "Flick the thing on the belt down into a bin, or tap the bin.",
            "♻️" to "Paper, plastic, glass, metal or compost?",
            "⏩" to "Sort it before it rolls off the belt!",
            "🦸" to "Sort 3 in a row for a recycling fact.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "whoosh" to R.raw.sfx_whoosh, "clang" to R.raw.sfx_clang, "pop" to R.raw.sfx_pop,
            "error" to R.raw.sfx_error, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily sort",
        logoArt = { m -> LogoBin(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = RecycleGame(daily, exit)
}
