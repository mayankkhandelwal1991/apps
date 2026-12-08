package com.mayank.sweetcandysort

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Sweet Candy Sort",
        logo = "🍬",
        tagline = "Catch the candies, fill the jars!",
        palette = Palette(
            skyTop = Color(0xFFFFB3D1), skyBottom = Color(0xFFE0447F),
            primary = Color(0xFFE0447F), secondary = Color(0xFF2ECC71), accent = Color(0xFF7A5AF8),
        ),
        shareText = "Sweet Candy Sort: a free candy factory game for kids. Catch candies from the belt and fill the matching jars. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_09_Sweet_Candy_Sort/web/privacy.html",
        help = listOf(
            "🍬" to "Candies ride along the conveyor belt.",
            "👆" to "Drag a candy into the jar with the same candy on its label. Or tap the candy, then tap the jar.",
            "🔄" to "Missed one? It will come round again!",
            "🌈" to "Rainbow candies fit in any jar.",
            "⭐" to "Fill every jar with no slips for 3 stars.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily treat",
        logoArt = { m -> LogoCandy(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = CandyGame(daily, exit)
}
