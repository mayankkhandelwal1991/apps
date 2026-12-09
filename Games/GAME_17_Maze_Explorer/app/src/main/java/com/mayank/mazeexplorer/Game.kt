package com.mayank.mazeexplorer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.GameBackground
import com.mayank.gamekit.Kid
import com.mayank.gamekit.LevelSelect
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.PopupPanel
import com.mayank.gamekit.RoundButton
import com.mayank.gamekit.Stars
import com.mayank.gamekit.Title
import com.mayank.gamekit.rememberSpeaker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
/** Ground and hedge colours per hero world. */
private val grounds = listOf(Color(0xFFF3E3C3), Color(0xFFD9F2C6), Color(0xFFFFF1C9), Color(0xFFE6E0D4), Color(0xFFE3F2FF))
private val hedges = listOf(Color(0xFFB57A45), Color(0xFF3CB45A), Color(0xFFFF9EC4), Color(0xFF8A6D4F), Color(0xFF7FB8E6))

@Composable
fun MazeGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val ex = remember { Levels.make(n, today) }
    val m = ex.maze
    val hero = Levels.hero(n, today)
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var hint by remember { mutableStateOf<List<Pair<Int, Int>>>(emptyList()) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var facing by remember { mutableIntStateOf(1) }
    val hop = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_600, easing = LinearEasing)), label = "loop")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "pulse")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("Help the ${Levels.heroes[hero].lowercase()} find the ${Levels.treats[hero]}!") }

    fun moved(d: Int) {
        if (d == 1 || d == 3) facing = if (d == 1) 1 else -1
        kit.sound.play("tap", 1f + (ex.steps % 4) * .08f); tick++
        scope.launch { hop.snapTo(1f); hop.animateTo(0f, tween(180)) }
        if (hint.isNotEmpty() && ex.at == hint.first()) hint = hint.drop(1)
        val si = ex.stars.indexOf(ex.at)
        if (si >= 0 && ex.got[si] && ex.got.count { it } >= 1) { kit.sound.play("star", 1f + si * .1f); kit.sound.buzz(25) }
        if (ex.done) {
            done = true; hint = emptyList()
            if (n == Levels.DAILY) { if (ex.rating > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", ex.rating) } else kit.prefs.setStars(n, ex.rating)
            scope.launch { kit.sound.play("complete"); delay(500); kit.sound.play("win"); speaker.say("Yum! You found the ${Levels.treats[hero]}!"); delay(1_600); panel = true }
        }
    }
    fun tryStep(d: Int) { if (!done) { if (ex.step(d)) moved(d) else { kit.sound.play("error", 1.4f) } } }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "maze_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("${Levels.heroes[hero]} Maze", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text((if (n == Levels.DAILY) "Daily maze" else "Level $n") + " · ${m.cols}×${m.rows}", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                @Suppress("UNUSED_EXPRESSION") tick
                Text("★".repeat(ex.got.count { it }) + "☆".repeat(3 - ex.got.count { it }), style = Kid.copy(fontSize = 24.sp, color = Color(0xFFFFD54F)), modifier = Modifier.testTag("got_${ex.got.count { it }}"))
                Spacer(Modifier.width(8.dp))
                RoundButton("💡", p.secondary, size = 48.dp, enabled = !done, tag = "hint") { hint = ex.hint(); kit.sound.play("hint") }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                @Suppress("UNUSED_EXPRESSION") tick   // the position tag below must follow each step
                val cell = minOf(constraints.maxWidth.toFloat() / m.cols, constraints.maxHeight.toFloat() / m.rows)
                val wDp = with(LocalDensity.current) { (cell * m.cols).toDp() }; val hDp = with(LocalDensity.current) { (cell * m.rows).toDp() }
                val onDrag by rememberUpdatedState { o: Offset ->
                    // follow the finger: step toward the cell under it if it is next door (several steps for quick fingers)
                    repeat(3) {
                        val c = (o.x / cell).toInt().coerceIn(0, m.cols - 1); val r = (o.y / cell).toInt().coerceIn(0, m.rows - 1)
                        if (c to r == ex.at || done) return@repeat
                        val dc = c - ex.at.first; val dr = r - ex.at.second
                        val d = if (abs(dc) >= abs(dr)) (if (dc > 0) 1 else 3) else (if (dr > 0) 2 else 0)
                        val alt = if (abs(dc) >= abs(dr)) (if (dr > 0) 2 else if (dr < 0) 0 else -1) else (if (dc > 0) 1 else if (dc < 0) 3 else -1)
                        if (ex.step(d)) moved(d) else if (alt >= 0 && ex.step(alt)) moved(alt) else return@repeat
                    }
                }
                Box(Modifier.size(wDp, hDp).shadow(10.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(grounds[hero])
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(); onDrag(down.position)
                            while (true) {
                                val ev = awaitPointerEvent(); val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!ch.pressed) break
                                onDrag(ch.position); ch.consume()
                            }
                        }
                    }.testTag("maze")) {
                    Canvas(Modifier.fillMaxSize()) {
                        @Suppress("UNUSED_EXPRESSION") tick
                        fun mid(c: Pair<Int, Int>) = Offset((c.first + .5f) * cell, (c.second + .5f) * cell)
                        // ground speckles
                        for (y in 0 until m.rows) for (x in 0 until m.cols) if ((x * 7 + y * 3) % 5 == 0) drawCircle(hedges[hero].copy(alpha = .15f), cell * .06f, Offset((x + .3f) * cell, (y + .7f) * cell))
                        // trail of footprints
                        for ((k, c) in ex.trail.withIndex()) if (k < ex.trail.size - 1) drawCircle(Color.White.copy(alpha = .7f), cell * .09f, mid(c))
                        // hint path
                        for ((k, c) in hint.withIndex()) drawCircle(Color(0xFFFFC233).copy(alpha = (.9f - k * .15f) * (.6f + .4f * pulse)), cell * .14f, mid(c))
                        // stars
                        for ((i, s) in ex.stars.withIndex()) if (!ex.got[i]) rotate(sin((t + i * .3f) * 2 * PI.toFloat()) * 12f, mid(s)) { star(mid(s), cell * .3f, Color(0xFFFFD54F)) }
                        // the treat
                        treat(hero, mid(ex.goal), cell * .34f * (1f + .08f * pulse))
                        // walls: rounded hedges
                        val wt = cell * .16f
                        for (y in 0 until m.rows) for (x in 0 until m.cols) {
                            val x0 = x * cell; val y0 = y * cell
                            if (!m.canGo(x, y, 0)) drawLine(hedges[hero], Offset(x0, y0), Offset(x0 + cell, y0), wt, StrokeCap.Round)
                            if (!m.canGo(x, y, 3)) drawLine(hedges[hero], Offset(x0, y0), Offset(x0, y0 + cell), wt, StrokeCap.Round)
                            if (y == m.rows - 1) drawLine(hedges[hero], Offset(x0, y0 + cell), Offset(x0 + cell, y0 + cell), wt, StrokeCap.Round)
                            if (x == m.cols - 1) drawLine(hedges[hero], Offset(x0 + cell, y0), Offset(x0 + cell, y0 + cell), wt, StrokeCap.Round)
                        }
                        // the hero
                        val hc = mid(ex.at) - Offset(0f, cell * .12f * hop.value)
                        heroArt(hero, hc, cell * .36f, facing, t, done)
                    }
                    if (done) Box(Modifier.fillMaxSize().testTag("home"))
                    Box(Modifier.size(1.dp).testTag("at_${ex.at.first}_${ex.at.second}"))
                }
            }
            // arrow pad for kids who prefer buttons
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                RoundButton("⬅️", Color.White.copy(alpha = .9f), size = 54.dp, tag = "go_3") { tryStep(3) }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RoundButton("⬆️", Color.White.copy(alpha = .9f), size = 54.dp, tag = "go_0") { tryStep(0) }
                    RoundButton("⬇️", Color.White.copy(alpha = .9f), size = 54.dp, tag = "go_2") { tryStep(2) }
                }
                Spacer(Modifier.width(8.dp))
                RoundButton("➡️", Color.White.copy(alpha = .9f), size = 54.dp, tag = "go_1") { tryStep(1) }
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Home at last!", "Great exploring!", "Star explorer!")[ex.rating - 1])
        Stars(ex.rating)
        Text("${ex.got.count { it }} of 3 stars collected", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next maze", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

fun DrawScope.star(c: Offset, r: Float, col: Color) {
    if (r < 1f) return
    val p = Path()
    for (k in 0 until 10) { val a = -PI / 2 + k * PI / 5; val rr = if (k % 2 == 0) r else r * .45f
        val x = c.x + (cos(a) * rr).toFloat(); val y = c.y + (sin(a) * rr).toFloat(); if (k == 0) p.moveTo(x, y) else p.lineTo(x, y) }
    p.close(); drawPath(p, col); drawPath(p, Color(0xFFF2A81D), style = Stroke(r * .1f))
}

/** The five heroes, drawn in code. [face] 1 = right, -1 = left. */
fun DrawScope.heroArt(h: Int, c: Offset, r: Float, face: Int, t: Float, happy: Boolean) {
    val bounce = if (happy) abs(sin(t * 4 * PI.toFloat())) * r * .3f else 0f
    val cc = c - Offset(0f, bounce)
    fun o(x: Float, y: Float) = cc + Offset(x * r * face, y * r)
    when (h) {
        0 -> { drawCircle(Color(0xFFB9B3C9), r * .45f, o(-.45f, -.6f)); drawCircle(Color(0xFFFFB3C7), r * .25f, o(-.45f, -.6f)); drawOval(Color(0xFFB9B3C9), cc - Offset(r * .85f, r * .6f), Size(r * 1.7f, r * 1.3f))
            drawCircle(Color(0xFFFF8FB1), r * .12f, o(.85f, 0f)); drawLine(Color(0xFFFF8FB1), o(-.8f, .3f), o(-1.2f, .1f + sin(t * 12f) * .2f), r * .08f, StrokeCap.Round) }
        1 -> { for (dx in listOf(-.25f, .2f)) drawOval(Color.White, cc + Offset(dx * r * face - r * .15f, -r * 1.35f), Size(r * .3f, r * .9f)); drawCircle(Color.White, r * .8f, cc)
            drawCircle(Color(0xFFFF8FB1), r * .1f, o(.55f, .05f)); drawCircle(Color.White, r * .25f, o(-.8f, .3f)) }
        2 -> { val flap = sin(t * 30f) * .2f; drawOval(Color.White.copy(alpha = .8f), cc + Offset(-r * .5f, -r * (1.1f + flap)), Size(r * .6f, r * .7f)); drawOval(Color(0xFFFFC233), cc - Offset(r * .85f, r * .6f), Size(r * 1.7f, r * 1.2f))
            for (k in 0..1) drawRect(Ink, cc + Offset((-.3f + k * .35f) * r, -r * .58f), Size(r * .18f, r * 1.15f)) }
        3 -> { drawOval(Color(0xFFC98B55), cc - Offset(r * .85f, r * .7f), Size(r * 1.7f, r * 1.4f)); drawOval(Color(0xFF8A5530), cc + Offset(-r * .4f * face - r * .2f, -r * .85f), Size(r * .4f, r * .7f))
            drawCircle(Ink, r * .12f, o(.8f, 0f)); drawLine(Color(0xFFC98B55), o(-.8f, -.1f), o(-1.15f, -.5f + sin(t * 20f) * .15f), r * .12f, StrokeCap.Round) }
        else -> { drawOval(Color(0xFF2B2140), cc - Offset(r * .7f, r * .85f), Size(r * 1.4f, r * 1.7f)); drawOval(Color.White, cc - Offset(r * .45f, r * .5f), Size(r * .9f, r * 1.3f))
            drawPath(Path().apply { moveTo(o(.35f, -.35f).x, o(.35f, -.35f).y); lineTo(o(.75f, -.25f).x, o(.75f, -.25f).y); lineTo(o(.35f, -.15f).x, o(.35f, -.15f).y); close() }, Color(0xFFFF8A3D)) }
    }
    drawCircle(Ink, r * .1f, o(.35f, -.35f)); drawCircle(Color.White, r * .035f, o(.38f, -.39f))
    drawArc(Ink, 20f, 140f, false, cc + Offset(r * .1f * face - r * .15f, -r * .2f), Size(r * .3f, r * .2f), style = Stroke(r * .06f, cap = StrokeCap.Round))
}

fun DrawScope.treat(h: Int, c: Offset, r: Float) {
    when (h) {
        0 -> { drawPath(Path().apply { moveTo(c.x - r, c.y + r * .6f); lineTo(c.x + r, c.y + r * .6f); lineTo(c.x + r, c.y - r * .2f); lineTo(c.x - r, c.y + r * .2f); close() }, Color(0xFFFFD54F))
            for ((x, y) in listOf(-.4f to .3f, .3f to .1f, .6f to .4f)) drawCircle(Color(0xFFF2B630), r * .12f, c + Offset(x * r, y * r)) }
        1 -> { drawPath(Path().apply { moveTo(c.x, c.y + r); lineTo(c.x - r * .35f, c.y - r * .4f); lineTo(c.x + r * .35f, c.y - r * .4f); close() }, Color(0xFFFF8A3D))
            for (dx in listOf(-.2f, 0f, .2f)) drawLine(Color(0xFF3CB45A), c + Offset(0f, -r * .4f), c + Offset(dx * r * 2, -r), r * .12f, StrokeCap.Round) }
        2 -> { for (k in 0 until 5) { val a = k * 2 * PI / 5; drawCircle(Color(0xFFFF6FB5), r * .38f, c + Offset((cos(a) * r * .45).toFloat(), (sin(a) * r * .45).toFloat())) }; drawCircle(Color(0xFFFFC233), r * .3f, c) }
        3 -> { drawRoundRect(Color(0xFFF4ECDC), c - Offset(r * .7f, r * .15f), Size(r * 1.4f, r * .3f), CornerRadius(r * .1f))
            for (x in listOf(-.75f, .75f)) for (y in listOf(-.2f, .2f)) drawCircle(Color(0xFFF4ECDC), r * .22f, c + Offset(x * r, y * r)) }
        else -> { drawOval(Color(0xFF5B8DEF), c - Offset(r * .9f, r * .4f), Size(r * 1.4f, r * .8f)); drawPath(Path().apply { moveTo(c.x + r * .4f, c.y); lineTo(c.x + r, c.y - r * .4f); lineTo(c.x + r, c.y + r * .4f); close() }, Color(0xFF5B8DEF)) }
    }
}

/** Drawn logo: a little maze with a mouse and its cheese. */
@Composable
fun LogoMaze(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_200), RepeatMode.Reverse), label = "k")
    Canvas(modifier) {
        val s = size.minDimension; val w = s * .07f; val col = Color(0xFF3CB45A)
        drawRoundRect(col, Offset(s * .1f, s * .1f), Size(s * .8f, s * .8f), CornerRadius(s * .08f), style = Stroke(w))
        drawLine(col, Offset(s * .1f, s * .37f), Offset(s * .63f, s * .37f), w, StrokeCap.Round); drawLine(col, Offset(s * .37f, s * .63f), Offset(s * .9f, s * .63f), w, StrokeCap.Round)
        heroArt(0, Offset(s * (.25f + k * .3f), s * .24f), s * .1f, 1, k, false); treat(0, Offset(s * .75f, s * .78f), s * .1f)
    }
}
