package com.mayank.timemachine

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Time Machine",
        logo = "⏳",
        tagline = "Put history in order!",
        palette = Palette(
            skyTop = Color(0xFF7E57C2), skyBottom = Color(0xFF311B92),
            primary = Color(0xFF5E35B1), secondary = Color(0xFFD4A537), accent = Color(0xFF26A69A),
        ),
        shareText = "Time Machine: kids put dinosaurs, the pyramids, the first aeroplane and the Moon landing in order on a timeline, and travel back in time to learn about each. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_40_Time_Machine/web/privacy.html",
        help = listOf(
            "⏳" to "Oldest things go at the top, newest at the bottom.",
            "👆" to "Tap the gap where the new card belongs.",
            "🌀" to "Right place? The time machine takes you there!",
            "📅" to "Later trips hide the years. Think it through!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "warp" to R.raw.sfx_warp, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily trip",
        logoArt = { m -> LogoTime(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = TimeGame(daily, exit)
}
