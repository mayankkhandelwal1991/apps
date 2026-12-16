package com.mk.fourpiconeword

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private val Roboto = FontFamily(Font(R.font.roboto_bold))
private val DarkGreen = Color(0xFF006400)
private val TitleRed = Color(0xFFC81A1A)

/** The original's 1280-wide coordinate system: [u] is one unit, [left] centres it, [h] is the height in units. */
private class Stage(val u: Dp, val left: Dp, val h: Float) {
    /** A box [w] x [ht] units, centred on ([cx], [cy]). */
    fun at(cx: Float, cy: Float, w: Float, ht: Float) =
        Modifier.offset(left + u * (cx - w / 2), u * (cy - ht / 2)).requiredSize(u * w, u * ht)
}

private sealed interface Popup {
    data object Quit : Popup
    data object Finished : Popup
    data object Rate : Popup
    data class Hint(val cost: Int) : Popup
    data object Video : Popup
    data object Loading : Popup
    data class Oops(val text: String) : Popup
}

@Composable
fun App(
    levels: List<Level>, save: Save, onAd: (next: () -> Unit) -> Unit, findVideo: (then: (Boolean) -> Unit) -> Unit, onVideo: (onReward: () -> Unit) -> Unit, onRate: () -> Unit, onKidsQuiz: () -> Unit, onMore: () -> Unit, onExit: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf("home") }
    var popup by remember { mutableStateOf<Popup?>(null) }
    var level by remember { mutableIntStateOf(save.level) }
    var coins by remember { mutableIntStateOf(save.coins) }
    var hints by remember { mutableIntStateOf(save.hints) }

    /** Opens the current level; a level not opened before costs a few coins. */
    fun open() {
        if (save.started != level) {
            save.started = level
            coins = afterStart(coins); save.coins = coins
        }
        screen = "game"
    }

    fun play() {
        if (level >= levels.size) { // everything solved: start again, keeping the coins
            save.level = 0; level = 0; hints = 0
        }
        open()
    }

    fun rate() { save.rated = true; onRate() }
    fun home() { level = save.level; hints = 0; screen = "home" }

    BackHandler {
        when {
            popup != null -> popup = null
            screen == "won" -> home()
            else -> popup = Popup.Quit
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val u = minOf(maxWidth / 1280f, maxHeight / 600f)
        val stage = Stage(u, (maxWidth - u * 1280f) / 2, maxHeight / u)
        Image(painterResource(R.drawable.main_bg), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)

        when (screen) {
            "game" -> if (level < levels.size) androidx.compose.runtime.key(level) {
                GameScreen(stage, levels[level], level + 1, coins, hints,
                    onHint = {
                        val cost = if (hints == 0) HINT1_COST else HINT2_COST
                        popup = when {
                            hints >= 2 -> Popup.Oops("You have already taken hints. No more hints are available.")
                            coins < cost -> Popup.Video
                            else -> Popup.Hint(cost)
                        }
                    },
                    onWin = {
                        popup = null
                        coins += WIN_COINS; save.coins = coins
                        save.level = level + 1 // also clears this level's hints
                        screen = "won"
                    })
            }
            "won" -> WonScreen(stage, maxHeight, nextCost = if (save.level < levels.size) START_COST else 0,
                onHome = ::home,
                onNext = {
                    fun next() {
                        level = save.level; hints = 0
                        if (level < levels.size) {
                            open()
                            if (!save.rated && asksRating(level)) popup = Popup.Rate
                        } else { screen = "home"; popup = Popup.Finished }
                    }
                    if (save.level % AD_EVERY == 0) onAd(::next) else next()
                })
            else -> HomeScreen(stage, onStart = ::play, onRate = ::rate, onKidsQuiz = onKidsQuiz, onMore = onMore)
        }

        popup?.let { p ->
            PopupBox(stage, p, promo = p is Popup.Quit && screen != "game", onKidsQuiz = onKidsQuiz, onMore = onMore,
                onNo = { popup = null },
                onYes = {
                    popup = null
                    when (p) {
                        is Popup.Quit -> if (screen == "game") screen = "home" else onExit()
                        is Popup.Hint -> {
                            coins -= p.cost; save.coins = coins
                            hints++; save.hints = hints
                        }
                        is Popup.Rate -> rate()
                        is Popup.Video -> { // free hint
                            popup = Popup.Loading
                            findVideo { ready ->
                                if (popup == Popup.Loading) { // not cancelled meanwhile
                                    popup = if (ready) null else Popup.Oops("No video is available right now. Please try again later.")
                                    if (ready) onVideo { hints++; save.hints = hints }
                                }
                            }
                        }
                        else -> {}
                    }
                })
        }
    }
}

@Composable
private fun HomeScreen(s: Stage, onStart: () -> Unit, onRate: () -> Unit, onKidsQuiz: () -> Unit, onMore: () -> Unit) {
    val tall = ((s.h - 606) / 114).coerceIn(0f, 1f) // extra room on 16:9 and squarer screens
    Pic(R.drawable.logo, "4 Pic 1 Word", s.at(640f, s.h * 0.26f + 10 * tall, 540f, 200f))
    Pic(R.drawable.rate_us, "Rate us", s.at(1114f, s.h * 0.154f, 120f, 120f), onRate)
    Pic(R.drawable.start_btn, "Start", s.at(640f, s.h * 0.77f, 178f, 178f), onStart)
    KidsQuiz(s, 226f, s.h * 0.83f, onKidsQuiz)
    MoreGames(s, 1054f, s.h * 0.83f, onMore)
}

@Composable
private fun GameScreen(
    s: Stage, level: Level, number: Int, coins: Int, hints: Int, onHint: () -> Unit, onWin: () -> Unit,
) {
    val n = level.answer.length
    val slots = remember { mutableStateListOf<Int?>().apply { repeat(n) { add(null) } } } // key index in each box
    val removed = remember(hints >= 1) { if (hints >= 1) removedByHint(level) else emptySet() }
    LaunchedEffect(hints) { if (hints > 0) for (i in slots.indices) slots[i] = null } // as before: a hint clears the boxes
    val full = slots.all { it != null }
    val won = full && slots.map { level.keys[it!!] }.joinToString("") == level.answer
    LaunchedEffect(won) { if (won) { delay(700); onWin() } }

    // Rows keep the original's spacing; spare height is shared between the gaps.
    val gap = (s.h - 514f) / 92f
    val bar = 11 * gap + 33
    val pics = 22 * gap + 66 + 134
    val boxes = 36 * gap + 66 + 268 + 40
    val keys = 62 * gap + 66 + 268 + 80 + 50

    Badge(s.at(160f, bar, 192f, 66f), "LEVEL: $number", s)
    Badge(s.at(1120f, bar, 192f, 66f), "SCORE: $coins", s)

    for (i in 0 until 4) {
        val cx = 198f + i * 294.67f
        Photo(level.image(i + 1), s.at(cx, pics, 250f, 250f))
        Pic(R.drawable.image_frame, "Picture ${i + 1}", s.at(cx, pics, 268f, 268f))
    }

    val start = 604f - 48f * n
    for (i in 0 until n) {
        val k = slots[i]
        val color = when { k == null -> Color(0xFFAAAAAA); won -> DarkGreen; full -> Color.Red; else -> Color.Black }
        val text = if (k != null) level.keys[k].toString() else if (hints >= 2) level.answer[i].toString() else ""
        Tile(R.drawable.white_box, s.at(start + 40 + i * 96, boxes, 80f, 80f), text, 50f, color, s, "Box ${i + 1} $text",
            onClick = if (k != null && !won) ({ slots[i] = null }) else null)
    }
    Pic(R.drawable.hint_icon, "Hint", s.at(start + n * 96 + 72, boxes, 72f, 80f)) { if (!won) onHint() }

    for (i in level.keys.indices) {
        if (i in removed || i in slots) continue
        val c = level.keys[i].toString()
        Tile(R.drawable.green_box, s.at(114f + i * 116.9f, keys, 100f, 100f), c, 64f, DarkGreen, s, "Letter $c",
            onClick = {
                val free = slots.indexOf(null)
                if (free >= 0 && i !in slots && !won) slots[free] = i
            })
    }
}

@Composable
private fun WonScreen(s: Stage, height: Dp, nextCost: Int, onHome: () -> Unit, onNext: () -> Unit) {
    // Keep the picture's own proportions (cut off at the bottom on wide screens), or stretch it on squarer ones.
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val h = maxOf(height, maxWidth * (720f / 1280f))
        Image(painterResource(R.drawable.game_over), "Level cleared. You have earned 10 gold coins",
            Modifier.offset(0.dp, (h - height) / 2).requiredSize(maxWidth, h), contentScale = ContentScale.FillBounds)
    }
    val y = maxOf(s.h * 0.885f, 0f)
    Pic(R.drawable.btn_home, "Home", s.at(512f, y, 120f, 120f), onHome)
    Pic(R.drawable.btn_next, "Next", s.at(768f, y, 120f, 120f), onNext)
    if (nextCost > 0) Label("Next level: $nextCost gold", s.at(1010f, y, 320f, 60f), 32f, Color.Black, s)
}

@Composable
private fun PopupBox(s: Stage, p: Popup, promo: Boolean, onKidsQuiz: () -> Unit, onMore: () -> Unit, onNo: () -> Unit, onYes: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xB3000000))
        .clickable(remember { MutableInteractionSource() }, null) {}) // swallow taps behind the popup
    val top = s.h / 2 - 284
    Pic(R.drawable.popup_bg, null, s.at(640f, s.h / 2, 820f, 568f))
    val (title, text) = when (p) {
        is Popup.Quit -> "Quit ?" to "Do you really want to quit ?"
        is Popup.Hint -> "Hint ?" to "Do you want this hint for cost ${p.cost} gold."
        is Popup.Video -> "Free hint ?" to "Not enough gold. Watch a short video to get this hint free ?"
        is Popup.Loading -> "Free hint" to "Getting your video…"
        is Popup.Oops -> "Oops !" to p.text
        is Popup.Rate -> "Rate us" to "Do you like this game ? Please rate it on Google Play."
        is Popup.Finished -> "Well done !" to "You have completed all the levels !"
    }
    Label(title, s.at(640f, top + 86, 700f, 100f), 80f, TitleRed, s)
    if (promo) {
        Label(text, s.at(640f, top + 178, 700f, 80f), 50f, Color.Black, s)
        KidsQuiz(s, 472f, top + 296, onKidsQuiz)
        MoreGames(s, 808f, top + 296, onMore)
    } else Label(text, s.at(640f, top + 238, 640f, 230f), 58f, Color.Black, s)
    val y = top + 455
    when (p) {
        is Popup.Quit -> {
            Pic(R.drawable.yes_btn, "Yes", s.at(517f, y, 120f, 120f), onYes)
            Pic(R.drawable.no_btn, "No", s.at(763f, y, 120f, 120f), onNo)
        }
        is Popup.Hint, is Popup.Rate, is Popup.Video -> {
            Pic(R.drawable.no_btn, "No", s.at(517f, y, 120f, 120f), onNo)
            Pic(R.drawable.yes_btn, "Yes", s.at(763f, y, 120f, 120f), onYes)
        }
        is Popup.Loading -> Pic(R.drawable.no_btn, "Cancel", s.at(640f, y, 120f, 120f), onNo)
        else -> Pic(R.drawable.btn_okay, "Ok", s.at(640f, y, 120f, 120f), onNo)
    }
}

/** The promotion for our Kids Quiz app. */
@Composable
private fun KidsQuiz(s: Stage, cx: Float, cy: Float, onClick: () -> Unit) {
    Plate(s.at(cx, cy, 320f, 112f), Color.White, "Kids Quiz", s, onClick)
    Pic(R.drawable.kids_quiz, null, s.at(cx - 106, cy, 88f, 88f))
    Label("Kids Quiz", s.at(cx + 48, cy - 18, 210f, 50f), 36f, DarkGreen, s)
    Label("Play free", s.at(cx + 48, cy + 24, 210f, 40f), 26f, Color.DarkGray, s)
}

@Composable
private fun MoreGames(s: Stage, cx: Float, cy: Float, onClick: () -> Unit) {
    Plate(s.at(cx, cy, 320f, 112f), DarkGreen, "More Games", s, onClick)
    Label("More Games", s.at(cx, cy, 300f, 60f), 42f, Color.White, s)
}

@Composable
private fun Plate(modifier: Modifier, color: Color, label: String, s: Stage, onClick: () -> Unit) {
    val shape = RoundedCornerShape(s.u * 24)
    Box(modifier.background(color, shape).border(s.u * 5, if (color == Color.White) DarkGreen else Color.White, shape)
        .tap(onClick).semantics { contentDescription = label })
}

@Composable
private fun Pic(@DrawableRes id: Int, label: String?, modifier: Modifier, onClick: (() -> Unit)? = null) =
    Image(painterResource(id), label, modifier.tap(onClick), contentScale = ContentScale.FillBounds)

@Composable
private fun Photo(path: String, modifier: Modifier) {
    val assets = LocalContext.current.assets
    val bitmap = remember(path) {
        runCatching { assets.open(path).use { BitmapFactory.decodeStream(it) } }.getOrNull()?.asImageBitmap()
    }
    if (bitmap != null) Image(bitmap, null, modifier, contentScale = ContentScale.FillBounds)
}

@Composable
private fun Badge(modifier: Modifier, text: String, s: Stage) = Box(modifier, Alignment.Center) {
    Image(painterResource(R.drawable.score_bg), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
    Glyphs(text, if (text.length > 11) 24f else 29f, Color.Black, s)
}

@Composable
private fun Tile(
    @DrawableRes id: Int, modifier: Modifier, text: String, size: Float, color: Color, s: Stage, label: String, onClick: (() -> Unit)?,
) = Box(modifier.tap(onClick).semantics { contentDescription = label }, Alignment.Center) {
    Image(painterResource(id), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
    Glyphs(text, size, color, s)
}

@Composable
private fun Label(text: String, modifier: Modifier, size: Float, color: Color, s: Stage) =
    Box(modifier, Alignment.Center) { Glyphs(text, size, color, s) }

/** Text sized in stage units, so it ignores the phone's font-size setting exactly like the original. */
@Composable
private fun Glyphs(text: String, size: Float, color: Color, s: Stage) = with(LocalDensity.current) {
    BasicText(text, style = TextStyle(color, (s.u * size).toSp(), fontFamily = Roboto, textAlign = TextAlign.Center,
        lineHeight = (s.u * size * 1.16f).toSp()))
}

@Composable
private fun Modifier.tap(onClick: (() -> Unit)?): Modifier =
    if (onClick == null) this else clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClick = onClick)
