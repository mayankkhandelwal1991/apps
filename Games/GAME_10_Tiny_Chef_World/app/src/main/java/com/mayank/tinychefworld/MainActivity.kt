package com.mayank.tinychefworld

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Tiny Chef World",
        logo = "🍔",
        tagline = "Cook burgers, pizza and ice cream!",
        palette = Palette(
            skyTop = Color(0xFFFFC46B), skyBottom = Color(0xFFFF7A3D),
            primary = Color(0xFFFF8A3D), secondary = Color(0xFF2ECC71), accent = Color(0xFFD8433A),
        ),
        shareText = "Tiny Chef World: a free cooking game for kids. Make burgers, pizza and ice cream for hungry animal friends. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_10_Tiny_Chef_World/web/privacy.html",
        help = listOf(
            "🐻" to "An animal friend shows what they would like to eat.",
            "✅" to "The row under the kitchen shows the recipe. The glowing circle is the next step.",
            "🍔" to "Tap the ingredients in that order to build the dish.",
            "🔥" to "Patties sizzle on the grill and pizzas bake in the oven by themselves.",
            "⭐" to "No wrong taps = 3 stars. You can never lose!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "drop" to R.raw.sfx_drop,
            "error" to R.raw.sfx_error, "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily special",
        logoArt = { m -> LogoChef(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = ChefGame(daily, exit)
}
