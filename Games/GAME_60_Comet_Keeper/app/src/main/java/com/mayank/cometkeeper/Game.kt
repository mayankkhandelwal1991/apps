package com.mayank.cometkeeper

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.*
import com.mayank.gamekit.*
import kotlinx.coroutines.*

val WORLDS = listOf(
    World("Moon Base", "🌙", Color(0xFF1A237E), Color(0xFF3949AB)), World("Red Planet", "🔴", Color(0xFF4A1512), Color(0xFFBF360C)),
    World("Ring World", "💍", Color(0xFF3B2A14), Color(0xFFA1662F)), World("Ice Moon", "❄️", Color(0xFF0D3B57), Color(0xFF0277BD)),
    World("Green Cloud", "💚", Color(0xFF0F3B2E), Color(0xFF00796B)), World("Pink Nebula", "💗", Color(0xFF45123F), Color(0xFFAD1457)),
    World("Comet Trail", "☄️", Color(0xFF26324A), Color(0xFF546E7A)), World("Star Core", "🌟", Color(0xFF2B174D), Color(0xFF5E35B1)),
)
fun DrawScope.ship(m: Offset, s: Float, a: Float, blink: Boolean) = rotate(Math.toDegrees(a.toDouble()).toFloat() + 90f, m) {
    val k = if (blink) .45f else 1f
    drawPath(Path().apply { moveTo(m.x - s * .12f, m.y + s * .3f); lineTo(m.x, m.y + s * .62f); lineTo(m.x + s * .12f, m.y + s * .3f); close() }, Color(0xFFFFB300).copy(alpha = k))
    drawPath(Path().apply { moveTo(m.x, m.y - s * .5f); lineTo(m.x + s * .4f, m.y + s * .38f); lineTo(m.x, m.y + s * .2f); lineTo(m.x - s * .4f, m.y + s * .38f); close() }, Color(0xFFECEFF1).copy(alpha = k))
    drawPath(Path().apply { moveTo(m.x, m.y - s * .5f); lineTo(m.x, m.y + s * .2f); lineTo(m.x - s * .4f, m.y + s * .38f); close() }, Color(0xFFB0BEC5).copy(alpha = k))
    drawCircle(Color(0xFF29B6F6).copy(alpha = k), s * .12f, m - Offset(0f, s * .08f))
}
/** A grumpy space rock. */
fun DrawScope.rock(q: Rock, m: Offset, u: Float, t: Float) {
    val r = Space.SIZE[q.type] * u * 1.15f; val c = if (q.hit > 0) Color.White else listOf(Color(0xFF8D6E63), Color(0xFFEF6C00), Color(0xFF78909C), Color(0xFF6A1B9A))[q.type]
    drawPath(Path().apply { for (i in 0..8) { val a = i * 6.283f / 9 + t; val k = r * (if (i % 2 == 0) 1f else .86f); val x = m.x + kotlin.math.cos(a) * k; val y = m.y + kotlin.math.sin(a) * k; if (i == 0) moveTo(x, y) else lineTo(x, y) }; close() }, c)
    drawCircle(Color(0x33000000), r * .2f, m + Offset(r * .4f, -r * .45f)); drawCircle(Color(0x33000000), r * .14f, m + Offset(-r * .5f, r * .45f))
    for (k in listOf(-1f, 1f)) { drawCircle(Color.White, r * .2f, m + Offset(k * r * .28f, 0f)); drawCircle(Color.Black, r * .09f, m + Offset(k * r * .25f, r * .03f)); drawLine(Color(0xFF3E2723), m + Offset(k * r * .5f, -r * .34f), m + Offset(k * r * .12f, -r * .16f), r * .1f) }
}

@Composable
fun SpaceGame(daily: Boolean, exit: () -> Unit) = SagaHost(WORLDS, Space.PER, daily, exit) { run ->
    val kit = LocalKit.current
    val s = remember { Space(run.n, run.day) }
    var tick by remember { mutableIntStateOf(0) }
    var stick by remember { mutableStateOf(Offset.Zero) }; var from by remember { mutableStateOf<Offset?>(null) }; var face by remember { mutableFloatStateOf(-1.57f) }
    val stars = remember { List(60) { Triple(kotlin.random.Random(it).nextFloat(), kotlin.random.Random(it + 99).nextFloat(), 1f + it % 3) } }
    LaunchedEffect(Unit) {
        var last = 0L
        while (!s.won && !s.lost) withFrameNanos { now ->
            if (last != 0L) { val h = s.hearts; val b = s.broken; val o = s.offer.isEmpty()
                var left = ((now - last) / 1e9f).coerceAtMost(.1f); while (left > 0f) { s.step(minOf(left, 1 / 60f), stick.x, stick.y); left -= 1 / 60f }
                if (s.hearts < h) { kit.sound.play("error"); kit.sound.buzz(60) } else if (s.broken > b) kit.sound.play("pop", .7f + s.broken % 7 * .1f)
                if (o && s.offer.isNotEmpty()) { kit.sound.play("star"); stick = Offset.Zero; from = null } }
            last = now; tick++
        }
        tick++; if (s.won) kit.sound.play("complete"); delay(600); run.finish(s.stars)
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(run.world.top.darker(.5f), run.world.top))).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoundButton("◀️", kit.p.primary, size = 46.dp, tag = "level_back", onClick = run.quit)
                Column(Modifier.weight(1f)) {
                    Text("${"❤️".repeat(s.hearts.coerceAtLeast(0))}", fontSize = 17.sp)
                    Text("${if (run.n == 0) "Daily" else run.world.name + " · " + run.n}", style = Kid.copy(color = Color.White, fontSize = 14.sp), maxLines = 1)
                }
                Text("${kotlin.math.ceil((s.length - s.time).coerceAtLeast(0f)).toInt()}s", style = Kid.copy(color = Color.White, fontSize = 28.sp), modifier = Modifier.testTag("clock"))
            }
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(12.dp).clip(RoundedCornerShape(6.dp)).background(Color(0x44FFFFFF))) { Box(Modifier.fillMaxHeight().fillMaxWidth((s.gems / s.need.toFloat()).coerceIn(0f, 1f)).background(Color(0xFF4DD0E1))) }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(8.dp).testTag("space").pointerInput(Unit) {
                awaitEachGesture { val d = awaitFirstDown(); val o = d.position; from = o; val reach = size.width * .13f
                    while (true) { val e = awaitPointerEvent().changes.first(); if (!e.pressed) break; val v = (e.position - o) / reach; val l = v.getDistance(); stick = if (l > 1f) v / l else v; if (l > .2f) face = kotlin.math.atan2(v.y, v.x); e.consume() }
                    stick = Offset.Zero; from = null }
            }, contentAlignment = Alignment.Center) {
                val u = minOf(maxWidth / Space.W, maxHeight / Space.H)
                Canvas(Modifier.size(u * Space.W, u * Space.H)) {
                    @Suppress("UNUSED_EXPRESSION") tick
                    val c = size.width / Space.W; fun at(x: Float, y: Float) = Offset(x * c, y * c)
                    drawRoundRect(Color.White.copy(alpha = .05f), cornerRadius = CornerRadius(c * .4f)); drawRoundRect(Color.White.copy(alpha = .25f), cornerRadius = CornerRadius(c * .4f), style = Stroke(4f))
                    for ((x, y, z) in stars) drawCircle(Color.White.copy(alpha = .5f), z * 1.2f, Offset(x * size.width, y * size.height))
                    for (g in s.drops) { val m = at(g.x, g.y); drawPath(Path().apply { moveTo(m.x, m.y - c * .16f); lineTo(m.x + c * .12f, m.y); lineTo(m.x, m.y + c * .16f); lineTo(m.x - c * .12f, m.y); close() }, Color(0xFF4DD0E1)) }
                    for (q in s.rocks) rock(q, at(q.x, q.y), c, s.time * .3f + q.type)
                    for (p in s.sparks) { drawCircle(Color(0x66FFF176), c * .16f, at(p.x, p.y)); drawCircle(Color(0xFFFFF59D), c * .09f, at(p.x, p.y)) }
                    val m = at(s.x, s.y)
                    for (i in 0 until s.got[5]) { val a = s.spin + i * 6.283f / s.got[5]; val p = m + Offset(kotlin.math.cos(a), kotlin.math.sin(a)) * (1.25f * c); drawCircle(Color(0x55FFF59D), c * .34f, p); drawCircle(Color(0xFFFFD54F), c * .22f, p) }
                    if (s.got[6] > 0 && s.nova > 4.5f - s.got[6] * .5f - .4f) drawCircle(Color(0x88FFF59D), Space.NOVA * c * ((4.5f - s.got[6] * .5f - s.nova) / .4f).coerceIn(0f, 1f), m, style = Stroke(c * .1f))
                    ship(m, c * 1.05f, face, s.safe > 0 && (s.safe * 8).toInt() % 2 == 0)
                }
                if (s.time < 4f && from == null) Text("Touch and drag to fly", style = Kid.copy(color = Color.White, fontSize = 20.sp), modifier = Modifier.align(Alignment.BottomCenter).padding(30.dp))
            }
        }
        if (s.offer.isNotEmpty()) Box(Modifier.fillMaxSize().background(Color(0x88000000)).pointerInput(Unit) { detectTapGestures {} }, contentAlignment = Alignment.Center) {
            Column(Modifier.width(300.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Title("Pick a boost", Color.White, 28)
                s.offer.forEachIndexed { i, b -> val o = Space.BOOSTS[b]
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color.White).clickable { s.choose(b); kit.sound.play("click"); tick++ }.testTag("boost_$i").padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(o.emoji, fontSize = 34.sp); Column(Modifier.padding(start = 14.dp)) { Text(o.name, style = Kid.copy(fontSize = 19.sp)); Text(o.text, style = Kid.copy(fontSize = 14.sp, color = Color(0xFF6B6580))) } } }
            }
        }
    }
}
