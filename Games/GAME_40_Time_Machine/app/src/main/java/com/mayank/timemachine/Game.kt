package com.mayank.timemachine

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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Brass = Color(0xFFD4A537)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** The time machine: a brass capsule with a glass dome, spinning dials and a glowing swirl. */
fun DrawScope.machine(t: Float, spin: Float, glow: Float) {
    val w = size.width; val h = size.height; val c = Offset(w / 2, h * .55f); val s = minOf(w, h) * .45f
    // portal swirl behind
    for (k in 0 until 5) {
        val r = s * (1.1f - k * .16f) * (1 + glow * .15f)
        drawArc(Color.hsv(((t * 40 + k * 60) % 360), .6f, 1f).copy(alpha = .25f + .35f * glow), spin * (if (k % 2 == 0) 1 else -1) + k * 40, 250f, false, c - Offset(r, r), Size(r * 2, r * 2), style = Stroke(s * .06f, cap = StrokeCap.Round))
    }
    // body
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF2C94C), Color(0xFFB8860B)), c.y - s * .2f, c.y + s * .55f), c + Offset(-s * .7f, -s * .15f), Size(s * 1.4f, s * .65f), CornerRadius(s * .3f))
    drawArc(Brush.verticalGradient(listOf(Color(0xCCB3E5FC), Color(0x8881D4FA)), c.y - s * .7f, c.y), 180f, 180f, true, c + Offset(-s * .5f, -s * .65f), Size(s, s))
    drawArc(Color.White.copy(alpha = .7f), 200f, 50f, false, c + Offset(-s * .4f, -s * .55f), Size(s * .8f, s * .8f), style = Stroke(s * .05f, cap = StrokeCap.Round))
    // pilot (a friendly round face)
    drawCircle(Color(0xFFFFCC80), s * .2f, c + Offset(0f, -s * .3f))
    drawCircle(Ink, s * .03f, c + Offset(-s * .07f, -s * .33f)); drawCircle(Ink, s * .03f, c + Offset(s * .07f, -s * .33f))
    drawArc(Ink, 20f, 140f, false, c + Offset(-s * .08f, -s * .32f), Size(s * .16f, s * .12f), style = Stroke(s * .025f, cap = StrokeCap.Round))
    // dials
    for (k in -1..1) {
        val dc = c + Offset(k * s * .4f, s * .17f)
        drawCircle(Color.White, s * .13f, dc); drawCircle(Color(0xFF6D4C41), s * .13f, dc, style = Stroke(s * .025f))
        rotate(spin * (2 + k) + k * 50, dc) { drawLine(Color(0xFFE53935), dc, dc + Offset(0f, -s * .1f), s * .025f, StrokeCap.Round) }
    }
    // lights
    for (k in 0 until 5) drawCircle(Color.hsv(((k * 70 + t * 200) % 360), .8f, 1f).copy(alpha = .6f + .4f * glow), s * .04f, c + Offset(-s * .5f + k * s * .25f, s * .42f))
    // legs
    drawLine(Color(0xFF6D4C41), c + Offset(-s * .5f, s * .5f), c + Offset(-s * .65f, s * .7f), s * .06f, StrokeCap.Round)
    drawLine(Color(0xFF6D4C41), c + Offset(s * .5f, s * .5f), c + Offset(s * .65f, s * .7f), s * .06f, StrokeCap.Round)
}

@Composable
fun TimeGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val tl = remember { Timeline(Levels.level(n, today)) }
    val lv = tl.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var wrong by remember { mutableStateOf(false) }
    var travel by remember { mutableStateOf<Moment?>(null) }
    var fresh by remember { mutableStateOf<Moment?>(null) }
    var panel by remember { mutableStateOf(false) }
    val warp = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(4_000, easing = LinearEasing)), label = "s")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "p")
    val scroll = rememberScrollState()
    BackHandler(onBack = onLevels)

    fun ask() { val m = tl.current ?: return; val at = if (lv.years) ", " + m.`when` else ""; speaker.say("${m.title}$at. Where does it go on the timeline?") }
    LaunchedEffect(Unit) { delay(500); speaker.say("Welcome aboard the time machine! Oldest things go at the top, newest at the bottom."); delay(3_800); ask() }

    fun place(gap: Int) {
        if (travel != null) return
        val m = tl.current ?: return
        when (tl.place(gap)) {
            Fit.TOO_EARLY, Fit.TOO_LATE -> {
                val later = tl.placed.getOrNull(gap)?.takeIf { it.ago > m.ago }
                val earlier = tl.placed.getOrNull(gap - 1)?.takeIf { it.ago < m.ago }
                note = when { later != null -> "Too early! ${m.title} came after ${later.title.lowercase()}."; earlier != null -> "Too late! ${m.title} came before ${earlier.title.lowercase()}."; else -> "Try another place." }
                wrong = true; kit.sound.play("error"); kit.sound.buzz(30); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 420; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }); wrong = false }
            }
            Fit.RIGHT, Fit.DONE -> {
                travel = m; fresh = m; note = null; kit.sound.play("warp"); kit.sound.buzz(30)
                scope.launch {
                    warp.snapTo(0f); warp.animateTo(1f, tween(900))
                    kit.sound.play("star"); speaker.say("${m.title}, ${m.`when`}. ${m.fact}")
                    delay(4_200); warp.animateTo(0f, tween(500)); travel = null; tick++
                    if (tl.done) {
                        if (n == Levels.DAILY) { if (tl.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", tl.stars) } else kit.prefs.setStars(n, tl.stars)
                        kit.sound.play("complete"); speaker.say("The timeline is complete!"); delay(1_800); kit.sound.play("win"); panel = true
                    } else ask()
                }
            }
            Fit.IGNORED -> {}
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF311B92), Color(0xFF5E35B1), Color(0xFF7E57C2))))) {
        // stars in the background
        Canvas(Modifier.fillMaxSize()) { for (k in 0 until 50) { val x = (k * 73 % 100) / 100f * size.width; val y = (k * 37 % 100) / 100f * size.height
            drawCircle(Color.White.copy(alpha = .2f + .3f * ((sin(t * 2 + k) + 1) / 2)), 1.5f + k % 3, Offset(x, y)) } }
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "time_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily trip" else "Trip $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text("On the timeline: ${tl.placed.size} of ${lv.moments.size}", style = Kid.copy(color = Brass, fontSize = 14.sp), modifier = Modifier.testTag("placed_${tl.placed.size}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            // the machine and the moment to place
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(130.dp).offset(x = shake.value.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(130.dp)) { machine(t, spin * (if (travel != null) 4f else 1f), if (travel != null) 1f else .3f * pulse) }
                val m = tl.current
                if (m != null && travel == null) Column(Modifier.weight(1f).shadow(8.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                    .background(if (wrong) Color(0xFFFFEBEE) else Color.White).padding(10.dp).testTag("now_${m.name}"), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(m.emoji, fontSize = 40.sp)
                    Text(m.title, style = Kid.copy(fontSize = 16.sp, color = Ink), textAlign = TextAlign.Center)
                    if (lv.years) Text(m.`when`, style = Kid.copy(fontSize = 13.sp, color = Color(0xFF7E57C2)))
                } else if (tl.done && travel == null) Text("Timeline complete!", style = Kid.copy(fontSize = 22.sp, color = Color.White), modifier = Modifier.weight(1f).testTag("complete"))
                else Spacer(Modifier.weight(1f))
            }
            @Suppress("UNUSED_EXPRESSION") tick
            Text(note ?: "Tap the gap where it belongs.", style = Kid.copy(fontSize = 15.sp, color = if (note != null) Color(0xFFFFCDD2) else Color(0xFFD1C4E9)), textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp).testTag(if (note != null) "wrong" else "tip"))
            // the timeline: oldest at the top
            @Suppress("UNUSED_EXPRESSION") tick
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp).verticalScroll(scroll).testTag("timeline")) {
                Text("⏳ Long, long ago", style = Kid.copy(fontSize = 13.sp, color = Color(0xFFD1C4E9)), modifier = Modifier.padding(start = 40.dp, bottom = 2.dp))
                val active = tl.current != null && travel == null
                for (i in 0..tl.placed.size) {
                    Gap(i, active, pulse) { place(i) }
                    if (i < tl.placed.size) {
                        val m = tl.placed[i]
                        Row(Modifier.fillMaxWidth().height(58.dp).scale(if (fresh == m && travel != null) 1f + .06f * pulse else 1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.width(34.dp).fillMaxSize(), contentAlignment = Alignment.Center) {
                                Box(Modifier.width(6.dp).fillMaxSize().background(Brass))
                                Box(Modifier.size(18.dp).clip(CircleShape).background(Color(m.sky)).border(3.dp, Brass, CircleShape))
                            }
                            Row(Modifier.weight(1f).padding(vertical = 4.dp).fillMaxSize().shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(Color(m.sky).copy(alpha = .35f), Color.White))).padding(horizontal = 10.dp).testTag("row_${i}_${m.name}"),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(m.emoji, fontSize = 26.sp); Spacer(Modifier.width(8.dp))
                                Column { Text(m.title, style = Kid.copy(fontSize = 14.sp, color = Ink), maxLines = 1); Text(m.`when`, style = Kid.copy(fontSize = 11.sp, color = Color(0xFF6B6580))) }
                            }
                        }
                    }
                }
                Text("📱 Now", style = Kid.copy(fontSize = 13.sp, color = Color(0xFFD1C4E9)), modifier = Modifier.padding(start = 40.dp, top = 2.dp, bottom = 10.dp))
            }
        }
        // time travel overlay
        val tr = travel
        if (tr != null && warp.value > 0f) Box(Modifier.fillMaxSize().alpha(warp.value).background(Color(tr.sky).copy(alpha = .92f)).testTag("travel_${tr.name}"), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2, size.height * .4f)
                for (k in 0 until 14) { val r = size.minDimension * (.1f + k * .06f) * (2 - warp.value)
                    drawArc(Color.White.copy(alpha = .25f), spin * 3 + k * 25f, 200f, false, c - Offset(r, r), Size(r * 2, r * 2), style = Stroke(6f, cap = StrokeCap.Round)) }
                for (k in 0 until 24) { val a = k * PI.toFloat() / 12 + t; val d = size.minDimension * (.3f + (t * .5f + k * .04f) % .5f)
                    drawCircle(Color.White.copy(alpha = .6f), 3f, c + Offset(cos(a), sin(a)) * d) }
            }
            Column(Modifier.padding(26.dp).shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr.emoji, fontSize = 64.sp, modifier = Modifier.rotate((1 - warp.value) * 180f).scale(.5f + .5f * warp.value))
                Text(tr.`when`.replaceFirstChar { it.uppercase() }, style = Kid.copy(fontSize = 16.sp, color = Color(0xFF7E57C2)))
                Text(tr.title, style = Kid.copy(fontSize = 22.sp, color = Ink), textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(tr.fact, style = Kid.copy(fontSize = 16.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag("fact"))
            }
        }
        if (tl.done && travel == null) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good trip!", "Great time traveller!", "History expert!")[tl.stars - 1])
        Stars(tl.stars)
        Text(tl.placed.joinToString(" ") { it.emoji }, fontSize = 24.sp)
        Text(if (tl.mistakes == 0) "No wrong stops!" else "${tl.mistakes} wrong stop" + (if (tl.mistakes > 1) "s" else ""), style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next trip", p.secondary, Modifier.fillMaxWidth(), emoji = "⏳", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Trips", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** A gap in the timeline that the child taps to put the current moment there. */
@Composable
private fun Gap(i: Int, active: Boolean, pulse: Float, onTap: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(if (active) 40.dp else 14.dp).then(if (active) Modifier.clickable(onClick = onTap) else Modifier).testTag("gap_$i"),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(34.dp).fillMaxSize(), contentAlignment = Alignment.Center) { Box(Modifier.width(6.dp).fillMaxSize().background(Brass)) }
        if (active) Box(Modifier.weight(1f).height(30.dp).clip(RoundedCornerShape(15.dp)).border(2.dp, Color.White.copy(alpha = .35f + .5f * pulse), RoundedCornerShape(15.dp))
            .background(Color.White.copy(alpha = .08f)), contentAlignment = Alignment.Center) {
            Text("＋ put it here", style = Kid.copy(fontSize = 13.sp, color = Color.White.copy(alpha = .85f)))
        }
    }
}

/** Drawn logo: the time machine with its swirling portal. */
@Composable
fun LogoTime(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 60f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "t")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(4_000, easing = LinearEasing)), label = "s")
    Canvas(modifier.size(150.dp)) { machine(t, spin, .6f) }
}

