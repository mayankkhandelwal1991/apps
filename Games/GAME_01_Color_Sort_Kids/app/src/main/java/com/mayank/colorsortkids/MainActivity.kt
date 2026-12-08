package com.mayank.colorsortkids

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.Palette
import com.mayank.gamekit.ToggleRow

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Color Sort Kids",
        logo = "🧪",
        tagline = "Sort the colourful balls!",
        palette = Palette(
            skyTop = Color(0xFF9B6BFF), skyBottom = Color(0xFF4A2BC2),
            primary = Color(0xFF7C4DFF), secondary = Color(0xFF2ECC71), accent = Color(0xFFFFC233),
        ),
        shareText = "My kids love Color Sort Kids, a free and calm colour puzzle game. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_01_Color_Sort_Kids/web/privacy.html",
        help = listOf(
            "👆" to "Tap a tube to pick up the top ball.",
            "🧪" to "Tap another tube to drop it in.",
            "🎨" to "A ball can go on the same colour or into an empty tube.",
            "🏆" to "Fill each tube with one colour to win!",
            "💡" to "Stuck? Use Undo, Restart or a Hint.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily puzzle",
        logoArt = { m -> LogoTubes(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = ColorSortGame(daily, exit)

    @Composable override fun ExtraSettings() {
        val kit = LocalKit.current
        var on by remember { mutableStateOf(kit.prefs.bool("symbols")) }
        ToggleRow("🔷", "Shapes on balls", on, kit.p.primary, "set_symbols") { on = it; kit.prefs.putBool("symbols", it) }
    }
}
