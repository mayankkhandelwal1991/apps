package com.mayank.numberfrog

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Number Line Frog",
        logo = "🐸",
        tagline = "Hop along the number line!",
        palette = Palette(
            skyTop = Color(0xFFB2EBF2), skyBottom = Color(0xFF00897B),
            primary = Color(0xFF00897B), secondary = Color(0xFF7CB342), accent = Color(0xFFEF6C00),
        ),
        shareText = "Number Line Frog: kids hop a frog along lily pads with +2, +5 and back jumps to catch bugs, learning adding and taking away on a number line. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_44_Number_Line_Frog/web/privacy.html",
        help = listOf(
            "🐞" to "A bug lands on a lily pad. Catch it!",
            "➕" to "Tap the green jump cards to hop forward.",
            "➖" to "Orange cards hop back.",
            "🤔" to "Sometimes: tap where the frog will land.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "boing" to R.raw.sfx_boing, "plop" to R.raw.sfx_plop, "gulp" to R.raw.sfx_gulp, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily pond",
        logoArt = { m -> LogoFrog(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = FrogGame(daily, exit)
}
