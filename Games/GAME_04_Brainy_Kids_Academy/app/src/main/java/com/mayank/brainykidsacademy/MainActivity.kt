package com.mayank.brainykidsacademy

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Brainy Kids Academy",
        logo = "🦉",
        tagline = "Learn, play and grow with Professor Hoot!",
        palette = Palette(
            skyTop = Color(0xFF4FC3F7), skyBottom = Color(0xFF1E6FD9),
            primary = Color(0xFF1E88E5), secondary = Color(0xFF2ECC71), accent = Color(0xFFFFB300),
        ),
        shareText = "Brainy Kids Academy: free maths, memory and pattern games for kids. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_04_Brainy_Kids_Academy/web/privacy.html",
        help = listOf(
            "📚" to "Pick a lesson: counting, plus and minus, times tables, memory or patterns.",
            "👆" to "Tap the right answer bubble.",
            "🙂" to "Wrong? No problem, just try another one.",
            "⭐" to "Get answers right the first time to earn 3 stars.",
            "🔓" to "Win Easy to open Medium, then Hard.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily quiz",
        logoArt = { m -> LogoOwl(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = BrainyGame(daily, exit)
}
