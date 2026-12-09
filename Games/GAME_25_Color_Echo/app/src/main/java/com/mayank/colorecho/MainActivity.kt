package com.mayank.colorecho

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Color Echo",
        logo = "🐦",
        tagline = "Sing it back!",
        palette = Palette(
            skyTop = Color(0xFFFFD6A8), skyBottom = Color(0xFFFF7FA8),
            primary = Color(0xFFE85A8A), secondary = Color(0xFF3D8BFF), accent = Color(0xFF2ECC71),
        ),
        shareText = "Color Echo: colourful birds sing a little tune and kids tap them to sing it back. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_25_Color_Echo/web/privacy.html",
        help = listOf(
            "👂" to "Listen and watch: the birds sing one after another.",
            "👆" to "When it says Your turn, tap the birds in the same order.",
            "➕" to "Each round the song gets one note longer.",
            "🔁" to "Forgot? Tap the replay button to hear it again.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
            "note0" to R.raw.sfx_note0, "note1" to R.raw.sfx_note1, "note2" to R.raw.sfx_note2,
            "note3" to R.raw.sfx_note3, "note4" to R.raw.sfx_note4, "note5" to R.raw.sfx_note5,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily song",
        logoArt = { m -> LogoEcho(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = EchoGame(daily, exit)
}
