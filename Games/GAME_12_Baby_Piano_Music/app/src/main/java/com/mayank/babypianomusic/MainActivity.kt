package com.mayank.babypianomusic

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {
    override fun info() = GameInfo(
        name = "Baby Piano Music",
        logo = "🎹",
        tagline = "Piano, xylophone, bells and songs!",
        palette = Palette(
            skyTop = Color(0xFFB79BFF), skyBottom = Color(0xFF5B3FD6),
            primary = Color(0xFF7A5AF8), secondary = Color(0xFF2ECC71), accent = Color(0xFFFF6FB5),
        ),
        shareText = "Baby Piano Music: a free music app for kids with a singing-animal piano, xylophone, bells and 10 songs to play. No sign-up!",
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/GAME_12_Baby_Piano_Music/web/privacy.html",
        help = listOf(
            "🎹" to "Pick piano, xylophone or bells and tap any key. Use many fingers at once!",
            "🐱" to "Every key has an animal friend who sings its note.",
            "🎵" to "Song book: tap the glowing key to play the song.",
            "👂" to "Tap the ear to hear the song first.",
            "⭐" to "No wrong keys = 3 stars.",
        ),
        sounds = buildMap {
            put("click", R.raw.sfx_click); put("tap", R.raw.sfx_tap); put("pop", R.raw.sfx_pop); put("error", R.raw.sfx_error)
            put("hint", R.raw.sfx_hint); put("complete", R.raw.sfx_complete); put("star", R.raw.sfx_star); put("win", R.raw.sfx_win)
            put("note_piano_0", R.raw.note_piano_0)
            put("note_piano_1", R.raw.note_piano_1)
            put("note_piano_2", R.raw.note_piano_2)
            put("note_piano_3", R.raw.note_piano_3)
            put("note_piano_4", R.raw.note_piano_4)
            put("note_piano_5", R.raw.note_piano_5)
            put("note_piano_6", R.raw.note_piano_6)
            put("note_piano_7", R.raw.note_piano_7)
            put("note_xylo_0", R.raw.note_xylo_0)
            put("note_xylo_1", R.raw.note_xylo_1)
            put("note_xylo_2", R.raw.note_xylo_2)
            put("note_xylo_3", R.raw.note_xylo_3)
            put("note_xylo_4", R.raw.note_xylo_4)
            put("note_xylo_5", R.raw.note_xylo_5)
            put("note_xylo_6", R.raw.note_xylo_6)
            put("note_xylo_7", R.raw.note_xylo_7)
            put("note_bells_0", R.raw.note_bells_0)
            put("note_bells_1", R.raw.note_bells_1)
            put("note_bells_2", R.raw.note_bells_2)
            put("note_bells_3", R.raw.note_bells_3)
            put("note_bells_4", R.raw.note_bells_4)
            put("note_bells_5", R.raw.note_bells_5)
            put("note_bells_6", R.raw.note_bells_6)
            put("note_bells_7", R.raw.note_bells_7)
        },
        music = null,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = "Song of the day",
        logoArt = { m -> LogoPiano(m) },
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = PianoGame(daily, exit)
}
