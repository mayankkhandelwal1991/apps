package com.mayank.humanbodylab

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Human Body Lab",
        logo = "🩻",
        tagline = "X-ray and find what's inside!",
        palette = Palette(
            skyTop = Color(0xFF7FD8FF), skyBottom = Color(0xFF2A7FC4),
            primary = Color(0xFF1F6FB5), secondary = Color(0xFFFF6B81), accent = Color(0xFFFFB82E),
        ),
        shareText = "Human Body Lab: kids slide an X-ray lens over a friendly child to find the heart, lungs, brain and bones, and learn what each one does. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_32_Human_Body_Lab/web/privacy.html",
        help = listOf(
            "🔍" to "Hold the orange handle and slide the X-ray lens over the body.",
            "❤️" to "Find the part asked for. Keep the lens on it for a moment.",
            "🦴" to "Some check-ups show bones, others show the insides.",
            "💡" to "Stuck? The light bulb makes the right place glow.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "hint" to R.raw.sfx_hint,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily check-up",
        logoArt = { m -> LogoBody(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = BodyGame(daily, exit)
}
