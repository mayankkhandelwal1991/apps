package com.mayank.magicdrawingkids

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Magic Drawing Kids",
        logo = "🖍️",
        tagline = "Colour, doodle and make magic art!",
        palette = Palette(
            skyTop = Color(0xFFC79BFF), skyBottom = Color(0xFF7B3FE4),
            primary = Color(0xFF8E4DFF), secondary = Color(0xFF2ECC71), accent = Color(0xFFFFC233),
        ),
        shareText = "Magic Drawing Kids: a free colouring and drawing app for kids with rainbow and sparkle brushes. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_06_Magic_Drawing_Kids/web/privacy.html",
        help = listOf(
            "📖" to "Colouring book: pick a colour, then tap a part of the picture to fill it.",
            "🌈" to "Try the magic fills: rainbow, polka dots and twinkling stars!",
            "↩️" to "Made a mistake? Tap Undo.",
            "✏️" to "Magic doodle: draw anything with crayon, rainbow, glow, sparkle or star brushes.",
            "💾" to "Your coloured pictures are saved in the book.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Picture of the day",
        logoArt = { m -> LogoCrayon(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = DrawingGame(daily, exit)
}
