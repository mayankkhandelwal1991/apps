package com.mayank.dressupfriends

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Dress Up Friends",
        logo = "👗",
        tagline = "Dress for the day!",
        palette = Palette(
            skyTop = Color(0xFFFFB3D9), skyBottom = Color(0xFFB06AE0),
            primary = Color(0xFFB04FD9), secondary = Color(0xFFFF7A59), accent = Color(0xFF3D8BFF),
        ),
        shareText = "Dress Up Friends: kids pick hats, tops, shoes and more to dress 4 animal friends for snow, rain, beach, parties and bedtime. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_18_Dress_Up_Friends/web/privacy.html",
        help = listOf(
            "🎩" to "Pick a tab: hats, tops, bottoms, shoes or extras.",
            "👆" to "Tap a piece of clothing to put it on. Tap again to take it off.",
            "✅" to "The circles at the top show what the day needs.",
            "✨" to "Press Ready when your friend is dressed!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily outfit",
        logoArt = { m -> LogoDress(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = DressGame(daily, exit)
}
