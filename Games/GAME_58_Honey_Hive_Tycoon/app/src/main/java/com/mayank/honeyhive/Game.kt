package com.mayank.honeyhive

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
import androidx.compose.foundation.lazy.*

private val Wax = listOf(Color(0xFF66BB6A), Color(0xFFFFCA28), Color(0xFFEF5350), Color(0xFFFFA000), Color(0xFFFF7043), Color(0xFF8D6E63), Color(0xFF26A69A), Color(0xFFEC407A), Color(0xFF42A5F5), Color(0xFF7E57C2), Color(0xFF0288D1), Color(0xFF5C6BC0))

fun DrawScope.bee(m: Offset, s: Float, flap: Float) {
    drawOval(Color.White.copy(alpha = .8f), m + Offset(-s * .1f, -s * (.75f + flap * .12f)), Size(s * .45f, s * .5f)); drawOval(Color.White.copy(alpha = .8f), m + Offset(-s * .45f, -s * (.7f + flap * .12f)), Size(s * .4f, s * .45f))
    drawOval(Color(0xFFFFC107), m - Offset(s * .6f, s * .35f), Size(s * 1.2f, s * .7f)); for (k in listOf(-.25f, .05f)) drawLine(Color(0xFF3E2723), m + Offset(s * k, -s * .3f), m + Offset(s * k, s * .3f), s * .13f)
    drawCircle(Color(0xFF3E2723), s * .07f, m + Offset(s * .4f, -s * .06f))
}

@Composable
fun HiveGame(exit: () -> Unit) {
    val kit = LocalKit.current
    val h = remember { Hive.load(kit.prefs.string("hive")) }
    var tick by remember { mutableIntStateOf(0) }; var many by remember { mutableIntStateOf(1) }; var panel by remember { mutableStateOf<String?>(null) }
    var gift by remember { mutableDoubleStateOf(0.0) }
    fun save() { kit.prefs.putString("hive", h.save()); kit.prefs.putString("hive_at", System.currentTimeMillis().toString()) }
    LaunchedEffect(Unit) {
        val at = kit.prefs.string("hive_at").toLongOrNull()
        if (at != null) { val s = (System.currentTimeMillis() - at) / 1000.0; if (s > 60) { gift = h.away(s); if (gift > 0) panel = "gift" } }
        var last = 0L; var saved = 0f
        while (true) withFrameNanos { now -> if (last != 0L) { val dt = ((now - last) / 1e9).coerceIn(0.0, 1.0); h.step(dt); saved += dt.toFloat(); if (saved > 3f) { saved = 0f; save() }; tick++ }; last = now }
    }
    DisposableEffect(Unit) { onDispose { save() } }
    androidx.activity.compose.BackHandler { save(); exit() }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFD54F)))).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundButton("◀️", kit.p.primary, size = 46.dp, tag = "level_back") { save(); exit() }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🍯 ${Hive.show(h.honey)}", style = Kid.copy(fontSize = 28.sp), maxLines = 1, modifier = Modifier.testTag("honey"))
                Text("${Hive.show(h.rate())} a second" + if (h.queens > 0) "  👑 ${h.queens}" else "", style = Kid.copy(fontSize = 13.sp, color = Color(0xFF6D4C41)), maxLines = 1)
            }
            RoundButton("🏆", kit.p.secondary, size = 46.dp, badge = "${h.goals.size}", tag = "goals") { panel = "goals"; kit.sound.play("click") }
            RoundButton("👑", kit.p.accent.darker(.15f), size = 46.dp, badge = h.newQueens().takeIf { it > 0 }?.let { "+$it" }, tag = "queen") { panel = "queen"; kit.sound.play("click") }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (k in listOf(1, 10, 0)) Box(Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(19.dp)).background(if (many == k) kit.p.primary else Color.White).clickable { many = k; kit.sound.play("tap") }.testTag("many_$k"), contentAlignment = Alignment.Center) { Text(if (k == 0) "Buy max" else "Buy $k", style = Kid.copy(fontSize = 15.sp, color = if (many == k) Color.White else Color(0xFF6D4C41))) }
        }
        LazyColumn(Modifier.weight(1f).testTag("places"), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(Hive.N) { i ->
                @Suppress("UNUSED_EXPRESSION") tick
                val pl = Hive.PLACES[i]; val on = h.level[i] > 0; val open = h.open(i); val col = Wax[i]
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(if (open) Color.White else Color(0xFFE5DCC5)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(74.dp).clip(CircleShape).background(if (open) col.lighter(.55f) else Color(0xFFD0C6AE)).clickable(enabled = on) { if (h.start(i)) { kit.sound.play("tap"); tick++ } }.testTag("pot_$i"), contentAlignment = Alignment.Center) {
                        Text(if (open) pl.emoji else "🔒", fontSize = 34.sp)
                        if (h.helper[i]) Canvas(Modifier.fillMaxSize()) { val a = h.clock[i].coerceAtLeast(0.0) / h.time(i) * 6.283; bee(Offset(size.width / 2 + kotlin.math.cos(a).toFloat() * size.width * .38f, size.height / 2 + kotlin.math.sin(a).toFloat() * size.width * .3f), size.width * .14f, (tick % 6) / 6f) }
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(pl.name, style = Kid.copy(fontSize = 16.sp), maxLines = 1)
                        if (on) {
                            Box(Modifier.fillMaxWidth().height(20.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFEFE6D2))) {
                                val f = if (h.helper[i] && h.time(i) < .4) 1f else (h.clock[i].coerceAtLeast(0.0) / h.time(i)).toFloat().coerceIn(0f, 1f)
                                Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(col))
                                Text("+${Hive.show(h.payout(i))}", style = Kid.copy(fontSize = 12.sp), modifier = Modifier.align(Alignment.Center))
                            }
                            Text("Level ${h.level[i]}" + (h.nextMile(h.level[i])?.let { "  ·  x2 at $it" } ?: ""), style = Kid.copy(fontSize = 12.sp, color = Color(0xFF8D6E63)), maxLines = 1, modifier = Modifier.testTag("lv_${i}_${h.level[i]}"))
                            if (!h.helper[i]) { val ok = h.honey >= h.helperPrice(i); Box(Modifier.clip(RoundedCornerShape(12.dp)).background(if (ok) kit.p.secondary else Color(0xFFCFC6B8)).clickable { if (h.hire(i)) { kit.sound.play("complete"); tick++; save() } else kit.sound.play("error") }.testTag("helper_$i").padding(horizontal = 8.dp, vertical = 5.dp)) { Text("🐝 Helper ${Hive.show(h.helperPrice(i))}", style = Kid.copy(fontSize = 12.sp, color = Color.White), maxLines = 1) } }
                        } else Text(if (open) "Tap Buy to open" else "Open ${Hive.PLACES[i - 1].name} first", style = Kid.copy(fontSize = 12.sp, color = Color(0xFF8D6E63)))
                    }
                    val k = if (many == 0) h.canBuy(i).coerceAtLeast(1) else many; val ok = open && h.price(i, k) <= h.honey
                    Column(Modifier.width(84.dp).clip(RoundedCornerShape(16.dp)).background(if (ok) kit.p.primary else Color(0xFFB8AF9F)).clickable { if (h.buy(i, k)) { kit.sound.play("pop"); kit.sound.buzz(12); tick++ } else kit.sound.play("error") }.testTag("buy_$i").padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Buy $k", style = Kid.copy(fontSize = 13.sp, color = Color.White)); Text(Hive.show(h.price(i, k)), style = Kid.copy(fontSize = 15.sp, color = Color.White), maxLines = 1)
                    }
                }
            }
        }
    }
    when (panel) {
        "gift" -> PopupPanel({ panel = null }) { Text("🐝", fontSize = 52.sp); Title("While you were away", size = 22); Text("Your helper bees made ${Hive.show(gift)} honey!", style = Kid.copy(fontSize = 17.sp)); BigButton("Thank you, bees!", kit.p.primary, Modifier.fillMaxWidth(), height = 52.dp, fontSize = 18, tag = "gift_ok") { panel = null; save() } }
        "goals" -> PopupPanel({ panel = null }) {
            Title("Goals ${h.goals.size}/${Hive.N * Hive.GOALS.size}", size = 23); Text("Each goal adds 5% honey for good", style = Kid.copy(fontSize = 14.sp))
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0 until Hive.N) { Text("${Hive.PLACES[i].emoji} ${Hive.PLACES[i].name}", style = Kid.copy(fontSize = 15.sp)); Text(Hive.GOALS.indices.joinToString("   ") { g -> (if (i * Hive.GOALS.size + g in h.goals) "🏅" else "○") + " ${Hive.GOALS[g]}" }, style = Kid.copy(fontSize = 13.sp, color = Color(0xFF8D6E63)), modifier = Modifier.fillMaxWidth()) } }
            BigButton("OK", kit.p.primary, Modifier.fillMaxWidth(), height = 50.dp, fontSize = 18, tag = "goals_ok") { panel = null }
        }
        "queen" -> PopupPanel({ panel = null }) {
            val q = h.newQueens(); Text("👑", fontSize = 48.sp); Title("New queen", size = 24)
            Text(if (q > 0) "Start a fresh hive and take $q queen${if (q > 1) "s" else ""} with you. Every queen adds 10% honey for good!" else "Make ${Hive.show(1e8)} honey in this hive to welcome a queen. So far: ${Hive.show(h.total)}", style = Kid.copy(fontSize = 16.sp))
            if (q > 0) BigButton("Start a fresh hive", kit.p.secondary, Modifier.fillMaxWidth(), height = 52.dp, fontSize = 18, tag = "queen_yes") { if (h.swarm()) { kit.sound.play("win"); save() }; panel = null; kit.ads.levelBreak(kit.activity) {} }
            BigButton("Keep going", kit.p.primary, Modifier.fillMaxWidth(), height = 50.dp, fontSize = 18, tag = "queen_no") { panel = null }
        }
    }
}
