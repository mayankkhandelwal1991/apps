package com.mayank.watercycle

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** Where things are in the scene, as fractions. */
object Spot {
    val sun = Offset(.16f, .13f)
    val cloudSea = Offset(.3f, .3f)
    val cloudHill = Offset(.7f, .2f)
    val peak = Offset(.78f, .36f)
    val goal = Offset(.53f, .9f)
    val wind = Offset(.9f, .1f)
}

/** Everything the scene needs for one frame. */
class SceneState(
    val t: Float, val vapour: Float, val cloud: Float, val cloudX: Float, val dark: Float, val rain: Float,
    val snow: Float, val snowy: Boolean, val flow: Float, val fill: Float, val heat: Float, val goal: Goal,
)

fun DrawScope.scene(s: SceneState) {
    val w = size.width; val h = size.height
    fun at(o: Offset) = Offset(o.x * w, o.y * h)
    drawRect(Brush.verticalGradient(listOf(lerp(Color(0xFF81D4FA), Color(0xFF90A4AE), s.dark * .6f), Color(0xFFE1F5FE))))
    // sun
    val sc = at(Spot.sun); val sr = w * .08f
    drawCircle(Brush.radialGradient(listOf(Color(0x88FFF176), Color(0x00FFF176)), sc, sr * (2.2f + s.heat)), sr * (2.2f + s.heat), sc)
    for (k in 0 until 12) { val a = k * PI.toFloat() / 6 + s.t * .2f; drawLine(Color(0xFFFFB300), sc + Offset(cos(a), sin(a)) * sr * 1.2f, sc + Offset(cos(a), sin(a)) * sr * (1.55f + .15f * s.heat), sr * .14f, StrokeCap.Round) }
    drawCircle(Color(0xFFFFD54F), sr, sc)
    drawCircle(Ink, sr * .09f, sc + Offset(-sr * .3f, -sr * .1f)); drawCircle(Ink, sr * .09f, sc + Offset(sr * .3f, -sr * .1f))
    drawArc(Ink, 20f, 140f, false, sc + Offset(-sr * .35f, -sr * .15f), Size(sr * .7f, sr * .6f), style = Stroke(sr * .08f, cap = StrokeCap.Round))
    // mountain with snow cap
    val m = Path().apply { moveTo(w * .5f, h * .78f); lineTo(w * .78f, h * .36f); lineTo(w * .9f, h * .5f); lineTo(w * 1.05f, h * .4f); lineTo(w * 1.05f, h * .78f); close() }
    drawPath(m, Brush.verticalGradient(listOf(Color(0xFF8D6E63), Color(0xFF5D4037)), h * .36f, h * .78f))
    val cap = .03f + .1f * s.snow
    if (s.snow > .01f) drawPath(Path().apply { moveTo(w * (.78f - cap * 1.1f), h * (.36f + cap * 1.6f)); lineTo(w * .78f, h * .36f); lineTo(w * (.78f + cap * .5f), h * (.36f + cap * .9f)); close() }, Color.White)
    // land, sea, river and the goal basin
    drawRect(Color(0xFF8BC34A), Offset(0f, h * .76f), Size(w, h * .24f))
    val sea = Path().apply { moveTo(0f, h * .74f); var x = 0f; while (x <= w * .36f) { lineTo(x, h * .74f + sin(x / w * 30 + s.t * 2) * h * .006f); x += w / 60 }; lineTo(w * .4f, h); lineTo(0f, h); close() }
    drawPath(sea, Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF01579B)), h * .74f, h))
    val river = Path().apply { moveTo(w * .66f, h * .74f); cubicTo(w * .64f, h * .8f, w * .7f, h * .84f, w * .62f, h * .88f) }
    drawPath(river, Color(0xFF6D4C41).copy(alpha = .35f), style = Stroke(w * .035f, cap = StrokeCap.Round))
    if (s.flow > 0f) drawPath(river, Color(0xFF4FC3F7), style = Stroke(w * .025f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), -s.t * 60f)))
    val gc = at(Spot.goal); val gw = w * .26f; val gh = h * .09f
    drawOval(Color(0xFF795548), Offset(gc.x - gw / 2, gc.y - gh / 2), Size(gw, gh))
    if (s.fill > .01f) drawOval(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1))), Offset(gc.x - gw / 2 * s.fill, gc.y - gh / 2 * s.fill), Size(gw * s.fill, gh * s.fill))
    // vapour rising from the sea
    if (s.vapour > 0f) for (k in 0 until (4 + s.vapour * 10).toInt()) {
        val u = (s.t * .35f + k * .137f) % 1f; val x = w * (.06f + (k * 47 % 30) / 100f) + sin(u * 9 + k) * w * .02f
        val y = h * (.72f - u * .38f)
        drawCircle(Color.White.copy(alpha = (1 - u) * .7f * s.vapour.coerceAtLeast(.3f)), w * (.008f + u * .012f), Offset(x, y))
    }
    // cloud
    if (s.cloud > 0f) {
        val cc = Offset(w * s.cloudX, h * (Spot.cloudSea.y + (Spot.cloudHill.y - Spot.cloudSea.y) * ((s.cloudX - Spot.cloudSea.x) / (Spot.cloudHill.x - Spot.cloudSea.x)).coerceIn(0f, 1f)))
        val cr = w * .07f * (.4f + .6f * s.cloud)
        val col = lerp(Color.White, Color(0xFF78909C), s.dark)
        // rain or snow
        if (s.rain > 0f) for (k in 0 until 18) {
            val u = (s.t * (if (s.snowy) .5f else 1.6f) + k * .173f) % 1f
            val x = cc.x + (k % 6 - 2.5f) * cr * .45f + (if (s.snowy) sin(s.t * 3 + k) * 6f else 0f)
            val y = cc.y + cr * .5f + u * (h * .75f - cc.y)
            if (s.snowy) drawCircle(Color.White.copy(alpha = s.rain), w * .008f, Offset(x, y))
            else drawLine(Color(0xFF29B6F6).copy(alpha = s.rain), Offset(x, y), Offset(x - 3f, y + h * .03f), w * .006f, StrokeCap.Round)
        }
        for ((dx, dy, rr) in listOf(Triple(-1f, .1f, .7f), Triple(0f, -.25f, 1f), Triple(1f, .05f, .75f), Triple(-.5f, .3f, .7f), Triple(.55f, .3f, .7f)))
            drawCircle(col, cr * rr, cc + Offset(dx * cr * .9f, dy * cr))
        if (s.cloud > .5f) { drawCircle(Ink, cr * .07f, cc + Offset(-cr * .3f, 0f)); drawCircle(Ink, cr * .07f, cc + Offset(cr * .3f, 0f))
            drawArc(Ink, if (s.dark > .5f) 200f else 20f, 140f, false, cc + Offset(-cr * .25f, cr * (if (s.dark > .5f) .2f else -.05f)), Size(cr * .5f, cr * .35f), style = Stroke(cr * .06f, cap = StrokeCap.Round)) }
    }
}

@Composable
fun CycleGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val cy = remember { Cycle(Levels.level(n, today)) }
    val lv = cy.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var hint by remember { mutableStateOf<String?>(null) }
    var flowing by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var snowCap by remember { mutableStateOf(0f) }
    val fill = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "p")
    BackHandler(onBack = onLevels)

    @Suppress("UNUSED_EXPRESSION") tick
    val st = cy.stage; val pr = cy.progress / Levels.STEPS.toFloat()
    val vapour by animateFloatAsState(when (st) { Stage.EVAPORATION -> pr; Stage.CONDENSATION -> 1f - pr; else -> 0f }, tween(500), label = "v")
    val cloud by animateFloatAsState(when (st) { Stage.EVAPORATION -> pr * .5f; Stage.CONDENSATION -> .5f + pr * .5f; Stage.PRECIPITATION -> 1f - pr * .5f; Stage.MELTING -> .5f; Stage.COLLECTION -> if (flowing) .5f else .5f }, tween(600), label = "c")
    val cloudX by animateFloatAsState(if (st == Stage.EVAPORATION) Spot.cloudSea.x else if (st == Stage.CONDENSATION) Spot.cloudSea.x + (Spot.cloudHill.x - Spot.cloudSea.x) * pr else Spot.cloudHill.x, tween(700), label = "x")
    val dark by animateFloatAsState(when (st) { Stage.CONDENSATION -> pr; Stage.PRECIPITATION -> 1f - pr * .7f; else -> 0f }, tween(600), label = "d")
    val rain by animateFloatAsState(if (st == Stage.PRECIPITATION && cy.progress > 0) 1f else 0f, tween(400), label = "r")
    val heat by animateFloatAsState(if (st == Stage.EVAPORATION || st == Stage.MELTING) .3f + pr * .7f else 0f, tween(400), label = "h")

    fun tell() { speaker.say(when (val q = cy.question) { null -> cy.stage.tell + " " + nextTip(cy); else -> q.stage.ask }) }
    LaunchedEffect(Unit) { delay(500); speaker.say(lv.goal.story); delay(3_200); tell() }

    fun finish() {
        if (n == Levels.DAILY) { if (cy.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", cy.stars) } else kit.prefs.setStars(n, cy.stars)
        scope.launch { kit.sound.play("complete"); speaker.say("You did it! The water cycle goes round and round, all the time."); delay(3_000); kit.sound.play("win"); panel = true }
    }

    fun collect() {
        flowing = true; kit.sound.play("stream")
        scope.launch {
            speaker.say(Stage.COLLECTION.tell)
            fill.animateTo((cy.cycles + 1f) / lv.cycles, tween(2_600))
            flowing = false; cy.collected(); tick++; kit.sound.play("star")
            if (cy.question != null) { delay(400); tell() } else if (cy.done) finish() else { delay(600); tell() }
        }
    }

    fun act(a: Action) {
        val before = cy.stage
        when (cy.act(a)) {
            Act.WRONG -> {
                kit.sound.play("error"); kit.sound.buzz(20); hint = nextTip(cy); speaker.say("Not yet! " + hint)
            }
            Act.STEP -> {
                hint = null
                kit.sound.play(when (a) { Action.SUN -> "warm"; Action.WIND -> "wind"; Action.CLOUD -> "rain" })
                if (before == Stage.MELTING) snowCap = 1f - cy.progress / Levels.STEPS.toFloat()
            }
            Act.STAGE_DONE -> {
                hint = null; kit.sound.play("star")
                if (before == Stage.PRECIPITATION && cy.stage == Stage.MELTING) snowCap = 1f
                if (before == Stage.MELTING) snowCap = 0f
                if (cy.stage == Stage.COLLECTION) collect() else speaker.say(cy.stage.tell + " " + nextTip(cy))
            }
            else -> {}
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "cycle_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily story" else lv.goal.title, style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("Water cycles: ${cy.cycles} of ${lv.cycles}", style = Kid.copy(color = Color(0xFF0277BD), fontSize = 14.sp), modifier = Modifier.testTag("cycle_${cy.cycles}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); tell() }
            }
            @Suppress("UNUSED_EXPRESSION") tick
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 64.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(if (hint != null) Color(0xFFFFF3E0) else Color.White).padding(10.dp), contentAlignment = Alignment.Center) {
                val q = cy.question
                Text(when { q != null -> q.stage.ask; cy.done -> "The ${lv.goal.title.lowercase()} is full!"; hint != null -> hint!!; else -> "${cy.stage.title}: ${nextTip(cy)}" },
                    style = Kid.copy(fontSize = 16.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag(if (q != null) "quiz" else if (hint != null) "hint" else "tell"))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))) {
                val dens = LocalDensity.current.density
                val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
                Canvas(Modifier.fillMaxSize().testTag("sky").pointerInput(Unit) {
                    var dragged = 0f
                    detectHorizontalDragGestures(onDragStart = { dragged = 0f }, onDragEnd = { if (dragged > size.width * .15f) act(Action.WIND) }) { ch, dx -> dragged += dx; ch.consume() }
                }) {
                    scene(SceneState(t, vapour, cloud, cloudX, dark, rain, if (lv.snow) snowCap else 0f, cy.snowing && (st == Stage.PRECIPITATION), if (flowing) 1f else 0f, fill.value, heat, lv.goal))
                }
                // sun target
                val want = cy.wants()
                @Suppress("UNUSED_EXPRESSION") tick
                Hot(Offset(Spot.sun.x * w, Spot.sun.y * h), 96f, dens, "sun", want == Action.SUN && cy.question == null, pulse) { act(Action.SUN) }
                val cyPos = Offset(cloudX * w, h * (Spot.cloudSea.y + (Spot.cloudHill.y - Spot.cloudSea.y) * ((cloudX - Spot.cloudSea.x) / (Spot.cloudHill.x - Spot.cloudSea.x)).coerceIn(0f, 1f)))
                Hot(cyPos, 110f, dens, "cloud", want == Action.CLOUD && cy.question == null, pulse) { act(Action.CLOUD) }
                // the wind friend
                Box(Modifier.offset(((Spot.wind.x * w) / dens - 34).dp, ((Spot.wind.y * h) / dens - 30).dp).size(68.dp, 60.dp)
                    .clip(RoundedCornerShape(30.dp)).background(Color.White.copy(alpha = .9f))
                    .border(if (want == Action.WIND && cy.question == null) 3.dp else 0.dp, Color(0xFF29B6F6).copy(alpha = .4f + .6f * pulse), RoundedCornerShape(30.dp))
                    .clickable { act(Action.WIND) }.testTag("wind"), contentAlignment = Alignment.Center) {
                    Text("🌬️", fontSize = 32.sp)
                }
                // goal decoration
                val goalEmoji = when (lv.goal) { Goal.LAKE -> "🦆"; Goal.FARM -> "🌽"; Goal.WELL -> "🏡"; Goal.FOREST -> "🌳" }
                Text(goalEmoji, fontSize = (22 + 16 * fill.value).sp, modifier = Modifier.offset(((Spot.goal.x * w) / dens + 46).dp, ((Spot.goal.y * h) / dens - 44).dp))
            }
            // quiz choices or the stage strip
            @Suppress("UNUSED_EXPRESSION") tick
            val q = cy.question
            if (q != null) Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                for (row in q.choices.chunked(2)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (s in row) Box(Modifier.weight(1f).padding(vertical = 4.dp).heightIn(min = 50.dp).shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(Color.White)
                        .clickable {
                            if (cy.answer(s) == true) { kit.sound.play("complete"); speaker.say("Yes! ${s.title}."); tick++; if (cy.done) finish() else scope.launch { delay(1_200); tell() } }
                            else { kit.sound.play("error"); kit.sound.buzz(20); speaker.say("Not quite. Try again!"); tick++ }
                        }.testTag("choice_${s.name}"), contentAlignment = Alignment.Center) { Text(s.title, style = Kid.copy(fontSize = 17.sp, color = Ink)) }
                }
            } else Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                val stages = listOf(Stage.EVAPORATION, Stage.CONDENSATION, Stage.PRECIPITATION) + (if (lv.snow) listOf(Stage.MELTING) else emptyList()) + Stage.COLLECTION
                val icons = mapOf(Stage.EVAPORATION to "♨️", Stage.CONDENSATION to "☁️", Stage.PRECIPITATION to "🌧️", Stage.MELTING to "❄️", Stage.COLLECTION to "🏞️")
                for (s in stages) {
                    val now = s == cy.stage && !cy.done
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (now) Color(0xFF0288D1) else Color(0x33FFFFFF)).padding(vertical = 4.dp)
                        .testTag(if (now) "stage_${s.name}" else "chip_${s.name}"), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(icons.getValue(s), fontSize = 20.sp)
                        Text(s.title, style = Kid.copy(fontSize = 9.sp, color = if (now) Color.White else Ink), maxLines = 1)
                        if (now) Row { for (k in 0 until Levels.STEPS) Box(Modifier.padding(1.dp).size(5.dp).clip(CircleShape).background(if (k < cy.progress) Color.White else Color(0x66FFFFFF))) }
                    }
                }
            }
        }
        if (cy.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good work!", "Great weather maker!", "Water cycle expert!")[cy.stars - 1])
        Stars(cy.stars)
        Text("♨️ → ☁️ → 🌧️ → 🏞️", fontSize = 24.sp)
        Text(if (cy.mistakes == 0) "No oops!" else "${cy.mistakes} oops", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next story", p.secondary, Modifier.fillMaxWidth(), emoji = "💧", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Stories", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

fun nextTip(c: Cycle): String = when (c.wants()) {
    Action.SUN -> if (c.stage == Stage.MELTING) "Tap the Sun to melt the snow." else "Tap the Sun to warm the sea."
    Action.WIND -> "Blow the wind (or swipe the sky) to push the cloud up the cold mountain."
    Action.CLOUD -> "Tap the heavy cloud to make it ${if (c.snowing) "snow" else "rain"}."
    null -> "Watch the water flow."
}

/** A round, glowing tap target over something drawn in the scene. */
@Composable
private fun Hot(c: Offset, sizeDp: Float, dens: Float, tag: String, glow: Boolean, pulse: Float, onTap: () -> Unit) {
    Box(Modifier.offset((c.x / dens - sizeDp / 2).dp, (c.y / dens - sizeDp / 2).dp).size(sizeDp.dp).clip(CircleShape)
        .border(if (glow) 3.dp else 0.dp, Color.White.copy(alpha = .3f + .7f * pulse), CircleShape).clickable(onClick = onTap).testTag(tag))
}

/** Drawn logo: the whole cycle in a little scene. */
@Composable
fun LogoCycle(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 60f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "t")
    Canvas(modifier.size(180.dp, 120.dp).clip(RoundedCornerShape(18.dp))) {
        scene(SceneState(t, .8f, 1f, .62f, .6f, 1f, .6f, false, 1f, .7f, .6f, Goal.LAKE))
    }
}
