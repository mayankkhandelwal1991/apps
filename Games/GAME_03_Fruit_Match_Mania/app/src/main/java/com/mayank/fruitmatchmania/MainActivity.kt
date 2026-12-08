package com.mayank.fruitmatchmania

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Fruit Match Mania",
        logo = "🍓",
        tagline = "Swap, match and collect juicy fruit!",
        palette = Palette(
            skyTop = Color(0xFFFFA25C), skyBottom = Color(0xFFFF4E7A),
            primary = Color(0xFFFF5A6E), secondary = Color(0xFF2ECC71), accent = Color(0xFFFFC233),
        ),
        shareText = "Fruit Match Mania: a free, cheerful fruit matching game for kids. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_03_Fruit_Match_Mania/web/privacy.html",
        help = listOf(
            "👆" to "Swipe a fruit, or tap two fruits next to each other, to swap them.",
            "🍓" to "Line up 3 or more of the same fruit to collect them.",
            "🎯" to "Collect the fruits shown at the top before the moves run out.",
            "🌈" to "Line up 4 for a striped fruit, 5 for a rainbow fruit!",
            "💡" to "Wait a moment and two fruits will wiggle to show a good move.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily fruit",
        logoArt = { m -> LogoFruits(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = FruitGame(daily, exit)
}
