package com.mayank.shapebuilder

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Shape Builder",
        logo = "🔺",
        tagline = "Build pictures with shapes!",
        palette = Palette(
            skyTop = Color(0xFFFFE29A), skyBottom = Color(0xFFFF9A5A),
            primary = Color(0xFFF06A3A), secondary = Color(0xFF3D8BFF), accent = Color(0xFF2ECC71),
        ),
        shareText = "Shape Builder: kids fit squares, triangles and circles into outlines to build a rocket, a castle, a fish and more. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_27_Shape_Builder/web/privacy.html",
        help = listOf(
            "✋" to "Drag a shape from the tray onto its outline.",
            "👆" to "Or tap a shape, then tap where it goes.",
            "🔄" to "Tap a chosen shape again (or the turn button) to turn it.",
            "🎉" to "Finish the picture and watch it come alive!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily build",
        logoArt = { m -> LogoShapes(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = ShapeGame(daily, exit)
}
