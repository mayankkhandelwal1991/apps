package com.mayank.animalrescuepuzzle

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Animal Rescue Puzzle",
        logo = "🐶",
        tagline = "Turn the paths and bring the babies home!",
        palette = Palette(
            skyTop = Color(0xFF8FE08A), skyBottom = Color(0xFF2F9E52),
            primary = Color(0xFF2F9E52), secondary = Color(0xFFFF8A3D), accent = Color(0xFFFFC233),
        ),
        shareText = "Animal Rescue Puzzle: a free path puzzle for kids. Help the baby animals find their way home! No sign-up.",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_07_Animal_Rescue_Puzzle/web/privacy.html",
        help = listOf(
            "🐶" to "A baby animal is lost! Its home is on the other side of the meadow.",
            "👆" to "Tap a tile to turn its path.",
            "✨" to "Paths joined to the baby turn gold.",
            "🏠" to "Join a gold path all the way to the house to bring the baby home.",
            "💡" to "Stuck? The Hint button lights up a tile to turn.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily rescue",
        logoArt = { m -> LogoAnimals(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = RescueGame(daily, exit)
}
