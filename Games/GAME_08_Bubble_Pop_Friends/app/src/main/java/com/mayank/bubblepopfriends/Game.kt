package com.mayank.bubblepopfriends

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

const val DAILY = -1
val BubbleColors = listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFFA259FF), Color(0xFFFF8A3D))

@Composable
fun BubbleGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf(if (daily) DAILY else null) }
    when (val lv = playing) {
        null -> LevelSelect(Levels.COUNT, onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> key(lv) { Shooter(lv, onLevels = { if (lv == DAILY) exit() else playing = null }, onNext = { playing = it }) }
    }
}

/** Something animating after a shot: a pop, a falling bubble, or a freed chick flying away. */
private class Fx(val id: Int, val kind: Int, val at: Pt, val bubble: Bubble, val delayMs: Int)   // kind 0 pop, 1 fall, 2 chick flies off

@Composable
private fun Shooter(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val scope = rememberCoroutineScope()
    val today = remember { System.currentTimeMillis() / 86_400_000L }
    val level = remember { if (levelNo == DAILY) Levels.daily(today) else Levels.level(levelNo) }
    var round by remember { mutableIntStateOf(0) }
    val game = remember(round) { Game(level, round) }
    var tick by remember { mutableIntStateOf(0) }                // bump to redraw after the game object changes
    var aim by remember(round) { mutableStateOf<Float?>(null) }
    var flying by remember(round) { mutableStateOf<Pair<List<Pt>, Bubble>?>(null) }
    val flyT = remember { Animatable(0f) }
    val fx = remember(round) { mutableStateListOf<Fx>() }
    var fxId by remember { mutableIntStateOf(0) }
    var busy by remember(round) { mutableStateOf(false) }
    var won by remember(round) { mutableStateOf(false) }
    var lost by remember(round) { mutableStateOf(false) }
    var stars by remember(round) { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var cheer by remember(round) { mutableStateOf<String?>(null) }
    BackHandler { if (!won && !lost) paused = true }

    fun shoot(angle: Float) {
        if (busy || won || lost) return
        busy = true; aim = null
        val ball = game.current
        val prev = game.grid
        val s = game.shoot(angle)
        kit.sound.play("tap")
        scope.launch {
            // fly along the path
            val len = s.path.zipWithNext().sumOf { (a, b) -> hypot(b.x - a.x, b.y - a.y).toDouble() }.toFloat()
            flying = s.path to ball
            flyT.snapTo(0f); flyT.animateTo(1f, tween((len * 38).toInt().coerceIn(180, 900), easing = LinearEasing))
            flying = null
            kit.sound.play("drop", 1.2f)
            // pops and drops
            val before = s.popped + s.dropped
            if (s.popped.isNotEmpty()) {
                kit.sound.play("pop", 1f + minOf(s.popped.size, 10) * .03f)
                s.popped.forEachIndexed { k, i ->
                    val (r, c) = Geo.rc(i); val b = prev.cells[i] ?: ball
                    fx += Fx(fxId++, 0, Geo.center(r, c), b, k * 35)
                    if (b.friend) fx += Fx(fxId++, 2, Geo.center(r, c), b, k * 35)
                }
                s.dropped.forEachIndexed { k, i ->
                    val (r, c) = Geo.rc(i); val b = prev.cells[i] ?: return@forEachIndexed
                    fx += Fx(fxId++, if (b.friend) 2 else 1, Geo.center(r, c), b, 120 + k * 15)
                }
                if (s.dropped.size >= 3) { kit.sound.play("complete", 1.1f); cheer = listOf("Whoosh!", "Wow!", "Super!")[s.dropped.size % 3] }
            } else kit.sound.buzz(20)
            tick++
            if (s.freed > 0) { kit.sound.play("star", 1.2f); cheer = if (s.freed > 1) "Yay! ${s.freed} friends!" else "Yay! Free!" }
            if (before.isNotEmpty()) delay(450)
            if (game.won) {
                stars = Levels.stars(game.shotsLeft, level.shots)
                if (levelNo == DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(levelNo, stars)
                delay(500); won = true; kit.sound.play("win")
            } else if (game.shotsLeft == 0) { delay(300); lost = true; kit.sound.play("error", .8f) }
            busy = false
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("⏸️", p.primary, size = 50.dp, tag = "btn_pause") { kit.sound.play("click"); paused = true }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (levelNo == DAILY) "Daily bubbles" else "Level $levelNo", style = Kid.copy(color = Color.White, fontSize = 22.sp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.size(26.dp)) { drawChick(center, size.minDimension * .45f, 0f) }
                        Text(" ${game.grid.friends.also { tick }} to free", style = Kid.copy(color = Color.White, fontSize = 16.sp), modifier = Modifier.testTag("friends"))
                    }
                }
                Column(Modifier.size(64.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(if (game.shotsLeft <= 3) Color(0xFFFF4D6D) else Color.White),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("${game.shotsLeft.also { tick }}", style = Kid.copy(fontSize = 24.sp, color = if (game.shotsLeft <= 3) Color.White else p.primary), modifier = Modifier.testTag("shots"))
                    Text("shots", style = Kid.copy(fontSize = 11.sp, color = if (game.shotsLeft <= 3) Color.White else Color(0xFF8E8AA0)))
                }
            }
            Spacer(Modifier.height(8.dp))
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val unitW = minOf(maxWidth / Geo.COLS, maxHeight / Geo.HEIGHT)
                Box(Modifier.size(unitW * Geo.COLS, unitW * Geo.HEIGHT).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = .18f)).testTag("board")
                    .pointerInput(round) {
                        val u = size.width / Geo.COLS.toFloat()
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            if (busy || won || lost) return@awaitEachGesture
                            aim = Geo.angleTo(down.position.x / u, down.position.y / u)
                            while (true) {
                                val e = awaitPointerEvent(); val ch = e.changes.firstOrNull() ?: break
                                if (!ch.pressed) { aim?.let { shoot(it) }; break }
                                aim = Geo.angleTo(ch.position.x / u, ch.position.y / u); ch.consume()
                            }
                        }
                    }) {
                    val inf = rememberInfiniteTransition(label = "b")
                    val bob by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "bob")
                    Canvas(Modifier.fillMaxSize()) {
                        tick
                        val u = size.width / Geo.COLS
                        // ceiling
                        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = .35f), Color.Transparent), 0f, u * .4f), size = size.copy(height = u * .4f))
                        // aim guide: dotted, through the wall bounces
                        aim?.let { a ->
                            val path = game.grid.trace(a).first
                            var carry = 0f
                            for ((s, e) in path.zipWithNext()) {
                                val len = hypot(e.x - s.x, e.y - s.y); var t = carry
                                while (t < len) { val k = t / len; drawCircle(Color.White.copy(alpha = .85f), u * .07f, Offset((s.x + (e.x - s.x) * k) * u, (s.y + (e.y - s.y) * k) * u)); t += .45f }
                                carry = t - len
                            }
                        }
                        // bubbles on the grid
                        for (i in game.grid.cells.indices) {
                            val b = game.grid.cells[i] ?: continue
                            val (r, c) = Geo.rc(i); val pt = Geo.center(r, c)
                            drawBubble(b, Offset(pt.x * u, pt.y * u + if (b.friend) (bob - .5f) * u * .04f else 0f), u * .48f, bob)
                        }
                        // launcher frog + loaded bubble
                        drawFrog(Offset(Geo.LX * u, (Geo.LY + .25f) * u), u * .95f, aim ?: (-PI / 2).toFloat())
                        if (flying == null && !won && !lost) drawBubble(game.current, Offset(Geo.LX * u, (Geo.LY - .2f) * u), u * .48f, 0f)
                        flying?.let { (path, ball) -> val pt = along(path, flyT.value); drawBubble(ball, Offset(pt.x * u, pt.y * u), u * .48f, 0f) }
                    }
                    for (f in fx) key(f.id) { FxView(f, unitW.value) { fx.remove(f) } }
                    cheer?.let { t -> key(t, tick) { Cheer(t) { cheer = null } } }
                }
            }
            // next bubble + swap
            Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Next", style = Kid.copy(color = Color.White, fontSize = 18.sp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(58.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(Color.White.copy(alpha = .9f))
                    .clickable(enabled = !busy) { kit.sound.play("click"); game.swap(); tick++ }.testTag("btn_swap"), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(44.dp)) { tick; drawBubble(game.upcoming, center, size.minDimension * .46f, 0f) }
                }
                Spacer(Modifier.width(10.dp))
                Text("⇄ tap to swap", style = Kid.copy(color = Color.White.copy(alpha = .85f), fontSize = 15.sp))
            }
        }
        if (won) Confetti(BubbleColors)
    }

    if (paused) PopupPanel({ paused = false }) {
        Title("Paused")
        BigButton("Resume", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "pause_resume") { paused = false }
        BigButton("Restart", p.primary, Modifier.fillMaxWidth(), emoji = "🔄", height = 52.dp, fontSize = 19, tag = "pause_restart") { paused = false; round++ }
        BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.accent.darker(0.15f), Modifier.fillMaxWidth(), emoji = "🏠", height = 52.dp, fontSize = 19, tag = "pause_levels") { paused = false; onLevels() }
    }
    if (lost) PopupPanel({}, dismissible = false) {
        Title("Out of bubbles!")
        Text("${game.grid.friends} friends still waiting. Try again?", style = Kid.copy(fontSize = 17.sp, color = Color(0xFF6B6580)))
        BigButton("Try again", p.secondary, Modifier.fillMaxWidth(), emoji = "🔄", height = 56.dp, fontSize = 21, tag = "lose_retry") { round++ }
        if (kit.ads.rewardedReady) BigButton("+5 bubbles (watch a video)", p.accent.darker(0.1f), Modifier.fillMaxWidth(), height = 52.dp, fontSize = 16, tag = "lose_more") {
            kit.ads.showRewarded(kit.activity, onReward = { game.shotsLeft += 5; lost = false; tick++ }, onUnavailable = {})
        }
        BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🏠", height = 50.dp, fontSize = 18, tag = "lose_levels") { onLevels() }
    }
    if (won) {
        LaunchedEffect(Unit) { repeat(stars) { delay(380); kit.sound.play("star", 1f + it * .12f) } }
        PopupPanel({}, dismissible = false) {
            Canvas(Modifier.size(70.dp)) { drawChick(center, size.minDimension * .4f, 1f) }
            Title(when (stars) { 3 -> "All friends free!"; 2 -> "Great popping!"; else -> "You did it!" })
            Stars(stars)
            Text("${game.shotsLeft} bubbles left", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)))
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

private fun along(path: List<Pt>, t: Float): Pt {
    val segs = path.zipWithNext(); val total = segs.sumOf { (a, b) -> hypot(b.x - a.x, b.y - a.y).toDouble() }.toFloat()
    var d = t * total
    for ((a, b) in segs) { val l = hypot(b.x - a.x, b.y - a.y); if (d <= l && l > 0f) return Pt(a.x + (b.x - a.x) * d / l, a.y + (b.y - a.y) * d / l); d -= l }
    return path.last()
}

/** Glossy bubble; a friend bubble has a chick inside. */
fun DrawScope.drawBubble(b: Bubble, c: Offset, r: Float, phase: Float) {
    val col = BubbleColors[b.color]
    drawCircle(Brush.radialGradient(listOf(col.lighter(0.45f), col, col.darker(0.2f)), c - Offset(r * .35f, r * .4f), r * 1.5f), r, c)
    if (b.friend) {
        drawCircle(Color.White.copy(alpha = .6f), r * .86f, c)
        drawChick(c + Offset(0f, r * .1f), r * .66f, phase)
    }
    drawCircle(Color.White.copy(alpha = .35f), r * .92f, c, style = Stroke(r * .06f))
    drawOval(Color.White.copy(alpha = .75f), c + Offset(-r * .62f, -r * .66f), androidx.compose.ui.geometry.Size(r * .42f, r * .3f))
}

/** Original chick character; [flap] 0..1 lifts the little wings. */
fun DrawScope.drawChick(c: Offset, r: Float, flap: Float) {
    val y = Color(0xFFFFE45C)
    for (dx in listOf(-1f, 1f)) drawOval(Color(0xFFFFD02E), c + Offset(dx * r * .78f - r * .25f, -r * .1f - flap * r * .3f), androidx.compose.ui.geometry.Size(r * .5f, r * .62f))
    drawCircle(y, r, c)
    val tuft = androidx.compose.ui.graphics.Path().apply { moveTo(c.x - r * .12f, c.y - r * .9f); lineTo(c.x, c.y - r * 1.32f); lineTo(c.x + r * .14f, c.y - r * .9f); close() }
    drawPath(tuft, y)
    for (dx in listOf(-.36f, .36f)) { drawCircle(Color(0xFF2B2140), r * .13f, c + Offset(dx * r, -r * .12f)); drawCircle(Color.White, r * .05f, c + Offset(dx * r - r * .04f, -r * .17f)) }
    val beak = androidx.compose.ui.graphics.Path().apply { moveTo(c.x - r * .17f, c.y + r * .08f); lineTo(c.x + r * .17f, c.y + r * .08f); lineTo(c.x, c.y + r * .36f); close() }
    drawPath(beak, Color(0xFFFF8A00))
    for (dx in listOf(-.6f, .6f)) drawCircle(Color(0xFFFF8FA3).copy(alpha = .6f), r * .13f, c + Offset(dx * r, r * .15f))
}

/** Ribbit the frog, the launcher (original). Eyes follow the aim. */
fun DrawScope.drawFrog(c: Offset, s: Float, aim: Float) {
    val g = Color(0xFF4CD964)
    drawOval(Brush.verticalGradient(listOf(g.lighter(0.2f), g.darker(0.1f)), c.y - s * .6f, c.y + s * .6f), c - Offset(s, s * .6f), androidx.compose.ui.geometry.Size(s * 2, s * 1.2f))
    val lx = cos(aim) * s * .07f; val ly = sin(aim) * s * .07f
    for (dx in listOf(-.5f, .5f)) {
        val e = c + Offset(dx * s, -s * .62f)
        drawCircle(g, s * .3f, e); drawCircle(Color.White, s * .21f, e); drawCircle(Color(0xFF2B2140), s * .1f, e + Offset(lx, ly))
    }
    drawArc(Color(0xFF1E7A3A), 20f, 140f, false, c + Offset(-s * .45f, -s * .1f), androidx.compose.ui.geometry.Size(s * .9f, s * .55f), style = Stroke(s * .07f))
    for (dx in listOf(-.72f, .72f)) drawCircle(Color(0xFFFF8FA3).copy(alpha = .55f), s * .12f, c + Offset(dx * s, s * .08f))
}

@Composable
private fun FxView(f: Fx, unitDp: Float, done: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(f.delayMs.toLong()); t.animateTo(1f, tween(when (f.kind) { 0 -> 380; 1 -> 750; else -> 1400 }, easing = LinearEasing)); done() }
    Canvas(Modifier.fillMaxSize()) {
        val u = size.width / Geo.COLS; val v = t.value
        val c = Offset(f.at.x * u, f.at.y * u)
        if (f.kind == 1) {          // fall away and fade
            drawBubble(f.bubble.copy(friend = false), c + Offset(0f, v * v * u * 7f), u * .48f, 0f)
        } else if (f.kind == 2) {   // chick flies up, flapping
            val flap = (v * 10f) % 1f
            drawChick(c + Offset(sin(v * 12f) * u * .35f, -v * u * 6f), u * (.3f + .15f * minOf(1f, v * 3f)), if (flap > .5f) 1f else 0f)
        } else {                    // pop: ring + droplets
            val col = BubbleColors[f.bubble.color]
            drawCircle(col.copy(alpha = 1f - v), u * (.48f + v * .5f), c, style = Stroke(u * .08f * (1f - v)))
            for (k in 0 until 6) { val a = k * PI / 3 + f.id; val d = u * (.3f + v * .7f)
                drawCircle(col.copy(alpha = 1f - v), u * .08f * (1f - v), c + Offset((d * cos(a)).toFloat(), (d * sin(a)).toFloat())) }
        }
    }
}

@Composable
private fun Cheer(text: String, done: () -> Unit) {
    val s = remember { Animatable(.3f) }; val a = remember { Animatable(1f) }
    LaunchedEffect(Unit) { s.animateTo(1.1f, spring(.4f, 300f)); delay(600); a.animateTo(0f, tween(250)); done() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = Kid.copy(fontSize = 40.sp, color = Color.White, shadow = androidx.compose.ui.graphics.Shadow(Color(0xFF3A7BFF), Offset(3f, 4f), 8f)),
            modifier = Modifier.graphicsLayer { scaleX = s.value; scaleY = s.value; alpha = a.value; rotationZ = -5f })
    }
}

/** Drawn logo for splash and menu. */
@Composable
fun LogoBubbles(modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "logo")
    val f by t.animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "f")
    Canvas(modifier) {
        val r = size.minDimension * .2f
        drawBubble(Bubble(0), Offset(size.width * .3f, size.height * .38f), r, 0f)
        drawBubble(Bubble(1), Offset(size.width * .7f, size.height * .38f), r, 0f)
        drawBubble(Bubble(2, friend = true), Offset(size.width * .5f, size.height * .66f), r * 1.15f, f)
    }
}
