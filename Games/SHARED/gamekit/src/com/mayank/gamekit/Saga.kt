package com.mayank.gamekit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Big-content games: worlds of levels, coins, helpers bought with coins, and trophies. Nothing costs real money. */
class World(val name: String, val emoji: String, val top: Color, val bottom: Color)
class Trophy(val emoji: String, val title: String, val have: Int, val need: Int) { val won get() = have >= need }

/** What a game needs to know about the level it is running. [n] = 0 is the daily level (seeded by [day]). */
class Run(val n: Int, val day: Long, val world: World, val finish: (stars: Int) -> Unit, val quit: () -> Unit)

object Wallet {
    fun coins(k: Kit) = k.prefs.int("coins", 60)
    fun add(k: Kit, v: Int) { k.prefs.putInt("coins", coins(k) + v); if (v > 0) k.prefs.putInt("coins_ever", k.prefs.int("coins_ever") + v) }
    fun spend(k: Kit, v: Int): Boolean { if (coins(k) < v) return false; add(k, -v); return true }
}

fun trophies(k: Kit, total: Int): List<Trophy> {
    val done = (1..total).count { k.prefs.stars(it) > 0 }; val stars = k.prefs.totalStars(total)
    val ever = k.prefs.int("coins_ever"); val days = k.prefs.int("daily_count")
    return listOf(
        Trophy("🌱", "First win", done, 1), Trophy("🎒", "Win 25 levels", done, 25), Trophy("🧭", "Win 100 levels", done, 100),
        Trophy("🏔️", "Win every level", done, total), Trophy("⭐", "50 stars", stars, 50), Trophy("🌟", "250 stars", stars, 250),
        Trophy("👑", "Every star", stars, total * 3), Trophy("💰", "Earn 1000 coins", ever, 1000),
        Trophy("📅", "7 daily wins", days, 7), Trophy("🗓️", "30 daily wins", days, 30),
    )
}

@Composable
fun SagaHost(worlds: List<World>, perWorld: Int, daily: Boolean, exit: () -> Unit, play: @Composable (Run) -> Unit) {
    val kit = LocalKit.current
    val total = worlds.size * perWorld
    val day = remember { System.currentTimeMillis() / 86_400_000L }
    var level by remember { mutableIntStateOf(if (daily) 0 else -1) }
    var attempt by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<Pair<Int, Int>?>(null) }   // stars to coins won
    fun leave() { result = null; if (level == 0) exit() else level = -1 }
    if (level < 0) { SagaMap(worlds, perWorld, exit) { attempt++; level = it }; return }
    BackHandler { leave() }
    val world = if (level == 0) worlds[(day % worlds.size).toInt()] else worlds[(level - 1) / perWorld]
    key(level, attempt) {
        val run = remember {
            Run(level, day, world, finish = { stars ->
                if (result == null) {
                    var won = 0
                    if (stars > 0) {
                        val before = if (level == 0) kit.prefs.int("daily_$day") else kit.prefs.stars(level)
                        won = if (before == 0) 10 + stars * 5 else maxOf(0, stars - before) * 5
                        if (level == 0) { if (before == 0) kit.prefs.putInt("daily_count", kit.prefs.int("daily_count") + 1); if (stars > before) kit.prefs.putInt("daily_$day", stars) }
                        else kit.prefs.setStars(level, stars)
                        Wallet.add(kit, won); kit.sound.play("win"); kit.sound.buzz(40)
                    } else kit.sound.play("error")
                    result = stars to won
                }
            }, quit = ::leave)
        }
        play(run)
    }
    result?.let { (stars, won) ->
        if (stars > 0) Confetti(listOf(kit.p.primary, kit.p.secondary, kit.p.accent, Color.White))
        PopupPanel({}, dismissible = false) {
            Title(if (stars == 0) "So close!" else listOf("Well done!", "Great work!", "Perfect!")[stars - 1])
            if (stars > 0) Stars(stars)
            Text(if (won > 0) "💰 +$won coins" else if (stars == 0) "Have another go" else " ", style = Kid.copy(fontSize = 18.sp), modifier = Modifier.testTag(if (stars > 0) "result" else "result_fail"))
            fun go(f: () -> Unit) { result = null; kit.ads.levelBreak(kit.activity, f) }
            if (stars > 0 && level in 1 until total) BigButton("Next", kit.p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 22, tag = "result_next") { go { attempt++; level++ } }
            BigButton(if (stars == 0) "Try again" else "Play again", kit.p.accent.darker(.1f), Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 19, tag = "result_again") { go { attempt++ } }
            BigButton(if (level == 0) "Menu" else "Map", kit.p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 19, tag = "result_map") { go { leave() } }
        }
    }
}

@Composable
private fun SagaMap(worlds: List<World>, per: Int, exit: () -> Unit, pick: (Int) -> Unit) {
    val kit = LocalKit.current; val p = kit.p
    val total = worlds.size * per
    val stars = remember { IntArray(total + 1) { if (it == 0) 0 else kit.prefs.stars(it) } }
    val first = (1..total).firstOrNull { stars[it] == 0 } ?: total
    var panel by remember { mutableStateOf(false) }
    val grid = rememberLazyGridState(initialFirstVisibleItemIndex = ((first - 1) + (first - 1) / per - 5).coerceAtLeast(0))
    BackHandler(onBack = exit)
    GameBackground(p) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "levels_back", onClick = exit)
                Text("⭐ ${stars.sum()}   💰 ${Wallet.coins(kit)}", style = Kid.copy(color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center), modifier = Modifier.weight(1f))
                RoundButton("🏆", p.secondary, size = 48.dp, tag = "trophies") { kit.sound.play("click"); panel = true }
            }
            LazyVerticalGrid(GridCells.Fixed(5), state = grid, modifier = Modifier.weight(1f).testTag("levels"), contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                worlds.forEachIndexed { w, world ->
                    item(span = { GridItemSpan(5) }) {
                        val range = w * per + 1..(w + 1) * per
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(world.bottom).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(world.emoji, fontSize = 30.sp)
                            Text(world.name, style = Kid.copy(color = Color.White, fontSize = 20.sp), modifier = Modifier.weight(1f).padding(start = 10.dp))
                            Text("${range.sumOf { stars[it] }}/${per * 3} ★", style = Kid.copy(color = Color.White, fontSize = 15.sp))
                        }
                    }
                    items(per) { i -> val n = w * per + i + 1; LevelBubble(n, n == 1 || stars[n - 1] > 0, stars[n], n == first) { kit.sound.play("click"); pick(n) } }
                }
            }
            kit.ads.Banner()
        }
    }
    if (panel) PopupPanel({ panel = false }) {
        Title("Trophies", size = 24)
        trophies(kit, total).forEach { t ->
            Text("${if (t.won) t.emoji else "🔒"}  ${t.title}  ${minOf(t.have, t.need)}/${t.need}", style = Kid.copy(fontSize = 15.sp, color = if (t.won) Color(0xFF2E7D32) else Color(0xFF6B6580)), modifier = Modifier.fillMaxWidth())
        }
        BigButton("OK", p.primary, Modifier.fillMaxWidth(), height = 50.dp, fontSize = 19, tag = "trophies_ok") { panel = false }
    }
}

/** Top bar for a level: back, name, a status line and helper buttons. */
@Composable
fun SagaBar(run: Run, status: String, statusTag: String, helpers: @Composable () -> Unit = {}) {
    val p = LocalKit.current.p
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RoundButton("◀️", p.primary, size = 48.dp, tag = "level_back", onClick = run.quit)
        Column(Modifier.weight(1f)) {
            Text(if (run.n == 0) "Daily · ${run.world.name}" else "${run.world.name} · ${run.n}", style = Kid.copy(fontSize = 18.sp))
            Text(status, style = Kid.copy(fontSize = 15.sp, color = Color(0xFF4A4360)), modifier = Modifier.testTag(statusTag))
        }
        helpers()
    }
}
