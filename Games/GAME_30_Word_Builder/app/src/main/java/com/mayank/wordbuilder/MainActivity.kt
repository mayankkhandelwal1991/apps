package com.mayank.wordbuilder

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Word Builder",
        logo = "🔤",
        tagline = "Spell what you see!",
        palette = Palette(
            skyTop = Color(0xFF8FE3C8), skyBottom = Color(0xFF2FA88A),
            primary = Color(0xFF1F9C7E), secondary = Color(0xFFFF6B81), accent = Color(0xFFFFB82E),
        ),
        shareText = "Word Builder: kids spell CAT, DOG, FISH and more from picture clues with big letter tiles. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_30_Word_Builder/web/privacy.html",
        help = listOf(
            "🖼️" to "Look at the picture. What is it?",
            "🔤" to "Tap the letters in order to spell it.",
            "🔊" to "Tap the speaker to hear the question again.",
            "💡" to "Stuck? The light bulb shows the next letter.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily words",
        logoArt = { m -> LogoWord(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = WordGame(daily, exit)
}
