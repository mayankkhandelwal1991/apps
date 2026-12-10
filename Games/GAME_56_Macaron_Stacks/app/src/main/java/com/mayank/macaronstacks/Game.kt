package com.mayank.macaronstacks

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
    World("Corner Café", "☕", Color(0xFFFFF3E6), Color(0xFF8D5A34)), World("Rose Terrace", "🌹", Color(0xFFFDE7EE), Color(0xFFC2185B)),
    World("Lemon Grove", "🍋", Color(0xFFFFFDE0), Color(0xFFB8960B)), World("Mint Meadow", "🌿", Color(0xFFE2F7EC), Color(0xFF00897B)),
    World("Blueberry Hill", "🍇", Color(0xFFE8EAFB), Color(0xFF3949AB)), World("Caramel Castle", "🏰", Color(0xFFFBEBD3), Color(0xFFE65100)),
    World("Lavender Lane", "💜", Color(0xFFF1E6FA), Color(0xFF7B1FA2)), World("Festival Night", "🎆", Color(0xFFDEE3F5), Color(0xFF1A237E)),
)
private val Shells = listOf(Color(0xFFF06292), Color(0xFF81C784), Color(0xFFFFD54F), Color(0xFF64B5F6), Color(0xFFA1795B), Color(0xFFBA68C8), Color(0xFFFF8A65))
private val Marks = listOf("●", "▲", "★", "◆", "■", "♥", "✚")

private fun DrawScope.macaron(m: Offset, w: Float, f: Int) {
    val h = w * .2f; val c = Shells[f]
    drawOval(c.darker(.22f), m + Offset(-w / 2, -h * .55f), Size(w, h * 1.7f))
    drawOval(Color(0xFFFFF8E1), m + Offset(-w * .48f, -h * .75f), Size(w * .96f, h * 1.6f))
    drawOval(c, m + Offset(-w / 2, -h * 1.15f), Size(w, h * 1.7f))
    drawOval(c.lighter(.3f), m + Offset(-w * .34f, -h * .95f), Size(w * .5f, h * .6f))
}
/** A pile seen from the side; the flavour mark and the count of the top flavour sit on top. */
fun DrawScope.pile(p: List<Int>, base: Offset, w: Float, tm: androidx.compose.ui.text.TextMeasurer, lift: Float = 1f) {
    val shown = p.takeLast(9); val dy = w * .11f * lift
    shown.forEachIndexed { i, f -> macaron(base - Offset(0f, i * dy), w, f) }
    val top = base - Offset(0f, (shown.size - 1) * dy + w * .06f)
    val t = tm.measure(Marks[p.last()] + p.takeLastWhile { it == p.last() }.size, Kid.copy(fontSize = (w * .22f / density).sp, color = Color(0xFF3E2723)))
    drawText(t, topLeft = top - Offset(t.size.width / 2f, t.size.height / 2f))
}

@Composable
fun MacaronGame(daily: Boolean, exit: () -> Unit) = SagaHost(WORLDS, Table.PER, daily, exit) { run ->
    val kit = LocalKit.current; val scope = rememberCoroutineScope(); val tm = rememberTextMeasurer()
    val g = remember { Table(run.n, run.day) }
    var tick by remember { mutableIntStateOf(0) }; var busy by remember { mutableStateOf(false) }; var over by remember { mutableStateOf(false) }
    var pick by remember { mutableIntStateOf(0) }; var glow by remember { mutableStateOf(emptyList<Int>()) }
    fun put(c: Int) {
        if (busy || over) return
        if (g.tray[pick] == null) pick = g.tray.indexOfFirst { it != null }
        if (!g.place(pick, c)) { kit.sound.play("error"); return }
        kit.sound.play("drop"); kit.sound.buzz(12); busy = true; tick++
        scope.launch {
            delay(140)
            while (true) { val before = g.boxed; glow = g.step() ?: break; kit.sound.play(if (g.boxed > before) "complete" else "pop"); tick++; delay(if (g.boxed > before) 260L else 170L) }
            glow = emptyList(); g.rest(); pick = g.tray.indexOfFirst { it != null }; busy = false; tick++
            if (g.won) { over = true; delay(400); run.finish(g.stars) }
        }
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(run.world.top, run.world.top.darker(.1f)))).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "Boxed ${minOf(g.boxed, g.goal)}/${g.goal}", if (busy) "busy" else "placed_${g.placed}") {
            RoundButton("🥄", kit.p.secondary, size = 48.dp, badge = "30", tag = "spoon") { if (!busy && !over && Wallet.spend(kit, 30)) { g.spoon(); kit.sound.play("hint"); tick++ } else kit.sound.play("error") }
        }
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp)) {
            Canvas(Modifier.fillMaxSize().testTag("table").pointerInput(Unit) {
                detectTapGestures { o -> val l = Grid(g, size.width.toFloat(), size.height.toFloat()); val c = g.plates.indices.minByOrNull { (l.at(it) - o).getDistance() }!!; if ((l.at(c) - o).getDistance() < l.w * .62f) put(c) }
            }) {
                @Suppress("UNUSED_EXPRESSION") tick
                val l = Grid(g, size.width, size.height)
                for (c in g.plates.indices) { val m = l.at(c); val hex = Path().apply { for (i in 0..5) { val a = Math.toRadians(60.0 * i - 30).toFloat(); val x = m.x + kotlin.math.cos(a) * l.w * .54f; val y = m.y + kotlin.math.sin(a) * l.w * .54f; if (i == 0) moveTo(x, y) else lineTo(x, y) }; close() }
                    drawPath(hex, if (c in g.shut) Color(0xFFBCAAA4) else if (c in glow) Color(0xFFFFF59D) else Color.White.copy(alpha = .85f)); drawPath(hex, Color(0xFF8D6E63).copy(alpha = .5f), style = Stroke(3f))
                    if (c in g.shut) { val t = tm.measure("🌷", androidx.compose.ui.text.TextStyle(fontSize = (l.w * .42f / density).sp)); drawText(t, topLeft = m - Offset(t.size.width / 2f, t.size.height / 2f)) } }
                for (c in g.plates.indices) if (g.plates[c].isNotEmpty()) pile(g.plates[c], l.at(c) + Offset(0f, l.w * .22f), l.w * .74f, tm, .8f)
            }
            if (g.lost && !busy && !over) Column(Modifier.align(Alignment.Center).clip(RoundedCornerShape(24.dp)).background(Color.White).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("The table is full!", style = Kid.copy(fontSize = 23.sp), modifier = Modifier.testTag("stuck"))
                if (Wallet.coins(kit) >= 30) BigButton("Clear a pile (30 coins)", kit.p.secondary, Modifier.width(250.dp), height = 52.dp, fontSize = 17, tag = "rescue") { if (Wallet.spend(kit, 30)) { g.spoon(); tick++ } }
                BigButton("Finish", kit.p.primary, Modifier.width(250.dp), height = 52.dp, fontSize = 18, tag = "give_up") { over = true; run.finish(0) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            for (i in 0..2) Box(Modifier.size(104.dp, 108.dp).clip(RoundedCornerShape(20.dp)).background(if (i == pick) Color(0xFFFFF59D) else Color.White.copy(alpha = .6f)).clickable { if (g.tray[i] != null && !busy) { pick = i; kit.sound.play("tap") } }.testTag("tray_$i")) {
                Canvas(Modifier.fillMaxSize()) { @Suppress("UNUSED_EXPRESSION") tick; g.tray[i]?.let { pile(it, Offset(size.width / 2, size.height * .8f), size.width * .66f, tm) } }
            }
        }
        Text(if (run.n in 1..3) "Pick a pile, tap a place. Same tops slide together; 10 get boxed" else " ", style = Kid.copy(fontSize = 14.sp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(4.dp))
    }
}
/** Where each plate is drawn. */
class Grid(private val g: Table, private val W: Float, private val H: Float) {
    val w = minOf(W / (g.cols + .6f), H / (g.rows * .87f + .6f))
    private val ox = (W - (g.cols + .5f) * w) / 2; private val oy = (H - (g.rows * .87f) * w) / 2
    fun at(c: Int) = Offset(ox + (c % g.cols + .5f + (if (c / g.cols % 2 == 1) .5f else 0f)) * w, oy + (c / g.cols + .55f) * .87f * w)
}
