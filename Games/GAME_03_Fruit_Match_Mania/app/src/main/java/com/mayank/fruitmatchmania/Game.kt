package com.mayank.fruitmatchmania

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

const val DAILY = -1

@Composable
fun FruitGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf(if (daily) DAILY else null) }
    when (val lv = playing) {
        null -> LevelSelect(Levels.COUNT, onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> key(lv) { Match(lv, onLevels = { if (lv == DAILY) exit() else playing = null }, onNext = { playing = it }) }
    }
}

private class Burst(val id: Int, val cell: Int, val color: Color)

@Composable
private fun Match(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val scope = rememberCoroutineScope()
    val today = remember { System.currentTimeMillis() / 86_400_000L }
    var round by remember { mutableIntStateOf(0) }
    val level = remember { if (levelNo == DAILY) Levels.daily(today) else Levels.level(levelNo) }
    val engine = remember(round) { Engine(Levels.W, Levels.H, level.kinds, level.seed + round * 7_777L) }
    var board by remember(round) { mutableStateOf(engine.deal()) }
    var moves by remember(round) { mutableIntStateOf(level.moves) }
    val need = remember(round) { mutableStateMapOf<Int, Int>().apply { putAll(level.goals) } }
    val spawnFrom = remember(round) { mutableStateMapOf<Int, Int>() }
    var clearing by remember(round) { mutableStateOf(emptySet<Int>()) }
    val bursts = remember(round) { mutableStateListOf<Burst>() }
    var burstId by remember { mutableIntStateOf(0) }
    var selected by remember(round) { mutableStateOf<Int?>(null) }
    var busy by remember(round) { mutableStateOf(false) }
    var hint by remember(round) { mutableStateOf<Pair<Int, Int>?>(null) }
    var combo by remember(round) { mutableStateOf<Pair<Int, String>?>(null) }
    var won by remember(round) { mutableStateOf(false) }
    var outOfMoves by remember(round) { mutableStateOf(false) }
    var stars by remember(round) { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var activity by remember(round) { mutableIntStateOf(0) }     // bumps on every touch, restarts the hint timer
    BackHandler { if (!won && !outOfMoves) paused = true }

    // Idle hint: after 5 s without a move the two fruits of a good swap wiggle.
    LaunchedEffect(activity, busy, board, won, outOfMoves, paused) {
        hint = null
        if (busy || won || outOfMoves || paused) return@LaunchedEffect
        delay(5_000); hint = board.moves().firstOrNull()
    }

    fun swap(a: Int, b: Int) {
        if (busy || won || outOfMoves || !board.adjacent(a, b)) return
        busy = true; selected = null; hint = null; activity++
        val start = board
        scope.launch {
            kit.sound.play("tap")
            board = start.swapped(a, b); delay(190)
            val steps = engine.play(start, a, b)
            if (steps.isEmpty()) {
                kit.sound.play("error", 1.1f); kit.sound.buzz(40)
                board = start; delay(200); busy = false; return@launch
            }
            moves--
            steps.forEachIndexed { k, s ->
                clearing = s.cleared + s.made.keys
                kit.sound.play("pop", 1f + k * 0.12f)
                val before = board
                for (c in s.cleared) before.cells[c]?.let { bursts += Burst(burstId++, c, FruitColors[it.kind]) }
                for ((kind, n) in s.collected.withIndex()) if (n > 0 && kind in need) need[kind] = maxOf(0, need[kind]!! - n)
                if (k >= 1) combo = k to listOf("Sweet!", "Juicy!", "Fruity!", "Fruitastic!", "Wow!")[minOf(k - 1, 4)]
                if (s.made.isNotEmpty()) kit.sound.play("hint")
                delay(230)
                for ((id, row) in s.spawnedFrom) spawnFrom[id] = row
                for ((cell, t) in s.made) spawnFrom[t.id] = cell / Levels.W
                board = s.board; clearing = emptySet()
                delay(300)
                kit.sound.play("drop", 0.9f + k * 0.05f)
            }
            if (need.values.all { it == 0 }) {
                stars = Levels.stars(moves, level.moves)
                if (levelNo == DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) }
                else kit.prefs.setStars(levelNo, stars)
                delay(250); won = true; kit.sound.play("win")
            } else if (moves == 0) {
                delay(200); outOfMoves = true; kit.sound.play("error", .8f)
            } else if (board.moves().isEmpty()) {
                combo = 99 to "Shuffle!"; delay(300); board = engine.shuffle(board)
            }
            busy = false
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("⏸️", p.primary, size = 50.dp, tag = "btn_pause") { kit.sound.play("click"); paused = true }
                Spacer(Modifier.width(10.dp))
                Text(if (levelNo == DAILY) "Daily fruit" else "Level $levelNo", style = Kid.copy(color = Color.White, fontSize = 24.sp), modifier = Modifier.weight(1f))
                MovesBadge(moves)
            }
            Spacer(Modifier.height(10.dp))
            GoalBar(level.goals.keys.toList(), need)
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val cell = minOf(maxWidth / Levels.W, maxHeight / Levels.H)
                val cellPx = with(LocalDensity.current) { cell.toPx() }
                Box(
                    Modifier.size(cell * Levels.W, cell * Levels.H).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = .28f)).testTag("board")
                        .pointerInput(round) {
                            detectTapGestures { o ->
                                val i = (o.y / cellPx).toInt().coerceIn(0, Levels.H - 1) * Levels.W + (o.x / cellPx).toInt().coerceIn(0, Levels.W - 1)
                                activity++
                                val s = selected
                                when {
                                    s == null -> { selected = i; kit.sound.play("click") }
                                    s == i -> selected = null
                                    board.adjacent(s, i) -> swap(s, i)
                                    else -> { selected = i; kit.sound.play("click") }
                                }
                            }
                        }
                        .pointerInput(round) {
                            var from = -1; var acc = Offset.Zero; var used = false
                            detectDragGestures(
                                onDragStart = { o -> from = (o.y / cellPx).toInt().coerceIn(0, Levels.H - 1) * Levels.W + (o.x / cellPx).toInt().coerceIn(0, Levels.W - 1); acc = Offset.Zero; used = false },
                                onDrag = { ch, d ->
                                    ch.consume(); acc += d
                                    if (!used && maxOf(abs(acc.x), abs(acc.y)) > cellPx * .35f) {
                                        used = true
                                        val c = from % Levels.W; val r = from / Levels.W
                                        val to = if (abs(acc.x) > abs(acc.y)) { if (acc.x > 0 && c < Levels.W - 1) from + 1 else if (acc.x < 0 && c > 0) from - 1 else -1 }
                                        else { if (acc.y > 0 && r < Levels.H - 1) from + Levels.W else if (acc.y < 0 && r > 0) from - Levels.W else -1 }
                                        if (to >= 0) swap(from, to)
                                    }
                                },
                            )
                        },
                ) {
                    // checker cells + test handles (no input of their own)
                    Canvas(Modifier.fillMaxSize()) {
                        for (i in 0 until Levels.W * Levels.H) if ((i / Levels.W + i % Levels.W) % 2 == 0)
                            drawRect(Color.White.copy(alpha = .18f), Offset((i % Levels.W) * cellPx, (i / Levels.W) * cellPx), androidx.compose.ui.geometry.Size(cellPx, cellPx))
                    }
                    for (i in 0 until Levels.W * Levels.H) Box(Modifier.offset(cell * (i % Levels.W), cell * (i / Levels.W)).size(cell).testTag("cell_$i"))
                    board.cells.forEachIndexed { i, t ->
                        if (t != null) key(t.id) {
                            FruitTile(t, i, cell, spawnFrom[t.id], i == selected, i in clearing, hint?.let { i == it.first || i == it.second } == true)
                        }
                    }
                    for (b in bursts) key(b.id) { JuiceBurst(b, cell) { bursts.remove(b) } }
                    combo?.let { (k, text) -> key(k, text) { ComboText(text) { combo = null } } }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        if (won) Confetti(FruitColors)
    }

    if (paused) PopupPanel({ paused = false }) {
        Title("Paused")
        BigButton("Resume", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "pause_resume") { paused = false }
        BigButton("Restart", p.primary, Modifier.fillMaxWidth(), emoji = "🔄", height = 52.dp, fontSize = 19, tag = "pause_restart") { paused = false; round++ }
        BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.accent.darker(0.15f), Modifier.fillMaxWidth(), emoji = "🏠", height = 52.dp, fontSize = 19, tag = "pause_levels") { paused = false; onLevels() }
    }
    if (outOfMoves) PopupPanel({}, dismissible = false) {
        Title("Out of moves!")
        Text("So close! Try again?", style = Kid.copy(fontSize = 18.sp, color = Color(0xFF6B6580)))
        BigButton("Try again", p.secondary, Modifier.fillMaxWidth(), emoji = "🔄", height = 56.dp, fontSize = 21, tag = "lose_retry") { round++ }
        if (kit.ads.rewardedReady) BigButton("+5 moves (watch a video)", p.accent.darker(0.1f), Modifier.fillMaxWidth(), height = 52.dp, fontSize = 16, tag = "lose_more") {
            kit.ads.showRewarded(kit.activity, onReward = { moves += 5; outOfMoves = false }, onUnavailable = {})
        }
        BigButton(if (levelNo == DAILY) "Menu" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🏠", height = 50.dp, fontSize = 18, tag = "lose_levels") { onLevels() }
    }
    if (won) {
        LaunchedEffect(Unit) { repeat(stars) { delay(380); kit.sound.play("star", 1f + it * .12f) } }
        PopupPanel({}, dismissible = false) {
            Title(when (stars) { 3 -> "Fruitastic!"; 2 -> "Juicy win!"; else -> "You did it!" })
            Stars(stars)
            Text("$moves moves left", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)))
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

@Composable
private fun MovesBadge(moves: Int) {
    val low = moves <= 3
    val t = rememberInfiniteTransition(label = "mv")
    val pulse by t.animateFloat(1f, if (low) 1.12f else 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "pulse")
    val bump = remember { Animatable(1f) }
    LaunchedEffect(moves) { bump.snapTo(1.25f); bump.animateTo(1f, spring(0.4f)) }
    Column(Modifier.graphicsLayer { scaleX = pulse * bump.value; scaleY = pulse * bump.value }.size(68.dp).shadow(6.dp, CircleShape).clip(CircleShape)
        .background(if (low) Color(0xFFFF4D6D) else Color.White), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("$moves", style = Kid.copy(fontSize = 26.sp, color = if (low) Color.White else Color(0xFFFF5A6E)), modifier = Modifier.testTag("moves"))
        Text("moves", style = Kid.copy(fontSize = 11.sp, color = if (low) Color.White else Color(0xFF8E8AA0)))
    }
}

@Composable
private fun GoalBar(kinds: List<Int>, need: Map<Int, Int>) {
    Row(Modifier.shadow(6.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White).padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Collect", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF8E8AA0)))
        for (k in kinds) {
            val left = need[k] ?: 0
            val bump = remember { Animatable(1f) }
            LaunchedEffect(left) { bump.snapTo(1.3f); bump.animateTo(1f, spring(0.35f)) }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.graphicsLayer { scaleX = bump.value; scaleY = bump.value }) {
                Canvas(Modifier.size(40.dp)) { drawFruit(k, center, size.minDimension * .45f, happy = left == 0) }
                Text(if (left == 0) "✓" else "$left", style = Kid.copy(fontSize = 22.sp, color = if (left == 0) Color(0xFF2ECC71) else Color(0xFF2B2140)),
                    modifier = Modifier.testTag("goal_$k"))
            }
        }
    }
}

/** One fruit: falls to its cell with a springy bounce, wiggles as a hint, shrinks and spins away when cleared. */
@Composable
private fun FruitTile(t: Tile, index: Int, cell: Dp, spawnRow: Int?, selected: Boolean, clearing: Boolean, hinting: Boolean) {
    val col = index % Levels.W; val row = index / Levels.W
    val x = remember { Animatable(col.toFloat()) }
    val y = remember { Animatable((spawnRow ?: row).toFloat()) }
    LaunchedEffect(col) { x.animateTo(col.toFloat(), spring(0.75f, Spring.StiffnessMediumLow)) }
    LaunchedEffect(row) { y.animateTo(row.toFloat(), spring(0.55f, Spring.StiffnessLow)) }
    val appear = remember { Animatable(if (t.special != Special.NONE && spawnRow != null) 0.2f else 1f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, spring(0.4f, 400f)) }
    val gone by animateFloatAsState(if (clearing) 0f else 1f, tween(220), label = "gone")
    val sel by animateFloatAsState(if (selected) 1.16f else 1f, spring(0.4f), label = "sel")
    val inf = rememberInfiniteTransition(label = "tile")
    val wig by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(160), RepeatMode.Reverse), label = "wig")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "spin")
    val density = LocalDensity.current
    val cellPx = with(density) { cell.toPx() }
    Canvas(
        Modifier.offset { IntOffset((x.value * cellPx).roundToInt(), (y.value * cellPx).roundToInt()) }.size(cell)
            .graphicsLayer {
                val s = gone * sel * appear.value
                scaleX = s; scaleY = s; alpha = gone.coerceIn(0f, 1f)
                rotationZ = (if (hinting) wig * 10f else 0f) + (1f - gone) * 90f
            }
    ) {
        val c = center; val r = size.minDimension * .42f
        if (selected) drawCircle(Color.White.copy(alpha = .55f), r * 1.15f, c)
        if (t.special == Special.RAINBOW) drawSpecial(Special.RAINBOW, t.kind, c, r, spin)
        else {
            drawFruit(t.kind, c, r, happy = selected || clearing)
            if (t.special != Special.NONE) drawSpecial(t.special, t.kind, c, r, spin)
        }
    }
}

/** Juice droplets flying out of a cleared fruit. */
@Composable
private fun JuiceBurst(b: Burst, cell: Dp, done: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(520)); done() }
    val col = b.cell % Levels.W; val row = b.cell / Levels.W
    Canvas(Modifier.offset(cell * col - cell / 2, cell * row - cell / 2).size(cell * 2)) {
        val c = center; val v = t.value
        for (k in 0 until 9) {
            val a = k * 2 * PI / 9 + b.id
            val d = size.minDimension * (.12f + .36f * v)
            drawCircle(b.color.copy(alpha = 1f - v), size.minDimension * (.06f * (1f - v * .6f)), c + Offset((d * cos(a)).toFloat(), (d * sin(a)).toFloat() + v * v * size.minDimension * .15f))
        }
        drawCircle(Color.White.copy(alpha = (1f - v) * .6f), size.minDimension * .25f * v, c)
    }
}

@Composable
private fun ComboText(text: String, done: () -> Unit) {
    val s = remember { Animatable(0.3f) }
    val a = remember { Animatable(1f) }
    LaunchedEffect(Unit) { s.animateTo(1.15f, spring(0.4f, 300f)); delay(350); a.animateTo(0f, tween(250)); done() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = Kid.copy(fontSize = 48.sp, color = Color.White, shadow = androidx.compose.ui.graphics.Shadow(Color(0xFFFF4D6D), Offset(4f, 5f), 8f)),
            modifier = Modifier.graphicsLayer { scaleX = s.value; scaleY = s.value; alpha = a.value; rotationZ = -6f })
    }
}

/** Drawn logo for splash and menu: three happy fruits. */
@Composable
fun LogoFruits(modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "logo")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "b")
    Canvas(modifier) {
        val r = size.minDimension * .2f
        drawFruit(1, Offset(size.width * .26f, size.height * .6f - b * r * .15f), r)
        drawFruit(3, Offset(size.width * .74f, size.height * .6f - (1 - b) * r * .15f), r)
        drawFruit(0, Offset(size.width * .5f, size.height * .45f - b * r * .2f), r * 1.15f, happy = true)
    }
}
