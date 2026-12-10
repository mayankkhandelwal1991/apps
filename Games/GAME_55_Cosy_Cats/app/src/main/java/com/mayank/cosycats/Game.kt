package com.mayank.cosycats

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
    World("Kitten Corner", "🐱", Color(0xFFFFF3E0), Color(0xFFEF6C00)), World("Sunny Window", "🌞", Color(0xFFFFFDE7), Color(0xFFB8860B)),
    World("Yarn Shop", "🧶", Color(0xFFFCE4EC), Color(0xFFC2185B)), World("Garden Wall", "🌷", Color(0xFFE8F5E9), Color(0xFF2E7D32)),
    World("Fish Market", "🐟", Color(0xFFE1F5FE), Color(0xFF0277BD)), World("Old Library", "📚", Color(0xFFEFEBE9), Color(0xFF5D4037)),
    World("Rooftops", "🏘️", Color(0xFFF3E5F5), Color(0xFF7B1FA2)), World("Midnight Nap", "🌙", Color(0xFFE8EAF6), Color(0xFF283593)),
)
private val Rugs = listOf(Color(0xFFFFCC80), Color(0xFF90CAF9), Color(0xFFA5D6A7), Color(0xFFF48FB1), Color(0xFFFFF59D), Color(0xFFCE93D8), Color(0xFFBCAAA4), Color(0xFF80DEEA), Color(0xFFEF9A9A))
private val Fur = listOf(Color(0xFFFB8C00), Color(0xFF616161), Color(0xFFFFFFFF), Color(0xFF8D6E63), Color(0xFF37474F))

/** A round sleepy cat, drawn in code. */
fun DrawScope.cat(m: Offset, s: Float, look: Int) {
    val f = Fur[look % Fur.size]; val line = Color(0xFF3E2723)
    for (k in listOf(-1f, 1f)) { drawPath(Path().apply { moveTo(m.x + k * s * .36f, m.y - s * .4f); lineTo(m.x + k * s * .38f, m.y - s * .02f); lineTo(m.x + k * s * .06f, m.y - s * .26f); close() }, f)
        drawPath(Path().apply { moveTo(m.x + k * s * .31f, m.y - s * .3f); lineTo(m.x + k * s * .31f, m.y - s * .12f); lineTo(m.x + k * s * .16f, m.y - s * .22f); close() }, Color(0xFFF8BBD0)) }
    drawOval(f, m - Offset(s * .4f, s * .28f), Size(s * .8f, s * .66f)); drawOval(line.copy(alpha = .35f), m - Offset(s * .4f, s * .28f), Size(s * .8f, s * .66f), style = Stroke(s * .025f))
    val face = if (f.luminance() < .3f) Color.White else line
    for (k in listOf(-1f, 1f)) { drawArc(face, 10f, 160f, false, m + Offset(k * s * .17f - s * .07f, -s * .06f), Size(s * .14f, s * .1f), style = Stroke(s * .035f, cap = StrokeCap.Round)); drawCircle(Color(0x66FF8A80), s * .06f, m + Offset(k * s * .27f, s * .14f)); for (j in 0..1) drawLine(face.copy(alpha = .6f), m + Offset(k * s * .22f, s * (.1f + j * .06f)), m + Offset(k * s * .42f, s * (.07f + j * .1f)), s * .015f) }
    drawCircle(Color(0xFFEC407A), s * .045f, m + Offset(0f, s * .1f))
    drawArc(face, 20f, 140f, false, m + Offset(-s * .1f, s * .08f), Size(s * .2f, s * .12f), style = Stroke(s * .025f))
}

@Composable
fun CatsGame(daily: Boolean, exit: () -> Unit) {
    val res = LocalContext.current.resources
    val lines = remember { res.openRawResource(R.raw.puzzles).bufferedReader().readLines().filter { it.isNotBlank() } }
    SagaHost(WORLDS, Cats.PER, daily, exit) { run -> CatsLevel(run, remember { Cats.level(lines, run.n, run.day) }) }
}

@Composable
private fun CatsLevel(run: Run, g: Cats) {
    val kit = LocalKit.current; val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }; var wrong by remember { mutableIntStateOf(-1) }
    val pop = remember { Animatable(1f) }; var fresh by remember { mutableIntStateOf(-1) }
    fun put(c: Int) {
        if (g.cat(c)) { fresh = c; wrong = -1; kit.sound.play("pop", 1f + g.found * .06f); scope.launch { pop.snapTo(.4f); pop.animateTo(1f, spring(.4f)) } }
        else { wrong = c; kit.sound.play("error"); kit.sound.buzz(50) }
        tick++
        if (g.won) { over = true; scope.launch { delay(700); run.finish(g.stars) } } else if (g.lost) { over = true; scope.launch { delay(700); run.finish(0) } }
    }
    fun tap(c: Int) { if (over) return; when (g.cell[c]) { 0 -> { g.mark(c); wrong = -1; kit.sound.play("tap"); tick++ }; 1 -> if (c == wrong) kit.sound.play("tap", .6f) else put(c); else -> {} } }
    Column(Modifier.fillMaxSize().background(run.world.top).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "❤️".repeat(3 - g.slips) + "   Cats ${g.found}/${g.n}", "cats_${g.found}") {
            RoundButton("💡", kit.p.secondary, size = 48.dp, badge = "20", tag = "hint") { if (!over && Wallet.spend(kit, 20)) put(g.hint()) else kit.sound.play("error") }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(minOf(maxWidth, maxHeight)).testTag("rug").pointerInput(Unit) {
                detectTapGestures { o -> val x = (o.x / size.width * g.n).toInt(); val y = (o.y / size.height * g.n).toInt(); if (x in 0 until g.n && y in 0 until g.n) tap(y * g.n + x) }
            }) {
                @Suppress("UNUSED_EXPRESSION") tick
                val u = size.width / g.n; val ink = Color(0xFF4E342E)
                for (c in g.cell.indices) { val o = Offset(c % g.n * u, c / g.n * u); drawRect(Rugs[g.rug[c]], o, Size(u, u)); drawRect(Color.White.copy(alpha = .5f), o, Size(u, u), style = Stroke(2f)) }
                for (c in g.cell.indices) { val o = Offset(c % g.n * u, c / g.n * u); val w = u * .07f
                    if (c % g.n < g.n - 1 && g.rug[c] != g.rug[c + 1]) drawLine(ink, o + Offset(u, 0f), o + Offset(u, u), w, StrokeCap.Round)
                    if (c / g.n < g.n - 1 && g.rug[c] != g.rug[c + g.n]) drawLine(ink, o + Offset(0f, u), o + Offset(u, u), w, StrokeCap.Round) }
                drawRoundRect(ink, style = Stroke(u * .1f), cornerRadius = CornerRadius(u * .1f))
                for (c in g.cell.indices) { val m = Offset((c % g.n + .5f) * u, (c / g.n + .5f) * u)
                    if (g.cell[c] == 2) cat(m, u * (if (c == fresh) pop.value else 1f), g.rug[c])
                    else if (g.cell[c] == 1) { val col = if (c == wrong) Color(0xFFD50000) else Color(0x99000000); val k = u * (if (c == wrong) .25f else .11f); drawLine(col, m - Offset(k, k), m + Offset(k, k), u * .05f, StrokeCap.Round); drawLine(col, m + Offset(-k, k), m + Offset(k, -k), u * .05f, StrokeCap.Round) } }
            }
        }
        Text("One cat in every row, column and rug.\nCats never touch. Tap once for ✕, again for a cat.", style = Kid.copy(fontSize = 15.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center), modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp))
    }
}
