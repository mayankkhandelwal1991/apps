package com.mayank.quiltpop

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
        name = "Quilt Pop", logo = "🧵", tagline = "Fit, fill, pop!",
        palette = Palette(skyTop = Color(0xFFFFE0B2), skyBottom = Color(0xFFFB8C00), primary = Color(0xFFD84315), secondary = Color(0xFF00897B), accent = Color(0xFFFFB300)),
        shareText = "Quilt Pop: Fit cloth patches, fill rows and columns, and free every button on the quilt! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_52_Quilt_Pop/web/privacy.html",
        help = listOf(
            "👆" to "Drag cloth patches onto the quilt.",
            "🧵" to "Fill a whole row or column to pop it.",
            "🔘" to "Free all the buttons to win.",
            "⭐" to "Use fewer patches for more stars.",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily quilt",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = QuiltGame(daily, exit)
}
