package com.mayank.fractionpizza

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Fraction Pizza",
        logo = "🍕",
        tagline = "Cut, top and serve fractions!",
        palette = Palette(
            skyTop = Color(0xFFFFCCBC), skyBottom = Color(0xFFD84315),
            primary = Color(0xFFD84315), secondary = Color(0xFF43A047), accent = Color(0xFFFFA000),
        ),
        shareText = "Fraction Pizza: kids cut pizzas into halves, thirds, quarters and eighths, add toppings to the right fraction and compare slices. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_45_Fraction_Pizza/web/privacy.html",
        help = listOf(
            "🔪" to "Cut the pizza: the bottom number says how many equal slices.",
            "🍅" to "Tap slices to add toppings: the top number says how many.",
            "🔔" to "Tap Serve when it matches the order.",
            "⚖️" to "Later: which pizza has more?",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "chop" to R.raw.sfx_chop, "plop" to R.raw.sfx_plop, "bell" to R.raw.sfx_bell,
            "error" to R.raw.sfx_error, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily pizzas",
        logoArt = { m -> LogoPizza(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = PizzaGame(daily, exit)
}
