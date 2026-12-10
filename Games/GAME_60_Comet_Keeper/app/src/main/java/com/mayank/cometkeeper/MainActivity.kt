package com.mayank.cometkeeper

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
        name = "Comet Keeper", logo = "🚀", tagline = "Guard the stars!",
        palette = Palette(skyTop = Color(0xFF3949AB), skyBottom = Color(0xFF1A1447), primary = Color(0xFF5E35B1), secondary = Color(0xFFF4511E), accent = Color(0xFFFFB300)),
        shareText = "Comet Keeper: Fly, dodge grumpy space rocks, collect gems and pick boosts. 160 patrols! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_60_Comet_Keeper/web/privacy.html",
        help = listOf(
            "👆" to "Touch and drag to fly the ship.",
            "✨" to "It shoots sparks by itself.",
            "💎" to "Collect gems to pick a boost.",
            "⏱️" to "Keep away from rocks until time is up!",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily patrol",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = SpaceGame(daily, exit)
}
