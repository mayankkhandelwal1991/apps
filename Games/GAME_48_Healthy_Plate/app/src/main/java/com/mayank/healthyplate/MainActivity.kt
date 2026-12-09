package com.mayank.healthyplate

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Healthy Plate",
        logo = "🥗",
        tagline = "Fill a plate with every food group!",
        palette = Palette(
            skyTop = Color(0xFFDCEDC8), skyBottom = Color(0xFF558B2F),
            primary = Color(0xFF558B2F), secondary = Color(0xFFEF6C00), accent = Color(0xFF1E88E5),
        ),
        shareText = "Healthy Plate: kids fill a plate with vegetables, fruit, grains, protein and dairy, learn why each food group matters, and spot treats. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_48_Healthy_Plate/web/privacy.html",
        help = listOf(
            "🥦" to "Tap foods to put them on the plate.",
            "🍽️" to "Fill every coloured part: vegetables, fruit, grains, protein.",
            "🍩" to "Treats are for sometimes: leave them on the shelf!",
            "🧒" to "Healthy meals fill up the energy bar.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "plop" to R.raw.sfx_plop, "munch" to R.raw.sfx_munch, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily lunch",
        logoArt = { m -> LogoPlate(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = PlateGame(daily, exit)
}
