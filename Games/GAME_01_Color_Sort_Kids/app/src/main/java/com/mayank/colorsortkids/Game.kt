package com.mayank.colorsortkids

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.GameBackground
import com.mayank.gamekit.Kid
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.PopupPanel
import com.mayank.gamekit.RoundButton
import com.mayank.gamekit.Stars
import com.mayank.gamekit.Title
import com.mayank.gamekit.ToggleRow
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Level select + puzzle. [daily] starts today's daily challenge directly. */
@Composable
fun ColorSortGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf<Int?>(if (daily) DAILY else null) }   // level number, DAILY, or null = level select
    when (val lv = playing) {
        null -> LevelSelect(onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> Puzzle(lv, onLevels = { if (lv == DAILY) exit() else playing = null }, onNext = { playing = it })
    }
}

const val DAILY = -1

private fun ballColor(c: Int) = Color(Levels.Palette.colors[c])

@Composable
private fun LevelSelect(onBack: () -> Unit, onPick: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val first = (1..Levels.COUNT).firstOrNull { kit.prefs.stars(it) == 0 } ?: Levels.COUNT
    val grid = rememberLazyGridState(initialFirstVisibleItemIndex = ((first - 1) / 5 * 5 - 10).coerceAtLeast(0))
    BackHandler(onBack = onBack)
    GameBackground(p) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 50.dp, tag = "levels_back", onClick = onBack)
                Text("Levels", style = Kid.copy(color = Color.White, fontSize = 30.sp, textAlign = TextAlign.Center), modifier = Modifier.weight(1f))
                Box(Modifier.clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.25f)).padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("⭐ ${kit.prefs.totalStars(Levels.COUNT)}", style = Kid.copy(color = Color.White, fontSize = 18.sp))
                }
            }
            LazyVerticalGrid(
                GridCells.Fixed(5), state = grid, modifier = Modifier.weight(1f).testTag("levels"),
                contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items((1..Levels.COUNT).toList()) { n -> LevelBubble(n, kit.prefs.unlocked(n), kit.prefs.stars(n), n == first) { onPick(n) } }
            }
            kit.ads.Banner()
        }
    }
}

@Composable
private fun LevelBubble(n: Int, open: Boolean, stars: Int, current: Boolean, onClick: () -> Unit) {
    val p = LocalKit.current.p
    val t = rememberInfiniteTransition(label = "cur")
    val pulse by t.animateFloat(1f, if (current) 1.08f else 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "p")
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(pulse)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape)
                .background(
                    when {
                        !open -> Brush.verticalGradient(listOf(Color(0xFFBFB6D6), Color(0xFF9C92B8)))
                        stars > 0 -> Brush.verticalGradient(listOf(p.secondary.lighter(0.3f), p.secondary))
                        else -> Brush.verticalGradient(listOf(Color(0xFFFFE27A), p.accent))
                    }
                )
                .testTag("level_$n")
                .clickable(enabled = open, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (open) Text("$n", style = Kid.copy(color = Color.White, fontSize = 22.sp)) else Text("🔒", fontSize = 20.sp)
        }
        Text(if (stars > 0) "★".repeat(stars) + "☆".repeat(3 - stars) else " ", style = Kid.copy(color = Color(0xFFFFE27A), fontSize = 13.sp))
    }
}

private class Flying(val color: Int, val count: Int, val from: Int, val to: Int, val toSize: Int)

@Composable
private fun Puzzle(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now().toEpochDay() }

    var level by remember(levelNo) { mutableStateOf<Level?>(null) }
    LaunchedEffect(levelNo) { level = withContext(Dispatchers.Default) { if (levelNo == DAILY) Levels.daily(today) else Levels.level(levelNo) } }
    val lv = level ?: run {
        GameBackground(p) { Text("✨", fontSize = 60.sp, modifier = Modifier.align(Alignment.Center)) }
        return
    }

    var board by remember(lv) { mutableStateOf(lv.board) }
    val history = remember(lv) { mutableStateListOf<Board>() }
    var selected by remember(lv) { mutableStateOf<Int?>(null) }
    var moves by remember(lv) { mutableIntStateOf(0) }
    var hints by remember(lv) { mutableIntStateOf(0) }
    var hint by remember(lv) { mutableStateOf<Pair<Int, Int>?>(null) }
    var message by remember(lv) { mutableStateOf<String?>(null) }
    var won by remember(lv) { mutableStateOf(false) }
    var stars by remember(lv) { mutableIntStateOf(0) }
    var paused by remember(lv) { mutableStateOf(false) }
    var flying by remember(lv) { mutableStateOf<Flying?>(null) }
    val fly = remember(lv) { Animatable(1f) }
    val rects = remember(lv) { mutableStateMapOf<Int, Rect>() }
    val tutorial = levelNo == 1 && kit.prefs.stars(1) == 0
    val symbols = kit.prefs.bool("symbols")

    BackHandler { if (!won) paused = true }

    fun stuck(b: Board) = !b.solved && b.usefulMoves().isEmpty()

    fun tapTube(i: Int) {
        if (won || flying != null) return
        val sel = selected
        if (sel == null) {
            if (board.tubes[i].isEmpty() || board.isComplete(i)) { kit.sound.play("error"); return }
            selected = i; kit.sound.play("pop"); return
        }
        if (sel == i) { selected = null; kit.sound.play("drop", 0.8f); return }
        val res = board.pour(sel, i)
        if (res == null) {
            // Not allowed: pick the new tube instead, or wiggle.
            if (board.tubes[i].isNotEmpty() && !board.isComplete(i)) { selected = i; kit.sound.play("pop") } else { kit.sound.play("error"); kit.sound.buzz() }
            return
        }
        val (next, mv) = res
        history += board
        flying = Flying(board.tubes[sel].last(), mv.count, sel, i, board.tubes[i].size)
        board = next; selected = null; moves++; hint = null; message = null
        scope.launch {
            fly.snapTo(0f); fly.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
            flying = null
            kit.sound.play("drop", 1f + 0.05f * next.tubes[i].size)
            if (next.isComplete(i)) { kit.sound.play("complete"); kit.sound.buzz(40) }
            if (next.solved) {
                stars = Levels.stars(moves, lv.par, hints)
                if (levelNo == DAILY) kit.prefs.putInt("daily_$today", maxOf(stars, kit.prefs.int("daily_$today")))
                else kit.prefs.setStars(levelNo, stars)
                delay(450); kit.sound.play("win"); won = true
            } else if (stuck(next)) message = "No more moves! Try Undo ↩️"
        }
    }

    fun undo() {
        if (history.isEmpty() || flying != null || won) { kit.sound.play("error"); return }
        board = history.removeAt(history.size - 1); selected = null; hint = null; message = null; kit.sound.play("tap")
    }

    fun restart() { board = lv.board; history.clear(); selected = null; moves = 0; hint = null; message = null; kit.sound.play("tap") }

    fun askHint() {
        if (won || flying != null) return
        val b = board
        scope.launch {
            val sol = withContext(Dispatchers.Default) { Solver.solve(b, 120_000) }
            if (b != board) return@launch
            if (sol.isNullOrEmpty()) { message = "Stuck here. Tap Undo ↩️ or Restart 🔄"; kit.sound.play("error") }
            else { hint = sol.first(); hints++; selected = null; kit.sound.play("hint") }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            // Top bar
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("⏸️", p.primary, size = 50.dp, tag = "btn_pause") { kit.sound.play("click"); paused = true }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (levelNo == DAILY) "Daily challenge" else "Level $levelNo", style = Kid.copy(color = Color.White, fontSize = 26.sp))
                    Text("Moves: $moves", style = Kid.copy(color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp))
                }
                Box(Modifier.size(50.dp))
            }
            // Message / tutorial line
            Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                val line = message ?: if (tutorial && !won) (if (selected == null) "Tap a tube to pick up its top ball" else "Now tap a tube with the same colour on top, or an empty tube") else null
                if (line != null) Text(
                    line, style = Kid.copy(color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center),
                    modifier = Modifier.padding(horizontal = 20.dp).clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.18f)).padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            // Tubes
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                val n = board.tubes.size
                val perRow = if (n <= 6) n else (n + 1) / 2
                val rows = (n + perRow - 1) / perRow
                // Fit both width and height: one tube column is ~4.6 tube-widths tall, rows are 1.25 apart.
                val tubeW: Dp = minOf(66.dp, maxWidth / perRow * 0.66f, maxHeight * 0.94f / (rows * 4.62f + (rows - 1) * 1.25f))
                val ball = tubeW * 0.78f
                val tubeH = ball * Levels.CAPACITY * 1.06f + tubeW * 0.45f
                val gap = minOf(18.dp, (maxWidth - tubeW * perRow) / (perRow + 1))
                val density = LocalDensity.current
                val tutorialMove = if (tutorial && hint == null && !won) Solver.solve(board, 20_000)?.firstOrNull() else null
                val showHint = hint ?: tutorialMove
                var origin by remember { mutableStateOf(Offset.Zero) }
                Box(Modifier.onGloballyPositioned { origin = it.positionInRoot() }) {
                    Column(verticalArrangement = Arrangement.spacedBy(ball * 1.6f), horizontalAlignment = Alignment.CenterHorizontally) {
                        for (r in 0 until rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                for (i in r * perRow until minOf(n, (r + 1) * perRow)) {
                                    val f = flying
                                    TubeView(
                                        balls = board.tubes[i], capacity = board.capacity, w = tubeW, h = tubeH, ball = ball,
                                        lifted = selected == i, complete = board.isComplete(i),
                                        hideTop = if (f != null && f.to == i) f.count else 0,
                                        hintFrom = showHint?.first == i && selected == null, hintTo = showHint?.second == i && (selected == showHint.first || showHint == hint),
                                        symbols = symbols,
                                        modifier = Modifier.testTag("tube_$i").onGloballyPositioned { rects[i] = it.boundsInRoot() }
                                            .clickable(remember { MutableInteractionSource() }, null) { tapTube(i) },
                                    )
                                }
                            }
                        }
                    }
                    // Balls flying from one tube to another
                    val f = flying
                    if (f != null) Canvas(Modifier.matchParentSize()) {
                        val a = rects[f.from]?.translate(-origin) ?: return@Canvas
                        val b = rects[f.to]?.translate(-origin) ?: return@Canvas
                        val bp = with(density) { ball.toPx() }
                        for (k in 0 until f.count) {
                            val start = Offset(a.center.x, a.top + bp * 0.5f)
                            val slot = f.toSize + k
                            val end = Offset(b.center.x, b.bottom - bp * 0.625f - slot * bp * 1.06f)
                            val t = (fly.value * 1.15f - k * 0.08f).coerceIn(0f, 1f)
                            val ctrl = Offset((start.x + end.x) / 2, minOf(start.y, end.y) - bp * 2.2f)
                            val pos = quad(start, ctrl, end, t)
                            drawBall(this, ballColor(f.color), pos, bp / 2, null)
                        }
                    }
                }
            }
            // Bottom controls
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                RoundButton("↩️", p.primary, label = "Undo", tag = "btn_undo", enabled = history.isNotEmpty()) { undo() }
                RoundButton("🔄", p.primary, label = "Restart", tag = "btn_restart") { restart() }
                RoundButton("💡", p.accent.darker(0.1f), label = "Hint", tag = "btn_hint") { askHint() }
            }
        }
        if (won) Confetti(Levels.Palette.colors.take(8).map { Color(it) })
    }

    if (paused) PopupPanel({ paused = false }) {
        Title("Paused")
        ToggleRow("🔊", "Sounds", kit.prefs.sound.value, p.primary) { kit.prefs.setSound(it) }
        ToggleRow("🎵", "Music", kit.prefs.music.value, p.primary) { kit.prefs.setMusic(it); kit.sound.updateMusic() }
        BigButton("Resume", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "pause_resume") { paused = false }
        BigButton("Restart", p.primary, Modifier.fillMaxWidth(), emoji = "🔄", height = 52.dp, fontSize = 19) { paused = false; restart() }
        BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.accent.darker(0.15f), Modifier.fillMaxWidth(), emoji = "🏠", height = 52.dp, fontSize = 19, tag = "pause_levels") { paused = false; onLevels() }
    }

    if (won) PopupPanel({}, dismissible = false) {
        Title(if (stars == 3) "Perfect!" else if (stars == 2) "Great job!" else "Well done!", size = 30)
        Stars(stars)
        Text("$moves moves" + if (hints > 0) " · $hints hint${if (hints > 1) "s" else ""}" else "", style = Kid.copy(fontSize = 17.sp, color = Color(0xFF6B6380)))
        if (levelNo != DAILY && levelNo < Levels.COUNT) BigButton("Next", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 60.dp, fontSize = 23, tag = "win_next") {
            kit.ads.levelBreak(kit.activity) { onNext(levelNo + 1) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("Replay", p.primary, Modifier.weight(1f), height = 52.dp, fontSize = 18, tag = "win_replay") { won = false; restart() }
            BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.accent.darker(0.15f), Modifier.weight(1f), height = 52.dp, fontSize = 18, tag = "win_levels") {
                kit.ads.levelBreak(kit.activity) { onLevels() }
            }
        }
    }
}

private fun quad(a: Offset, c: Offset, b: Offset, t: Float): Offset {
    val u = 1 - t
    return Offset(u * u * a.x + 2 * u * t * c.x + t * t * b.x, u * u * a.y + 2 * u * t * c.y + t * t * b.y)
}

private fun drawBall(d: DrawScope, color: Color, center: Offset, r: Float, symbol: (DrawScope.(Offset, Float) -> Unit)?) = with(d) {
    drawCircle(Color.Black.copy(alpha = 0.18f), r, center + Offset(0f, r * 0.12f))
    drawCircle(Brush.radialGradient(listOf(color.lighter(0.35f), color, color.darker(0.18f)), center - Offset(r * 0.3f, r * 0.35f), r * 1.5f), r, center)
    if (color == Color.White) drawCircle(Color(0xFFCFC9DC), r, center, style = Stroke(r * 0.08f))
    drawCircle(Color.White.copy(alpha = 0.65f), r * 0.24f, center - Offset(r * 0.35f, r * 0.38f))
    symbol?.invoke(this, center, r)
}

@Composable
private fun TubeView(
    balls: List<Int>, capacity: Int, w: Dp, h: Dp, ball: Dp, lifted: Boolean, complete: Boolean, hideTop: Int,
    hintFrom: Boolean, hintTo: Boolean, symbols: Boolean, modifier: Modifier,
) {
    val lift by animateFloatAsState(if (lifted) 1f else 0f, spring(0.55f, 600f), label = "lift")
    val pulseT = rememberInfiniteTransition(label = "hint")
    val pulse by pulseT.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "pulse")
    val tm = rememberTextMeasurer()
    val pop = remember { Animatable(1f) }
    LaunchedEffect(complete) { if (complete) { pop.snapTo(1.15f); pop.animateTo(1f, spring(0.35f, 400f)) } }
    Box(modifier.width(w).height(h + ball * 1.1f).scale(pop.value)) {
        Canvas(Modifier.fillMaxSize()) {
            val bw = w.toPx(); val bh = h.toPx(); val top = ball.toPx() * 1.1f; val br = ball.toPx() / 2
            // glow for hints
            if (hintFrom || hintTo) drawRoundRect(
                Color(0xFFFFF176).copy(alpha = 0.55f * pulse), Offset(-6f, top - 6f), Size(bw + 12f, bh + 12f), CornerRadius(bw / 2 + 6f),
            )
            // glass
            drawRoundRect(Color.White.copy(alpha = 0.22f), Offset(0f, top), Size(bw, bh), CornerRadius(bw / 2, bw / 2))
            drawRect(Color.White.copy(alpha = 0.22f), Offset(0f, top), Size(bw, bh / 2))
            drawRoundRect(Color.White.copy(alpha = 0.9f), Offset(0f, top), Size(bw, bh), CornerRadius(bw / 2, bw / 2), style = Stroke(3.dp.toPx()))
            drawRect(Color.White.copy(alpha = 0.18f), Offset(bw * 0.18f, top + 8f), Size(bw * 0.12f, bh * 0.7f))
            // balls
            val shown = balls.size - hideTop
            for (j in 0 until shown) {
                val isTop = j == balls.size - 1
                var cy = top + bh - br * 1.25f - j * br * 2.12f
                if (isTop && lift > 0f) cy -= lift * (cy - br * 1.0f)
                val c = ballColor(balls[j])
                drawBall(this, c, Offset(bw / 2, cy), br, if (symbols) { o, r ->
                    val s = Levels.Palette.shapes[balls[j]]
                    val layout = tm.measure(s, TextStyle(fontSize = (r * 0.9f / density).sp, color = if (balls[j] == 11 || balls[j] == 2) Color(0xFF2B2140) else Color.White))
                    drawText(layout, topLeft = o - Offset(layout.size.width / 2f, layout.size.height / 2f))
                } else null)
            }
            // cork on a finished tube
            if (complete) {
                drawRoundRect(Color(0xFFB07A4C), Offset(bw * 0.1f, top - br * 0.5f), Size(bw * 0.8f, br * 0.9f), CornerRadius(br * 0.3f))
                drawRoundRect(Color(0xFFD39B6A), Offset(bw * 0.1f, top - br * 0.5f), Size(bw * 0.8f, br * 0.3f), CornerRadius(br * 0.3f))
            }
        }
        if (hintTo || hintFrom) Text(
            if (hintFrom) "👆" else "⬇️", fontSize = 26.sp,
            modifier = Modifier.align(Alignment.BottomCenter).offset { IntOffset(0, (12 + 10 * pulse).dp.roundToPx()) },
        )
    }
}

/** Logo: three small tubes of balls, drawn (no emoji font needed). */
@Composable
fun LogoTubes(modifier: Modifier) {
    val cols = listOf(listOf(0, 1, 0), listOf(1, 2, 1), listOf(2, 0, 2))
    Canvas(modifier) {
        val tw = size.width / 4.2f; val gap = (size.width - tw * 3) / 2
        val br = tw * 0.38f
        for (i in 0 until 3) {
            val x = i * (tw + gap)
            drawRoundRect(Color(0xFF7C4DFF).copy(alpha = 0.15f), Offset(x, 0f), Size(tw, size.height), CornerRadius(tw / 2))
            drawRoundRect(Color(0xFF7C4DFF), Offset(x, 0f), Size(tw, size.height), CornerRadius(tw / 2), style = Stroke(tw * 0.09f))
            cols[i].forEachIndexed { j, c -> drawBall(this, ballColor(c), Offset(x + tw / 2, size.height - br * 1.3f - j * br * 2.15f), br, null) }
        }
    }
}
