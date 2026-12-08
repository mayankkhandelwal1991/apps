package com.mayank.dottodotpictures

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Dot to Dot Pictures",
        logo = "✏️",
        tagline = "Join the dots, find the picture!",
        palette = Palette(
            skyTop = Color(0xFFFFB38A), skyBottom = Color(0xFFE8556F),
            primary = Color(0xFFFF6F61), secondary = Color(0xFF2ECC71), accent = Color(0xFF3D8BFF),
        ),
        shareText = "Dot to Dot Pictures: kids join numbered dots (and ABC dots) to find 30 pictures that come alive. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_14_Dot_to_Dot_Pictures/web/privacy.html",
        help = listOf(
            "🟢" to "The green dot is next. Touch it, or slide your finger from dot to dot.",
            "🔢" to "Count along: 1, 2, 3… Later pictures use A, B, C!",
            "🦋" to "Join every dot and the picture comes alive.",
            "⭐" to "Touching the wrong dot costs a star.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Picture of the day",
        logoArt = { m -> LogoDots(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = DotsGame(daily, exit)
}
