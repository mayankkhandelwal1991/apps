package com.mayank.clockmaster

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val HourHand = Color(0xFFE53935)
private val MinuteHand = Color(0xFF1E88E5)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** A wooden cuckoo-clock house with a face, hands, a swinging pendulum and a bird door. */
fun DrawScope.cuckooClock(hourDeg: Float, minuteDeg: Float, numbers: Boolean, tm: TextMeasurer, swing: Float, bird: Float, glowHour: Boolean, glowMinute: Boolean) {
    val w = size.width; val h = size.height
    val c = Offset(w / 2, h * .5f); val r = minOf(w * .38f, h * .3f)
    // pendulum
    rotate(swing * 14f, Offset(w / 2, c.y + r)) {
        drawLine(Color(0xFFB8860B), Offset(w / 2, c.y + r), Offset(w / 2, h * .95f), r * .04f)
        drawCircle(Color(0xFFFFC107), r * .14f, Offset(w / 2, h * .95f)); drawCircle(Color(0xFFFFE082), r * .07f, Offset(w / 2 - r * .03f, h * .94f))
    }
    // house
    val roof = Path().apply { moveTo(c.x - r * 1.45f, c.y - r * .9f); lineTo(c.x, c.y - r * 1.75f); lineTo(c.x + r * 1.45f, c.y - r * .9f); close() }
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFA1887F), Color(0xFF6D4C41)), c.y - r, c.y + r * 1.15f), Offset(c.x - r * 1.2f, c.y - r * 1.05f), Size(r * 2.4f, r * 2.25f), CornerRadius(r * .15f))
    drawPath(roof, Brush.verticalGradient(listOf(Color(0xFF8D3B2B), Color(0xFF5D2A1E)), c.y - r * 1.75f, c.y - r * .9f))
    for (k in 0 until 6) drawLine(Color(0x33000000), Offset(c.x - r * 1.2f + k * r * .48f, c.y - r * 1.05f), Offset(c.x - r * 1.2f + k * r * .48f, c.y + r * 1.2f), 2f)
    // bird door
    val door = Offset(c.x, c.y - r * 1.25f); val dw = r * .36f
    drawRoundRect(Color(0xFF3E2723), door - Offset(dw / 2, dw / 2), Size(dw, dw), CornerRadius(dw * .2f))
    if (bird > 0f) {
        val b = door + Offset(0f, -bird * dw * .6f)
        drawCircle(Color(0xFFFFEB3B), dw * .38f, b); drawCircle(Color(0xFFFFEB3B), dw * .26f, b + Offset(-dw * .3f, -dw * .2f))
        drawPath(Path().apply { moveTo(b.x - dw * .55f, b.y - dw * .25f); lineTo(b.x - dw * .8f, b.y - dw * .15f); lineTo(b.x - dw * .55f, b.y - dw * .1f); close() }, Color(0xFFFF7043))
        drawCircle(Ink, dw * .05f, b + Offset(-dw * .35f, -dw * .27f))
    } else {
        drawLine(Color(0xFF8D6E63), door + Offset(-dw / 2, 0f), door + Offset(dw / 2, 0f), 2f)
    }
    // face
    drawCircle(Color(0x33000000), r * 1.04f, c + Offset(0f, r * .04f))
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFFFF8E1)), c, r), r, c)
    drawCircle(Color(0xFF5D4037), r, c, style = Stroke(r * .06f))
    for (k in 0 until 60) { val a = Math.toRadians(k * 6.0 - 90).toFloat(); val big = k % 5 == 0
        drawLine(if (big) Ink else Color(0xFF9E9E9E), c + Offset(cos(a), sin(a)) * r * (if (big) .82f else .88f), c + Offset(cos(a), sin(a)) * r * .93f, if (big) r * .03f else r * .012f) }
    for (k in 1..12) { val a = Math.toRadians(k * 30.0 - 90).toFloat(); val p = c + Offset(cos(a), sin(a)) * r * .68f
        val res = tm.measure("$k", TextStyle(fontSize = (r * .17f / density).sp, fontWeight = FontWeight.Bold, color = Ink))
        drawText(res, topLeft = p - Offset(res.size.width / 2f, res.size.height / 2f)) }
    if (numbers) for (k in 0 until 12) { val a = Math.toRadians(k * 30.0 - 90).toFloat(); val p = c + Offset(cos(a), sin(a)) * r * 1.1f
        val res = tm.measure("${(k * 5).toString().padStart(2, '0')}", TextStyle(fontSize = (r * .09f / density).sp, color = MinuteHand))
        drawText(res, topLeft = p - Offset(res.size.width / 2f, res.size.height / 2f)) }
    // hands
    fun hand(deg: Float, len: Float, width: Float, col: Color, glow: Boolean) {
        val a = Math.toRadians(deg - 90.0).toFloat(); val tip = c + Offset(cos(a), sin(a)) * len
        if (glow) drawLine(col.copy(alpha = .25f), c, tip, width * 2.6f, StrokeCap.Round)
        drawLine(col, c, tip, width, StrokeCap.Round); drawCircle(col, width * .9f, tip)
    }
    hand(hourDeg, r * .48f, r * .085f, HourHand, glowHour)
    hand(minuteDeg, r * .78f, r * .055f, MinuteHand, glowMinute)
    drawCircle(Ink, r * .07f, c); drawCircle(Color(0xFFFFC107), r * .035f, c)
}

@Composable
fun ClockGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val day = remember { Day(Levels.level(n, today)) }
    val lv = day.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }
    var happy by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val bird = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val jump = remember { Animatable(1f) }
    val tm = rememberTextMeasurer()
    val inf = rememberInfiniteTransition(label = "t")
    val swing by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_000), RepeatMode.Reverse), label = "s")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "p")
    BackHandler(onBack = onLevels)

    @Suppress("UNUSED_EXPRESSION") tick
    val hourDeg by animateFloatAsState(day.clock.hourAngle, spring(stiffness = Spring.StiffnessMediumLow), label = "h")
    val minDeg by animateFloatAsState(day.clock.minuteAngle + (day.clock.total / 60) * 360f, spring(stiffness = Spring.StiffnessMediumLow), label = "m")
    val night by animateFloatAsState(if (day.task?.activity?.night == true) 1f else 0f, tween(1_200), label = "n")

    fun ask() {
        when (val t = day.task) {
            is Task.Set -> speaker.say("Time to ${t.activity.title} at ${t.time.words()}. Set the clock!")
            is Task.Read -> speaker.say("Look at the clock. What time do we ${t.activity.title}?")
            null -> {}
        }
    }
    LaunchedEffect(Unit) { day.showTask(); tick++; delay(500); ask() }

    fun good() {
        happy = true; note = null; bad = false; kit.sound.play("cuckoo"); kit.sound.play("star")
        scope.launch {
            launch { jump.snapTo(.6f); jump.animateTo(1f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessLow)) }
            repeat(2) { bird.animateTo(1f, tween(220)); delay(200); bird.animateTo(0f, tween(220)) }
            delay(700); happy = false
            if (day.done) {
                if (n == Levels.DAILY) { if (day.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", day.stars) } else kit.prefs.setStars(n, day.stars)
                kit.sound.play("complete"); speaker.say("What a busy day! Good night!"); delay(1_800); kit.sound.play("win"); panel = true
            } else { day.showTask(); tick++; ask() }
            tick++
        }
    }
    fun oops(msg: String) {
        bad = true; note = msg; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(msg)
        scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) }
        tick++
    }
    fun turn(minutes: Int) { if (day.task !is Task.Set || happy) return; day.clock.step(minutes); kit.sound.play("tick"); note = null; bad = false; tick++ }

    val bgTop = lerp(Color(0xFF81D4FA), Color(0xFF1A237E), night); val bgBottom = lerp(Color(0xFFFFF9C4), Color(0xFF5C6BC0), night)
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(bgTop, bgBottom)))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "clock_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Row(Modifier.weight(1f).testTag("round_${day.round}"), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for ((i, t) in lv.tasks.withIndex()) Box(Modifier.size(38.dp).clip(CircleShape).background(if (i < day.round) Color(0xFF66BB6A) else if (i == day.round) Color.White else Color(0x55FFFFFF)), contentAlignment = Alignment.Center) {
                        Text(if (i < day.round) "✔" else t.activity.emoji, fontSize = 18.sp, color = Color.White)
                    }
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            // story card
            @Suppress("UNUSED_EXPRESSION") tick
            val task = day.task
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 70.dp).offset(x = shake.value.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (task != null) Text(task.activity.emoji, fontSize = 40.sp, modifier = Modifier.scale(if (happy) jump.value else 1f))
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    if (!happy) Box(Modifier.testTag("ready"))
                    when {      // the task stays on screen; a hint for a wrong try shows under it
                        task is Task.Set -> {
                            Text("Time to ${task.activity.title} at", style = Kid.copy(fontSize = 15.sp, color = Ink))
                            Text(task.time.words() + if (lv.numbers) "  (${task.time.digital()})" else "", style = Kid.copy(fontSize = 20.sp, color = MinuteHand), modifier = Modifier.testTag("set_${task.time.h}_${task.time.m}"))
                        }
                        task is Task.Read -> Text("What time do we ${task.activity.title}?", style = Kid.copy(fontSize = 18.sp, color = Ink), modifier = Modifier.testTag("read_${day.round}"))
                        else -> Text("All done for today!", style = Kid.copy(fontSize = 18.sp, color = Ink), modifier = Modifier.testTag("day_done"))
                    }
                    note?.let { Text(it, style = Kid.copy(fontSize = 14.sp, color = Color(0xFFD32F2F)), modifier = Modifier.testTag("wrong")) }
                }
            }
            // the clock
            @Suppress("UNUSED_EXPRESSION") tick
            Box(Modifier.weight(1f).fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                var grab by remember { mutableStateOf(0) }  // 1 = hour hand, 2 = minute hand
                Canvas(Modifier.fillMaxSize().aspectRatio(.8f).testTag("clock").pointerInput(Unit) {
                    detectDragGestures(onDragStart = { o ->
                        val c = Offset(size.width / 2f, size.height * .5f); val r = minOf(size.width * .38f, size.height * .3f)
                        val d = hypot(o.x - c.x, o.y - c.y)
                        grab = if (d < r * .55f && d > r * .1f) 1 else 2
                    }, onDragEnd = { grab = 0 }, onDragCancel = { grab = 0 }) { ch, _ ->
                        if (day.task is Task.Set && !happy) {
                            val c = Offset(size.width / 2f, size.height * .5f)
                            val deg = (Math.toDegrees(atan2((ch.position.y - c.y).toDouble(), (ch.position.x - c.x).toDouble())).toFloat() + 90f + 360f) % 360f
                            val before = day.clock.total
                            if (grab == 1) day.clock.hourTo(deg) else day.clock.minuteTo(deg)
                            if (day.clock.total != before) { kit.sound.play("tick"); note = null; bad = false; tick++ }
                        }
                        ch.consume()
                    }
                }) { cuckooClock(hourDeg, minDeg, lv.numbers, tm, swing, bird.value, grab == 1, grab == 2) }
            }
            // controls
            @Suppress("UNUSED_EXPRESSION") tick
            when (val t = day.task) {
                is Task.Set -> Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Step("hour ◀", HourHand, Modifier.weight(1f), "hour_minus") { turn(-60) }
                        Step("min ◀", MinuteHand, Modifier.weight(1f), "min_minus") { turn(-5) }
                        Step("min ▶", MinuteHand, Modifier.weight(1f), "min_plus") { turn(5) }
                        Step("hour ▶", HourHand, Modifier.weight(1f), "hour_plus") { turn(60) }
                    }
                    Spacer(Modifier.height(8.dp))
                    BigButton("Check", p.secondary, Modifier.fillMaxWidth(), emoji = "✅", height = 56.dp, fontSize = 21, tag = "check") {
                        if (happy) return@BigButton
                        when (day.check()) {
                            true -> { speaker.say("Yes! ${t.time.words()}. Time to ${t.activity.title}!"); good() }
                            false -> { val now = day.clock.time
                                oops(if (now.h != t.time.h && now.m == t.time.m) "The short red hand shows the hour. Try again!" else if (now.m != t.time.m) "The long blue hand shows the minutes. Try again!" else "Nearly! Look again.") }
                            null -> {}
                        }
                    }
                }
                is Task.Read -> Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in t.choices) Column(Modifier.weight(1f).heightIn(min = 76.dp).shadow(6.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(Color.White)
                        .clickable {
                            if (happy) return@clickable
                            if (day.pick(c) == true) { speaker.say("Yes! ${c.words()}."); good() } else oops("Not ${c.words()}. Look at the short hand and the long hand again.")
                        }.padding(6.dp).testTag("choice_${c.h}_${c.m}"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(c.digital(), style = Kid.copy(fontSize = 22.sp, color = Ink))
                        Text(c.words(), style = Kid.copy(fontSize = 12.sp, color = Color(0xFF6B6580)), textAlign = TextAlign.Center)
                    }
                }
                null -> Spacer(Modifier.height(80.dp))
            }
        }
        if (day.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good telling!", "Great timekeeper!", "Clock master!")[day.stars - 1])
        Stars(day.stars)
        Text(lv.tasks.joinToString(" ") { it.activity.emoji }, fontSize = 26.sp)
        Text(if (day.mistakes == 0) "No oops!" else "${day.mistakes} oops", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next day", p.secondary, Modifier.fillMaxWidth(), emoji = "⏰", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Days", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

@Composable
private fun Step(label: String, color: Color, modifier: Modifier, tag: String, onClick: () -> Unit) {
    Box(modifier.height(48.dp).shadow(4.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp)).background(color).clickable(onClick = onClick).testTag(tag), contentAlignment = Alignment.Center) {
        Text(label, style = Kid.copy(fontSize = 15.sp, color = Color.White))
    }
}

/** Drawn logo: the cuckoo clock with its bird out. */
@Composable
fun LogoClock(modifier: Modifier) {
    val tm = rememberTextMeasurer()
    val inf = rememberInfiniteTransition(label = "logo")
    val swing by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_000), RepeatMode.Reverse), label = "s")
    val bird by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "b")
    Canvas(modifier.size(130.dp, 160.dp)) { cuckooClock(300f, 0f, false, tm, swing, bird, false, false) }
}
