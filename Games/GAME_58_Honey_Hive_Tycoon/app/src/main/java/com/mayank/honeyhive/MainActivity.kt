package com.mayank.honeyhive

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
        name = "Honey Hive Tycoon", logo = "🐝", tagline = "Grow a honey empire!",
        palette = Palette(skyTop = Color(0xFFFFECB3), skyBottom = Color(0xFFFFA000), primary = Color(0xFF6D4C41), secondary = Color(0xFFE65100), accent = Color(0xFFFFCA28)),
        shareText = "Honey Hive Tycoon: Grow a tiny clover patch into a honey empire. Helper bees work while you rest! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_58_Honey_Hive_Tycoon/web/privacy.html",
        help = listOf(
            "🍀" to "Tap a place to make honey.",
            "🛒" to "Buy levels to make more.",
            "🐝" to "Hire helper bees to work for you.",
            "👑" to "A new queen makes the next hive faster.",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = null,
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = HiveGame(exit)
}
