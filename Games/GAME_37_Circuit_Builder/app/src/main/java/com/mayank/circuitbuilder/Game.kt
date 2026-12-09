package com.mayank.circuitbuilder

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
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
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Copper = Color(0xFFE08A3C)
private val Dead = Color(0xFF8E8A99)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** Board geometry: one battery column on the left, then the grid. */
class Layout(w: Float, h: Float, val rows: Int, val cols: Int) {
    val cell = minOf(w / (cols + 1.1f), h / rows)
    val left = (w - cell * (cols + 1.1f)) / 2 + cell * 1.1f
    val top = (h - cell * rows) / 2
    fun center(r: Int, c: Int) = Offset(left + (c + .5f) * cell, top + (r + .5f) * cell)
}

private fun dirVec(d: Int) = when (d) { Dir.N -> Offset(0f, -1f); Dir.S -> Offset(0f, 1f); Dir.E -> Offset(1f, 0f); else -> Offset(-1f, 0f) }

/** One wire tile (or the wire part of a device) centred at [c]. */
fun DrawScope.wires(mask: Int, c: Offset, s: Float, on: Boolean) {
    for (d in Dir.all) if (mask and d != 0) {
        val e = c + dirVec(d) * (s / 2)
        drawLine(Color(0xFF3B3355), c, e, s * .2f, StrokeCap.Round)
        drawLine(if (on) Copper else Dead, c, e, s * .12f, StrokeCap.Round)
    }
    drawCircle(if (on) Copper else Dead, s * .1f, c)
}

fun DrawScope.bulb(c: Offset, s: Float, on: Boolean, t: Float) {
    if (on) { for (k in 0 until 10) { val a = k * PI.toFloat() / 5 + t * .3f; val l = s * (.42f + .05f * sin(t * 6 + k)); drawLine(Color(0xFFFFE082), c + Offset(cos(a), sin(a)) * s * .3f, c + Offset(cos(a), sin(a)) * l, s * .03f, StrokeCap.Round) }
        drawCircle(Brush.radialGradient(listOf(Color(0xCCFFF59D), Color(0x00FFF59D)), c, s * .6f), s * .6f, c) }
    drawRoundRect(Color(0xFF90A4AE), c + Offset(-s * .1f, s * .12f), Size(s * .2f, s * .16f), CornerRadius(s * .03f))
    drawCircle(if (on) Color(0xFFFFEB3B) else Color(0xFFECEFF1), s * .2f, c - Offset(0f, s * .03f))
    drawCircle(Color.White.copy(alpha = .7f), s * .2f, c - Offset(0f, s * .03f), style = Stroke(s * .025f))
    drawLine(if (on) Color(0xFFFF6F00) else Color(0xFF78909C), c + Offset(-s * .06f, s * .02f), c + Offset(s * .06f, s * .02f), s * .025f)
}

fun DrawScope.fan(c: Offset, s: Float, on: Boolean, spin: Float) {
    drawCircle(Color(0xFF4FC3F7), s * .3f, c)
    drawCircle(Color.White, s * .3f, c, style = Stroke(s * .03f))
    rotate(if (on) spin else 20f, c) {
        for (k in 0 until 3) rotate(k * 120f, c) { drawOval(Color(0xFFFFFFFF).copy(alpha = .92f), c + Offset(-s * .06f, -s * .27f), Size(s * .12f, s * .25f)) }
    }
    drawCircle(Color(0xFF0277BD), s * .05f, c)
}

fun DrawScope.bell(c: Offset, s: Float, on: Boolean, t: Float) {
    val sw = if (on) sin(t * 25f) * 16f else 0f
    rotate(sw, c - Offset(0f, s * .26f)) {
        drawArc(Color(0xFFFFC107), 180f, 180f, true, c + Offset(-s * .22f, -s * .26f), Size(s * .44f, s * .5f))
        drawRect(Color(0xFFFFC107), c + Offset(-s * .22f, -s * .02f), Size(s * .44f, s * .14f))
        drawRect(Color(0xFFFFA000), c + Offset(-s * .27f, s * .1f), Size(s * .54f, s * .06f))
        drawCircle(Color(0xFF6D4C41), s * .05f, c + Offset(0f, s * .2f))
    }
    if (on) for (k in 1..2) { val r = s * (.3f + k * .08f + (t * 2 % 1f) * .05f)
        drawArc(Color(0xFFFFD54F), -40f, 80f, false, c - Offset(r, r), Size(r * 2, r * 2), style = Stroke(s * .025f))
        drawArc(Color(0xFFFFD54F), 140f, 80f, false, c - Offset(r, r), Size(r * 2, r * 2), style = Stroke(s * .025f)) }
}

fun DrawScope.switchLever(c: Offset, s: Float, closed: Boolean, mask: Int, on: Boolean) {
    val dirs = Dir.all.filter { mask and it != 0 }
    val a = c + dirVec(dirs[0]) * (s / 2); val b = c + dirVec(dirs[1]) * (s / 2)
    val pa = c + dirVec(dirs[0]) * (s * .25f); val pb = c + dirVec(dirs[1]) * (s * .25f)
    for ((from, to) in listOf(a to pa, b to pb)) { drawLine(Color(0xFF3B3355), from, to, s * .2f, StrokeCap.Round); drawLine(if (on) Copper else Dead, from, to, s * .12f, StrokeCap.Round) }
    drawRoundRect(Color(0xFF5D4037), c - Offset(s * .32f, s * .32f), Size(s * .64f, s * .64f), CornerRadius(s * .1f))
    drawCircle(Color(0xFFB0BEC5), s * .06f, pa); drawCircle(Color(0xFFB0BEC5), s * .06f, pb)
    val tip = if (closed) pb else pa + (pb - pa).let { Offset(it.x * .7f - it.y * .7f, it.y * .7f + it.x * .7f) }
    drawLine(Color(0xFFCFD8DC), pa, tip, s * .07f, StrokeCap.Round)
    drawCircle(if (closed) Color(0xFF66BB6A) else Color(0xFFEF5350), s * .07f, c + Offset(s * .22f, s * .22f))
}

fun DrawScope.battery(l: Layout, plusRow: Int, minusRow: Int, on: Boolean) {
    val x = l.left - l.cell * .55f
    val y1 = l.top + (plusRow + .5f) * l.cell; val y2 = l.top + (minusRow + .5f) * l.cell
    for (y in listOf(y1, y2)) { drawLine(Color(0xFF3B3355), Offset(x, y), Offset(l.left, y), l.cell * .2f, StrokeCap.Round); drawLine(if (on) Copper else Dead, Offset(x, y), Offset(l.left, y), l.cell * .12f, StrokeCap.Round) }
    val bw = l.cell * .62f; val top = y1 - l.cell * .3f; val bot = y2 + l.cell * .3f
    drawRoundRect(Color(0xFF263238), Offset(x - bw / 2, top), Size(bw, bot - top), CornerRadius(bw * .2f))
    drawRoundRect(Color(0xFFFFB300), Offset(x - bw / 2, top), Size(bw, (bot - top) * .45f), CornerRadius(bw * .2f))
    drawRect(Color(0xFF90A4AE), Offset(x - bw * .2f, top - l.cell * .1f), Size(bw * .4f, l.cell * .1f))
    // + and - marks
    drawLine(Color.White, Offset(x - bw * .2f, y1), Offset(x + bw * .2f, y1), bw * .08f); drawLine(Color.White, Offset(x, y1 - bw * .2f), Offset(x, y1 + bw * .2f), bw * .08f)
    drawLine(Color.White, Offset(x - bw * .2f, y2), Offset(x + bw * .2f, y2), bw * .08f)
    if (on) drawCircle(Color(0x66FFEB3B), bw * .7f, Offset(x, (top + bot) / 2))
}

@Composable
fun CircuitGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val board = remember { Board(Levels.level(n, today)) }
    val lv = board.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var lit by remember { mutableStateOf(false) }
    var fact by remember { mutableStateOf<String?>(null) }
    var panel by remember { mutableStateOf(false) }
    val turn = remember { Array(board.tiles.size) { Animatable(0f) } }
    val glow = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "p")
    BackHandler(onBack = onLevels)

    val parts = board.tiles.filter { it.device }.joinToString(" and ") { it.kind.name.lowercase() }
    val goal = "Turn the wires to make a loop from the battery through the $parts" + (if (lv.switch) ", then close the switch." else ".")
    LaunchedEffect(Unit) { delay(500); speaker.say(goal) }

    fun tap(r: Int, c: Int) {
        if (lit) return
        val i = r * board.cols + c
        val tile = board.at(r, c)
        if (!board.tap(r, c)) { kit.sound.play("tap"); return }
        if (tile.turns) { kit.sound.play("click"); scope.launch { turn[i].snapTo(-90f); turn[i].animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) } }
        else kit.sound.play("switch")
        tick++
        if (board.solved()) {
            lit = true
            if (n == Levels.DAILY) { if (board.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", board.stars) } else kit.prefs.setStars(n, board.stars)
            scope.launch {
                delay(250); kit.sound.play("zap"); kit.sound.buzz(40)
                glow.animateTo(1f, tween(700))
                if (board.tiles.any { it.kind == Kind.BELL }) kit.sound.play("bell")
                val f = Facts.all[(if (n == Levels.DAILY) today.toInt() else n) % Facts.all.size]
                fact = f; speaker.say("It works! $f"); delay(4_200)
                kit.sound.play("win"); panel = true
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1A2340), Color(0xFF2F3E6B))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "circuit_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily circuit" else "Circuit $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text("Turns: ${board.taps}", style = Kid.copy(color = Color(0xFFFFD54F), fontSize = 14.sp), modifier = Modifier.testTag("taps_${board.taps}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); speaker.say(goal) }
            }
            @Suppress("UNUSED_EXPRESSION") tick
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 64.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(if (lit) Color(0xFFFFF59D) else Color.White).padding(10.dp), contentAlignment = Alignment.Center) {
                Text(fact ?: goal, style = Kid.copy(fontSize = 16.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag(if (lit) "lit" else "goal"))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp)) {
                val dens = LocalDensity.current.density
                val l = Layout(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat(), board.rows, board.cols)
                @Suppress("UNUSED_EXPRESSION") tick
                Canvas(Modifier.fillMaxSize().testTag("board")) {
                    val power = board.powered()
                    val on = lit
                    // breadboard
                    drawRoundRect(Color(0xFF2E7D5B), Offset(l.left - l.cell * .08f, l.top - l.cell * .08f), Size(l.cell * (board.cols + .16f), l.cell * (board.rows + .16f)), CornerRadius(l.cell * .2f))
                    for (r in 0 until board.rows) for (c in 0 until board.cols) {
                        val cc = l.center(r, c)
                        drawRoundRect(Color(0xFF358F68), cc - Offset(l.cell * .45f, l.cell * .45f), Size(l.cell * .9f, l.cell * .9f), CornerRadius(l.cell * .12f))
                        for (k in 0 until 4) drawCircle(Color(0x33000000), l.cell * .03f, cc + Offset(if (k % 2 == 0) -.36f else .36f, if (k < 2) -.36f else .36f) * l.cell)
                    }
                    battery(l, lv.plusRow, lv.minusRow, on)
                    for (r in 0 until board.rows) for (c in 0 until board.cols) {
                        val i = r * board.cols + c; val tile = board.tiles[i]; val cc = l.center(r, c)
                        val near = (r to c) in power
                        when (tile.kind) {
                            Kind.EMPTY -> {}
                            Kind.WIRE -> rotate(turn[i].value, cc) { wires(tile.mask, cc, l.cell, on || near) }
                            Kind.SWITCH -> switchLever(cc, l.cell, tile.closed, tile.mask, on || near)
                            else -> {
                                wires(tile.mask, cc, l.cell, on || near)
                                drawCircle(Color(0xFF263238), l.cell * .36f, cc)
                                when (tile.kind) {
                                    Kind.BULB -> bulb(cc, l.cell, on, t)
                                    Kind.FAN -> fan(cc, l.cell, on, t * 900f)
                                    else -> bell(cc, l.cell, on, t)
                                }
                            }
                        }
                        if (!on && tile.device && near) drawCircle(Color(0xFFFFEB3B).copy(alpha = .3f * pulse), l.cell * .45f, cc, style = Stroke(l.cell * .04f))
                    }
                    // electrons running round the loop
                    if (on) {
                        val pts = buildList {
                            add(Offset(l.left - l.cell * .55f, l.top + (lv.plusRow + .5f) * l.cell))
                            for ((r, c) in board.path) add(l.center(r, c))
                            add(Offset(l.left - l.cell * .55f, l.top + (lv.minusRow + .5f) * l.cell))
                        }
                        val segs = pts.size - 1
                        for (k in 0 until segs * 2) {
                            val u = ((k / 2f + t * 3f) % segs); val a = u.toInt().coerceAtMost(segs - 1); val f = u - a
                            val pos = pts[a] + (pts[a + 1] - pts[a]) * f
                            drawCircle(Color(0xFFFFF59D).copy(alpha = glow.value), l.cell * .07f, pos)
                        }
                    }
                }
                for (r in 0 until board.rows) for (c in 0 until board.cols) {
                    val tile = board.at(r, c)
                    if (tile.kind == Kind.EMPTY) continue
                    val cc = l.center(r, c)
                    @Suppress("UNUSED_EXPRESSION") tick
                    Box(Modifier.offset(((cc.x - l.cell / 2) / dens).dp, ((cc.y - l.cell / 2) / dens).dp).size((l.cell / dens).dp)
                        .clickable { tap(r, c) }.testTag("cell_${r}_$c"))
                }
                if (lv.switch) { @Suppress("UNUSED_EXPRESSION") tick
                    Box(Modifier.testTag(if (board.tiles.first { it.kind == Kind.SWITCH }.closed) "switch_closed" else "switch_open")) }
            }
        }
        if (lit && glow.value > .9f) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("It works!", "Great circuit!", "Super engineer!")[board.stars - 1])
        Stars(board.stars)
        Text("${board.taps} turns (best ${board.minTaps})", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next circuit", p.secondary, Modifier.fillMaxWidth(), emoji = "💡", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Circuits", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a battery, a wire loop and a glowing bulb with flowing electrons. */
@Composable
fun LogoCircuit(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 60f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "t")
    Canvas(modifier.size(170.dp, 120.dp)) {
        val l = Layout(size.width, size.height, 2, 2)
        battery(l, 0, 1, true)
        wires(Dir.W or Dir.E, l.center(0, 0), l.cell, true); wires(Dir.W or Dir.S, l.center(0, 1), l.cell, true)
        wires(Dir.N or Dir.W, l.center(1, 1), l.cell, true)
        drawCircle(Color(0xFF263238), l.cell * .36f, l.center(1, 0)); wires(Dir.W or Dir.E, l.center(1, 0), l.cell, true); bulb(l.center(1, 0), l.cell, true, t)
    }
}
