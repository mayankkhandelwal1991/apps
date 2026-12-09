package com.mayank.animaldoctor

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Animal Doctor",
        logo = "🩺",
        tagline = "Make them all better!",
        palette = Palette(
            skyTop = Color(0xFFA8E6E0), skyBottom = Color(0xFF2BAE9F),
            primary = Color(0xFF1E9E90), secondary = Color(0xFFFF6B81), accent = Color(0xFFFFB82E),
        ),
        shareText = "Animal Doctor: kids care for a puppy, a kitten, a bunny and more, step by step. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_26_Animal_Doctor/web/privacy.html",
        help = listOf(
            "🧽" to "Pick a tool from the tray at the bottom.",
            "👆" to "Then tap the right place on your patient to use it.",
            "📋" to "The cards at the top show what to do, in order.",
            "💡" to "Not sure? The light bulb shows the next tool.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily patient",
        logoArt = { m -> LogoDoctor(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = DoctorGame(daily, exit)
}
