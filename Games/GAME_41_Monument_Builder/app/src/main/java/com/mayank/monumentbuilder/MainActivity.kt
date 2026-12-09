package com.mayank.monumentbuilder

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Monument Builder",
        logo = "🏛️",
        tagline = "Build the wonders of the world!",
        palette = Palette(
            skyTop = Color(0xFFFFCC80), skyBottom = Color(0xFFE65100),
            primary = Color(0xFFBF360C), secondary = Color(0xFF0288D1), accent = Color(0xFF6D4C41),
        ),
        shareText = "Monument Builder: kids build the Great Pyramid, the Eiffel Tower, the Taj Mahal and more, piece by piece from the ground up, and learn where each one is. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_41_Monument_Builder/web/privacy.html",
        help = listOf(
            "🧱" to "Tap a piece, then tap its outline on the building site.",
            "⬆️" to "Build from the ground up: every piece needs support.",
            "🚩" to "Finish the monument to raise its country's flag.",
            "🌍" to "Later: say which country it is in.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "thud" to R.raw.sfx_thud, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily monument",
        logoArt = { m -> LogoMonuments(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = MonumentGame(daily, exit)
}
