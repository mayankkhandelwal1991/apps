package com.mayank.picnictiles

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
        name = "Picnic Tiles", logo = "🧺", tagline = "Pack three the same!",
        palette = Palette(skyTop = Color(0xFFC8E6C9), skyBottom = Color(0xFF43A047), primary = Color(0xFF2E7D32), secondary = Color(0xFFF4511E), accent = Color(0xFFFFB300)),
        shareText = "Picnic Tiles: Tap the picnic tiles, match three the same and clear the whole table! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_53_Picnic_Tiles/web/privacy.html",
        help = listOf(
            "👆" to "Tap a bright tile to take it.",
            "🍎" to "Three the same pack into the basket.",
            "🧺" to "The basket holds seven. Don't fill it!",
            "↩️" to "Undo puts the last tile back.",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily picnic",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = PicnicGame(daily, exit)
}
