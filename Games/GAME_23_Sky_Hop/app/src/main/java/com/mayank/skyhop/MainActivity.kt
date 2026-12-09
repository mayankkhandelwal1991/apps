package com.mayank.skyhop

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Sky Hop",
        logo = "🐤",
        tagline = "Flap through the clouds!",
        palette = Palette(
            skyTop = Color(0xFF8FD8FF), skyBottom = Color(0xFF4FA3F7),
            primary = Color(0xFF3D8BFF), secondary = Color(0xFFFFB300), accent = Color(0xFFFF6B9A),
        ),
        shareText = "Sky Hop: kids tap to help a little chick flap through soft cloud gaps back to its nest. No game over. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_23_Sky_Hop/web/privacy.html",
        help = listOf(
            "👆" to "Tap anywhere to flap. Let go to glide down.",
            "☁️" to "Fly through the gaps between the clouds.",
            "🫐" to "Clean flights through a gap earn a berry.",
            "🌈" to "Reach the rainbow and the nest to finish.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily flight",
        logoArt = { m -> LogoSky(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = SkyGame(daily, exit)
}
