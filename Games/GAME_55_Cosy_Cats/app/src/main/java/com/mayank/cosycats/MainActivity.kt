package com.mayank.cosycats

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
        name = "Cosy Cats", logo = "🐱", tagline = "A nap for every cat",
        palette = Palette(skyTop = Color(0xFFFFE0B2), skyBottom = Color(0xFFF48FB1), primary = Color(0xFFAD1457), secondary = Color(0xFF6A1B9A), accent = Color(0xFFFFB74D)),
        shareText = "Cosy Cats: One cat in every row, column and rug. A calm logic puzzle with 240 levels! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_55_Cosy_Cats/web/privacy.html",
        help = listOf(
            "🐱" to "Put one cat in every row, column and rug.",
            "↔️" to "Cats never touch, not even at corners.",
            "👆" to "Tap once for a cross, again for a cat.",
            "❤️" to "Three wrong cats and you start again.",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily nap",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = CatsGame(daily, exit)
}
