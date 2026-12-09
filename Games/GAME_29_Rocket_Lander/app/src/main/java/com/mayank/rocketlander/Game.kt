package com.mayank.rocketlander

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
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
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val Alien = listOf(Color(0xFF7ED957), Color(0xFFFF8FD1), Color(0xFF7FD6FF))

@Composable
fun LanderGame(daily: Boolean, exit: () -> Unit) {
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
    var bumpAt by remember { mutableLongStateOf(-9_999L) }
    var cheerAt by remember { mutableLongStateOf(-9_999L) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val inf = rememberInfiniteTransition(label = "t")
    val tw by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3_000, easing = LinearEasing)), label = "twinkle")
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) {
        speaker.say(if (lv.pads.size == 1) "Hold to fly! Land gently by the alien." else "Hold to fly! Bring a parcel to each alien.")
        var last = -1L; var engine = 0L
        while (!f.done) withFrameMillis { now ->
            if (last >= 0 && started) {
                when (f.step(((now - last) / 1000f).coerceAtMost(1 / 20f))) {
                    Event.BUMP -> { bumpAt = now; kit.sound.play("pop", .6f); kit.sound.buzz(30) }
                    Event.DELIVERED -> { cheerAt = now; kit.sound.play("star"); speaker.say("Delivered!") }
                    Event.LANDED -> kit.sound.play("tap", .8f)
                    else -> {}
                }
                if (f.thrust && f.flying && now - engine > 130) { engine = now; kit.sound.play("tap", .45f) }
            }
            frame = now; last = now
        }
        done = true; cheerAt = frame
        if (n == Levels.DAILY) { if (f.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", f.stars) } else kit.prefs.setStars(n, f.stars)
        kit.sound.play("complete"); delay(400); kit.sound.play("win"); kit.sound.buzz(40); speaker.say("All parcels delivered!"); delay(1_600); panel = true
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "lander_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily flight" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    @Suppress("UNUSED_EXPRESSION") frame
                    Text("📦 ${f.target}/${lv.pads.size}" + if (f.bumps > 0) "  ·  bumps ${f.bumps}" else "", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 14.sp),
                        modifier = Modifier.testTag("delivered_${f.target}"))
                }
                if (lv.wind != 0f) Text(if (lv.wind > 0) "💨➡️" else "⬅️💨", fontSize = 22.sp)
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                val unit = minOf(maxWidth / W, maxHeight / H)
                @Suppress("UNUSED_EXPRESSION") frame
                Box(Modifier.size(unit * W, unit * H).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            if (f.done) return@awaitEachGesture
                            started = true
                            fun zone(x: Float) = when { x < size.width / 3f -> -1; x > size.width * 2f / 3f -> 1; else -> 0 }
                            f.thrust = true; f.dir = zone(down.position.x)
                            while (true) {
                                val e = awaitPointerEvent(); val ch = e.changes.first()
                                if (!ch.pressed) break
                                f.dir = zone(ch.position.x); ch.consume()
                            }
                            f.thrust = false; f.dir = 0
                        }
                    }.testTag("sky")) {
                    Canvas(Modifier.fillMaxSize()) {
                        val u = size.width / W
                        space(u, tw, lv.wind, f.t)
                        for ((i, pad) in lv.pads.withIndex()) pad(pad, i, u, f.t, i < f.target, i == f.target && !done, frame - cheerAt < 1_500 && i == f.target - 1 || done)
                        val squash = if (frame - bumpAt < 300) 1f - (300 - (frame - bumpAt)) / 300f * .25f else 1f
                        rocket(Offset(f.x * u, f.y * u), u, f.dir * 12f, f.thrust && f.flying, frame, squash)
                        if (frame - bumpAt < 600) drawCircle(Color.White.copy(alpha = (600 - (frame - bumpAt)) / 600f * .6f), u * (.6f + (frame - bumpAt) / 600f), Offset(f.x * u, (f.y + FOOT) * u), style = Stroke(u * .08f))
                        // zone hints along the bottom
                        if (!started) for (z in 0..2) drawRoundRect(Color.White.copy(alpha = .12f), Offset(size.width * z / 3f + u * .2f, size.height - u * 1.6f), Size(size.width / 3f - u * .4f, u * 1.2f), CornerRadius(u * .4f))
                    }
                    if (!started) Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("👆 Hold to fly", style = Kid.copy(fontSize = 26.sp, color = Color.White), modifier = Modifier.testTag("ready"))
                        Text("Hold on the left or right to steer", style = Kid.copy(fontSize = 15.sp, color = Color.White.copy(alpha = .9f)))
                    }
                    if (frame - bumpAt < 600) Text("Boing!", style = Kid.copy(fontSize = 22.sp, color = Color(0xFFFFD54F)), modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp))
                    // what a calm pilot would do now (lets device tests fly like a careful child)
                    val (th, d) = Autopilot.decide(f)
                    Box(Modifier.testTag("ap_${if (th) 1 else 0}_$d"))
                    if (!f.flying && !done) Box(Modifier.testTag("landed"))
                    if (done) Box(Modifier.fillMaxSize().testTag("all_delivered"))
                }
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Delivered!", "Smooth flying!", "Super pilot!")[f.stars - 1])
        Stars(f.stars)
        Text("${lv.pads.size} parcels" + if (f.bumps > 0) " · ${f.bumps} bumps" else " · no bumps!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next flight", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun DrawScope.space(u: Float, tw: Float, wind: Float, t: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF120B3A), Color(0xFF3A2C8C), Color(0xFF6B4FC8))))
    for (k in 0..34) drawCircle(Color.White.copy(alpha = .35f + .65f * ((sin((tw * 6.28f) + k * 1.3f) + 1) / 2)), u * (.04f + (k % 3) * .02f), Offset(w * ((k * .377f) % 1f), h * ((k * .613f) % .75f)))
    drawCircle(Color(0xFFFF8FB1), u * 1.6f, Offset(w * .85f, h * .13f)); drawArc(Color(0xFFFFD1E0), 200f, 140f, false, Offset(w * .85f - u * 2.3f, h * .13f - u * .4f), Size(u * 4.6f, u * .9f), style = Stroke(u * .15f))
    if (wind != 0f) for (k in 0..3) { val x = (((t * .25f * wind * 4 + k * .27f) % 1f + 1f) % 1f) * w; val y = h * (.25f + k * .12f); drawLine(Color.White.copy(alpha = .25f), Offset(x, y), Offset(x - u * 1.2f * kotlin.math.sign(wind), y), u * .08f, StrokeCap.Round) }
    // moon ground with craters
    drawRect(Color(0xFFB8B3D6), Offset(0f, GROUND * u), Size(w, h - GROUND * u))
    drawRect(Color(0xFFD5D1EC), Offset(0f, GROUND * u), Size(w, u * .15f))
    for ((x, r) in listOf(1.5f to .5f, 4.2f to .3f, 7f to .45f, 9f to .25f)) drawOval(Color(0xFF9E98C2), Offset((x - r) * u, (GROUND + .45f) * u), Size(r * 2 * u, r * u))
}

private fun DrawScope.pad(pad: Pad, i: Int, u: Float, t: Float, delivered: Boolean, isTarget: Boolean, cheer: Boolean) {
    val x = pad.x(t) * u; val top = pad.top * u; val pw = pad.w * u
    val pillar = pw * .45f
    drawRect(Color(0xFF7A729E), Offset(x - pillar / 2, top), Size(pillar, GROUND * u - top))
    for (k in 0 until ((GROUND - pad.top) / .8f).toInt()) drawLine(Color(0xFF8F87B5), Offset(x - pillar / 2, top + (k + .5f) * .8f * u), Offset(x + pillar / 2, top + (k + .9f) * .8f * u), u * .06f)
    drawRoundRect(if (delivered) Color(0xFF2ECC71) else Color(0xFFE6E2F5), Offset(x - pw / 2, top - u * .05f), Size(pw, u * .3f), CornerRadius(u * .1f))
    for (k in 0..3) drawRect(Color(0xFFFFC233), Offset(x - pw / 2 + (k + .25f) * pw / 4, top), Size(pw / 8, u * .2f))
    for (s in listOf(-1f, 1f)) drawCircle(if (isTarget && (t * 3) % 1f < .5f) Color(0xFFFF4D6D) else Color(0xFF6B6580), u * .1f, Offset(x + s * pw / 2, top - u * .05f))
    // the alien friend waiting at the side of the pad
    val ax = x + pw * .38f; val hop = if (cheer) kotlin.math.abs(sin(t * 12f)) * u * .3f else 0f
    val c = Offset(ax, top - u * .45f - hop); val col = Alien[i % 3]
    drawLine(col, c, c - Offset(u * .12f, u * .45f), u * .05f); drawCircle(col, u * .08f, c - Offset(u * .12f, u * .47f))
    drawCircle(col, u * .32f, c); drawCircle(Color.White, u * .12f, c - Offset(0f, u * .05f)); drawCircle(Ink, u * .06f, c - Offset(0f, u * .05f))
    drawArc(Ink, 20f, 140f, false, c + Offset(-u * .12f, u * .02f), Size(u * .24f, u * .16f), style = Stroke(u * .04f))
    val wave = if (isTarget || cheer) sin(t * 8f) * 25f else 0f
    rotate(-30f + wave, c + Offset(-u * .3f, 0f)) { drawLine(col, c + Offset(-u * .3f, 0f), c + Offset(-u * .65f, -u * .1f), u * .09f, StrokeCap.Round) }
    if (delivered) { drawRoundRect(Color(0xFFC98B4F), c + Offset(u * .2f, u * .05f), Size(u * .35f, u * .3f), CornerRadius(u * .04f)); drawLine(Color(0xFFFF4D6D), c + Offset(u * .375f, u * .05f), c + Offset(u * .375f, u * .35f), u * .05f) }
    if (isTarget) { val by = top - u * (1.6f + sin(t * 5f) * .15f)
        drawPath(Path().apply { moveTo(x - u * .3f, by); lineTo(x + u * .3f, by); lineTo(x, by + u * .4f); close() }, Color(0xFFFFD54F)) }
}

/** The little rocket with a face in the window. */
fun DrawScope.rocket(c: Offset, u: Float, tilt: Float, fire: Boolean, frame: Long, squash: Float = 1f) {
    rotate(tilt, c) { scale(1f / squash, squash, c + Offset(0f, FOOT * u)) {
        if (fire) { val k = .7f + ((frame / 40) % 3) * .15f
            drawPath(Path().apply { moveTo(c.x - u * .22f, c.y + u * .45f); lineTo(c.x, c.y + u * (.45f + 1f * k)); lineTo(c.x + u * .22f, c.y + u * .45f); close() }, Color(0xFFFF8A3D))
            drawPath(Path().apply { moveTo(c.x - u * .12f, c.y + u * .45f); lineTo(c.x, c.y + u * (.45f + .6f * k)); lineTo(c.x + u * .12f, c.y + u * .45f); close() }, Color(0xFFFFE07A)) }
        for (s in listOf(-1f, 1f)) { drawLine(Color(0xFF6B6580), c + Offset(s * u * .25f, u * .3f), c + Offset(s * u * .45f, FOOT * u), u * .07f, StrokeCap.Round)
            drawPath(Path().apply { moveTo(c.x + s * u * .28f, c.y); lineTo(c.x + s * u * .55f, c.y + u * .45f); lineTo(c.x + s * u * .28f, c.y + u * .35f); close() }, Color(0xFFE8333F)) }
        drawRoundRect(Color(0xFFF4F4F8), Offset(c.x - u * .3f, c.y - u * .45f), Size(u * .6f, u * .95f), CornerRadius(u * .3f))
        drawPath(Path().apply { moveTo(c.x - u * .29f, c.y - u * .3f); quadraticTo(c.x, c.y - u * 1.05f, c.x + u * .29f, c.y - u * .3f); close() }, Color(0xFFE8333F))
        drawCircle(Color(0xFF7FD6FF), u * .17f, c + Offset(0f, -u * .05f)); drawCircle(Color(0xFF3D8BFF), u * .17f, c + Offset(0f, -u * .05f), style = Stroke(u * .05f))
        for (s in listOf(-1f, 1f)) drawCircle(Ink, u * .03f, c + Offset(s * u * .06f, -u * .08f))
        drawArc(Ink, 20f, 140f, false, c + Offset(-u * .06f, -u * .06f), Size(u * .12f, u * .08f), style = Stroke(u * .025f))
    } }
}

/** Drawn logo: the rocket bobbing over a pad with its flame flickering. */
@Composable
fun LogoLander(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_600, easing = LinearEasing)), label = "k")
    Canvas(modifier) {
        val s = size.minDimension; val u = s / 3.2f
        drawCircle(Color(0xFF3A2C8C), s * .48f, center)
        drawRoundRect(Color(0xFFE6E2F5), Offset(s * .3f, s * .78f), Size(s * .4f, s * .05f), CornerRadius(s * .02f))
        rocket(Offset(s / 2, s * (.48f + sin(k * 6.28f) * .04f)), u, 0f, true, (k * 1000).toLong())
    }
}
