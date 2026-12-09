package com.mayank.fishingfun

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Fishing Fun",
        logo = "🎣",
        tagline = "Catch the right fish!",
        palette = Palette(
            skyTop = Color(0xFF9EE7FF), skyBottom = Color(0xFF2A7FD0),
            primary = Color(0xFF1E88E5), secondary = Color(0xFFFF8A3D), accent = Color(0xFF2ECC71),
        ),
        shareText = "Fishing Fun: kids catch the fish on the order card by colour, stripes, spots and size. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_20_Fishing_Fun/web/privacy.html",
        help = listOf(
            "📋" to "The card at the top shows which fish to catch.",
            "👆" to "Tap a fish to drop the hook on it.",
            "💦" to "Wrong fish are put back with a splash.",
            "👢" to "Watch out for old boots!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily catch",
        logoArt = { m -> LogoFishing(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = FishingGame(daily, exit)
}
