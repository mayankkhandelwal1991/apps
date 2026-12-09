package com.mayank.foodchain

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Food Chain",
        logo = "🦊",
        tagline = "Who eats what? Draw the chain!",
        palette = Palette(
            skyTop = Color(0xFFC5E1A5), skyBottom = Color(0xFF558B2F),
            primary = Color(0xFF558B2F), secondary = Color(0xFFFF9800), accent = Color(0xFF0288D1),
        ),
        shareText = "Food Chain: kids draw arrows from the Sun to plants to animals and learn who eats what in meadows, ponds, oceans and the savanna. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_38_Food_Chain/web/privacy.html",
        help = listOf(
            "☀️" to "Every food chain starts with the Sun.",
            "➡️" to "Drag an arrow from a thing to what eats it (or tap one, then the other).",
            "🌱" to "Plants come first: they make food from sunlight.",
            "🦉" to "Keep going until you reach the top predator!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "munch" to R.raw.sfx_munch, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily chain",
        logoArt = { m -> LogoChain(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = FoodGame(daily, exit)
}
