package com.mayank.coinshop

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Coin Shop",
        logo = "💰",
        tagline = "Run the shop, count the coins!",
        palette = Palette(
            skyTop = Color(0xFFFFE0B2), skyBottom = Color(0xFFE65100),
            primary = Color(0xFFD84315), secondary = Color(0xFF43A047), accent = Color(0xFF1E88E5),
        ),
        shareText = "Coin Shop: kids run a little shop, count coins to the right price and give change to animal customers. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_43_Coin_Shop/web/privacy.html",
        help = listOf(
            "🏷️" to "Look at the price on the yellow tag.",
            "💰" to "Tap coins in your purse to put them on the counter.",
            "🤝" to "When the counter shows the price, tap Pay.",
            "🔁" to "Later: customers pay with a big coin. Give the change!",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "coin" to R.raw.sfx_coin, "till" to R.raw.sfx_till, "error" to R.raw.sfx_error,
            "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily shop",
        logoArt = { m -> LogoCoins(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = ShopGame(daily, exit)
}
