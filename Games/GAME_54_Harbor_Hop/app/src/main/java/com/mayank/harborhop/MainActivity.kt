package com.mayank.harborhop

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
        name = "Harbor Hop", logo = "⛵", tagline = "All aboard!",
        palette = Palette(skyTop = Color(0xFFB3E5FC), skyBottom = Color(0xFF039BE5), primary = Color(0xFF01579B), secondary = Color(0xFFFF7043), accent = Color(0xFFFFCA28)),
        shareText = "Harbor Hop: Send the right boats to the docks and help every animal get aboard! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_54_Harbor_Hop/web/privacy.html",
        help = listOf(
            "👆" to "Tap a front boat to send it to a dock.",
            "🐱" to "Animals only board a boat of their own kind.",
            "⛵" to "Three animals fill a boat and it sails away.",
            "⚓" to "Don't let all the docks get stuck!",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily sailing",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = HarborGame(daily, exit)
}
