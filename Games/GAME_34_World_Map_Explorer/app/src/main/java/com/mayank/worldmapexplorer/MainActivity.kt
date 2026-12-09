package com.mayank.worldmapexplorer

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "World Map Explorer",
        logo = "🌍",
        tagline = "Fly around the world!",
        palette = Palette(
            skyTop = Color(0xFF4FC3F7), skyBottom = Color(0xFF1A5DB5),
            primary = Color(0xFF1A5DB5), secondary = Color(0xFFFF7043), accent = Color(0xFF26A69A),
        ),
        shareText = "World Map Explorer: kids fly a little plane around a world map to find continents, oceans, animals and famous places, and fill a passport with stamps. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_34_World_Map_Explorer/web/privacy.html",
        help = listOf(
            "❓" to "Read (or listen to) the question.",
            "👆" to "Tap the right place on the map. The plane flies there.",
            "🛂" to "Each right answer stamps your passport and tells you a fact.",
            "🔊" to "Tap the speaker to hear it again.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "whoosh" to R.raw.sfx_drop, "stamp" to R.raw.sfx_complete, "error" to R.raw.sfx_error,
            "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily journey",
        logoArt = { m -> LogoMap(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = MapGame(daily, exit)
}
