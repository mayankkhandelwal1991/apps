package com.mayank.littlegarden

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Little Garden",
        logo = "🌻",
        tagline = "Plant, water, grow!",
        palette = Palette(
            skyTop = Color(0xFFA8E6FF), skyBottom = Color(0xFF4FB86A),
            primary = Color(0xFF3FA85A), secondary = Color(0xFFFF8A3D), accent = Color(0xFF3D8BFF),
        ),
        shareText = "Little Garden: kids plant seeds, water them, give them sunshine and pick carrots, tomatoes, sunflowers and more. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_19_Little_Garden/web/privacy.html",
        help = listOf(
            "🌱" to "Pick a seed packet and tap an empty patch to plant it.",
            "💧" to "Plants ask for water, sunshine, or help with a ladybird.",
            "✋" to "Use the hand to shoo ladybirds and to pick ripe crops.",
            "🧺" to "Fill the basket at the top to finish the garden.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily garden",
        logoArt = { m -> LogoGarden(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = GardenGame(daily, exit)
}
