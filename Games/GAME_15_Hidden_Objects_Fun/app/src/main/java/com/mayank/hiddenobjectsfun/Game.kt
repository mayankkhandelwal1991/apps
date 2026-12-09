package com.mayank.hiddenobjectsfun

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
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
import com.mayank.gamekit.rememberSpeaker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
const val HINTS = 3
/** Scene width / height. */
const val ASPECT = .78f

@Composable
fun HiddenGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Hunt(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

private class Ripple(val id: Int, val at: Offset)

@Composable
private fun Hunt(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val scene = Levels.scene(n, today)
    val hunt = remember { Levels.layout(n, today).let { (t, d) -> Hunt(t, d) } }
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var hintAt by remember { mutableStateOf<Int?>(null) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val pops = remember { List(hunt.targets.size) { Animatable(0f) } }
    val ripples = remember { mutableStateListOf<Ripple>() }
    var rid by remember { mutableIntStateOf(0) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3_000, easing = LinearEasing)), label = "loop")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "pulse")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(500); speaker.say("Can you find them all?") }

    fun found(i: Int) {
        val k = hunt.targets[i].kind
        kit.sound.play("pop", .9f + hunt.found.count { it } * .06f); kit.sound.buzz(20); speaker.say(Things.names[k] + "!")
        if (hintAt == i) hintAt = null
        tick++
        scope.launch { pops[i].snapTo(0f); pops[i].animateTo(1f, spring(.35f, 220f)) }
        if (hunt.done) {
            done = true
            if (n == Levels.DAILY) { if (hunt.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", hunt.stars) } else kit.prefs.setStars(n, hunt.stars)
            scope.launch { delay(700); kit.sound.play("win"); speaker.say("You found them all!"); delay(1_600); panel = true }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "hunt_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(Levels.sceneNames[scene], style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text((if (n == Levels.DAILY) "Daily hunt" else "Level $n") + " · find ${hunt.targets.size}", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                @Suppress("UNUSED_EXPRESSION") tick   // recompose the counter and the to-find list after each find / hint
                val left = HINTS - hunt.hints
                RoundButton("🔍", p.secondary, size = 50.dp, enabled = left > 0 && !done, tag = "hint") {
                    hunt.hint()?.let { hintAt = it; kit.sound.play("hint"); tick++; scope.launch { delay(3_500); if (hintAt == it) hintAt = null } }
                }
                Text("$left", style = Kid.copy(color = Color.White, fontSize = 18.sp), modifier = Modifier.padding(start = 4.dp).testTag("hints_$left"))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                val onTap by rememberUpdatedState { o: Offset, w: Float, h: Float ->
                    if (!done) {
                        val i = hunt.tap(o.x / w, o.y / h, w / h)
                        if (i != null) found(i) else { kit.sound.play("tap", .7f); ripples += Ripple(rid++, o) }
                    }
                }
                Box(Modifier.aspectRatio(ASPECT, matchHeightConstraintsFirst = maxWidth / maxHeight > ASPECT).shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
                    .pointerInput(Unit) { detectTapGestures { o -> onTap(o, size.width.toFloat(), size.height.toFloat()) } }.testTag("scene")) {
                    Canvas(Modifier.fillMaxSize()) {
                        @Suppress("UNUSED_EXPRESSION") tick
                        drawScene(scene, t)
                        val w = size.width; val h = size.height
                        for (d in hunt.decoys) rotate(d.tilt, Offset(d.x * w, d.y * h)) { drawThing(d.kind, Offset(d.x * w, d.y * h), d.size * w / 2) }
                        for ((i, tg) in hunt.targets.withIndex()) {
                            val c = Offset(tg.x * w, tg.y * h); val r = tg.size * w / 2
                            if (hunt.found[i]) glow(c, r * 1.8f, .7f)
                            val s = if (hunt.found[i]) 1f + .25f * (1f - pops[i].value) + .05f * sin(t * 12.56f + i) else 1f
                            rotate(if (hunt.found[i]) 0f else tg.tilt, c) { scale(s, c) { drawThing(tg.kind, c, r) } }
                            if (hunt.found[i]) drawCircle(Color(0xFF2ECC71), r * 1.25f, c, style = Stroke(w * .008f))
                            if (hintAt == i) { drawCircle(Color(0xFFFFC233), r * (1.6f + .4f * pulse), c, style = Stroke(w * .012f)); drawCircle(Color.White.copy(alpha = .25f), r * 1.6f, c) }
                        }
                    }
                    for (rp in ripples) key(rp.id) {
                        val a = remember { Animatable(0f) }
                        LaunchedEffect(Unit) { a.animateTo(1f, tween(450)); ripples.remove(rp) }
                        Canvas(Modifier.fillMaxSize()) { drawCircle(Color.White.copy(alpha = .7f * (1f - a.value)), size.width * .06f * a.value + 1f, rp.at, style = Stroke(size.width * .008f)) }
                    }
                    // star burst on each find
                    for ((i, tg) in hunt.targets.withIndex()) if (hunt.found[i] && pops[i].value < 1f) Canvas(Modifier.fillMaxSize()) {
                        val c = Offset(tg.x * size.width, tg.y * size.height); val a = pops[i].value
                        for (k in 0 until 8) { val ang = k * .785f; drawLine(Party[k % Party.size].copy(alpha = 1f - a), c + Offset(cos(ang), sin(ang)) * (size.width * .05f * a), c + Offset(cos(ang), sin(ang)) * (size.width * (.05f * a + .03f)), size.width * .01f, StrokeCap.Round) }
                    }
                }
            }
            // what to find
            Row(Modifier.fillMaxWidth().padding(10.dp).shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Color.White).padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly) {
                for ((i, tg) in hunt.targets.withIndex()) {
                    val f = hunt.found[i]
                    Box(Modifier.weight(1f).aspectRatio(1f).graphicsLayer { val s = if (f) 1f + .3f * (1f - pops[i].value) else 1f; scaleX = s; scaleY = s }
                        .testTag(if (f) "found_$i" else "find_$i"), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize().padding(3.dp)) { drawThing(tg.kind, center, size.minDimension * .42f, shadow = !f) }
                        if (f) Text("✔", style = Kid.copy(fontSize = 13.sp, color = Color(0xFF2ECC71)), modifier = Modifier.align(Alignment.BottomEnd))
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Well done!", "Sharp eyes!", "Super seeker!")[hunt.stars - 1])
        Stars(hunt.stars)
        Text("You found all ${hunt.targets.size}" + if (hunt.hints > 0) " (${hunt.hints} hint${if (hunt.hints > 1) "s" else ""})" else "!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next level", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a magnifying glass over a duck and a star. */
@Composable
fun LogoHidden(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_600), RepeatMode.Reverse), label = "k")
    Canvas(modifier) {
        val s = size.minDimension
        drawThing(1, Offset(s * .25f, s * .3f), s * .14f); drawThing(4, Offset(s * .78f, s * .72f), s * .13f)
        val c = Offset(s * (.5f + k * .06f), s * .46f)
        drawCircle(Color(0xFFBFE4FF).copy(alpha = .6f), s * .24f, c); drawThing(2, c, s * .16f)
        drawCircle(Color(0xFF2B2140), s * .24f, c, style = Stroke(s * .05f))
        drawLine(Color(0xFF8A5530), c + Offset(s * .17f, s * .17f), c + Offset(s * .36f, s * .36f), s * .08f, StrokeCap.Round)
    }
}
