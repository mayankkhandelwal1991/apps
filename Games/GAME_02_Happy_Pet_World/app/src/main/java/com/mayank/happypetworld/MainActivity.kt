package com.mayank.happypetworld

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Happy Pet World",
        logo = "🐶",
        tagline = "Feed, wash, play and cuddle your pet!",
        palette = Palette(
            skyTop = Color(0xFF9FDBFF), skyBottom = Color(0xFF3F95E0),
            primary = Color(0xFF4DA8F0), secondary = Color(0xFF2ECC71), accent = Color(0xFFFF5C8A),
        ),
        shareText = "Happy Pet World: a free pet care game for kids. Feed, wash, play with and cuddle your own puppy, kitten or bunny. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_02_Happy_Pet_World/web/privacy.html",
        help = listOf(
            "🐶" to "Choose a puppy, kitten or bunny and give it a name.",
            "🍎" to "Food: tap a snack and watch your pet munch.",
            "🛁" to "Bath: rub your finger on your pet to make bubbles.",
            "⚽" to "Play: throw the ball and your pet jumps to catch it.",
            "🌙" to "Sleep: turn off the lights so your pet gets its energy back.",
            "🎁" to "Earn coins by caring and buy hats and room colours in the shop.",
            "💛" to "Your pet never gets sick. It just misses you a little!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily gift",
        logoArt = { m -> LogoPet(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = PetGame(daily, exit)
}
