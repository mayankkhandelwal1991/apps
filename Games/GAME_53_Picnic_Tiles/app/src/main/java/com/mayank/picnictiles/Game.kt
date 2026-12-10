package com.mayank.picnictiles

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
    World("City Park", "🌳", Color(0xFFDCEDC8), Color(0xFF388E3C)), World("Lakeside", "🦆", Color(0xFFB3E5FC), Color(0xFF0277BD)),
    World("Orchard", "🍎", Color(0xFFFFE0B2), Color(0xFFD84315)), World("Beach Day", "🏖️", Color(0xFFFFF9C4), Color(0xFFF9A825)),
    World("Forest Camp", "⛺", Color(0xFFC8E6C9), Color(0xFF2E7D32)), World("Rose Garden", "🌹", Color(0xFFF8BBD0), Color(0xFFAD1457)),
    World("Mountain View", "🏔️", Color(0xFFCFD8DC), Color(0xFF455A64)), World("Spring Fair", "🎪", Color(0xFFE1BEE7), Color(0xFF7B1FA2)),
    World("Sunset Hill", "🌇", Color(0xFFFFCCBC), Color(0xFFBF360C)), World("Starry Night", "🌠", Color(0xFFC5CAE9), Color(0xFF283593)),
)

@Composable
private fun Face(type: Int, u: Dp, dim: Boolean) = Box(Modifier.size(u).padding(1.dp).shadow(if (dim) 1.dp else 4.dp, RoundedCornerShape(u / 5)).clip(RoundedCornerShape(u / 5)).background(Color(0xFFC8A165)).padding(bottom = u / 14).clip(RoundedCornerShape(u / 5)).background(Color(0xFFFFFBF0)), contentAlignment = Alignment.Center) {
    Text(Picnic.FOOD[type], fontSize = (u.value * .52f).sp)
    if (dim) Box(Modifier.matchParentSize().background(Color(0x77453A55)))
}

@Composable
fun PicnicGame(daily: Boolean, exit: () -> Unit) = SagaHost(WORLDS, Picnic.PER, daily, exit) { run ->
    val kit = LocalKit.current; val scope = rememberCoroutineScope()
    val g = remember { Picnic(run.n, run.day) }
    var tick by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    val bounce = remember { Animatable(1f) }
    fun pick(id: Int) {
        if (over) return
        val m = g.pick(id) ?: run { kit.sound.play("tap", .6f); return }
        if (m.isEmpty()) kit.sound.play("tap") else { kit.sound.play("star", 1.1f); kit.sound.buzz(20); scope.launch { bounce.snapTo(1.12f); bounce.animateTo(1f, spring(.4f)) } }
        tick++
        if (g.won) { over = true; scope.launch { delay(500); run.finish(g.stars) } }
        else if (g.lost) { over = true; scope.launch { delay(600); run.finish(0) } }
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(run.world.top, run.world.top.darker(.15f)))).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "${g.onTable.size} tiles left", "tiles_${g.onTable.size}") {
            RoundButton("↩️", kit.p.secondary, size = 48.dp, badge = "10", tag = "undo") { if (!over && g.tray.isNotEmpty() && Wallet.spend(kit, 10)) { g.undo(); kit.sound.play("hint"); tick++ } else kit.sound.play("error") }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(10.dp).testTag("table"), contentAlignment = Alignment.Center) {
            @Suppress("UNUSED_EXPRESSION") tick
            val u = minOf(maxWidth / Picnic.COLS, maxHeight / Picnic.ROWS)
            Box(Modifier.size(u * Picnic.COLS, u * Picnic.ROWS)) {
                for (t in g.tiles) if (t.id in g.onTable) key(t.id) {
                    val ok = g.free(t.id)
                    Box(Modifier.offset(u * t.x / 2, u * t.y / 2).clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null, enabled = ok) { pick(t.id) }.testTag("tile_${t.id}")) { Face(t.type, u, !ok) }
                }
            }
        }
        Row(Modifier.align(Alignment.CenterHorizontally).padding(8.dp).scale(bounce.value).clip(RoundedCornerShape(18.dp)).background(Color(0xFF8D5A34)).padding(6.dp)) {
            @Suppress("UNUSED_EXPRESSION") tick
            val show = g.tray.sortedBy { id -> g.tray.indexOfFirst { g.tiles[it].type == g.tiles[id].type } }
            for (i in 0 until Picnic.TRAY) Box(Modifier.size(45.dp).padding(2.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x33000000)), contentAlignment = Alignment.Center) { show.getOrNull(i)?.let { Face(g.tiles[it].type, 41.dp, false) } }
        }
        Text(if (run.n in 1..3) "Tap tiles. Three the same pack into the basket" else " ", style = Kid.copy(fontSize = 15.sp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(6.dp))
    }
}
