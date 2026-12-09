package com.mayank.littlecarracing

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.drawscope.withTransform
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)

@Composable
fun RacingGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf<Int?>(if (daily) Tracks.DAILY else null) }
    when (val lv = playing) {
        null -> LevelSelect(Tracks.COUNT, onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> key(lv) { RaceScreen(lv, onLevels = { if (daily) exit() else playing = null }, onNext = { playing = if (it > Tracks.COUNT || daily) null else it }) }
    }
}

private class Pop(val id: Int, val x: Float, val y: Float, val kind: Kind)

@Composable
private fun RaceScreen(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val race = remember { Race(Tracks.track(levelNo, today)) }
    var car by remember { mutableIntStateOf(kit.prefs.int("car", 0)) }
    var phase by remember { mutableIntStateOf(0) }            // 0 garage, 1 countdown, 2 racing, 3 finished
    var count by remember { mutableIntStateOf(3) }
    var frame by remember { mutableLongStateOf(0L) }
    var carX by remember { mutableFloatStateOf(1f) }          // lane position, animated toward race.lane
    var time by remember { mutableFloatStateOf(0f) }
    var shownLane by remember { mutableIntStateOf(1) }
    val pops = remember { mutableStateListOf<Pop>() }
    var popId by remember { mutableIntStateOf(0) }
    val result = remember { Animatable(0f) }
    val totalStars = remember { kit.prefs.totalStars(Tracks.COUNT) }
    BackHandler(onBack = onLevels)

    LaunchedEffect(phase) {
        when (phase) {
            1 -> { for (c in 3 downTo 1) { count = c; kit.sound.play("tap", .8f + (3 - c) * .1f); delay(650) }; count = 0; kit.sound.play("complete", 1.2f); phase = 2 }   // changing phase restarts this effect, so "GO!" is hidden from branch 2
            2 -> {
                launch { delay(500); count = -1 }
                var last = -1L
                while (!race.finished) {
                    withFrameNanos { now ->
                        val dt = if (last < 0) 0f else ((now - last) / 1e9f).coerceAtMost(.05f); last = now
                        time += dt
                        for (k in race.step(dt)) when (k) {
                            Kind.COIN -> { kit.sound.play("pop", 1.1f + (race.coins % 5) * .06f); pops += Pop(popId++, carX, 0f, k) }
                            Kind.CONE -> { kit.sound.play("drop"); kit.sound.buzz(60); pops += Pop(popId++, carX, 0f, k) }
                            Kind.PUDDLE -> { kit.sound.play("error", 1.3f); pops += Pop(popId++, carX, 0f, k) }
                            Kind.BOOST -> kit.sound.play("complete", 1.4f)
                        }
                        carX += (race.lane - carX) * minOf(1f, dt * 14f)
                        if (abs(race.lane - carX) < .01f) carX = race.lane.toFloat()
                        shownLane = race.lane
                        frame++
                    }
                }
                val stars = race.stars
                if (levelNo == Tracks.DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(levelNo, stars)
                kit.prefs.putInt("coins", kit.prefs.int("coins") + race.coins)
                kit.sound.play("win"); phase = 3
                result.animateTo(1f, tween(500))
            }
        }
    }

    fun steer(d: Int) { if (phase == 2 && !race.finished) { val before = race.lane; race.steer(d); if (race.lane != before) kit.sound.play("click", 1.2f) } }

    Box(Modifier.fillMaxSize().background(Color(0xFF6FCF6A))) {
        BoxWithConstraints(Modifier.fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { o -> steer(if (o.x < size.width / 2) -1 else 1) } }
            .pointerInput(Unit) { var acc = 0f; detectHorizontalDragGestures(onDragStart = { acc = 0f }) { _, dx -> acc += dx; if (abs(acc) > 60f) { steer(if (acc > 0) 1 else -1); acc = 0f } } }
            .testTag("road")) {
            val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
            Canvas(Modifier.fillMaxSize()) {
                frame                                                   // redraw every frame
                val roadW = minOf(w * .78f, h * .5f); val left = (w - roadW) / 2; val laneW = roadW / Tracks.LANES
                val row = h / 8.5f; val carY = h * .76f
                val d = race.distance
                drawScenery(w, h, left, roadW, d, row)
                // road and lane lines
                drawRect(Color(0xFF5B5F6B), Offset(left, 0f), Size(roadW, h))
                drawRect(Color.White, Offset(left - 8f, 0f), Size(8f, h)); drawRect(Color.White, Offset(left + roadW, 0f), Size(8f, h))
                for (l in 1 until Tracks.LANES) {
                    var y = carY + (d % 2f) * row - 2 * row * 6
                    while (y < h) { drawRoundRect(Color.White.copy(alpha = .85f), Offset(left + l * laneW - 4f, y), Size(8f, row * .9f), CornerRadius(4f)); y += row * 2 }
                }
                // finish line
                val fy = carY - (race.track.length - d) * row
                if (fy > -row && fy < h + row) {
                    val sq = laneW / 6
                    for (i in 0 until 18) for (j in 0 until 2) drawRect(if ((i + j) % 2 == 0) Color.White else Ink, Offset(left + i * sq, fy - j * sq), Size(sq, sq))
                    for (x in listOf(left - 30f, left + roadW + 14f)) { drawLine(Color(0xFF8A8A96), Offset(x + 8f, fy), Offset(x + 8f, fy - row * 1.6f), 6f); drawPath(Path().apply { moveTo(x + 10f, fy - row * 1.6f); lineTo(x + 10f + row * .5f, fy - row * 1.4f); lineTo(x + 10f, fy - row * 1.2f); close() }, Color(0xFFFF4D4D)) }
                }
                // items
                for (it in race.track.items) {
                    val y = carY - (it.row - d) * row
                    if (y < -row || y > h + row) continue
                    if (it.row <= d && it.lane == shownLane && it.kind == Kind.COIN) continue          // collected
                    val c = Offset(left + (it.lane + .5f) * laneW, y)
                    when (it.kind) {
                        Kind.COIN -> drawCoin(c, laneW * .17f, time)
                        Kind.CONE -> drawCone(c, laneW * .22f)
                        Kind.PUDDLE -> drawPuddle(c, laneW * .3f, time)
                        Kind.BOOST -> drawBoost(c, laneW * .3f, time)
                    }
                }
                // the car
                val cx = left + (carX + .5f) * laneW
                val wob = if (race.slow > 0f) sin(time * 40f) * 6f else 0f
                val spin = if (race.spin > 0f) (1f - race.spin / .8f) * 360f else 0f
                if (race.boost > 0f) for (k in 0 until 5) { val yy = carY + row * (.6f + ((time * 6f + k * .2f) % 1f) * 1.2f); drawLine(Color.White.copy(alpha = .6f), Offset(cx - laneW * .25f + k * laneW * .12f, yy), Offset(cx - laneW * .25f + k * laneW * .12f, yy + row * .4f), 4f, StrokeCap.Round) }
                rotate(spin + wob + (race.lane - carX) * 14f, Offset(cx, carY)) { drawCarTop(Offset(cx, carY), laneW * .3f, Color(Garage.cars[car].body)) }
            }
            for (pp in pops) key(pp.id) { PopUp(pp, w, h) { pops.remove(pp) } }
        }
        Box(Modifier.size(1.dp).testTag("lane_$shownLane"))
        // HUD
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 46.dp, tag = "race_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f).height(18.dp).clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = .6f))) {
                    frame
                    Box(Modifier.fillMaxWidth(race.distance / race.track.length).height(18.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFFFFC233)))
                }
                Spacer(Modifier.width(10.dp))
                Row(Modifier.shadow(4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(22.dp)) { drawCoin(center, size.minDimension * .45f, 0f) }
                    frame
                    Text(" ${race.coins}", style = Kid.copy(fontSize = 19.sp), modifier = Modifier.testTag("coins"))
                }
            }
            Spacer(Modifier.weight(1f))
            if (phase == 2) Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                RoundButton("⬅️", Color.White.copy(alpha = .85f), size = 72.dp, tag = "steer_left") { steer(-1) }
                RoundButton("➡️", Color.White.copy(alpha = .85f), size = 72.dp, tag = "steer_right") { steer(1) }
            }
        }
        if (count >= 0 && phase >= 1) key(count) {
            val s = remember { Animatable(2f) }
            LaunchedEffect(Unit) { s.animateTo(1f, spring(.45f, 300f)) }
            Text(if (count == 0) "GO!" else "$count", style = Kid.copy(fontSize = 110.sp, color = if (count == 0) Color(0xFF2ECC71) else Color.White),
                modifier = Modifier.align(Alignment.Center).graphicsLayer { scaleX = s.value; scaleY = s.value }.testTag("countdown"))
        }
        if (phase == 3) Confetti(listOf(Color(0xFFFF4D4D), Color(0xFFFFC233), Color(0xFF3D8BFF), Color.White))
    }

    if (phase == 0) PopupPanel(onLevels) {
        Title(if (levelNo == Tracks.DAILY) "Daily race" else "Race $levelNo")
        Text("Pick your car", style = Kid.copy(fontSize = 17.sp, color = Color(0xFF6B6580)))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((i, c) in Garage.cars.withIndex()) {
                val open = totalStars >= c.stars; val sel = i == car
                Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(if (sel) Color(0xFFFFF1C9) else Color(0xFFF3F0F8))
                    .border(if (sel) 3.dp else 0.dp, p.accent, RoundedCornerShape(14.dp))
                    .clickable { if (open) { car = i; kit.prefs.putInt("car", i); kit.sound.play("pop") } else kit.sound.play("error", 1.2f) }
                    .testTag("car_$i").padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(width = 40.dp, height = 56.dp)) { drawCarTop(center, size.width * .4f, if (open) Color(c.body) else Color(0xFFBDB6CC)) }
                    Text(if (open) c.name else "⭐${c.stars}", style = Kid.copy(fontSize = 11.sp), maxLines = 1)
                }
            }
        }
        Text("Tap or swipe left and right to change lanes. Grab the coins, dodge the cones!", style = Kid.copy(fontSize = 15.sp, color = Color(0xFF6B6580)))
        BigButton("Go!", p.secondary, Modifier.fillMaxWidth(), emoji = "🏁", height = 60.dp, fontSize = 24, tag = "race_go") { phase = 1 }
    }
    if (phase == 3) PopupPanel({}, dismissible = false) {
        Title(listOf("Good driving!", "Great race!", "Super star racer!")[race.stars - 1])
        Stars(race.stars)
        Text("${race.coins} of ${race.track.coins} coins", style = Kid.copy(fontSize = 17.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (levelNo != Tracks.DAILY && levelNo < Tracks.COUNT)
            BigButton("Next race", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onNext(levelNo + 1) } }
        BigButton("Race again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onNext(levelNo) } }
        BigButton(if (levelNo == Tracks.DAILY) "Back" else "All races", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

@Composable
private fun PopUp(pp: Pop, w: Float, h: Float, done: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(650)); done() }
    Canvas(Modifier.fillMaxSize()) {
        val roadW = minOf(w * .78f, h * .5f); val left = (w - roadW) / 2; val laneW = roadW / Tracks.LANES
        val c = Offset(left + (pp.x + .5f) * laneW, h * .76f - laneW * .4f - t.value * h * .12f)
        val a = 1f - t.value
        when (pp.kind) {
            Kind.COIN -> for (k in 0 until 6) { val ang = k * 1.047f; drawCircle(Color(0xFFFFE07A).copy(alpha = a), laneW * .05f, c + Offset(cos(ang) * laneW * .3f * t.value, sin(ang) * laneW * .3f * t.value)) }
            Kind.CONE -> for (k in 0 until 4) drawCircle(Color.White.copy(alpha = a * .7f), laneW * (.08f + t.value * .1f), c + Offset((k - 1.5f) * laneW * .15f, laneW * .2f))
            else -> for (k in 0 until 7) { val ang = 3.4f + k * .45f; drawCircle(Color(0xFF7FD8FF).copy(alpha = a), laneW * .04f, c + Offset(cos(ang) * laneW * .45f * t.value, sin(ang) * laneW * .3f * t.value + laneW * .4f)) }
        }
    }
}

// ---------------------------------------------------------------- drawings (all original)

private fun DrawScope.drawScenery(w: Float, h: Float, left: Float, roadW: Float, d: Float, row: Float) {
    drawRect(Brush.horizontalGradient(listOf(Color(0xFF5DBE58), Color(0xFF7ED36B), Color(0xFF5DBE58))), size = size)
    // trees and flowers on both sides, scrolling with the road
    val first = floor(d - 2).toInt()
    for (r in first..first + 12) {
        val y = h * .76f - (r - d) * row
        val hash = (r * 7919 + 13) % 97
        for (side in 0..1) {
            val margin = if (side == 0) left else w - left - roadW
            if (margin < 30f) continue
            val x = if (side == 0) left * (.25f + (hash % 5) * .1f) else left + roadW + margin * (.25f + ((hash / 5) % 5) * .1f)
            when ((hash + side * 3) % 4) {
                0 -> { drawCircle(Color(0xFF2E8B3E), row * .55f, Offset(x, y)); drawCircle(Color(0xFF3FA552), row * .4f, Offset(x - row * .1f, y - row * .1f)) }
                1 -> for (k in 0 until 5) { val a = k * 1.256f; drawCircle(listOf(Color(0xFFFF8FB1), Color(0xFFFFE45C), Color.White)[(hash + side) % 3], row * .09f, Offset(x + cos(a) * row * .12f, y + sin(a) * row * .12f)); drawCircle(Color(0xFFFFC233), row * .06f, Offset(x, y)) }
                2 -> drawOval(Color(0xFF4CAF50), Offset(x - row * .3f, y - row * .15f), Size(row * .6f, row * .3f))
                else -> {}
            }
        }
    }
}

fun DrawScope.drawCarTop(c: Offset, s: Float, body: Color) {
    drawRoundRect(Color.Black.copy(alpha = .18f), c + Offset(-s * .9f, -s * 1.4f + s * .15f), Size(s * 1.8f, s * 2.9f), CornerRadius(s * .5f))
    for ((dx, dy) in listOf(-1f to -.85f, 1f to -.85f, -1f to .85f, 1f to .85f)) drawRoundRect(Ink, c + Offset(dx * s * .9f - s * .2f, dy * s - s * .3f), Size(s * .4f, s * .6f), CornerRadius(s * .12f))
    drawRoundRect(Brush.horizontalGradient(listOf(body.darker(0.12f), body.lighter(0.15f), body.darker(0.12f)), c.x - s * .85f, c.x + s * .85f), c - Offset(s * .85f, s * 1.4f), Size(s * 1.7f, s * 2.8f), CornerRadius(s * .55f))
    drawRoundRect(Color(0xFFBDE6FF), c + Offset(-s * .6f, -s * .75f), Size(s * 1.2f, s * .6f), CornerRadius(s * .2f))
    drawRoundRect(Color(0xFF9ACFEF), c + Offset(-s * .55f, s * .55f), Size(s * 1.1f, s * .4f), CornerRadius(s * .15f))
    drawRect(Color.White.copy(alpha = .85f), c + Offset(-s * .12f, -s * 1.38f), Size(s * .24f, s * 2.76f))
    for (dx in listOf(-.55f, .55f)) drawCircle(Color(0xFFFFE45C), s * .14f, c + Offset(dx * s, -s * 1.25f))
    // smiling eyes on the windscreen
    for (dx in listOf(-.25f, .25f)) drawCircle(Ink, s * .09f, c + Offset(dx * s, -s * .5f))
    drawArc(Ink, 20f, 140f, false, c + Offset(-s * .2f, -s * .45f), Size(s * .4f, s * .2f), style = Stroke(s * .05f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCoin(c: Offset, r: Float, t: Float) {
    val sx = abs(cos(t * 4f)).coerceAtLeast(.2f)
    withTransform({ scale(sx, 1f, c) }) {
        drawCircle(Color(0xFFE09A00), r, c); drawCircle(Color(0xFFFFC233), r * .85f, c)
        drawCircle(Color(0xFFFFE07A), r * .5f, c, style = Stroke(r * .12f))
    }
}

private fun DrawScope.drawCone(c: Offset, r: Float) {
    drawRoundRect(Color(0xFFE8631C), c + Offset(-r * .9f, r * .45f), Size(r * 1.8f, r * .35f), CornerRadius(r * .1f))
    drawPath(Path().apply { moveTo(c.x - r * .6f, c.y + r * .5f); lineTo(c.x, c.y - r * 1.1f); lineTo(c.x + r * .6f, c.y + r * .5f); close() }, Color(0xFFFF8A3D))
    drawPath(Path().apply { moveTo(c.x - r * .38f, c.y - r * .05f); lineTo(c.x - r * .2f, c.y - r * .5f); lineTo(c.x + r * .2f, c.y - r * .5f); lineTo(c.x + r * .38f, c.y - r * .05f); close() }, Color.White)
}

private fun DrawScope.drawPuddle(c: Offset, r: Float, t: Float) {
    val p = Path().apply {
        for (k in 0..16) { val a = k / 16f * 6.283f; val rr = r * (.85f + .15f * sin(a * 3 + 1f)); val x = c.x + cos(a) * rr; val y = c.y + sin(a) * rr * .6f; if (k == 0) moveTo(x, y) else lineTo(x, y) }
        close()
    }
    drawPath(p, Color(0xFF4FA8E0)); drawPath(p, Color(0xFF2F86C4), style = Stroke(r * .06f))
    drawOval(Color.White.copy(alpha = .5f + .2f * sin(t * 3f)), c + Offset(-r * .45f, -r * .25f), Size(r * .4f, r * .14f))
}

private fun DrawScope.drawBoost(c: Offset, r: Float, t: Float) {
    drawRoundRect(Color(0xFF3D8BFF).copy(alpha = .35f), c - Offset(r, r * .9f), Size(r * 2, r * 1.8f), CornerRadius(r * .3f))
    for (k in 0 until 3) {
        val y = c.y + r * .5f - k * r * .5f; val a = .4f + .6f * ((sin(t * 8f - k) + 1f) / 2f)
        drawPath(Path().apply { moveTo(c.x - r * .6f, y + r * .2f); lineTo(c.x, y - r * .25f); lineTo(c.x + r * .6f, y + r * .2f) }, Color(0xFFFFE45C).copy(alpha = a), style = Stroke(r * .18f, cap = StrokeCap.Round))
    }
}

/** Drawn logo: the red car driving with a little bounce. */
@Composable
fun LogoCar(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val b by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(350), RepeatMode.Reverse), label = "b")
    Canvas(modifier) {
        val s = size.minDimension * .2f; val c = Offset(center.x, center.y - b * s * .1f)
        drawRect(Color(0xFF5B5F6B), Offset(c.x - s * 1.6f, 0f), Size(s * 3.2f, size.height))
        for (k in 0 until 4) drawRect(Color.White, Offset(c.x - s * .06f, (k * s * 1.4f + b * s * .7f) % size.height), Size(s * .12f, s * .7f))
        rotate(-6f + b * 12f, c) { drawCarTop(c, s, Color(0xFFFF4D4D)) }
    }
}
