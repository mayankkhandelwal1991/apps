package com.mayank.weathermaker

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Weather Maker",
        logo = "🌦️",
        tagline = "Turn the dials, make the weather!",
        palette = Palette(
            skyTop = Color(0xFFB3E5FC), skyBottom = Color(0xFF0277BD),
            primary = Color(0xFF0277BD), secondary = Color(0xFFFF7043), accent = Color(0xFF7CB342),
        ),
        shareText = "Weather Maker: kids turn sun, cloud and wind dials to make rain, snow, storms, fog and rainbows, learn how weather works and what to wear. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_49_Weather_Maker/web/privacy.html",
        help = listOf(
            "🌡️" to "Turn up the sun to make it warm, down to make it cold.",
            "☁️" to "More clouds make rain or snow.",
            "🌬️" to "Strong wind blows the clouds and the trees.",
            "✨" to "Make the weather on the card, then tap the button.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "chime" to R.raw.sfx_chime, "wind" to R.raw.sfx_wind, "rain" to R.raw.sfx_rain,
            "thunder" to R.raw.sfx_thunder, "error" to R.raw.sfx_error, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily weather",
        logoArt = { m -> LogoWeather(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = WeatherGame(daily, exit)
}
