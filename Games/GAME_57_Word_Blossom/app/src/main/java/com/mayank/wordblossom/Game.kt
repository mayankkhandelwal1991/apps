package com.mayank.wordblossom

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
import androidx.compose.ui.text.*
import kotlinx.coroutines.*

val WORLDS = listOf(
    World("Daisy Field", "🌼", Color(0xFFFFFDE7), Color(0xFF9E7C0C)), World("Tulip Row", "🌷", Color(0xFFFCE4EC), Color(0xFFC2185B)),
    World("Bluebell Wood", "💙", Color(0xFFE8EAF6), Color(0xFF3949AB)), World("Sunflower Hill", "🌻", Color(0xFFFFF3E0), Color(0xFFEF6C00)),
    World("Cherry Blossom", "🌸", Color(0xFFFFEBF3), Color(0xFFAD1457)), World("Fern Forest", "🌿", Color(0xFFE8F5E9), Color(0xFF2E7D32)),
    World("Tropical Bay", "🌺", Color(0xFFE0F7FA), Color(0xFF00838F)), World("Rose Palace", "🌹", Color(0xFFF3E5F5), Color(0xFF6A1B9A)),
)
fun wheelSpot(i: Int, n: Int, w: Float, h: Float): Offset { val a = Math.toRadians(-90.0 + 360.0 * i / n); val r = minOf(w, h) * .34f; return Offset(w / 2 + (kotlin.math.cos(a) * r).toFloat(), h / 2 + (kotlin.math.sin(a) * r).toFloat()) }

@Composable
fun WordGame(daily: Boolean, exit: () -> Unit) {
    val res = LocalContext.current.resources
    val lines = remember { res.openRawResource(R.raw.levels).bufferedReader().readLines().filter { it.isNotBlank() } }
    SagaHost(WORLDS, Garden.PER, daily, exit) { run -> GardenLevel(run, remember { Garden.level(lines, run.n, run.day) }) }
}

@Composable
private fun GardenLevel(run: Run, g: Garden) {
    val kit = LocalKit.current; val scope = rememberCoroutineScope(); val tm = rememberTextMeasurer()
    var tick by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    val path = remember { mutableStateListOf<Int>() }; var finger by remember { mutableStateOf(Offset.Zero) }
    var fresh by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }; val pop = remember { Animatable(1f) }; val shake = remember { Animatable(0f) }
    var last by remember { mutableStateOf("") }
    fun check() { if (g.won && !over) { over = true; kit.sound.play("complete"); scope.launch { delay(800); run.finish(g.stars) } } }
    fun submit(s: String) {
        if (over || s.length < 2) return
        if (g.tryWord(s)) { fresh = g.words.first { it.text == s }.cells.toSet(); last = ""; kit.sound.play("pop"); kit.sound.buzz(20); scope.launch { pop.snapTo(.5f); pop.animateTo(1f, spring(.4f)) } }
        else { last = if (s in g.found) "$s: found already" else s; kit.sound.play("tap", .6f); scope.launch { shake.snapTo(1f); shake.animateTo(0f, spring(.2f, 900f)) } }
        tick++; check()
    }
    val color = run.world.bottom
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(run.world.top, run.world.top.darker(.12f)))).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "Words ${g.found.size}/${g.words.size}", "found_${g.found.size}") {
            RoundButton("🔀", kit.p.primary, size = 46.dp, tag = "shuffle") { if (!over) { g.shuffle(); kit.sound.play("tap"); tick++ } }
            RoundButton("💡", kit.p.secondary, size = 46.dp, badge = "20", tag = "hint") { if (!over && Wallet.spend(kit, 20)) { g.hint(); kit.sound.play("hint"); tick++; check() } else kit.sound.play("error") }
        }
        Canvas(Modifier.weight(1f).fillMaxWidth().padding(14.dp)) {
            @Suppress("UNUSED_EXPRESSION") tick
            val u = minOf(size.width / g.w, size.height / g.h, 52.dp.toPx()); val o = Offset((size.width - u * g.w) / 2, (size.height - u * g.h) / 2)
            for ((c, ch) in g.solution) {
                val p = o + Offset(c.first * u, c.second * u); val on = g.open(c); val k = if (c in fresh) pop.value else 1f; val s = u * .92f * k; val q = p + Offset((u - s) / 2, (u - s) / 2)
                drawRoundRect(if (on) color else Color.White, q, Size(s, s), CornerRadius(u * .2f)); drawRoundRect(color.copy(alpha = .5f), q, Size(s, s), CornerRadius(u * .2f), Stroke(3f))
                if (on) { val t = tm.measure("$ch", Kid.copy(fontSize = (u * .55f / density).sp, color = Color.White)); drawText(t, topLeft = p + Offset((u - t.size.width) / 2, (u - t.size.height) / 2)) }
            }
        }
        Text(if (path.isNotEmpty()) path.map { g.letters[it] }.joinToString("") else last.ifEmpty { if (run.n in 1..3) "Swipe letters to spell a word" else " " }, style = Kid.copy(fontSize = 24.sp, color = if (path.isEmpty()) Color(0xFF6B6580) else color),
            modifier = Modifier.align(Alignment.CenterHorizontally).offset((shake.value * 10).dp))
        Canvas(Modifier.fillMaxWidth().height(270.dp).testTag("wheel").pointerInput(Unit) {
            awaitEachGesture {
                val d = awaitFirstDown(); val W = size.width.toFloat(); val H = size.height.toFloat(); val hit = minOf(W, H) * .12f
                fun touch(p: Offset) { finger = p; val i = g.letters.indices.firstOrNull { (wheelSpot(it, g.letters.size, W, H) - p).getDistance() < hit } ?: return
                    if (path.size > 1 && path[path.size - 2] == i) { path.removeAt(path.lastIndex); kit.sound.play("tap", .8f) } else if (i !in path) { path += i; kit.sound.play("tap", .9f + path.size * .08f) } }
                touch(d.position); d.consume()
                while (true) { val e = awaitPointerEvent().changes.first(); if (!e.pressed) break; touch(e.position); e.consume() }
                val s = path.map { g.letters[it] }.joinToString(""); path.clear(); submit(s)
            }
        }) {
            @Suppress("UNUSED_EXPRESSION") tick
            val n = g.letters.size; val m = minOf(size.width, size.height)
            drawCircle(Color.White.copy(alpha = .75f), m * .48f); drawCircle(color.copy(alpha = .25f), m * .48f, style = Stroke(4f))
            val pts = path.map { wheelSpot(it, n, size.width, size.height) } + finger
            if (path.isNotEmpty()) for ((a, b) in pts.zipWithNext()) drawLine(color.copy(alpha = .7f), a, b, m * .035f, StrokeCap.Round)
            for (i in 0 until n) { val c = wheelSpot(i, n, size.width, size.height); if (i in path) drawCircle(color, m * .105f, c)
                val t = tm.measure("${g.letters[i]}", Kid.copy(fontSize = (m * .125f / density).sp, color = if (i in path) Color.White else Color(0xFF2B2140))); drawText(t, topLeft = c - Offset(t.size.width / 2f, t.size.height / 2f)) }
        }
        Spacer(Modifier.height(8.dp))
    }
}
