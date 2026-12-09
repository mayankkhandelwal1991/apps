package com.mayank.animalhomes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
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
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

@Composable
fun HomesGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

/** An animal picture: its emoji, or the drawn polar bear. */
@Composable
fun AnimalPic(a: Animal, size: Int, modifier: Modifier = Modifier) {
    if (a.emoji.isNotEmpty()) Text(a.emoji, fontSize = size.sp, modifier = modifier)
    else Canvas(modifier.size((size * 1.35f).dp)) { polarBear(center + Offset(-this.size.width * .1f, this.size.height * .05f), this.size.minDimension * .3f) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val trip = remember { Trip(Levels.level(n, today)) }
    val lv = trip.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var tick by remember { mutableIntStateOf(0) }
    val pan = remember { Animatable(0f) }          // in panels: 0 = first home
    var busy by remember { mutableStateOf(false) }   // an animal is falling
    var fact by remember { mutableStateOf<Animal?>(null) }
    var wrongAt by remember { mutableStateOf<Home?>(null) }
    var panel by remember { mutableStateOf(false) }
    val fall = remember { Animatable(0f) }          // 0 = in the basket, 1 = on the ground
    val joy = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val sway by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_600), RepeatMode.Reverse), label = "sway")
    BackHandler(onBack = onLevels)

    fun here() = lv.homes[pan.value.roundToInt().coerceIn(0, lv.homes.size - 1)]
    fun ask() { trip.animal?.let { speaker.say("Where does the ${it.title} live?") } }
    LaunchedEffect(Unit) { delay(500); ask() }

    fun fly(to: Int) { if (busy) return; scope.launch { pan.animateTo(to.toFloat().coerceIn(0f, lv.homes.size - 1f), spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow)); tick++ } }

    fun drop() {
        if (busy || trip.done || abs(pan.value - pan.value.roundToInt()) > .05f) return
        val a = trip.animal ?: return
        val h = here()
        busy = true; wrongAt = null; kit.sound.play("drop")
        scope.launch {
            fall.snapTo(0f); fall.animateTo(1f, tween(900))
            when (trip.drop(h)) {
                Drop.RIGHT, Drop.ALL_DONE -> {
                    kit.sound.play("complete"); fact = a; speaker.say(a.fact); tick++
                    joy.snapTo(0f); joy.animateTo(1f, tween(700))
                    fall.snapTo(0f)
                    delay(2_400)
                    if (trip.done) {
                        if (n == Levels.DAILY) { if (trip.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", trip.stars) } else kit.prefs.setStars(n, trip.stars)
                        kit.sound.play("win"); kit.sound.buzz(40); speaker.say("Every animal is home!"); delay(1_400); panel = true
                    } else { fact = null; kit.sound.play("star"); ask() }
                }
                Drop.WRONG -> {
                    kit.sound.play("error"); kit.sound.buzz(25); wrongAt = h
                    speaker.say("Oh no! The ${a.title} needs ${a.home.why}.")
                    fall.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
                }
                Drop.IGNORED -> fall.snapTo(0f)
            }
            busy = false; tick++
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF8FD3FF), Color(0xFF4FA3E0))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "homes_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily trip" else "Trip $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Row(Modifier.testTag("delivered_${trip.index}")) {
                        for (k in lv.animals.indices) Box(Modifier.padding(end = 5.dp, top = 4.dp).size(12.dp).clip(CircleShape).background(if (k < trip.index) Color(0xFFFFD54F) else Color.White.copy(alpha = .4f)))
                    }
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); fact?.let { speaker.say(it.fact) } ?: ask() }
            }
            // the card: question, fact or oops
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 72.dp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                .background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                val a = fact ?: trip.animal
                if (a != null) { AnimalPic(a, 34); Spacer(Modifier.width(10.dp)) }
                Column(Modifier.weight(1f)) {
                    val f = fact; val w = wrongAt; val cur = trip.animal
                    when {
                        f != null -> { Text("Home sweet home!", style = Kid.copy(fontSize = 17.sp, color = Color(0xFF1F9C5E))); Text(f.fact, style = Kid.copy(fontSize = 14.sp, color = Ink), modifier = Modifier.testTag("fact_${f.name}")) }
                        w != null && cur != null -> Text("Not the ${w.title}! The ${cur.title} needs ${cur.home.why}.", style = Kid.copy(fontSize = 15.sp, color = Color(0xFFE53950)), modifier = Modifier.testTag("wrong"))
                        cur != null -> Text("Where does the ${cur.title} live?", style = Kid.copy(fontSize = 19.sp, color = Ink), modifier = Modifier.testTag("ask_${cur.name}"))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            // the world
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp).clip(RoundedCornerShape(26.dp)).clipToBounds()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { ch, d -> if (!busy) { ch.consume(); scope.launch { pan.snapTo((pan.value - d / size.width).coerceIn(-.3f, lv.homes.size - .7f)) } } },
                        onDragEnd = { fly(pan.value.roundToInt()) },
                        onDragCancel = { fly(pan.value.roundToInt()) },
                    )
                }) {
                val pw = constraints.maxWidth.toFloat(); val ph = constraints.maxHeight.toFloat()
                @Suppress("UNUSED_EXPRESSION") tick
                for ((i, h) in lv.homes.withIndex()) {
                    val x = ((i - pan.value) * pw).roundToInt()
                    if (abs(i - pan.value) < 1.05f) Box(Modifier.offset { IntOffset(x, 0) }.fillMaxSize().testTag("scene_${h.name}")) {
                        Canvas(Modifier.fillMaxSize()) { scene(h, t) }
                        // animals already home
                        val homeAnimals = trip.delivered.filter { it.home == h }
                        for ((k, a) in homeAnimals.withIndex()) {
                            val fresh = a == fact && k == homeAnimals.size - 1
                            val hop = if (fresh) -sin(joy.value * PI.toFloat() * 3) * 30f * (1 - joy.value) else sin(t * 2f + k) * 3f
                            val ax = pw * (.18f + (k % 3) * .3f) / density.density; val ay = ph * groundY(h) / density.density - 52
                            AnimalPic(a, 44, Modifier.offset(x = ax.dp, y = (ay + hop).dp).testTag("home_${a.name}"))
                        }
                        if (lv.names) Text(h.title.replaceFirstChar { it.uppercase() }, style = Kid.copy(fontSize = 16.sp, color = Color.White), modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp)
                            .clip(RoundedCornerShape(12.dp)).background(Color(0x66000000)).padding(horizontal = 12.dp, vertical = 3.dp))
                    }
                }
                if (abs(pan.value - pan.value.roundToInt()) < .02f) Box(Modifier.size(1.dp).testTag("over_${here().name}"))
                // the balloon
                val a = trip.animal
                val bx = pw / 2 / density.density; val by = 16f + sway * 5
                Canvas(Modifier.offset(x = (bx - 50).dp, y = by.dp).size(100.dp, 130.dp).rotate(sway * 3)) { balloon() }
                if (a != null && !(fact != null)) {
                    val groundDp = ph * groundY(here()) / density.density - 52
                    val basketDp = by + 92
                    val y = basketDp + (groundDp - basketDp) * fall.value
                    AnimalPic(a, 38, Modifier.offset(x = (bx - 22 + sway * 3).dp, y = y.dp).scale(1f - .1f * fall.value))
                    if (fall.value > .05f && fall.value < .99f) Canvas(Modifier.offset(x = (bx - 30).dp, y = (y - 34).dp).size(60.dp, 34.dp)) {
                        drawArc(Color(0xFFFF6B81), 180f, 180f, true, Offset.Zero, Size(size.width, size.height * 1.6f))
                        drawLine(Color.White, Offset(size.width * .1f, size.height * .8f), Offset(size.width * .5f, size.height * 1.2f), 2f)
                        drawLine(Color.White, Offset(size.width * .9f, size.height * .8f), Offset(size.width * .5f, size.height * 1.2f), 2f)
                    }
                }
                Box(Modifier.offset(x = (bx - 50).dp, y = by.dp).size(100.dp, 130.dp).clip(CircleShape).clickable(enabled = !busy && !trip.done) { drop() }.testTag("balloon"))
                // arrows
                if (pan.value > .5f) Text("◀", fontSize = 34.sp, color = Color.White, modifier = Modifier.align(Alignment.CenterStart).padding(6.dp).clickable { kit.sound.play("tap"); fly(pan.value.roundToInt() - 1) }.testTag("left"))
                if (pan.value < lv.homes.size - 1.5f) Text("▶", fontSize = 34.sp, color = Color.White, modifier = Modifier.align(Alignment.CenterEnd).padding(6.dp).clickable { kit.sound.play("tap"); fly(pan.value.roundToInt() + 1) }.testTag("right"))
            }
            // map of the homes
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                for ((i, h) in lv.homes.withIndex()) {
                    val on = pan.value.roundToInt() == i
                    Box(Modifier.size(if (on) 48.dp else 40.dp).shadow(if (on) 8.dp else 2.dp, RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp))
                        .border(if (on) 3.dp else 0.dp, Color.White, RoundedCornerShape(12.dp)).clickable { kit.sound.play("tap"); fly(i) }.testTag("map_${h.name}")) {
                        Canvas(Modifier.fillMaxSize()) { scene(h, t) }
                    }
                }
                Spacer(Modifier.width(6.dp))
                BigButton("Drop!", p.secondary, Modifier.width(110.dp), emoji = "⬇️", height = 52.dp, fontSize = 19, tag = "drop") { drop() }
            }
        }
        if (trip.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good flying!", "Great helper!", "Animal expert!")[trip.stars - 1])
        Stars(trip.stars)
        Row { for (a in lv.animals) AnimalPic(a, 26) }
        Text("${lv.animals.size} animals home" + if (trip.mistakes > 0) " · ${trip.mistakes} oops" else " · no oops!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next trip", p.secondary, Modifier.fillMaxWidth(), emoji = "🎈", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Trips", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** A striped hot-air balloon with a basket, filling the canvas (basket at the bottom). */
fun androidx.compose.ui.graphics.drawscope.DrawScope.balloon() {
    val w = size.width; val h = size.height
    val env = Path().apply {
        moveTo(w * .5f, h * .02f)
        cubicTo(w * 1.05f, h * .02f, w * 1.0f, h * .45f, w * .62f, h * .66f)
        lineTo(w * .38f, h * .66f)
        cubicTo(w * .0f, h * .45f, w * -.05f, h * .02f, w * .5f, h * .02f)
        close()
    }
    drawPath(env, Color(0xFFFF6B81))
    val cols = listOf(Color(0xFFFFC233), Color(0xFF3D8BFF))
    for (k in 0 until 2) {
        val x = w * (.3f + k * .4f) - w * .06f
        drawPath(Path().apply { moveTo(w * .5f, h * .02f); quadraticTo(x - w * .05f, h * .3f, x + w * .04f, h * .66f); lineTo(x + w * .12f, h * .66f); quadraticTo(x + w * .1f, h * .3f, w * .5f, h * .02f); close() }, cols[k])
    }
    drawOval(Color.White.copy(alpha = .35f), Offset(w * .2f, h * .1f), Size(w * .18f, h * .14f))
    drawLine(Color(0xFF6D4C41), Offset(w * .4f, h * .66f), Offset(w * .36f, h * .78f), 3f); drawLine(Color(0xFF6D4C41), Offset(w * .6f, h * .66f), Offset(w * .64f, h * .78f), 3f)
    drawRoundRect(Color(0xFF8D6E63), Offset(w * .3f, h * .78f), Size(w * .4f, h * .16f), androidx.compose.ui.geometry.CornerRadius(8f))
    for (k in 0 until 3) drawLine(Color(0xFF6D4C41), Offset(w * (.35f + k * .12f), h * .78f), Offset(w * (.35f + k * .12f), h * .94f), 2f)
    drawRect(Color(0xFF5D4037), Offset(w * .28f, h * .77f), Size(w * .44f, h * .03f), style = Stroke(1f))
}

/** Drawn logo: the balloon drifting over a mini globe of homes. */
@Composable
fun LogoHomes(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val y by inf.animateFloat(-6f, 6f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "y")
    val t by inf.animateFloat(0f, 60f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "t")
    Box(modifier.size(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(110.dp).offset(y = 30.dp).clip(CircleShape)) {
            val hw = size.width / 3
            for ((k, h) in listOf(Home.OCEAN, Home.SAVANNA, Home.ICE).withIndex()) {
                drawContext.canvas.save(); drawContext.canvas.translate(k * hw, 0f)
                drawContext.canvas.clipRect(0f, 0f, hw, size.height)
                drawContext.canvas.scale(hw / size.width, 1f)
                scene(h, t)
                drawContext.canvas.restore()
            }
        }
        Canvas(Modifier.offset(y = (y - 30).dp).size(70.dp, 90.dp)) { balloon() }
    }
}
