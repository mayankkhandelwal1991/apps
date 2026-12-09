package com.mayank.balancescale

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
fun blockColor(b: Int) = when (b) { 1 -> Color(0xFF42A5F5); 2 -> Color(0xFF66BB6A); 5 -> Color(0xFFFFA726); else -> Color(0xFFAB47BC) }

/** Geometry of the scale for a canvas of [w] x [h] at beam angle [deg] (positive = right side down). */
class Rig(w: Float, h: Float, deg: Float) {
    val pivot = Offset(w / 2, h * .3f)
    val half = w * .36f
    private val a = Math.toRadians(deg.toDouble()).toFloat()
    val leftEnd = pivot + Offset(-cos(a) * half, -sin(a) * half)
    val rightEnd = pivot + Offset(cos(a) * half, sin(a) * half)
    val drop = h * .3f
    val panW = w * .3f
    fun pan(left: Boolean) = (if (left) leftEnd else rightEnd) + Offset(0f, drop)
}

fun DrawScope.scaleArt(rig: Rig, level: Boolean) {
    val w = size.width; val h = size.height
    // stand
    drawPath(Path().apply { moveTo(rig.pivot.x - w * .14f, h * .96f); lineTo(rig.pivot.x + w * .14f, h * .96f); lineTo(rig.pivot.x + w * .05f, h * .88f); lineTo(rig.pivot.x - w * .05f, h * .88f); close() }, Color(0xFF6D4C41))
    drawLine(Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFFB8860B))), rig.pivot, Offset(rig.pivot.x, h * .9f), w * .03f)
    // beam
    drawLine(Color(0xFF8D6E63), rig.leftEnd, rig.rightEnd, w * .025f, StrokeCap.Round)
    drawLine(Color(0xFFBCAAA4), rig.leftEnd, rig.rightEnd, w * .01f, StrokeCap.Round)
    // needle and dial
    drawArc(Color.White, 200f, 140f, true, rig.pivot - Offset(w * .08f, w * .08f), Size(w * .16f, w * .16f))
    drawLine(if (level) Color(0xFF43A047) else Color(0xFFE53935), rig.pivot, rig.pivot + (rig.rightEnd - rig.leftEnd).let { Offset(it.y, -it.x) } / (rig.half * 2) * (w * .075f), w * .008f, StrokeCap.Round)
    drawCircle(Color(0xFFFFC107), w * .025f, rig.pivot)
    // strings and pans
    for (left in listOf(true, false)) {
        val end = if (left) rig.leftEnd else rig.rightEnd; val pan = rig.pan(left)
        drawLine(Color(0xFF8D6E63), end, pan + Offset(-rig.panW / 2, 0f), 3f); drawLine(Color(0xFF8D6E63), end, pan + Offset(rig.panW / 2, 0f), 3f)
        drawArc(Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFB8860B)), pan.y, pan.y + rig.panW * .3f), 0f, 180f, true, pan - Offset(rig.panW / 2, rig.panW * .15f), Size(rig.panW, rig.panW * .3f))
        drawRoundRect(Color(0xFFFFD54F), pan - Offset(rig.panW / 2, 3f), Size(rig.panW, 6f), CornerRadius(3f))
    }
}

@Composable
fun BalanceGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val s = remember { Scale(Levels.level(n, today)) }
    val lv = s.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }      // red note until the child does something new (note cleared)
    var busy by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf<Round?>(lv.rounds.first()) }     // what the pans show (stays during the finish)
    var shownRight by remember { mutableStateOf<List<Int>>(emptyList()) }
    var panel by remember { mutableStateOf(false) }
    val tilt = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "p")
    BackHandler(onBack = onLevels)

    fun target(d: Int) = (-d * 2.2f).coerceIn(-16f, 16f)        // left heavier (d > 0) tips left down
    fun ask() {
        when (val r = s.current) {
            is Round.Balance -> speaker.say(if (r.hidden) "How heavy is the mystery box? Add blocks until the scale is level." else "The ${r.load.name.lowercase()} weighs ${r.weight}. Add blocks to balance the scale!")
            is Round.Heavier -> speaker.say("Which is heavier, the ${r.a.title} or the ${r.b.title}?")
            null -> {}
        }
    }
    LaunchedEffect(Unit) { tilt.snapTo(target(s.diff)); delay(500); ask() }

    fun settle() = scope.launch { tilt.animateTo(target(s.diff), spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }

    fun advance(msg: String) {
        busy = true; note = null; bad = false; kit.sound.play("ding"); kit.sound.play("star"); speaker.say(msg)
        scope.launch {
            delay(2_600)
            shown = s.current; shownRight = emptyList(); tilt.snapTo(target(s.diff)); busy = false; tick++
            if (s.done) {
                if (n == Levels.DAILY) { if (s.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", s.stars) } else kit.prefs.setStars(n, s.stars)
                kit.sound.play("complete"); speaker.say("Perfectly balanced!"); delay(1_400); kit.sound.play("win"); panel = true
            } else ask()
        }
    }

    fun add(b: Int) {
        if (busy) return
        val r = s.current as? Round.Balance ?: return
        val res = s.add(b)
        if (res == Move.IGNORED) return
        kit.sound.play("clunk", .8f + b * .03f); shownRight = shownRight + b
        if (res == Move.BALANCED) { scope.launch { tilt.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }; advance(if (r.hidden) "Level! The mystery box weighs ${r.weight}." else "Level! ${r.weight} on each side.") }
        else settle()
        note = null; bad = false; tick++
    }
    fun remove(i: Int) {
        if (busy) return
        val r = s.current as? Round.Balance ?: return
        val res = s.remove(i)
        if (res == Move.IGNORED) return
        kit.sound.play("tap"); shownRight = shownRight.toMutableList().also { it.removeAt(i) }
        if (res == Move.BALANCED) { scope.launch { tilt.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }; advance("Level! ${r.weight} on each side.") } else settle()
        tick++
    }
    fun pick(t: Thing) {
        if (busy) return
        val r = s.current as? Round.Heavier ?: return
        when (s.pick(t)) {
            Move.RIGHT -> {
                val other = if (t == r.a) r.b else r.a
                scope.launch { tilt.animateTo(if (t == r.a) -16f else 16f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)); kit.sound.play("clunk") }
                advance("Yes! A ${t.title} is heavier than a ${other.title}.")
            }
            Move.WRONG -> { bad = true; note = "Hmm, think again! Which one would be harder to lift?"; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) } }
            else -> {}
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE8EAF6), Color(0xFF9FA8DA))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "scale_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily balance" else "Balance $n", style = Kid.copy(color = Ink, fontSize = 21.sp))
                    Text("Round ${minOf(s.round + 1, Levels.ROUNDS)} of ${Levels.ROUNDS}", style = Kid.copy(color = Color(0xFF3949AB), fontSize = 14.sp), modifier = Modifier.testTag("round_${s.round}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            @Suppress("UNUSED_EXPRESSION") tick
            val r = shown
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 60.dp).offset(x = shake.value.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(10.dp), contentAlignment = Alignment.Center) {
                if (!busy) Box(Modifier.testTag("ready"))
                val text = note ?: when (r) {
                    is Round.Balance -> if (r.hidden) "Mystery box! Add blocks until the scale is level." else "Balance the ${r.load.name.lowercase()}: it weighs ${r.weight}. Right side: ${shownRight.sum()}"
                    is Round.Heavier -> if (busy) "${r.a.emoji} ${r.a.title}: about ${kg(r.a.kg)}   ${r.b.emoji} ${r.b.title}: about ${kg(r.b.kg)}" else "Which is heavier?"
                    null -> "All balanced!"
                }
                Text(text, style = Kid.copy(fontSize = 16.sp, color = if (bad) Color(0xFFD32F2F) else Ink), textAlign = TextAlign.Center,
                    modifier = Modifier.testTag(if (bad) "wrong" else "note"))
                Box(Modifier.testTag(if (r is Round.Heavier) "heavy_${s.round}" else "balance_${s.round}"))      // which round, while a hint shows too
            }
            // the scale
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(10.dp)) {
                val dens = LocalDensity.current.density
                val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
                val rig = Rig(w, h, tilt.value)
                @Suppress("UNUSED_EXPRESSION") tick
                Canvas(Modifier.fillMaxSize().testTag("scale")) { scaleArt(rig, kotlin.math.abs(tilt.value) < .5f) }
                Box(Modifier.testTag(when { s.diff > 0 -> "tilt_LEFT"; s.diff < 0 -> "tilt_RIGHT"; else -> "tilt_LEVEL" }))
                val lp = rig.pan(true); val rp = rig.pan(false)
                when (r) {
                    is Round.Balance -> {
                        Column(Modifier.offset((lp.x / dens - 50).dp, (lp.y / dens - 96).dp).size(100.dp, 96.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            if (r.hidden) Box(Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF6D4C41)), contentAlignment = Alignment.Center) { Text("?", style = Kid.copy(fontSize = 36.sp, color = Color.White)) }
                            else { Text(r.load.emoji, fontSize = 50.sp)
                                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFEB3B)).padding(horizontal = 8.dp)) { Text("${r.weight}", style = Kid.copy(fontSize = 18.sp, color = Ink)) } }
                        }
                        // stacked blocks on the right pan, tap one to take it off
                        Box(Modifier.offset((rp.x / dens - 60).dp, (rp.y / dens - 130).dp).size(120.dp, 130.dp)) {
                            for ((i, b) in shownRight.withIndex()) {
                                val row = i / 4; val col = i % 4
                                Box(Modifier.align(Alignment.BottomStart).offset((col * 29 + 2).dp, (-row * 26).dp).size(28.dp, 25.dp).clip(RoundedCornerShape(5.dp)).background(blockColor(b))
                                    .border(1.dp, Color.White, RoundedCornerShape(5.dp)).clickable { remove(i) }.testTag("pan_$i"), contentAlignment = Alignment.Center) {
                                    Text("$b", style = Kid.copy(fontSize = 13.sp, color = Color.White))
                                }
                            }
                        }
                    }
                    is Round.Heavier -> for ((t, pan) in listOf(r.a to lp, r.b to rp)) {
                        Column(Modifier.offset((pan.x / dens - 55).dp, (pan.y / dens - 100).dp).size(110.dp, 100.dp).clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = .001f + if (!busy) .25f * pulse else 0f)).clickable { pick(t) }.testTag("pick_${t.name}"),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Text(t.emoji, fontSize = 52.sp); Text(t.title, style = Kid.copy(fontSize = 13.sp, color = Ink))
                        }
                    }
                    null -> {}
                }
            }
            // blocks to add
            @Suppress("UNUSED_EXPRESSION") tick
            if (s.current is Round.Balance) Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (b in lv.blocks) Box(Modifier.weight(1f).height(68.dp).shadow(6.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(blockColor(b).copy(alpha = .8f), blockColor(b)))).border(3.dp, Color.White, RoundedCornerShape(16.dp))
                    .clickable { add(b) }.testTag("block_$b"), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$b", style = Kid.copy(fontSize = 28.sp, color = Color.White)); Text("block", style = Kid.copy(fontSize = 11.sp, color = Color.White)) }
                }
            } else Spacer(Modifier.height(92.dp))
        }
        if (s.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good weighing!", "Great balancer!", "Balance master!")[s.stars - 1])
        Stars(s.stars)
        Text("⚖️", fontSize = 44.sp)
        Text(if (s.mistakes == 0 && s.extra == 0) "Perfect!" else "${s.mistakes} oops, ${s.extra} extra moves", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next balance", p.secondary, Modifier.fillMaxWidth(), emoji = "⚖️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Balances", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

fun kg(x: Double): String = when {
    x < .001 -> "less than a gram"
    x < 1 -> "${(x * 1000).toInt()} grams"
    x >= 1000 -> "${"%,d".format(x.toLong())} kg"
    else -> "${x.toInt()} kg"
}

/** Drawn logo: a gently rocking scale. */
@Composable
fun LogoScale(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val a by inf.animateFloat(-8f, 8f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "a")
    Canvas(modifier.size(180.dp, 130.dp)) { scaleArt(Rig(size.width, size.height, a), false) }
}
