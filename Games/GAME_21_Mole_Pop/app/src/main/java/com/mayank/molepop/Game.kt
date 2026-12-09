package com.mayank.molepop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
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
private const val RISE = 200L

@Composable
fun MoleGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

private class Bonk(val hole: Int, val at: Long, val kind: Hit, val x: Float, val y: Float)

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val round = remember { Round(Levels.level(n, today)) }
    val lv = round.level
    val speaker = rememberSpeaker()
    var now by remember { mutableLongStateOf(-1_500L) }        // < 0: "Ready?"
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val bonks = remember { mutableStateListOf<Bonk>() }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_000, easing = LinearEasing)), label = "loop")
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) {
        speaker.say(if (lv.pops.any { it.kind == Kind.HEDGEHOG }) "Boop the moles, but not the hedgehogs!" else "Boop the moles!")
        var start = -1L
        while (!round.over(now)) {
            withFrameMillis { ms -> if (start < 0) start = ms; now = ms - start - 1_500L }
        }
        done = true
        if (n == Levels.DAILY) { if (round.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", round.stars) } else kit.prefs.setStars(n, round.stars)
        kit.sound.play("complete"); delay(400); kit.sound.play("win")
        speaker.say(listOf("Good booping!", "Great booping!", "Super booper!")[round.stars - 1]); delay(1_300); panel = true
    }

    fun tap(hole: Int, x: Float, y: Float) {
        if (done || now < 0) return
        val h = round.tap(hole, now)
        bonks += Bonk(hole, now, h, x, y); if (bonks.size > 12) bonks.removeAt(0)
        when (h) {
            Hit.MOLE -> { kit.sound.play("pop", 1f + (round.moles % 6) * .06f); kit.sound.buzz(15) }
            Hit.GOLD -> { kit.sound.play("star"); kit.sound.buzz(40); speaker.say("Golden mole!") }
            Hit.PRICKLY -> { kit.sound.play("error"); speaker.say("Ouch! Prickly!") }
            Hit.MISS -> kit.sound.play("tap", .7f)
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "mole_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily round" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    // time left
                    Box(Modifier.padding(top = 4.dp).fillMaxWidth(.8f).height(10.dp).clip(RoundedCornerShape(5.dp)).background(Color.White.copy(alpha = .35f))) {
                        Box(Modifier.fillMaxWidth((1f - now.coerceAtLeast(0).toFloat() / lv.length).coerceIn(0f, 1f)).height(10.dp).background(Color(0xFFFFD54F)))
                    }
                }
                Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 6.dp).testTag("score_${round.score}")) {
                    Text("🐹 ${round.score}", style = Kid.copy(fontSize = 22.sp, color = Ink))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) { meadow(t) }
                Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                    val vis = round.visible(now)
                    for (row in 0 until lv.rows) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        for (c in 0 until lv.cols) {
                            val i = row * lv.cols + c
                            val pop = vis[i]
                            // the last bonk in this hole, for the sinking + stars animation
                            val bonk = bonks.lastOrNull { it.hole == i && now - it.at < 450 && it.kind != Hit.MISS }
                            val gone = lv.pops.lastOrNull { it.hole == i && round.wasHit(it.id) && bonk != null }
                            Box(Modifier.weight(1f).aspectRatio(1f).padding(4.dp)
                                .pointerInput(i) { detectTapGestures(onPress = { o -> tap(i, o.x / size.width, o.y / size.height) }) }.testTag("hole_$i")) {
                                Canvas(Modifier.fillMaxSize()) {
                                    val shown = pop ?: gone
                                    val rise = when {
                                        bonk != null && gone != null -> (1f - (now - bonk.at) / 300f).coerceIn(0f, 1f)
                                        shown == null -> 0f
                                        else -> minOf(1f, (now - shown.at).toFloat() / RISE, (shown.at + shown.stay - now).toFloat() / RISE).coerceIn(0f, 1f)
                                    }
                                    hole(shown?.kind, rise, t, bonk != null)
                                    if (bonk != null) {
                                        val k = (now - bonk.at) / 450f
                                        hammer(Offset(bonk.x * size.width, bonk.y * size.height), size.width * .22f, k)
                                        if (bonk.kind != Hit.PRICKLY) for (s in 0 until 5) { val a = s * 2 * PI / 5 + k * 3
                                            drawCircle(Party[s], size.width * .03f * (1 - k), Offset(size.width / 2 + (cos(a) * size.width * .3f * (.5f + k)).toFloat(), size.height * .35f + (sin(a) * size.width * .2f * (.5f + k)).toFloat())) }
                                    }
                                }
                                if (pop != null) Box(Modifier.size(1.dp).testTag("up_${i}_${pop.kind.name}"))
                                bonk?.let { b ->
                                    val label = when (b.kind) { Hit.MOLE -> "+1"; Hit.GOLD -> "+3"; Hit.PRICKLY -> "Ouch!"; Hit.MISS -> "" }
                                    Text(label, style = Kid.copy(fontSize = 22.sp, color = if (b.kind == Hit.PRICKLY) Color(0xFFE8333F) else Color.White, textAlign = TextAlign.Center),
                                        modifier = Modifier.align(Alignment.TopCenter).padding(top = (20 - (now - b.at) / 25).coerceAtLeast(0).toInt().dp))
                                }
                            }
                        }
                    }
                }
                if (now < 0) Text(if (now < -700) "Ready?" else "Go!", style = Kid.copy(fontSize = 64.sp, color = Color.White), modifier = Modifier.testTag("ready"))
                if (done) Box(Modifier.fillMaxSize().testTag("round_over"))
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good booping!", "Great booping!", "Super booper!")[round.stars - 1])
        Stars(round.stars)
        Text("${round.score} points" + if (round.prickles > 0) " · ${round.prickles} prickly" else "", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next level", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun DrawScope.meadow(t: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF9BE08A), Color(0xFF5DB65A))))
    for (k in 0..14) { val x = w * ((k * .37f) % 1f); val y = h * ((k * .23f) % 1f); val s = sin(t * 6.28f + k) * 4f
        for (a in 0 until 5) { val ang = a * 2 * PI / 5; drawCircle(listOf(Color.White, Color(0xFFFFE07A), Color(0xFFFFB3C7))[k % 3], w * .012f, Offset(x + (cos(ang) * w * .014f).toFloat() + s, y + (sin(ang) * w * .014f).toFloat())) }
        drawCircle(Color(0xFFFFC233), w * .008f, Offset(x + s, y)) }
}

/** A hole with whatever is in it, [rise] 0 (hidden) .. 1 (fully up). */
private fun DrawScope.hole(kind: Kind?, rise: Float, t: Float, bonked: Boolean) {
    val w = size.width; val h = size.height
    val hc = Offset(w / 2, h * .72f)
    drawOval(Color(0xFF8A5530), Offset(w * .08f, h * .6f), Size(w * .84f, h * .3f))
    drawOval(Color(0xFF3B2418), Offset(w * .15f, h * .64f), Size(w * .7f, h * .2f))
    if (kind != null && rise > 0f) {
        val r = w * .26f
        val c = Offset(w / 2, hc.y - r * 1.25f * rise + r * .35f)
        clipRect(0f, 0f, w, hc.y + h * .02f) {
            when (kind) {
                Kind.MOLE, Kind.GOLD -> mole(c, r, kind == Kind.GOLD, t, bonked)
                Kind.HEDGEHOG -> hedgehog(c, r, t)
            }
        }
    }
    // front lip of the hole over the body
    drawArc(Color(0xFFA0683F), 0f, 180f, true, Offset(w * .08f, h * .6f), Size(w * .84f, h * .3f))
    drawArc(Color(0xFF8A5530), 0f, 180f, false, Offset(w * .08f, h * .6f), Size(w * .84f, h * .3f), style = Stroke(w * .03f))
}

fun DrawScope.mole(c: Offset, r: Float, gold: Boolean, t: Float, bonked: Boolean) {
    val fur = if (gold) Color(0xFFFFC233) else Color(0xFF8D6E63); val belly = if (gold) Color(0xFFFFE9A6) else Color(0xFFD7B79E)
    drawRoundRect(fur, c - Offset(r * .85f, r * .9f), Size(r * 1.7f, r * 2.4f), CornerRadius(r * .85f))
    drawOval(belly, c - Offset(r * .5f, -r * .1f), Size(r, r * 1.2f))
    for (s in listOf(-1f, 1f)) drawCircle(fur, r * .22f, c + Offset(s * r * .7f, -r * .75f))
    if (bonked) for (s in listOf(-1f, 1f)) { val e = c + Offset(s * r * .32f, -r * .3f); drawLine(Ink, e - Offset(r * .1f, r * .1f), e + Offset(r * .1f, r * .1f), r * .06f, StrokeCap.Round); drawLine(Ink, e + Offset(-r * .1f, r * .1f), e + Offset(r * .1f, -r * .1f), r * .06f, StrokeCap.Round) }
    else { val blink = if ((t * 3) % 1f > .93f) .15f else 1f; for (s in listOf(-1f, 1f)) { drawOval(Ink, c + Offset(s * r * .32f - r * .08f, -r * .4f), Size(r * .16f, r * .2f * blink)); drawCircle(Color.White, r * .035f, c + Offset(s * r * .32f + r * .02f, -r * .35f)) } }
    drawOval(Color(0xFFFF8FB1), c - Offset(r * .16f, r * .12f), Size(r * .32f, r * .22f))
    drawArc(Ink, 20f, 140f, false, c - Offset(r * .14f, -r * .02f), Size(r * .28f, r * .2f), style = Stroke(r * .05f, cap = StrokeCap.Round))
    drawRect(Color.White, c + Offset(-r * .07f, r * .12f), Size(r * .14f, r * .1f))
    for (s in listOf(-1f, 1f)) for (k in 0..1) drawLine(Ink.copy(alpha = .5f), c + Offset(s * r * .2f, -r * (.0f + k * .06f)), c + Offset(s * r * .6f, -r * (.05f + k * .1f)), r * .025f)
    for (s in listOf(-1f, 1f)) drawOval(Color(0xFFFFB3C7), c + Offset(s * r * .55f - r * .18f, r * .55f), Size(r * .36f, r * .22f))
    if (gold) { drawPath(Path().apply { moveTo(c.x - r * .4f, c.y - r * .85f); lineTo(c.x - r * .4f, c.y - r * 1.2f); lineTo(c.x - r * .2f, c.y - r * 1.0f); lineTo(c.x, c.y - r * 1.3f); lineTo(c.x + r * .2f, c.y - r * 1.0f); lineTo(c.x + r * .4f, c.y - r * 1.2f); lineTo(c.x + r * .4f, c.y - r * .85f); close() }, Color(0xFFFFE07A))
        for (k in 0..3) { val a = k * PI / 2 + t * 6.28; drawCircle(Color.White, r * .06f, c + Offset((cos(a) * r * 1.1).toFloat(), (sin(a) * r * .9).toFloat() - r * .3f)) } }
}

fun DrawScope.hedgehog(c: Offset, r: Float, t: Float) {
    val wig = sin(t * 25f) * 3f
    for (k in 0 until 13) { val a = PI + k * PI / 12; val tip = c + Offset((cos(a) * r * 1.35).toFloat(), (sin(a) * r * 1.35).toFloat())
        rotate(wig, c) { drawLine(Color(0xFF5D4037), c, tip, r * .22f, StrokeCap.Round) } }
    drawRoundRect(Color(0xFF6D4C41), c - Offset(r * .95f, r * .7f), Size(r * 1.9f, r * 2.2f), CornerRadius(r * .9f))
    drawOval(Color(0xFFF1D7B8), c - Offset(r * .6f, r * .45f), Size(r * 1.2f, r * 1.6f))
    for (s in listOf(-1f, 1f)) { drawCircle(Ink, r * .1f, c + Offset(s * r * .28f, -r * .15f)); drawCircle(Color(0xFFFF7A9A).copy(alpha = .5f), r * .1f, c + Offset(s * r * .42f, r * .1f)) }
    drawCircle(Ink, r * .12f, c + Offset(0f, r * .08f))
    drawArc(Ink, 200f, 140f, false, c - Offset(r * .15f, -r * .22f), Size(r * .3f, r * .2f), style = Stroke(r * .05f, cap = StrokeCap.Round))
}

/** A squeaky toy hammer swinging down at [at]; [k] 0..1 through the swing. */
private fun DrawScope.hammer(at: Offset, len: Float, k: Float) {
    if (k >= 1f) return
    val ang = if (k < .3f) -50f + k / .3f * 50f else 0f
    rotate(ang, at + Offset(len * .9f, len * .9f)) {
        drawLine(Color(0xFFFFC233), at + Offset(len * .9f, len * .9f), at + Offset(len * .1f, len * .1f), len * .18f, StrokeCap.Round)
        rotate(-45f, at) { drawRoundRect(Color(0xFFE8333F), at - Offset(len * .45f, len * .22f), Size(len * .9f, len * .44f), CornerRadius(len * .2f))
            drawRoundRect(Color.White.copy(alpha = .5f), at - Offset(len * .4f, len * .18f), Size(len * .8f, len * .1f), CornerRadius(len * .05f)) }
    }
}

/** Drawn logo: a mole popping out of a hole. */
@Composable
fun LogoMole(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_600, easing = LinearEasing)), label = "k")
    Canvas(modifier) { hole(Kind.MOLE, (sin(k * 2 * PI).toFloat() * .5f + .7f).coerceIn(0f, 1f), k, false) }
}
