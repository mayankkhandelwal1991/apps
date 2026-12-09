package com.mayank.watercycle

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Water Cycle Story",
        logo = "💧",
        tagline = "Sun, cloud, rain, river: make it go round!",
        palette = Palette(
            skyTop = Color(0xFF81D4FA), skyBottom = Color(0xFF0277BD),
            primary = Color(0xFF0277BD), secondary = Color(0xFFFFA000), accent = Color(0xFF43A047),
        ),
        shareText = "Water Cycle Story: kids warm the sea with the Sun, blow clouds up a mountain, make it rain and fill a lake, learning evaporation, condensation, precipitation and collection. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_39_Water_Cycle_Story/web/privacy.html",
        help = listOf(
            "☀️" to "Tap the Sun to warm the sea. Vapour rises.",
            "🌬️" to "Blow the wind to push the cloud up the cold mountain.",
            "🌧️" to "Tap the heavy cloud to make it rain (or snow!).",
            "🏞️" to "The water flows down the river. Fill the lake!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "warm" to R.raw.sfx_warm, "wind" to R.raw.sfx_wind, "rain" to R.raw.sfx_rain, "stream" to R.raw.sfx_stream,
            "error" to R.raw.sfx_error, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily story",
        logoArt = { m -> LogoCycle(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = CycleGame(daily, exit)
}
