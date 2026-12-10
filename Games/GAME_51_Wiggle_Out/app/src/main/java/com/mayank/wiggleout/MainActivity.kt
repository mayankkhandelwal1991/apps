package com.mayank.wiggleout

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
        name = "Wiggle Out", logo = "🐛", tagline = "Free every worm!",
        palette = Palette(skyTop = Color(0xFFDCEDC8), skyBottom = Color(0xFF7CB342), primary = Color(0xFF558B2F), secondary = Color(0xFFF4511E), accent = Color(0xFFFFCA28)),
        shareText = "Wiggle Out: Untangle the garden! Tap worms in the right order to set them all free. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_51_Wiggle_Out/web/privacy.html",
        help = listOf(
            "🐛" to "Tap a worm to send it wiggling out.",
            "➡️" to "Worms leave the way they face.",
            "💥" to "If another worm is in the way, it bumps!",
            "❤️" to "Three bumps and the level restarts.",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily tangle",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = WiggleGame(daily, exit)
}
