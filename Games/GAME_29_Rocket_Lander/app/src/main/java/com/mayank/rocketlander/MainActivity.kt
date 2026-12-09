package com.mayank.rocketlander

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Rocket Lander",
        logo = "🚀",
        tagline = "Fly gently, land softly!",
        palette = Palette(
            skyTop = Color(0xFF6B4FC8), skyBottom = Color(0xFF1E1452),
            primary = Color(0xFF5B3FD0), secondary = Color(0xFFFF8A3D), accent = Color(0xFF2ECC71),
        ),
        shareText = "Rocket Lander: kids fly a little rocket and land it gently to bring parcels to friendly aliens. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_29_Rocket_Lander/web/privacy.html",
        help = listOf(
            "👆" to "Hold your finger down to fire the engine. Let go to fall.",
            "↔️" to "Hold on the left or right side to fly that way.",
            "🛬" to "Land slowly on the pad with the waving alien.",
            "📦" to "Bring a parcel to every alien. Too fast? Boing! Try again.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily flight",
        logoArt = { m -> LogoLander(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = LanderGame(daily, exit)
}
