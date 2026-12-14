package com.mk.balloonCrush

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val Berlin = FontFamily(Font(R.font.berlin))
private val MessageRed = Color(0xFFC81414)

/** The original's coordinates: the screen is 1280 units high and [w] wide. [u] is one unit, [top] clears the camera cutout. */
private class Stage(val u: Dp, val w: Float, val top: Float) {
    val mid = w / 2
    fun at(cx: Float, cy: Float, w: Float, h: Float) =
        Modifier.offset(u * (cx - w / 2), u * (cy - h / 2)).requiredSize(u * w, u * h)
}

private enum class Screen { HOME, THEMES, READY, PLAY, OVER }
private enum class Ask { EXIT, QUIT }

@Composable
fun App(save: Save, sounds: Sounds, ads: Ads, visible: Boolean, onRate: () -> Unit, onExit: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var ask by remember { mutableStateOf<Ask?>(null) }
    var sound by remember { mutableStateOf(sounds.on) }
    var game by remember { mutableStateOf<Game?>(null) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val u = maxHeight / STAGE_H
        val cutout = with(LocalDensity.current) { WindowInsets.displayCutout.getTop(this).toDp() }
        val s = Stage(u, maxWidth / u, cutout / u)

        fun ready(t: Theme) {
            game = Game(t, s.w, if (t == Theme.COLOR) ASKED.random() else null)
            screen = Screen.READY
        }
        fun tap(f: () -> Unit): () -> Unit = { sounds.click(); f() }

        // Android may have killed the app in the background: the round is gone, so start from the menu.
        LaunchedEffect(Unit) { if (game == null && screen != Screen.HOME) screen = Screen.THEMES }
        LaunchedEffect(visible) { if (!visible && screen == Screen.PLAY && game?.over == false) ask = Ask.QUIT }

        BackHandler {
            when {
                ask != null -> ask = null
                screen == Screen.HOME -> ask = Ask.EXIT
                screen == Screen.THEMES -> screen = Screen.HOME
                screen == Screen.READY -> screen = Screen.THEMES
                screen == Screen.PLAY -> if (game?.over == false) ask = Ask.QUIT
                else -> screen = Screen.HOME
            }
        }

        Image(painterResource(R.drawable.main_bg), null, Modifier.fillMaxSize(),
            contentScale = if (s.w > 720f) ContentScale.FillBounds else ContentScale.Crop)

        val g = game
        when (screen) {
            Screen.HOME -> {
                Words("BALLOON", s.at(s.mid, 202f, s.w, 130f), 112f, s)
                Words("CRUSH", s.at(s.mid, 315f, s.w, 130f), 112f, s)
                Pic(R.drawable.playbtn, "Play", s.at(s.mid, 640f, 351f, 148f), tap { screen = Screen.THEMES })
                Pic(R.drawable.btn_rateus, "Rate us", s.at(s.mid, 832f, 351f, 134f), tap(onRate))
                Pic(if (sound) R.drawable.btn_music else R.drawable.btn_music_off, if (sound) "Sound on" else "Sound off",
                    s.at(s.w - 74f, 1049f, 134f, 134f)) { sound = !sound; sounds.on = sound; save.sound = sound; sounds.click() }
            }
            Screen.THEMES -> {
                Words("SELECT THEME", s.at(s.mid, 232f, s.w, 100f), 76f, s)
                Theme.entries.forEachIndexed { i, t ->
                    Box(s.at(s.mid, 448f + i * 175f, 351f, 134f).tap(tap { ready(t) }).semantics { contentDescription = t.label }, Alignment.Center) {
                        Image(painterResource(R.drawable.btn_green), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                        Outlined(t.label, 58f, s)
                    }
                }
            }
            else -> if (g != null) {
                PlayField(s, g, save.best(g.theme), running = screen == Screen.PLAY && ask == null,
                    onPop = sounds::pop,
                    onPause = tap { if (!g.over) ask = Ask.QUIT },
                    onOver = { save.score(g.theme, g.score); ask = null; screen = Screen.OVER })
                if (screen == Screen.READY) Card(s) {
                    Plain("Tap On", s.at(s.mid, 483f, s.w, 80f), 62f, Color.Black, s)
                    if (g.target == null) Plain("ALL BALLOONS", s.at(s.mid, 620f, s.w, 100f), 68f, MessageRed, s)
                    else Plain("Only\n${g.target.label} Balloons", s.at(s.mid, 650f, s.w, 180f), 62f, ink(g.target), s)
                    Pic(R.drawable.start_btn, "Start", s.at(s.mid, 881f, 351f, 134f), tap { screen = Screen.PLAY })
                }
                if (screen == Screen.OVER) GameOver(s, g.score, save.best(g.theme),
                    canRevive = !g.revived && ads.videoReady(),
                    onRevive = tap { ads.showVideo { g.revive(); screen = Screen.READY } },
                    onContinue = tap { ready(g.theme); ads.show() },
                    onRate = tap(onRate),
                    onHome = tap { screen = Screen.HOME; ads.show() })
            }
        }

        if (screen == Screen.HOME || screen == Screen.THEMES)
            AndroidView(factory = { ads.banner() }, modifier = Modifier.align(Alignment.BottomCenter))

        ask?.let { a ->
            Card(s) {
                Plain(if (a == Ask.QUIT) "Pause?" else "Quit?", s.at(s.mid, 490f, s.w, 90f), 70f, MessageRed, s)
                Plain(if (a == Ask.QUIT) "Do you really want\nto quit this game?" else "Do you really want\nto quit?",
                    s.at(s.mid, 650f, s.w, 160f), 54f, Color.Black, s)
                val dx = minOf(s.w * 0.211f, 140f)
                Pic(R.drawable.btn_yes, "Yes", s.at(s.mid - dx, 881f, 225f, 120f), tap {
                    ask = null
                    if (a == Ask.EXIT) onExit() else {
                        game?.let { save.score(it.theme, it.score) }
                        screen = Screen.HOME
                    }
                })
                Pic(R.drawable.btn_no, "No", s.at(s.mid + dx, 881f, 225f, 120f), tap { ask = null })
            }
        }
    }
}

@Composable
private fun PlayField(
    s: Stage, g: Game, best: Int, running: Boolean, onPop: () -> Unit, onPause: () -> Unit, onOver: () -> Unit,
) {
    val art = Hue.entries.map { ImageBitmap.imageResource(art(it)) }
    val coin = ImageBitmap.imageResource(R.drawable.coinscore)
    var frame by remember { mutableLongStateOf(0L) }
    var score by remember(g) { mutableIntStateOf(g.score) }

    LaunchedEffect(g, running) {
        if (!running) return@LaunchedEffect
        var last = 0L
        while (true) withFrameNanos { now ->
            if (last != 0L) g.step(((now - last) / 1e9f).coerceAtMost(0.1f))
            last = now
            frame = now
        }
    }
    // Let the last pop finish before the result appears.
    LaunchedEffect(g, frame != 0L && g.over) { if (g.over) { delay(400); onOver() } }

    Canvas(Modifier.fillMaxSize().pointerInput(g, running) {
        if (!running) return@pointerInput
        val px = size.height / STAGE_H
        awaitEachGesture { // every finger counts
            do {
                val e = awaitPointerEvent()
                for (c in e.changes) if (c.changedToDown()) {
                    c.consume()
                    if (g.tap(c.position.x / px, c.position.y / px)) { onPop(); score = g.score }
                }
            } while (e.changes.any { it.pressed })
        }
    }) {
        frame // redraw on every frame
        val px = size.height / STAGE_H
        for (b in g.balloons) {
            val k = g.scale * if (b.popped < 0) 1f else (1 - b.popped / POP_TIME).coerceIn(0f, 1f)
            picture(art[b.hue.ordinal], b.x * px, b.y * px, BALLOON_W * k * px, BALLOON_H * k * px)
        }
        for (c in g.coins) {
            val t = (c.t / COIN_TIME).coerceIn(0f, 1f)
            val toX = s.w - 150f
            val toY = s.top + 45f
            picture(coin, (c.x + (toX - c.x) * t) * px, (c.y + (toY - c.y) * t) * px, 46f * px, 45f * px)
        }
    }

    val y = s.top + 45f
    Pic(R.drawable.pause, null, s.at(45f, y, 41f, 50f))
    Box(s.at(55f, y + 10f, 110f, 110f).tap(onPause).semantics { contentDescription = "Pause" })
    Pic(R.drawable.topitem_bg, null, s.at(s.mid, s.top + 36f, 144f, 72f))
    Plain("%03d".format(score), s.at(s.mid, s.top + 30f, 144f, 60f), 42f, Color.White, s)
    Pic(R.drawable.coinscore, null, s.at(s.w - 150f, y, 44f, 43f))
    Words("%03d".format(maxOf(best, score)), s.at(s.w - 72f, y, 110f, 60f), 46f, s)
}

@Composable
private fun GameOver(
    s: Stage, score: Int, best: Int, canRevive: Boolean, onRevive: () -> Unit,
    onContinue: () -> Unit, onRate: () -> Unit, onHome: () -> Unit,
) {
    var awake by remember { mutableStateOf(false) } // so a last excited tap doesn't press a button
    LaunchedEffect(Unit) { delay(600); awake = true }
    fun guard(f: () -> Unit): () -> Unit = { if (awake) f() }
    Dim()
    Words("Game Over", s.at(s.mid, 195f, s.w, 120f), 96f, s, Color(0xFF00FF00))
    Words("Current Score: %03d".format(score), s.at(s.mid, 323f, s.w, 80f), 58f, s)
    Words("High Score: %03d".format(best), s.at(s.mid, 413f, s.w, 80f), 58f, s)
    if (canRevive) { // optional: a short video for one more try, keeping the score
        Box(s.at(s.mid, 540f, 351f, 134f).tap(guard(onRevive)).semantics { contentDescription = "One more try: watch a video" }, Alignment.Center) {
            Image(painterResource(R.drawable.btn_green), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) { Outlined("ONE MORE TRY", 40f, s) }
                Box(contentAlignment = Alignment.Center) { Outlined("\u25B6 watch a video", 28f, s) }
            }
        }
    }
    Pic(R.drawable.btn_continue, "Continue", s.at(s.mid, 704f, 351f, 134f), guard(onContinue))
    Pic(R.drawable.btn_rateus, "Rate us", s.at(s.mid, 878f, 351f, 134f), guard(onRate))
    Pic(R.drawable.btn_home, "Home", s.at(s.mid, 1053f, 311f, 134f), guard(onHome))
}

@Composable
private fun Dim() = Box(Modifier.fillMaxSize().background(Color(0xB4000000))
    .clickable(remember { MutableInteractionSource() }, null) {}.clearAndSetSemantics {})

@Composable
private fun Card(s: Stage, content: @Composable () -> Unit) {
    Dim()
    Pic(R.drawable.big_card, null, s.at(s.mid, 640f, minOf(638f, s.w * 0.96f), 495f))
    content()
}

@Composable
private fun Pic(@DrawableRes id: Int, label: String?, modifier: Modifier, onClick: (() -> Unit)? = null) =
    Image(painterResource(id), label, modifier.tap(onClick), contentScale = ContentScale.FillBounds)

@Composable
private fun Words(text: String, modifier: Modifier, size: Float, s: Stage, color: Color = Color.White) =
    Box(modifier, Alignment.Center) { Outlined(text, size, s, color) }

@Composable
private fun Plain(text: String, modifier: Modifier, size: Float, color: Color, s: Stage) =
    Box(modifier, Alignment.Center) { BasicText(text, style = style(size, color, s)) }

/** Black outline and soft shadow, as in the original titles. */
@Composable
private fun Outlined(text: String, size: Float, s: Stage, color: Color = Color.White) {
    val line = with(LocalDensity.current) { (s.u * (size * 0.09f)).toPx() }
    val base = style(size, Color.Black, s).copy(letterSpacing = 0.04.em)
    BasicText(text, Modifier.clearAndSetSemantics {}, style = base.copy(
        drawStyle = Stroke(line, join = StrokeJoin.Round), shadow = Shadow(Color(0x78000000), Offset(line * 0.7f, line * 0.7f), 1f)))
    BasicText(text, style = base.copy(color = color))
}

/** Text sized in stage units, so it ignores the phone's font-size setting exactly like the original. */
@Composable
private fun style(size: Float, color: Color, s: Stage) = with(LocalDensity.current) {
    TextStyle(color, (s.u * size).toSp(), fontFamily = Berlin, textAlign = TextAlign.Center, lineHeight = (s.u * size * 1.2f).toSp())
}

private fun DrawScope.picture(b: ImageBitmap, cx: Float, cy: Float, w: Float, h: Float) = drawImage(
    b, dstOffset = IntOffset((cx - w / 2).roundToInt(), (cy - h / 2).roundToInt()),
    dstSize = IntSize(w.roundToInt(), h.roundToInt()))

@DrawableRes
private fun art(h: Hue) = when (h) {
    Hue.GREEN -> R.drawable.b_green
    Hue.ORANGE -> R.drawable.b_orange
    Hue.PINK -> R.drawable.b_pink
    Hue.PURPLE -> R.drawable.b_purple
    Hue.RED -> R.drawable.b_red
    Hue.YELLOW -> R.drawable.b_yellow
    Hue.BLUE -> R.drawable.b_blue
    Hue.LIGHT_GREEN -> R.drawable.b_lightgreen
    Hue.LIGHT_BLUE -> R.drawable.b_lightskyblue
    Hue.SKY_BLUE -> R.drawable.b_skyblue
}

private fun ink(h: Hue) = Color(when (h) {
    Hue.GREEN -> 0xFF0B9A3A
    Hue.ORANGE -> 0xFFF07000
    Hue.PINK -> 0xFFF0186A
    Hue.PURPLE -> 0xFF8A10E0
    Hue.RED -> 0xFFD00000
    else -> 0xFFDDA400
})

@Composable
private fun Modifier.tap(onClick: (() -> Unit)?): Modifier =
    if (onClick == null) this else clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClick = onClick)
