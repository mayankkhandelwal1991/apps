package com.mayank.circuitbuilder

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Circuit Builder",
        logo = "💡",
        tagline = "Turn the wires, light the bulb!",
        palette = Palette(
            skyTop = Color(0xFF3949AB), skyBottom = Color(0xFF1A2340),
            primary = Color(0xFF3949AB), secondary = Color(0xFFFFA000), accent = Color(0xFF2E7D5B),
        ),
        shareText = "Circuit Builder: kids turn wire pieces to make a complete loop from a battery, then watch bulbs light, fans spin and bells ring. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_37_Circuit_Builder/web/privacy.html",
        help = listOf(
            "🔋" to "Electricity flows from the battery's + end round to its - end.",
            "🔄" to "Tap a wire to turn it. Make one complete loop.",
            "💡" to "The loop must go through every bulb, fan and bell.",
            "🎚️" to "Later circuits have a switch: tap it to close the gap.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "switch" to R.raw.sfx_switch, "zap" to R.raw.sfx_zap, "bell" to R.raw.sfx_bell,
            "error" to R.raw.sfx_error, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily circuit",
        logoArt = { m -> LogoCircuit(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = CircuitGame(daily, exit)
}
