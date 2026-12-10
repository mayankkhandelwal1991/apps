package com.mayank.macaronstacks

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
        name = "Macaron Stacks", logo = "🍪", tagline = "Stack, slide, box!",
        palette = Palette(skyTop = Color(0xFFF8BBD0), skyBottom = Color(0xFFCE93D8), primary = Color(0xFF6A1B9A), secondary = Color(0xFF00897B), accent = Color(0xFFFFB300)),
        shareText = "Macaron Stacks: Stack sweet macarons, slide matching flavours together and box up ten! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_56_Macaron_Stacks/web/privacy.html",
        help = listOf(
            "👆" to "Pick a pile, then tap a place on the table.",
            "🍪" to "Same flavours on top slide together.",
            "🎁" to "Ten of one flavour get boxed.",
            "🥄" to "Don't let the table fill up!",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily box",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = MacaronGame(daily, exit)
}
