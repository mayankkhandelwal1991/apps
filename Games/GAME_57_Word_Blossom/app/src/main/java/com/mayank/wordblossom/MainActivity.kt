package com.mayank.wordblossom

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
        name = "Word Blossom", logo = "🌸", tagline = "Swipe, spell, bloom!",
        palette = Palette(skyTop = Color(0xFFFCE4EC), skyBottom = Color(0xFFEC407A), primary = Color(0xFFAD1457), secondary = Color(0xFF2E7D32), accent = Color(0xFFFFB300)),
        shareText = "Word Blossom: Swipe letters to spell words and fill little crosswords. 400 cosy levels! Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_57_Word_Blossom/web/privacy.html",
        help = listOf(
            "👆" to "Swipe across letters to spell a word.",
            "🌸" to "Find every word to fill the crossword.",
            "🔀" to "Shuffle the letters for a fresh look.",
            "💡" to "Hints show a letter, but cost stars.",
        ),
        sounds = mapOf("click" to R.raw.sfx_click, "complete" to R.raw.sfx_complete, "drop" to R.raw.sfx_drop, "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "pop" to R.raw.sfx_pop, "star" to R.raw.sfx_star, "tap" to R.raw.sfx_tap, "win" to R.raw.sfx_win),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily bouquet",
        logoArt = { m -> Image(painterResource(R.drawable.logo_art), null, m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = WordGame(daily, exit)
}
