package com.mayank.sweetcandysort

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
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
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val Ink = Color(0xFF3B1F4A)
val CandyColors = listOf(Color(0xFFFF5C8A), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val RainbowCols = listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

@Composable
fun CandyGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf<Int?>(if (daily) Levels.DAILY else null) }
    when (val lv = playing) {
        null -> LevelSelect(Levels.COUNT, onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> key(lv) { Factory(lv, onLevels = { if (daily) exit() else playing = null }, onNext = { playing = if (it > Levels.COUNT || daily) null else it }) }
    }
}

private class Flyer(val id: Int, val color: Int, val from: Offset, val jar: Int)

@Composable
private fun Factory(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val belt = remember { Belt(Levels.level(levelNo, today), seed = if (levelNo == Levels.DAILY) today.toInt() else levelNo) }
    var frame by remember { mutableLongStateOf(0L) }
    var time by remember { mutableStateOf(0f) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val drag = remember { mutableStateMapOf<Int, Offset>() }
    val shake = remember { mutableStateMapOf<Int, Int>() }
    val jarBump = remember { mutableStateMapOf<Int, Int>() }
    val flyers = remember { mutableStateListOf<Flyer>() }
    var shown by remember { mutableStateOf(IntArray(belt.filled.size)) }      // what the jars show (after the fly-in)
    var finished by remember { mutableStateOf(false) }
    var missedOnce by remember { mutableStateOf(false) }
    var missTip by remember { mutableIntStateOf(0) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val inf = rememberInfiniteTransition(label = "factory")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "pulse")
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) {
        var last = -1L
        while (!belt.finished) {
            withFrameNanos { now ->
                val dt = if (last < 0) 0f else ((now - last) / 1e9f).coerceAtMost(.05f); last = now
                time += dt
                val e = belt.step(dt)
                if (e.spawned > 0) kit.sound.play("tap", .8f)
                if (e.fellOff > 0) { kit.sound.play("drop", 1.3f); if (!missedOnce) { missedOnce = true; missTip++ } }
                for (id in drag.keys.toList()) if (belt.find(id) == null) drag.remove(id)
                if (selected != null && belt.find(selected!!) == null) selected = null
                frame++
            }
        }
    }
    LaunchedEffect(shown.sum()) {
        if (belt.finished && shown.sum() >= belt.level.perJar * belt.level.jars.size && !finished) {
            val stars = belt.stars
            if (levelNo == Levels.DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(levelNo, stars)
            kotlinx.coroutines.delay(500); kit.sound.play("win"); finished = true
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "factory_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Text(if (levelNo == Levels.DAILY) "Daily treat" else "Level $levelNo", style = Kid.copy(color = Color.White, fontSize = 22.sp), modifier = Modifier.weight(1f))
                val total = belt.level.perJar * belt.level.jars.size
                Box(Modifier.width(120.dp).height(18.dp).clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = .6f))) {
                    Box(Modifier.fillMaxWidth(shown.sum().toFloat() / total).height(18.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFFFFC233)).testTag("progress"))
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
                val density = LocalDensity.current
                val beltY = h * .36f; val bx0 = w * .1f; val bx1 = w * .86f
                val cs = minOf(w * .13f, h * .085f)
                val n = belt.level.jars.size
                val jw = minOf(w / (n + .7f), h * .3f); val jh = jw * 1.2f; val jBottom = h * .97f
                val jarRect = { j: Int -> val cx = w * (j + .5f) / n; Rect(cx - jw / 2, jBottom - jh, cx + jw / 2, jBottom) }
                fun candyPos(c: Candy) = Offset(bx0 + c.x * (bx1 - bx0), beltY - cs * .55f) + (drag[c.id] ?: Offset.Zero) - (if (c.held && drag[c.id] == null) Offset(0f, cs * .35f) else Offset.Zero)

                fun dropOn(id: Int, jar: Int) {
                    val c = belt.find(id) ?: return
                    val from = candyPos(c)
                    when (belt.drop(id, jar)) {
                        Belt.Drop.OK -> {
                            flyers += Flyer(id, c.color, from, jar); kit.sound.play("pop", 1f + shown.sum() * .03f)
                            if (belt.finished) kit.sound.play("complete")
                        }
                        Belt.Drop.WRONG -> { shake[id] = (shake[id] ?: 0) + 1; jarBump[jar] = (jarBump[jar] ?: 0) + 1; kit.sound.play("error", 1.15f); kit.sound.buzz(40) }
                        Belt.Drop.FULL -> { jarBump[jar] = (jarBump[jar] ?: 0) + 1; kit.sound.play("hint") }
                    }
                    drag.remove(id); selected = null
                }

                // ---------------------------------------------------------------- machine, belt, chute (and taps on jars)
                Canvas(Modifier.fillMaxSize().testTag("factory").pointerInput(Unit) {
                    detectTapGestures { o ->
                        val sel = selected ?: return@detectTapGestures
                        val j = (0 until n).firstOrNull { jarRect(it).inflate(12f).contains(o) }
                        if (j != null) dropOn(sel, j) else { belt.release(sel); selected = null }
                    }
                }) {
                    frame
                    drawMachine(Offset(bx0, beltY), cs, time)
                    drawBelt(bx0 - cs * .6f, bx1 + cs * .3f, beltY, cs, time * belt.level.speed * (bx1 - bx0))
                    drawChute(Offset(bx1 + cs * .3f, beltY), cs, h)
                    // tutorial on level 1: dotted path from the first candy to its jar
                    if (levelNo == 1 && shown.sum() == 0) belt.candies.firstOrNull()?.let { c ->
                        val from = candyPos(c); val to = jarRect(belt.jarOf(c.color)).center
                        drawLine(Color.White.copy(alpha = .8f), from + Offset(0f, cs * .6f), to - Offset(0f, jh * .3f), 6f, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(16f, 16f), -time * 60f))
                        drawHand(from + Offset(cs * .3f, cs * .5f + pulse * cs * .2f), cs * .5f)
                    }
                }
                // ---------------------------------------------------------------- jars
                for (j in 0 until n) key(j) {
                    val r = jarRect(j)
                    val wob = remember { Animatable(0f) }
                    LaunchedEffect(jarBump[j]) { if ((jarBump[j] ?: 0) > 0) { repeat(2) { wob.animateTo(1f, tween(70)); wob.animateTo(-1f, tween(140)) }; wob.animateTo(0f, tween(70)) } }
                    val full = shown[j] >= belt.level.perJar
                    val lid = remember { Animatable(0f) }
                    LaunchedEffect(full) { if (full) { kit.sound.play("star"); lid.animateTo(1f, spring(.4f, 300f)) } }
                    Canvas(Modifier.offset { IntOffset(r.left.roundToInt(), r.top.roundToInt() - (jh * .3f).roundToInt()) }
                        .size(with(density) { r.width.toDp() }, with(density) { (r.height + jh * .3f).toDp() })
                        .graphicsLayer { rotationZ = wob.value * 6f }
                        .pointerInput(Unit) { detectTapGestures { selected?.let { dropOn(it, j) } } }
                        .testTag("jar_${belt.level.jars[j]}")) {
                        drawJar(belt.level.jars[j], shown[j], belt.level.perJar, lid.value, jh * .3f, time, pulse * (if (selected != null) 1f else 0f))
                    }
                    Text("${shown[j]}/${belt.level.perJar}", style = Kid.copy(fontSize = 16.sp, color = Ink),
                        modifier = Modifier.offset { IntOffset((r.center.x - 22.dp.toPx()).roundToInt(), (r.bottom - 30.dp.toPx()).roundToInt()) }.width(44.dp)
                            .clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = .85f)).testTag("count_${belt.level.jars[j]}"),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                // ---------------------------------------------------------------- candies on the belt
                frame
                for (c in belt.candies.toList()) key(c.id) {
                    val pos = candyPos(c)
                    val sh = remember { Animatable(0f) }
                    LaunchedEffect(shake[c.id]) { if ((shake[c.id] ?: 0) > 0) { repeat(3) { sh.animateTo(1f, tween(45)); sh.animateTo(-1f, tween(90)) }; sh.animateTo(0f, tween(45)) } }
                    val sel = selected == c.id || drag[c.id] != null
                    val danger = c.x > .78f
                    Canvas(Modifier.offset { IntOffset((pos.x - cs / 2).roundToInt(), (pos.y - cs / 2).roundToInt()) }
                        .size(with(density) { cs.toDp() })
                        .graphicsLayer { translationX = sh.value * 12f; val s = if (sel) 1.25f else 1f + (if (danger) pulse * .08f else 0f); scaleX = s; scaleY = s; rotationZ = sin(time * 5f + c.id) * 6f }
                        .pointerInput(c.id) {
                            detectTapGestures {
                                if (selected == c.id) { belt.release(c.id); selected = null }
                                else { selected?.let { belt.release(it) }; belt.hold(c.id); selected = c.id; kit.sound.play("click", 1.2f) }
                            }
                        }
                        .pointerInput(c.id) {
                            detectDragGestures(
                                onDragStart = { belt.hold(c.id); drag[c.id] = Offset(0f, -cs * .2f); kit.sound.play("click", 1.2f) },
                                onDragEnd = {
                                    val cur = belt.find(c.id)
                                    if (cur != null) {
                                        val at = candyPos(cur)
                                        val j = (0 until n).firstOrNull { jarRect(it).inflate(cs * .4f).contains(at) }
                                        if (j != null) dropOn(c.id, j) else { belt.release(c.id); drag.remove(c.id); if (selected == c.id) selected = null }
                                    }
                                },
                                onDragCancel = { belt.release(c.id); drag.remove(c.id) },
                            ) { ch, d -> ch.consume(); drag[c.id] = (drag[c.id] ?: Offset.Zero) + d }
                        }
                        .testTag(if (c.color == Candies.RAINBOW) "candy_rainbow_${c.id}" else "candy_${c.color}_${c.id}")) {
                        if (sel) drawCircle(Color.White.copy(alpha = .55f), size.minDimension * .6f)
                        drawCandy(c.color, center, size.minDimension * .42f, time)
                    }
                }
                // ---------------------------------------------------------------- candies flying into jars
                for (f in flyers) key(f.id) {
                    val t = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        t.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
                        flyers.remove(f); shown = shown.copyOf().also { it[f.jar]++ }
                    }
                    val to = jarRect(f.jar).let { Offset(it.center.x, it.top + jh * .3f) }
                    val pt = f.from + (to - f.from) * t.value - Offset(0f, sin(t.value * PI.toFloat()) * cs * 1.5f)
                    Canvas(Modifier.offset { IntOffset((pt.x - cs / 2).roundToInt(), (pt.y - cs / 2).roundToInt()) }.size(with(density) { cs.toDp() })) {
                        withTransform({ rotate(t.value * 360f); scale(1f - t.value * .35f, 1f - t.value * .35f) }) { drawCandy(f.color, center, size.minDimension * .42f, time) }
                    }
                }
                if (missTip > 0) key(missTip) {
                    val a = remember { Animatable(0f) }
                    LaunchedEffect(Unit) { a.animateTo(1f, tween(250)); kotlinx.coroutines.delay(2_200); a.animateTo(0f, tween(300)) }
                    Text("Oops! It will come round again.", style = Kid.copy(fontSize = 17.sp, color = Ink),
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp).graphicsLayer { alpha = a.value }
                            .clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }
        }
        if (finished) Confetti(CandyColors)
    }
    if (finished) PopupPanel({}, dismissible = false) {
        Title(listOf("Sweet!", "Yummy sorting!", "Candy champion!")[belt.stars - 1])
        Stars(belt.stars)
        Text(if (belt.slips == 0) "Every candy in the right jar!" else "${belt.slips} little slips", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (levelNo != Levels.DAILY && levelNo < Levels.COUNT)
            BigButton("Next level", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onNext(levelNo + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onNext(levelNo) } }
        BigButton(if (levelNo == Levels.DAILY) "Back" else "All levels", p.primary, Modifier.fillMaxWidth(), emoji = "🍬", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

// ---------------------------------------------------------------- drawings (all original)

/** Each colour has its own shape: swirl, star, wrapped sweet, heart, lollipop; rainbow is a striped ball. */
fun DrawScope.drawCandy(color: Int, c: Offset, r: Float, t: Float) {
    if (color == Candies.RAINBOW) {
        for ((k, col) in RainbowCols.withIndex()) drawArc(col, t * 90f + k * 60f, 60f, true, c - Offset(r, r), Size(r * 2, r * 2))
        drawCircle(Color.White, r * .35f, c); drawCircle(Color.White.copy(alpha = .5f), r * .2f, c + Offset(-r * .45f, -r * .45f)); return
    }
    val col = CandyColors[color]
    when (color) {
        0 -> { drawCircle(col, r, c); for (k in 0 until 3) { val rr = r * (.78f - k * .22f); drawArc(Color.White, 30f + k * 70f, 230f, false, c - Offset(rr, rr), Size(rr * 2, rr * 2), style = Stroke(r * .12f, cap = StrokeCap.Round)) } }
        1 -> { val p = Path(); for (i in 0 until 10) { val rr = if (i % 2 == 0) r * 1.1f else r * .5f; val a = -PI / 2 + i * PI / 5; val x = c.x + (rr * cos(a)).toFloat(); val y = c.y + (rr * sin(a)).toFloat(); if (i == 0) p.moveTo(x, y) else p.lineTo(x, y) }; p.close()
            drawPath(p, col); drawPath(p, col.darker(0.15f), style = Stroke(r * .08f)); drawCircle(Color.White.copy(alpha = .6f), r * .15f, c + Offset(-r * .2f, -r * .2f)) }
        2 -> { for (dx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(c.x + dx * r * .6f, c.y); lineTo(c.x + dx * r * 1.15f, c.y - r * .5f); lineTo(c.x + dx * r * 1.15f, c.y + r * .5f); close() }, col.darker(0.1f))
            drawOval(col, c - Offset(r * .75f, r * .6f), Size(r * 1.5f, r * 1.2f)); drawOval(Color.White.copy(alpha = .45f), c - Offset(r * .45f, r * .4f), Size(r * .45f, r * .25f)) }
        3 -> { val p = Path().apply { moveTo(c.x, c.y + r * .9f); cubicTo(c.x - r * 1.5f, c.y - r * .1f, c.x - r * .7f, c.y - r * 1.2f, c.x, c.y - r * .45f); cubicTo(c.x + r * .7f, c.y - r * 1.2f, c.x + r * 1.5f, c.y - r * .1f, c.x, c.y + r * .9f) }
            drawPath(p, col); drawCircle(Color.White.copy(alpha = .5f), r * .18f, c + Offset(-r * .4f, -r * .35f)) }
        else -> { drawLine(Color(0xFFF5E6D3), c + Offset(0f, r * .3f), c + Offset(0f, r * 1.1f), r * .16f, StrokeCap.Round); drawCircle(col, r * .78f, c - Offset(0f, r * .15f))
            for (k in 0 until 4) drawArc(Color.White.copy(alpha = .8f), k * 90f, 45f, true, c - Offset(r * .78f, r * .93f), Size(r * 1.56f, r * 1.56f)) }
    }
}

private fun DrawScope.drawMachine(at: Offset, cs: Float, t: Float) {
    val body = Rect(at.x - cs * .9f, at.y - cs * 3.1f, at.x + cs * .9f, at.y - cs * 1.4f)
    drawRoundRect(Color(0xFFFF8FB1), body.topLeft, body.size, CornerRadius(cs * .3f))
    drawRoundRect(Color(0xFFFFD6E8), body.topLeft + Offset(cs * .25f, cs * .25f), Size(body.width - cs * .5f, body.height * .55f), CornerRadius(cs * .2f))
    for (k in 0 until 4) drawCircle(CandyColors[(k + (t * 2).toInt()) % 5], cs * .16f, body.topLeft + Offset(cs * (.55f + k * .27f), cs * .7f))
    drawRect(Color(0xFFE0447F), Offset(at.x - cs * .3f, at.y - cs * 1.4f), Size(cs * .6f, cs * .55f))
    drawCircle(Color(0xFFFFC233), cs * .14f, body.topLeft + Offset(body.width * .8f, body.height * .82f))
    for (k in 0 until 3) { val a = t * 3f + k * 2.1f; drawCircle(Color.White.copy(alpha = .9f), cs * .05f, Offset(body.center.x + cos(a) * cs * 1.1f, body.top - cs * .1f + sin(a) * cs * .2f)) }
}

private fun DrawScope.drawBelt(x0: Float, x1: Float, y: Float, cs: Float, shift: Float) {
    val h = cs * .45f
    drawRoundRect(Color(0xFF5B4A7A), Offset(x0, y), Size(x1 - x0, h), CornerRadius(h / 2))
    drawRoundRect(Color(0xFF8F7FB8), Offset(x0, y), Size(x1 - x0, h * .3f), CornerRadius(h * .15f))
    val step = cs * .5f
    var x = x0 + (shift % step)
    while (x < x1 - h * .2f) { drawLine(Color(0xFF7562A3), Offset(x, y + h * .35f), Offset(x, y + h * .9f), 3f); x += step }
    for (k in 0..6) { val cx = x0 + h / 2 + k * (x1 - x0 - h) / 6; drawCircle(Color(0xFFB9AEDB), h * .28f, Offset(cx, y + h * 1.25f)); drawCircle(Color(0xFF5B4A7A), h * .1f, Offset(cx, y + h * 1.25f)) }
    for (lx in listOf(x0 + h, x1 - h)) drawRect(Color(0xFF8F7FB8), Offset(lx - h * .15f, y + h * 1.4f), Size(h * .3f, cs * 1.2f))
}

private fun DrawScope.drawChute(at: Offset, cs: Float, h: Float) {
    drawPath(Path().apply { moveTo(at.x - cs * .1f, at.y + cs * .1f); lineTo(at.x + cs * .55f, at.y + cs * .9f); lineTo(at.x + cs * .55f, at.y + cs * 1.2f); lineTo(at.x - cs * .1f, at.y + cs * .45f); close() }, Color(0xFFC9BFE6))
    drawRoundRect(Color(0xFFFFE1EE), Offset(at.x - cs * .05f, at.y + cs * 1.1f), Size(cs * .95f, cs * .75f), CornerRadius(cs * .15f))
    // "comes back" arrow
    drawArc(Color.White, 200f, 260f, false, Offset(at.x + cs * .07f, at.y + cs * 1.2f), Size(cs * .7f, cs * .55f), style = Stroke(cs * .08f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(at.x + cs * .1f, at.y + cs * 1.38f); lineTo(at.x + cs * .02f, at.y + cs * 1.22f); lineTo(at.x + cs * .22f, at.y + cs * 1.24f); close() }, Color.White)
}

private fun DrawScope.drawJar(color: Int, count: Int, per: Int, lid: Float, top: Float, t: Float, glow: Float) {
    val w = size.width; val h = size.height - top; val col = CandyColors[color]
    val body = Rect(w * .06f, top + h * .08f, w * .94f, top + h)
    if (glow > 0f) drawRoundRect(Color.White.copy(alpha = .35f * glow), body.topLeft - Offset(8f, 8f), Size(body.width + 16f, body.height + 16f), CornerRadius(w * .2f))
    drawRoundRect(Color.White.copy(alpha = .55f), body.topLeft, body.size, CornerRadius(w * .16f))
    // candies inside, in rows from the bottom
    val perRow = 3
    val r = w * .13f
    for (i in 0 until count) {
        val row = i / perRow; val k = i % perRow
        val c = Offset(body.left + body.width * (.22f + k * .28f) + (row % 2) * r * .4f, body.bottom - r * 1.1f - row * r * 1.55f)
        drawCandy(color, c, r * .9f, t)
    }
    drawRoundRect(Color.White, body.topLeft, body.size, CornerRadius(w * .16f), style = Stroke(w * .03f))
    drawRoundRect(Color.White.copy(alpha = .6f), body.topLeft + Offset(w * .1f, h * .08f), Size(w * .06f, h * .55f), CornerRadius(w * .03f))
    // label with the candy shape
    drawCircle(Color.White, w * .15f, Offset(w * .5f, body.top + h * .2f)); drawCandy(color, Offset(w * .5f, body.top + h * .2f), w * .1f, 0f)
    // lid: closes from above when the jar is full
    val ly = top * (1f - lid) + body.top - h * .1f
    rotate(-25f * (1f - lid), Offset(w * .9f, ly)) {
        drawRoundRect(col, Offset(w * .02f, ly), Size(w * .96f, h * .12f), CornerRadius(w * .06f))
        drawRoundRect(col.lighter(0.25f), Offset(w * .08f, ly + h * .02f), Size(w * .84f, h * .03f), CornerRadius(w * .02f))
    }
    if (lid > .95f) for (k in 0 until 5) { val a = t * 2f + k * 1.26f; drawCircle(Color.White.copy(alpha = .8f), w * .025f, Offset(w * .5f + cos(a) * w * .45f, body.top + sin(a) * h * .12f)) }
}

private fun DrawScope.drawHand(c: Offset, s: Float) {
    drawRoundRect(Color(0xFFFFD9B3), c - Offset(s * .18f, s * .1f), Size(s * .36f, s * .9f), CornerRadius(s * .18f))
    drawRoundRect(Color(0xFFFFD9B3), c + Offset(-s * .45f, s * .45f), Size(s * .9f, s * .7f), CornerRadius(s * .3f))
    drawRoundRect(Color(0xFFB57A45), c - Offset(s * .18f, s * .1f), Size(s * .36f, s * .9f), CornerRadius(s * .18f), style = Stroke(s * .05f))
}

/** Drawn logo: candies going round over a jar. */
@Composable
fun LogoCandy(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 6.283f, infiniteRepeatable(tween(3000, easing = androidx.compose.animation.core.LinearEasing)), label = "t")
    Canvas(modifier) {
        val s = size.minDimension
        drawRoundRect(Color.White.copy(alpha = .7f), Offset(s * .3f, s * .45f), Size(s * .4f, s * .42f), CornerRadius(s * .08f))
        drawRoundRect(Color(0xFFFF5C8A), Offset(s * .27f, s * .4f), Size(s * .46f, s * .07f), CornerRadius(s * .03f))
        for (k in 0 until 3) drawCandy(k, Offset(s * (.4f + k * .1f), s * .76f - (k % 2) * s * .06f), s * .055f, 0f)
        for (k in 0 until 5) { val a = t + k * 1.256f; drawCandy(k, Offset(s * .5f + cos(a) * s * .32f, s * .4f + sin(a) * s * .12f), s * .07f, t) }
    }
}
