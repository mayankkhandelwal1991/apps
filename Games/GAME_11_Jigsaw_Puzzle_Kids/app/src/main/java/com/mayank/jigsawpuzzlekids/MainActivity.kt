package com.mayank.jigsawpuzzlekids

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Jigsaw Puzzle Kids",
        logo = "🧩",
        tagline = "Drag the pieces, make the picture!",
        palette = Palette(
            skyTop = Color(0xFF7FE0C8), skyBottom = Color(0xFF1E9E8A),
            primary = Color(0xFF1EAE98), secondary = Color(0xFFFF8A3D), accent = Color(0xFFFF4D6D),
        ),
        shareText = "Jigsaw Puzzle Kids: free jigsaw puzzles for kids with 12 happy pictures, from 4 to 20 pieces. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_11_Jigsaw_Puzzle_Kids/web/privacy.html",
        help = listOf(
            "👆" to "Drag a piece from the tray onto the board.",
            "✨" to "Put it near its place and it clicks in with a sparkle.",
            "👁️" to "The eye button shows or hides the faint picture on the board.",
            "💡" to "Wait a moment and a piece will wiggle to help you.",
            "🎉" to "Finish the puzzle and the picture comes alive!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily puzzle",
        logoArt = { m -> LogoJigsaw(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = JigsawGame(daily, exit)
}
