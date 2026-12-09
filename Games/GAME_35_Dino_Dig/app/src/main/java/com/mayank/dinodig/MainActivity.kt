package com.mayank.dinodig

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Dino Dig",
        logo = "🦕",
        tagline = "Dig up bones, build a dinosaur!",
        palette = Palette(
            skyTop = Color(0xFFFFD27A), skyBottom = Color(0xFFD9822B),
            primary = Color(0xFF8A4B12), secondary = Color(0xFF3FA36B), accent = Color(0xFF4F86C6),
        ),
        shareText = "Dino Dig: kids brush away dirt to uncover fossil bones, build the skeleton, and watch the dinosaur come alive. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_35_Dino_Dig/web/privacy.html",
        help = listOf(
            "🖌️" to "Rub the dirt with your finger to brush it away.",
            "🦴" to "Find all five bones. Grey rock needs two brushes.",
            "🧩" to "Tap a bone, then tap its place on the skeleton.",
            "🦖" to "When it is complete, the dinosaur comes alive!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "brush" to R.raw.sfx_brush, "found" to R.raw.sfx_found, "roar" to R.raw.sfx_roar,
            "error" to R.raw.sfx_error, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily dig",
        logoArt = { m -> LogoDino(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = DinoGame(daily, exit)
}
