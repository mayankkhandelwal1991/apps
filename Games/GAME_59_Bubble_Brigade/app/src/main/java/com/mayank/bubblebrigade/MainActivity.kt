package com.mayank.bubblebrigade

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Bubble Brigade", logo = "🏡", tagline = "Wash the mud away!",
        palette = Palette(skyTop = Color(0xFFB3E5FC), skyBottom = Color(0xFF4FC3F7), primary = Color(0xFF00695C), secondary = Color(0xFFF4511E), accent = Color(0xFFFFCA28)),
        shareText = "Bubble Brigade: Place bubble machines and wash the grumpy mud blobs before they get home! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_59_Bubble_Brigade/web/privacy.html",
        help = listOf(
            "👆" to "Tap the grass to place bubble machines.",
            "🏡" to "Stop the mud before it reaches the house.",
            "💧" to "Washing mud earns drops to spend.",
            "⭐" to "Tap a machine to upgrade it.",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily clean-up",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = YardGame(daily, exit)
}
