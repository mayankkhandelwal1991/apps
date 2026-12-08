package com.mayank.abctracing

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "ABC Tracing",
        logo = "✏️",
        tagline = "Trace letters and numbers!",
        palette = Palette(
            skyTop = Color(0xFF8FD8FF), skyBottom = Color(0xFF2F7BEA),
            primary = Color(0xFF3D8BFF), secondary = Color(0xFF2ECC71), accent = Color(0xFFFF8A3D),
        ),
        shareText = "ABC Tracing: kids trace A-Z, a-z and 0-9 with a rainbow crayon and hear \"A is for apple\". Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_13_ABC_Tracing/web/privacy.html",
        help = listOf(
            "🟢" to "Put your finger on the green dot.",
            "➡️" to "Follow the arrow along the grey path.",
            "🖍️" to "Pick a crayon colour, or the rainbow!",
            "🍎" to "Finish the letter to meet its picture: A is for apple!",
            "⭐" to "Stay on the path for 3 stars.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Letter of the day",
        logoArt = { m -> LogoAbc(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = TracingGame(daily, exit)
}
