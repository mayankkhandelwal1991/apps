package com.mayank.animalrescuepuzzle

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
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
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

const val DAILY = -1
private val Grass = Color(0xFF5CC85C)
private val Road = Color(0xFFF3D9A4)
private val Gold = Color(0xFFFFCF4D)

@Composable
fun RescueGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf(if (daily) DAILY else null) }
    when (val lv = playing) {
        null -> LevelSelect(Levels.COUNT, onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> key(lv) { Meadow(lv, onLevels = { if (lv == DAILY) exit() else playing = null }, onNext = { playing = it }) }
    }
}

@Composable
private fun Meadow(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val scope = rememberCoroutineScope()
    val today = remember { System.currentTimeMillis() / 86_400_000L }
    val level = remember { if (levelNo == DAILY) Levels.daily(today) else Levels.level(levelNo) }
    var round by remember { mutableIntStateOf(0) }
    val puzzle = remember(round) { Puzzle(level) }
    val spins = remember(round) { mutableStateListOf<Int>().apply { addAll(level.turns.toList()) } }  // counts up, so tiles always turn clockwise
    var taps by remember(round) { mutableIntStateOf(0) }
    var lit by remember(round) { mutableStateOf(puzzle.reach().first.toSet()) }
    var hint by remember(round) { mutableStateOf<Int?>(null) }
    var walking by remember(round) { mutableStateOf(false) }
    val walk = remember(round) { Animatable(0f) }
    var route by remember(round) { mutableStateOf<List<Int>>(emptyList()) }
    var home by remember(round) { mutableStateOf(false) }
    var won by remember(round) { mutableStateOf(false) }
    var stars by remember(round) { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    BackHandler { if (!won) paused = true }

    fun tap(i: Int) {
        if (walking || won || level.solved[i] == 0) return
        puzzle.tap(i); spins[i] = spins[i] + 1; taps = puzzle.taps; hint = null
        kit.sound.play("tap", 0.95f + (i % 5) * 0.03f)
        val (reach, done) = puzzle.reach()
        if (reach.size > lit.size) kit.sound.play("hint", 1f + reach.size * .02f)
        lit = reach.toSet()
        if (done) {
            walking = true
            scope.launch {
                kit.sound.play("complete"); delay(350)
                route = puzzle.route()
                walk.snapTo(0f); walk.animateTo(1f, tween(450 * (route.size + 1), easing = LinearEasing))
                home = true; kit.sound.play("win"); delay(1200)
                stars = Levels.stars(puzzle.taps, Puzzle(level).minTaps)
                if (levelNo == DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(levelNo, stars)
                won = true
            }
        }
    }

    fun askHint() {
        kit.sound.play("hint")
        hint = level.path.firstOrNull { i ->
            val straight = level.solved[i] == (Dir.N or Dir.S) || level.solved[i] == (Dir.E or Dir.W)
            if (straight) puzzle.turns[i] % 2 != 0 else puzzle.turns[i] != 0
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("⏸️", p.primary, size = 50.dp, tag = "btn_pause") { kit.sound.play("click"); paused = true }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (levelNo == DAILY) "Daily rescue" else "Level $levelNo", style = Kid.copy(color = Color.White, fontSize = 22.sp))
                    Text("Bring the ${Animals.names[level.animal].lowercase()} home!", style = Kid.copy(color = Color.White.copy(alpha = .92f), fontSize = 15.sp))
                }
                Box(Modifier.clip(RoundedCornerShape(18.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("Turns $taps", style = Kid.copy(fontSize = 17.sp, color = p.primary), modifier = Modifier.testTag("taps"))
                }
            }
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val cell = minOf(maxWidth / (level.w + 1.3f), maxHeight / (level.h + 0.4f), 96.dp)
                val side = cell * 0.65f
                Box(Modifier.size(cell * level.w + side * 2, cell * level.h)) {
                    // the meadow
                    Box(Modifier.offset(side, 0.dp).size(cell * level.w, cell * level.h).shadow(10.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp)).background(Grass.darker(0.12f)))
                    for (i in 0 until level.w * level.h) key(i) {
                        Tile(level.solved[i], spins[i], i in lit, hint == i, cell,
                            Modifier.offset(side + cell * (i % level.w), cell * (i / level.w)).testTag("tile_$i")) { tap(i) }
                    }
                    // road stubs to the animal and the house
                    Canvas(Modifier.fillMaxSize()) {
                        val c = cell.toPx(); val s = side.toPx()
                        drawRect(if (level.startRow * level.w in lit) Gold else Road, Offset(s * .45f, level.startRow * c + c * .38f), Size(s * .6f, c * .24f))
                        drawRect(if (home || walking) Gold else Road, Offset(s + level.w * c - 2f, level.goalRow * c + c * .38f), Size(s * .6f, c * .24f))
                    }
                    // home
                    House(level.animal, home, Modifier.offset(side + cell * level.w + side * .05f, cell * level.goalRow - cell * .1f).size(side * .95f, cell * 1.2f))
                    // the animal: waits by the road, then walks it
                    val inf = rememberInfiniteTransition(label = "a")
                    val bob by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "bob")
                    val pos = if (walking && route.isNotEmpty()) walkPos(route, level, walk.value, cell, side) else Pair(side * .45f, cell * level.startRow + cell * .5f)
                    Canvas(Modifier.offset(pos.first - side * .45f, pos.second - side * .5f - (if (walking) 6.dp * bob else 2.dp * bob)).size(side * .9f)
                        .graphicsLayer { alpha = if (home) 0f else 1f }) {
                        drawAnimal(level.animal, center, size.minDimension * .44f, happy = walking)
                    }
                }
            }
            Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                RoundButton("🔄", p.primary, label = "Restart", tag = "btn_restart") { kit.sound.play("click"); round++ }
                RoundButton("💡", p.accent.darker(0.1f), label = "Hint", tag = "btn_hint") { askHint() }
            }
        }
        if (won) Confetti(listOf(Gold, Color(0xFFFF8FB1), Color(0xFF7FD8FF), Color.White, Color(0xFF8BE37A)))
    }

    if (paused) PopupPanel({ paused = false }) {
        Title("Paused")
        BigButton("Resume", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "pause_resume") { paused = false }
        BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.accent.darker(0.15f), Modifier.fillMaxWidth(), emoji = "🏠", height = 52.dp, fontSize = 19, tag = "pause_levels") { paused = false; onLevels() }
    }
    if (won) {
        LaunchedEffect(Unit) { repeat(stars) { delay(380); kit.sound.play("star", 1f + it * .12f) } }
        PopupPanel({}, dismissible = false) {
            Canvas(Modifier.size(80.dp)) { drawAnimal(level.animal, center, size.minDimension * .42f, happy = true) }
            Title("${Animals.names[level.animal]} is home!")
            Stars(stars)
            Text("$taps turns", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)))
            if (levelNo != DAILY && levelNo < Levels.COUNT) BigButton("Next", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 58.dp, fontSize = 22, tag = "win_next") {
                kit.ads.levelBreak(kit.activity) { onNext(levelNo + 1) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("Replay", p.primary, Modifier.weight(1f), height = 52.dp, fontSize = 18, tag = "win_replay") { round++ }
                BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.accent.darker(0.15f), Modifier.weight(1f), height = 52.dp, fontSize = 18, tag = "win_levels") {
                    kit.ads.levelBreak(kit.activity) { onLevels() }
                }
            }
        }
    }
}

/** Position along the walk: from beside the meadow, through every tile centre on the route, to the house. */
private fun walkPos(route: List<Int>, l: Level, t: Float, cell: Dp, side: Dp): Pair<Dp, Dp> {
    val pts = ArrayList<Pair<Dp, Dp>>()
    pts += side * .45f to cell * l.startRow + cell * .5f
    for (i in route) pts += side + cell * (i % l.w) + cell * .5f to cell * (i / l.w) + cell * .5f
    pts += side + cell * l.w + side * .5f to cell * l.goalRow + cell * .5f
    val f = t * (pts.size - 1); val k = f.toInt().coerceAtMost(pts.size - 2); val u = f - k
    val (a, b) = pts[k] to pts[k + 1]
    return (a.first + (b.first - a.first) * u) to (a.second + (b.second - a.second) * u)
}

/** A meadow tile: turns with a springy quarter-turn; joined road glows gold with paw prints. */
@Composable
private fun Tile(mask: Int, spins: Int, lit: Boolean, hint: Boolean, cell: Dp, modifier: Modifier, onTap: () -> Unit) {
    val angle = remember { Animatable(spins * 90f) }
    LaunchedEffect(spins) { angle.animateTo(spins * 90f, spring(0.5f, 500f)) }
    val press = remember { Animatable(1f) }
    LaunchedEffect(spins) { if (spins > 0) { press.snapTo(.9f); press.animateTo(1f, spring(.4f, 600f)) } }
    val inf = rememberInfiniteTransition(label = "h")
    val glow by inf.animateFloat(.3f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "glow")
    Box(modifier.size(cell).padding(2.dp).graphicsLayer { scaleX = press.value; scaleY = press.value }
        .clip(RoundedCornerShape(12.dp)).clickable(enabled = mask != 0, onClick = onTap)) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            drawRoundRect(Brush.verticalGradient(listOf(Grass.lighter(0.12f), Grass)), cornerRadius = CornerRadius(s * .12f))
            for (k in 0 until 5) { val x = s * (.15f + (k * 37 % 70) / 100f); val y = s * (.2f + (k * 53 % 60) / 100f)
                drawLine(Grass.darker(0.18f), Offset(x, y), Offset(x + s * .03f, y - s * .07f), s * .02f, StrokeCap.Round) }
            if (mask == 0) {
                for ((k, f) in listOf(.3f to .35f, .68f to .6f, .4f to .74f).withIndex()) {
                    val c = Offset(s * f.first, s * f.second); val r = s * .06f
                    for ((ox, oy) in listOf(-1f to 0f, 1f to 0f, 0f to -1f, 0f to 1f)) drawCircle(listOf(Color.White, Color(0xFFFF8FB1), Color(0xFFFFD84D))[k], r, c + Offset(ox * r, oy * r))
                    drawCircle(Color(0xFFFFB300), r * .7f, c)
                }
            } else rotate(angle.value) {
                val c = center; val hw = s * .17f; val col = if (lit) Gold else Road
                val edge = if (lit) Gold.darker(0.2f) else Road.darker(0.15f)
                for (d in Dir.all) if (mask and d != 0) {
                    val end = c + Offset(Dir.dc(d) * s * .5f, Dir.dr(d) * s * .5f)
                    drawLine(edge, c, end, hw * 2.3f)
                }
                drawCircle(edge, hw * 1.15f, c)
                for (d in Dir.all) if (mask and d != 0) drawLine(col, c, c + Offset(Dir.dc(d) * s * .5f, Dir.dr(d) * s * .5f), hw * 2f)
                drawCircle(col, hw, c)
                if (lit) for (d in Dir.all) if (mask and d != 0) drawPaw(c + Offset(Dir.dc(d) * s * .28f, Dir.dr(d) * s * .28f), s * .06f)
            }
            if (hint) drawRoundRect(Color.White.copy(alpha = glow), cornerRadius = CornerRadius(s * .12f), style = Stroke(s * .08f))
        }
    }
}

private fun DrawScope.drawPaw(c: Offset, r: Float) {
    val col = Color(0xFFB07A4F).copy(alpha = .55f)
    drawOval(col, c + Offset(-r * .9f, -r * .4f), Size(r * 1.8f, r * 1.5f))
    for (dx in listOf(-1.1f, -.4f, .4f, 1.1f)) drawCircle(col, r * .38f, c + Offset(dx * r, -r * (if (kotlin.math.abs(dx) > 1f) .75f else 1.15f)))
}

/** The family home; when the baby arrives a parent peeks out and hearts float up. */
@Composable
private fun House(animal: Int, home: Boolean, modifier: Modifier) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(home) { if (home) pop.animateTo(1f, spring(.35f, 260f)) }
    val inf = rememberInfiniteTransition(label = "hearts")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "t")
    Canvas(modifier) {
        val w = size.width; val h = size.height; val s = minOf(w, h * .8f)
        val base = Offset(w / 2, h * .62f)
        drawRect(Color(0xFFFFB86B), base + Offset(-s * .42f, -s * .1f), Size(s * .84f, s * .5f))
        val roof = Path().apply { moveTo(base.x - s * .52f, base.y - s * .08f); lineTo(base.x, base.y - s * .55f); lineTo(base.x + s * .52f, base.y - s * .08f); close() }
        drawPath(roof, Color(0xFFE8505B))
        drawRoundRect(Color(0xFF8B5A3C), base + Offset(-s * .14f, s * .08f), Size(s * .28f, s * .32f), CornerRadius(s * .12f))
        drawCircle(Color(0xFFFFF3B0), s * .08f, base + Offset(0f, -s * .2f))
        if (pop.value > 0f) {
            drawAnimal(animal, base + Offset(0f, -s * (.2f + .55f * pop.value)), s * .3f * pop.value + 1f, happy = true)
            for (k in 0 until 3) {
                val f = (t + k / 3f) % 1f
                drawHeart(base + Offset(sin((f + k) * 6f) * s * .3f, -s * (.6f + f * .9f)), s * .1f, Color(0xFFFF4D6D).copy(alpha = 1f - f))
            }
        }
    }
}

private fun DrawScope.drawHeart(c: Offset, r: Float, col: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y + r * .8f)
        cubicTo(c.x - r * 1.3f, c.y - r * .1f, c.x - r * .6f, c.y - r * 1.1f, c.x, c.y - r * .4f)
        cubicTo(c.x + r * .6f, c.y - r * 1.1f, c.x + r * 1.3f, c.y - r * .1f, c.x, c.y + r * .8f)
    }
    drawPath(p, col)
}

/** Six original baby animals: puppy, kitten, bunny, duckling, piglet, lamb. */
fun DrawScope.drawAnimal(kind: Int, c: Offset, r: Float, happy: Boolean) {
    val ink = Color(0xFF2B2140)
    val (head, ear, muzzle) = when (kind) {
        0 -> Triple(Color(0xFFB07A4F), Color(0xFF7A4E2D), Color(0xFFF5E1C8))
        1 -> Triple(Color(0xFFFFA64D), Color(0xFFFF8A1F), Color(0xFFFFF0DC))
        2 -> Triple(Color(0xFFF4F1F6), Color(0xFFFFB3C7), Color.White)
        3 -> Triple(Color(0xFFFFE45C), Color(0xFFFFD02E), Color(0xFFFF9A1F))
        4 -> Triple(Color(0xFFFFB3C7), Color(0xFFFF8FB1), Color(0xFFFF8FB1))
        else -> Triple(Color(0xFFFFFFFF), Color(0xFF6D5A55), Color(0xFFF2E6E0))
    }
    when (kind) {   // ears behind the head
        0 -> for (dx in listOf(-1f, 1f)) drawOval(ear, c + Offset(dx * r * .85f - r * .28f, -r * .55f), Size(r * .56f, r * 1.05f))
        1 -> for (dx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(c.x + dx * r * .85f, c.y - r * .2f); lineTo(c.x + dx * r * .7f, c.y - r * 1.1f); lineTo(c.x + dx * r * .2f, c.y - r * .75f); close() }, ear)
        2 -> for (dx in listOf(-.35f, .35f)) { drawOval(head, c + Offset(dx * r - r * .2f, -r * 1.75f), Size(r * .4f, r * 1.2f)); drawOval(ear, c + Offset(dx * r - r * .1f, -r * 1.6f), Size(r * .2f, r * .9f)) }
        4 -> for (dx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(c.x + dx * r * .9f, c.y - r * .3f); lineTo(c.x + dx * r * .85f, c.y - r * 1.0f); lineTo(c.x + dx * r * .35f, c.y - r * .8f); close() }, ear)
        5 -> { for (dx in listOf(-1f, 1f)) drawOval(ear, c + Offset(dx * r * 1.0f - r * .3f, -r * .25f), Size(r * .6f, r * .3f))
            for (k in 0 until 7) drawCircle(Color(0xFFF2EBE6), r * .32f, c + Offset((k - 3) * r * .28f, -r * (.82f - kotlin.math.abs(k - 3) * .05f))) }
        else -> {}
    }
    drawCircle(Brush.radialGradient(listOf(head.lighter(0.25f), head), c - Offset(r * .3f, r * .3f), r * 1.4f), r, c)
    if (kind == 3) drawPath(Path().apply { moveTo(c.x - r * .1f, c.y - r * .95f); lineTo(c.x, c.y - r * 1.35f); lineTo(c.x + r * .12f, c.y - r * .92f); close() }, head)
    // muzzle / beak / snout
    when (kind) {
        3 -> drawOval(muzzle, c + Offset(-r * .32f, r * .05f), Size(r * .64f, r * .3f))
        4 -> { drawOval(muzzle, c + Offset(-r * .32f, r * .05f), Size(r * .64f, r * .45f)); for (dx in listOf(-.12f, .12f)) drawCircle(ink.copy(alpha = .6f), r * .06f, c + Offset(dx * r, r * .27f)) }
        else -> drawOval(muzzle, c + Offset(-r * .4f, r * .05f), Size(r * .8f, r * .62f))
    }
    if (kind != 3 && kind != 4) {
        drawOval(if (kind == 2) Color(0xFFFF8FB1) else ink, c + Offset(-r * .12f, r * .12f), Size(r * .24f, r * .16f))
        drawArc(ink, 10f, 160f, false, c + Offset(-r * .2f, r * .18f), Size(r * .4f, r * .26f), style = Stroke(r * .06f, cap = StrokeCap.Round))
    }
    for (dx in listOf(-.38f, .38f)) {
        val e = c + Offset(dx * r, -r * .2f)
        if (happy) drawArc(ink, 200f, 140f, false, e - Offset(r * .14f, r * .06f), Size(r * .28f, r * .2f), style = Stroke(r * .08f, cap = StrokeCap.Round))
        else { drawCircle(ink, r * .13f, e); drawCircle(Color.White, r * .05f, e + Offset(-r * .04f, -r * .05f)) }
    }
    for (dx in listOf(-.66f, .66f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .4f), r * .13f, c + Offset(dx * r, r * .15f))
}

/** Drawn logo for splash and menu: a puppy peeking with a heart. */
@Composable
fun LogoAnimals(modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "logo")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "b")
    Canvas(modifier) {
        val r = size.minDimension * .3f
        drawAnimal(2, Offset(size.width * .3f, size.height * .62f), r * .7f, happy = true)
        drawAnimal(0, Offset(size.width * .58f, size.height * .55f - b * r * .1f), r, happy = false)
        drawHeart(Offset(size.width * .84f, size.height * .3f - b * r * .15f), r * .35f, Color(0xFFFF4D6D))
    }
}
