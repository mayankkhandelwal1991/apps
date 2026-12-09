package com.mayank.recyclehero

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.Kid
import com.mayank.gamekit.LevelSelect
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.PopupPanel
import com.mayank.gamekit.RoundButton
import com.mayank.gamekit.Stars
import com.mayank.gamekit.Title
import com.mayank.gamekit.rememberSpeaker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
fun binColor(b: Bin) = when (b) { Bin.PAPER -> Color(0xFF1E88E5); Bin.PLASTIC -> Color(0xFFFDD835); Bin.GLASS -> Color(0xFF43A047); Bin.FOOD -> Color(0xFF8D6E63); Bin.METAL -> Color(0xFF90A4AE) }

/** A wheelie bin with an open lid ([lid] 0 closed .. 1 open) and the recycling arrows. */
fun DrawScope.wheelieBin(c: Color, lid: Float) {
    val w = size.width; val h = size.height
    val body = Path().apply { moveTo(w * .1f, h * .28f); lineTo(w * .9f, h * .28f); lineTo(w * .82f, h * .92f); lineTo(w * .18f, h * .92f); close() }
    drawPath(body, Brush.verticalGradient(listOf(c, c.copy(red = c.red * .75f, green = c.green * .75f, blue = c.blue * .75f)), h * .28f, h * .92f))
    for (k in 1..3) drawLine(Color.Black.copy(alpha = .12f), Offset(w * (.1f + .2f * k), h * .34f), Offset(w * (.12f + .19f * k), h * .86f), w * .03f)
    drawCircle(Color(0xFF263238), w * .07f, Offset(w * .25f, h * .93f)); drawCircle(Color(0xFF263238), w * .07f, Offset(w * .75f, h * .93f))
    // recycle mark: three chasing arcs
    val rc = Offset(w * .5f, h * .6f); val rr = w * .16f
    for (k in 0 until 3) drawArc(Color.White, k * 120f + 10f, 90f, false, rc - Offset(rr, rr), Size(rr * 2, rr * 2), style = Stroke(w * .045f))
    // lid hinged at the back
    val lift = h * .16f * lid
    drawRoundRect(c.copy(red = c.red * .85f, green = c.green * .85f, blue = c.blue * .85f), Offset(w * .04f, h * .2f - lift), Size(w * .92f, h * .1f), CornerRadius(w * .04f))
    drawRoundRect(Color.Black.copy(alpha = .2f), Offset(w * .42f, h * .16f - lift), Size(w * .16f, h * .05f), CornerRadius(w * .02f))
}

@Composable
fun RecycleGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val y = remember { Yard(Levels.level(n, today)) }
    val lv = y.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var drag by remember { mutableStateOf<Offset?>(null) }      // finger offset from the item's belt position, in px
    var flyTo by remember { mutableStateOf<Bin?>(null) }
    var openBin by remember { mutableStateOf<Bin?>(null) }
    var flyItem by remember { mutableStateOf<Junk?>(null) }
    val belt = remember { Animatable(0f) }
    val fly = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val roll by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(700, easing = LinearEasing)), label = "r")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "b")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(300); speaker.say("Sort the rubbish! Flick each thing into the right bin.") }

    fun finish() = scope.launch {
        if (n == Levels.DAILY) { if (y.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", y.stars) } else kit.prefs.setStars(n, y.stars)
        kit.sound.play("complete"); speaker.say("You are a recycling hero!"); delay(1_400); kit.sound.play("win"); panel = true
    }

    fun toss(bin: Bin?) {
        if (busy || y.done) return
        val item = y.item!!
        busy = true; drag = null
        val res = y.toss(bin)
        flyItem = item; flyTo = bin
        scope.launch {
            if (bin != null) { openBin = bin; kit.sound.play("whoosh"); fly.snapTo(0f); fly.animateTo(1f, tween(380)) }
            when (res) {
                Toss.RIGHT -> {
                    kit.sound.play("clang"); kit.sound.play(if (y.streak > 0 && y.streak % 5 == 0) "star" else "pop")
                    note = null
                    if (y.streak > 0 && y.streak % 3 == 0) speaker.say(item.fact)
                }
                Toss.WRONG -> {
                    bad = true; kit.sound.play("error"); kit.sound.buzz(25)
                    note = "Oops! The ${item.title} goes in ${item.bin.title}."; speaker.say(note!!)
                    shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }); delay(700); bad = false
                }
                Toss.MISSED -> { kit.sound.play("tap"); note = "Too slow! The ${item.title} goes in ${item.bin.title}."; speaker.say(note!!); delay(900) }
                else -> {}
            }
            delay(200); openBin = null; flyItem = null; flyTo = null; fly.snapTo(0f); busy = false; tick++
            if (y.done) finish()
        }
    }

    // the belt carries each new item across; reaching the end is a miss
    LaunchedEffect(tick, busy) {
        if (busy || y.done) return@LaunchedEffect
        val at = y.index
        belt.snapTo(0f)
        belt.animateTo(1f, tween(lv.speedMs.toInt(), easing = LinearEasing))
        if (y.index == at && !busy && drag == null) toss(null)
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFB3E5FC), Color(0xFFDCEDC8), Color(0xFF9CCC65))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "yard_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily sort" else "Recycle yard $n", style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("♻️ ${y.right}   ✖ ${y.wrong + y.missed}   left ${lv.items.size - y.index}", style = Kid.copy(color = Color(0xFF2E7D32), fontSize = 14.sp), modifier = Modifier.testTag("right_${y.right}"))
                }
                Text("🦸", fontSize = 38.sp, modifier = Modifier.offset(y = (if (y.streak >= 3) bob * 5 else 0f).dp).scale(if (y.streak >= 3) 1.15f else 1f))
                if (y.streak >= 3) Text("x${y.streak}", style = Kid.copy(fontSize = 16.sp, color = Color(0xFFFF6F00)), modifier = Modifier.testTag("streak_${y.streak}"))
            }
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(52.dp).offset(x = shake.value.dp).clip(RoundedCornerShape(16.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White.copy(alpha = .85f)).padding(8.dp), contentAlignment = Alignment.Center) {
                @Suppress("UNUSED_EXPRESSION") tick
                if (!busy && !y.done) Box(Modifier.testTag("ready"))
                Text(note ?: y.item?.let { "Where does the ${it.title} go?" } ?: "All sorted!", style = Kid.copy(fontSize = 15.sp, color = if (bad) Color(0xFFD32F2F) else Ink),
                    textAlign = TextAlign.Center, modifier = Modifier.testTag(if (bad) "wrong" else if (note != null) "note" else "ask"))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val dens = LocalDensity.current.density
                val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
                val beltY = h * .22f
                val binW = w / lv.bins.size
                val binH = minOf(h * .34f, binW * 1.25f)
                val binTop = h - binH - 8 * dens
                fun binCenter(i: Int) = Offset(binW * (i + .5f), binTop + binH * .3f)
                val itemPos = Offset(w * (.06f + .88f * belt.value), beltY - 34 * dens)
                @Suppress("UNUSED_EXPRESSION") tick
                Box(Modifier.fillMaxSize().testTag("yard").pointerInput(lv) {
                    var start = Offset.Zero; var tracking = false
                    detectDragGestures(
                        onDragStart = { pos ->
                            val ip = Offset(size.width * (.06f + .88f * belt.value), size.height * .22f - 34 * density)
                            tracking = !busy && !y.done && hypot(pos.x - ip.x, pos.y - ip.y) < 90 * density
                            if (tracking) { start = ip; drag = pos - ip }
                        },
                        onDrag = { ch, d -> if (tracking) { ch.consume(); drag = (drag ?: Offset.Zero) + d } },
                        onDragEnd = {
                            if (!tracking) return@detectDragGestures
                            tracking = false
                            val v = drag ?: Offset.Zero
                            if (v.y < 30 * density) { drag = null; if (belt.value >= .999f) toss(null); return@detectDragGestures }
                            // follow the flick line down to the bins and choose the closest one
                            val reach = (size.height - size.height * .17f) - start.y
                            val hitX = start.x + v.x * (reach / v.y)
                            val i = ((hitX / (size.width / lv.bins.size)).toInt()).coerceIn(0, lv.bins.lastIndex)
                            toss(lv.bins[i])
                        },
                        onDragCancel = { tracking = false; drag = null },
                    )
                }) {
                    // conveyor belt
                    Canvas(Modifier.fillMaxSize()) {
                        drawRoundRect(Color(0xFF455A64), Offset(0f, beltY), Size(size.width, 22 * dens), CornerRadius(11 * dens))
                        val step = 28 * dens
                        var x = -step + roll * step
                        while (x < size.width) { drawLine(Color(0xFF78909C), Offset(x, beltY + 3 * dens), Offset(x + 10 * dens, beltY + 19 * dens), 3 * dens); x += step }
                        for (k in 0..6) drawCircle(Color(0xFF263238), 6 * dens, Offset(size.width * k / 6f, beltY + 11 * dens))
                        // a dotted guide from the item while dragging
                        drag?.let { d -> val a = itemPos + Offset(0f, 24 * dens); val b = itemPos + d
                            for (k in 0..10) drawCircle(Color.White.copy(alpha = .7f), 3 * dens, a + (b - a) * (k / 10f)) }
                    }
                    // bins
                    Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 8.dp)) {
                        for (b in lv.bins) Column(Modifier.weight(1f).clickable { toss(b) }.testTag("bin_${b.name}"), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size((binW / dens * .82f).dp, (binH / dens - 20).dp), contentAlignment = Alignment.Center) {
                                Canvas(Modifier.fillMaxSize()) { wheelieBin(binColor(b), if (openBin == b) 1f else 0f) }
                                Text(b.emoji, fontSize = 22.sp, modifier = Modifier.offset(y = (-6).dp))
                            }
                            Text(b.title, style = Kid.copy(fontSize = 13.sp, color = Ink))
                        }
                    }
                    // the item on the belt (or flying)
                    val item = flyItem ?: y.item
                    if (item != null) {
                        val target = flyTo?.let { binCenter(lv.bins.indexOf(it)) }
                        val pos = when {
                            target != null -> itemPos + (target - itemPos) * fly.value + Offset(0f, -120 * dens * fly.value * (1 - fly.value))
                            flyItem != null -> itemPos + Offset(0f, 60 * dens * fly.value)
                            else -> itemPos + (drag ?: Offset.Zero)
                        }
                        Box(Modifier.offset((pos.x / dens - 32).dp, (pos.y / dens - 32).dp).size(64.dp).scale(1f - .5f * fly.value).rotate(fly.value * 360f)
                            .shadow(if (drag != null) 10.dp else 4.dp, CircleShape).clip(CircleShape).background(Color.White).testTag("item_${y.index}"), contentAlignment = Alignment.Center) {
                            Text(item.emoji, fontSize = 36.sp)
                        }
                    }
                }
            }
        }
        if (y.done && panel) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good sorting!", "Great recycler!", "Recycle hero!")[y.stars - 1])
        Stars(y.stars)
        Text("♻️", fontSize = 44.sp)
        Text("${y.right} sorted, best streak ${y.best}", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next yard", p.secondary, Modifier.fillMaxWidth(), emoji = "♻️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Yards", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a green bin with its lid bobbing open. */
@Composable
fun LogoBin(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val lid by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "l")
    Canvas(modifier.size(110.dp, 140.dp)) { wheelieBin(Color(0xFF43A047), lid) }
}
