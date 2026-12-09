package com.mayank.skyhop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val skies = listOf(
    listOf(Color(0xFF8FD8FF), Color(0xFFE3F6FF)), listOf(Color(0xFFFFB38A), Color(0xFFFFE6C7)),
    listOf(Color(0xFFB59CFF), Color(0xFFFFD6EC)), listOf(Color(0xFF3B4BA8), Color(0xFF9EC9FF)),
)

@Composable
fun SkyGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val f = remember { Flight(Levels.level(n, today)) }
    val lv = f.level
    val speaker = rememberSpeaker()
    var frame by remember { mutableLongStateOf(0L) }
    var started by remember { mutableStateOf(false) }
    var lastFlap by remember { mutableLongStateOf(-10_000L) }
    var lastBonk by remember { mutableLongStateOf(-10_000L) }
    var passed by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val sky = skies[((if (n == Levels.DAILY) 15 else n) - 1).coerceAtLeast(0) / 8 % skies.size]
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) {
        speaker.say("Tap to flap! Fly through the clouds.")
        var last = -1L
        while (!f.done) withFrameMillis { now ->
            if (last >= 0 && started) {
                when (f.step(((now - last) / 1000f).coerceAtMost(1 / 30f))) {
                    Event.PASSED -> { passed = f.passed; kit.sound.play("pop", 1f + (passed % 6) * .07f) }
                    Event.BONK -> { lastBonk = now; kit.sound.play("tap", .6f); kit.sound.buzz(30) }
                    Event.NONE -> if (f.passed != passed) passed = f.passed
                }
            }
            frame = now; last = now
        }
        done = true
        if (n == Levels.DAILY) { if (f.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", f.stars) } else kit.prefs.setStars(n, f.stars)
        kit.sound.play("complete"); delay(400); kit.sound.play("win"); speaker.say("Home to the nest!"); delay(1_500); panel = true
    }

    fun tap() {
        if (done) return
        if (!started) started = true
        f.flap(); lastFlap = frame; kit.sound.play("click", 1.4f)
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "sky_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Text(if (n == Levels.DAILY) "Daily flight" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp), modifier = Modifier.weight(1f))
                Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 6.dp).testTag("passed_$passed")) {
                    Text("🫐 ${f.berries}   ☁️ $passed/${lv.gaps.size}", style = Kid.copy(fontSize = 18.sp, color = Ink))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
                .pointerInput(Unit) { detectTapGestures(onPress = { tap() }) }.testTag("sky")) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width; val h = size.height
                    drawRect(Brush.verticalGradient(sky))
                    // far hills and clouds scroll slower
                    for (k in -1..4) { val x = ((k * .5f - f.pos * .25f) % 2f + 2f) % 2f - .5f
                        drawOval(Color.White.copy(alpha = .45f), Offset(x * w, h * (.1f + (k and 1) * .08f)), Size(w * .3f, h * .06f)) }
                    for (k in -1..3) { val x = ((k * .8f - f.pos * .5f) % 3.2f + 3.2f) % 3.2f - .8f
                        drawOval(Color(0xFF9BE08A).copy(alpha = .7f), Offset(x * w, h * .86f), Size(w * .9f, h * .3f)) }
                    drawRect(Color(0xFF7ED36B), Offset(0f, h * .97f), Size(w, h * .03f))
                    // cloud columns and berries
                    for ((i, g) in lv.gaps.withIndex()) {
                        val cx = (g.x - f.pos) * w; if (cx < -w * .3f || cx > w * 1.3f) continue
                        val top = (g.cy - g.h / 2) * h; val bottom = (g.cy + g.h / 2) * h
                        val squish = if (i == f.passed && frame - lastBonk < 250) .92f + .08f * ((frame - lastBonk) / 250f) else 1f
                        column(cx, 0f, top, w * Levels.COL_W * squish, true)
                        column(cx, bottom, h, w * Levels.COL_W * squish, false)
                        if (i >= f.passed) berry(Offset(cx, g.cy * h + sin(frame / 300f + i) * h * .01f), w * .025f)
                    }
                    // the nest and rainbow at the end
                    val ex = (lv.end - f.pos) * w
                    if (ex < w * 1.6f) {
                        for ((k, c) in listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF)).withIndex())
                            drawArc(c, 180f, 180f, false, Offset(ex - w * .35f + k * w * .025f, h * .45f + k * w * .025f), Size(w * .7f - k * w * .05f, h * .7f), style = Stroke(w * .025f))
                        drawOval(Color(0xFF8A5530), Offset(ex - w * .12f, h * .86f), Size(w * .24f, h * .07f))
                    }
                    // the chick
                    val bx = Flight.BIRD_X * w; val by = f.y * h
                    val tilt = (f.vy * 60f).coerceIn(-25f, 40f)
                    val flapK = ((frame - lastFlap) / 220f).coerceIn(0f, 1f)
                    val bonkK = ((frame - lastBonk) / 400f).coerceIn(0f, 1f)
                    rotate(tilt, Offset(bx, by)) { chick(Offset(bx, by), Flight.R * h * 1.2f, flapK, bonkK < 1f, frame) }
                    if (bonkK < 1f) for (s in 0 until 5) { val a = s * 2 * PI / 5 + bonkK * 4
                        drawCircle(Color(0xFFFFE07A).copy(alpha = 1 - bonkK), w * .012f, Offset(bx + (cos(a) * w * .08f * (.5f + bonkK)).toFloat(), by - h * .03f + (sin(a) * w * .05f).toFloat())) }
                }
                if (!started && !done) Text("Tap to fly!", style = Kid.copy(fontSize = 40.sp, color = Color.White), modifier = Modifier.align(Alignment.Center).testTag("tap_to_fly"))
                // test hint (no visible effect): the chick is under the next gap's centre and not already rising
                val g = f.nextGap
                @Suppress("UNUSED_EXPRESSION") frame
                if (started && g != null && f.y > g.cy + .02f && f.vy > -.1f) Box(Modifier.size(1.dp).testTag("below"))
                if (done) Box(Modifier.fillMaxSize().testTag("landed"))
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Home at last!", "Lovely flying!", "Super flyer!")[f.stars - 1])
        Stars(f.stars)
        Text("${f.berries} berries" + if (f.bonks > 0) " · ${f.bonks} bumps" else " · no bumps!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next flight", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** A puffy column of cloud from [y0] to [y1], centred on [cx]. [hangs] = top column (rounded bottom end). */
private fun DrawScope.column(cx: Float, y0: Float, y1: Float, cw: Float, hangs: Boolean) {
    if (y1 - y0 < 2f) return
    val r = cw * .38f
    drawRect(Color.White, Offset(cx - cw / 2 + r * .4f, y0), Size(cw - r * .8f, y1 - y0))
    var y = y0; var k = 0
    while (y <= y1) { for (s in listOf(-1f, 1f)) drawCircle(Color.White, r, Offset(cx + s * (cw / 2 - r * .6f), y + if (k % 2 == 0) 0f else r * .3f)); y += r * 1.2f; k++ }
    val end = if (hangs) y1 else y0
    for (s in listOf(-1f, 0f, 1f)) drawCircle(Color.White, r * (if (s == 0f) 1.25f else 1f), Offset(cx + s * cw * .3f, end))
    drawCircle(Color(0xFFE3EEF9), r * .9f, Offset(cx + cw * .18f, end + (if (hangs) -r * .2f else r * .2f)))
}

private fun DrawScope.berry(c: Offset, r: Float) {
    for ((x, y) in listOf(-.5f to .2f, .5f to .2f, 0f to -.4f)) drawCircle(Color(0xFF5B5FEF), r, c + Offset(x * r * 1.4f, y * r * 1.4f))
    drawCircle(Color.White.copy(alpha = .5f), r * .3f, c + Offset(-r * .6f, -r * .1f))
    drawLine(Color(0xFF3CB45A), c - Offset(0f, r * 1.2f), c - Offset(-r * .6f, r * 2f), r * .3f, StrokeCap.Round)
}

/** The round chick. [flapK] 0 = just flapped .. 1 = gliding; [dizzy] after a bump. */
fun DrawScope.chick(c: Offset, r: Float, flapK: Float, dizzy: Boolean, frame: Long) {
    val wing = if (flapK < 1f) sin(flapK * PI.toFloat() * 3) * 50f else sin(frame / 140f) * 10f
    rotate(-30f + wing, c + Offset(-r * .2f, 0f)) { drawOval(Color(0xFFF2B630), Offset(c.x - r * 1.1f, c.y - r * .2f), Size(r * .9f, r * .55f)) }
    drawCircle(Color(0xFFFFD54F), r, c)
    drawOval(Color(0xFFFFF0A8), Offset(c.x - r * .5f, c.y), Size(r * .9f, r * .75f))
    for (k in -1..1) drawLine(Color(0xFFF2B630), c + Offset(k * r * .15f, -r * .95f), c + Offset(k * r * .3f, -r * 1.35f), r * .12f, StrokeCap.Round)
    val e = c + Offset(r * .35f, -r * .3f)
    if (dizzy) { drawArc(Ink, 0f, 300f, false, e - Offset(r * .14f, r * .14f), Size(r * .28f, r * .28f), style = Stroke(r * .07f)) }
    else { drawCircle(Ink, r * .14f, e); drawCircle(Color.White, r * .05f, e + Offset(r * .04f, -r * .05f)) }
    drawPath(Path().apply { moveTo(c.x + r * .8f, c.y - r * .15f); lineTo(c.x + r * 1.3f, c.y); lineTo(c.x + r * .8f, c.y + r * .15f); close() }, Color(0xFFFF8A3D))
    drawCircle(Color(0xFFFF7A9A).copy(alpha = .45f), r * .15f, c + Offset(r * .45f, r * .1f))
}

/** Drawn logo: the chick flying between two cloud columns. */
@Composable
fun LogoSky(modifier: Modifier) {
    val inf = androidx.compose.animation.core.rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1_800, easing = androidx.compose.animation.core.LinearEasing)), label = "k")
    val frame = (k * 1_800).toLong()
    Canvas(modifier) {
        val s = size.minDimension
        column(s * .15f, 0f, s * .3f, s * .22f, true); column(s * .15f, s * .72f, s, s * .22f, false)
        column(s * .85f, 0f, s * .42f, s * .22f, true); column(s * .85f, s * .85f, s, s * .22f, false)
        chick(Offset(s * .5f, s * .5f + sin(frame / 300f) * s * .05f), s * .14f, ((frame % 900) / 300f).coerceAtMost(1f), false, frame)
    }
}
