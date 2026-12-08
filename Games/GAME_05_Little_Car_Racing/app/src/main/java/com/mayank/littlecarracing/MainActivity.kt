package com.mayank.littlecarracing

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Little Car Racing",
        logo = "🚗",
        tagline = "Zoom, dodge the cones, grab the coins!",
        palette = Palette(
            skyTop = Color(0xFF8FD3FF), skyBottom = Color(0xFF2F6FD6),
            primary = Color(0xFF3D8BFF), secondary = Color(0xFF2ECC71), accent = Color(0xFFFF4D4D),
        ),
        shareText = "Little Car Racing: a free, gentle racing game for kids. Change lanes, grab coins and dodge cones. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_05_Little_Car_Racing/web/privacy.html",
        help = listOf(
            "👆" to "Tap the left or right side of the road (or swipe) to change lanes.",
            "💰" to "Drive over coins to collect them. Most coins = 3 stars!",
            "🚧" to "Cones slow you down and puddles make you spin. You never crash!",
            "⚡" to "Blue arrow pads give a speed boost.",
            "🚙" to "Earn stars to unlock new cars in the garage.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily race",
        logoArt = { m -> LogoCar(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = RacingGame(daily, exit)
}
