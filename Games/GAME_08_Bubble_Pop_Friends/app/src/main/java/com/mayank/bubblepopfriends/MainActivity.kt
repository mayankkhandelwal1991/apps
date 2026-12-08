package com.mayank.bubblepopfriends

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Bubble Pop Friends",
        logo = "🔵",
        tagline = "Aim, pop and free the little chicks!",
        palette = Palette(
            skyTop = Color(0xFF7FD8FF), skyBottom = Color(0xFF3A7BFF),
            primary = Color(0xFF3A7BFF), secondary = Color(0xFF2ECC71), accent = Color(0xFFFFC233),
        ),
        shareText = "Bubble Pop Friends: a free, gentle bubble game for kids. Pop bubbles and free the chicks! No sign-up.",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_08_Bubble_Pop_Friends/web/privacy.html",
        help = listOf(
            "👆" to "Touch the screen to aim. The dotted line shows where the bubble goes.",
            "🔵" to "Lift your finger to shoot. Bubbles bounce off the walls.",
            "🎯" to "Hit 3 or more of the same colour to pop them.",
            "🐥" to "Pop or drop the bubbles with chicks inside to free them all!",
            "🔄" to "Tap the next bubble to swap it with the one Ribbit the frog holds.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily bubbles",
        logoArt = { m -> LogoBubbles(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = BubbleGame(daily, exit)
}
