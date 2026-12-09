package com.mayank.mazeexplorer

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Maze Explorer",
        logo = "🧀",
        tagline = "Find the way home!",
        palette = Palette(
            skyTop = Color(0xFFB4E87A), skyBottom = Color(0xFF3E9E4F),
            primary = Color(0xFF43A84F), secondary = Color(0xFFFFB300), accent = Color(0xFF3D8BFF),
        ),
        shareText = "Maze Explorer: kids guide a mouse, bunny, bee, puppy or penguin through 40 mazes to their treat. Free, no sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_17_Maze_Explorer/web/privacy.html",
        help = listOf(
            "👆" to "Drag the animal along the paths, or use the arrows.",
            "⭐" to "Pick up the 3 stars on the way.",
            "🧀" to "Reach the treat to finish the maze.",
            "💡" to "Lost? The light bulb shows the next steps.",
        ),
        sounds = mapOf(
            "click" to R.raw.sfx_click, "tap" to R.raw.sfx_tap, "pop" to R.raw.sfx_pop, "error" to R.raw.sfx_error,
            "hint" to R.raw.sfx_hint, "complete" to R.raw.sfx_complete, "star" to R.raw.sfx_star, "win" to R.raw.sfx_win,
        ),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Daily maze",
        logoArt = { m -> LogoMaze(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = MazeGame(daily, exit)
}
