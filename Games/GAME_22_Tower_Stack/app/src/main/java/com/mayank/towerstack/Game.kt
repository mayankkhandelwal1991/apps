package com.mayank.towerstack

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.drawscope.translate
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
import kotlin.math.abs
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
val BlockColors = listOf(Color(0xFFFF6B6B), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF8A3D))
private const val BH = .1f        // block height as a fraction of the play width

@Composable
fun TowerGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

private class Falling(val id: Int, val b: Block, val fromY: Int, val spin: Float, val miss: Boolean)

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val tower = remember { Tower(Levels.level(n, today)) }
    val lv = tower.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var ms by remember { mutableLongStateOf(0L) }          // since the current block appeared
    var frame by remember { mutableLongStateOf(0L) }
    var busy by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var word by remember { mutableStateOf<String?>(null) }
    val land = remember { Animatable(1f) }
    val falling = remember { mutableStateListOf<Falling>() }
    var fid by remember { mutableIntStateOf(0) }
    val cam by animateFloatAsState((tower.height - 4).coerceAtLeast(0).toFloat(), tween(500), label = "cam")
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(6_000, easing = LinearEasing)), label = "clouds")
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) {
        speaker.say("Tap to drop the block. Build ${lv.target} high!")
        var last = -1L
        while (!done) withFrameMillis { now -> if (last >= 0 && !busy) ms += now - last; frame = now; last = now }
    }

    fun drop() {
        if (busy || done) return
        val x = tower.swingX(ms)
        val h = tower.height
        val (r, piece) = tower.drop(x)
        tick++; busy = true
        when (r) {
            Drop.PERFECT -> { kit.sound.play("star", 1f + (tower.perfects % 5) * .08f); kit.sound.buzz(20); word = "Perfect!" }
            Drop.TRIM -> { kit.sound.play("pop", .9f + h * .02f); word = null }
            Drop.MISS -> { kit.sound.play("error"); word = "Oops!"; speaker.say("Oops! Try again.") }
        }
        if (piece != null) falling += Falling(fid++, piece, h + 1, if (piece.cx > .5f) 1f else -1f, r == Drop.MISS)
        scope.launch {
            if (r != Drop.MISS) { land.snapTo(0f); land.animateTo(1f, tween(220, easing = FastOutLinearInEasing)) } else delay(220)
            ms = 0; busy = false
            if (tower.done) {
                done = true
                if (n == Levels.DAILY) { if (tower.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", tower.stars) } else kit.prefs.setStars(n, tower.stars)
                kit.sound.play("complete"); delay(400); kit.sound.play("win"); speaker.say("What a tall tower!"); delay(1_500); panel = true
            }
            delay(500); word = null
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "tower_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Text(if (n == Levels.DAILY) "Daily tower" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp), modifier = Modifier.weight(1f))
                @Suppress("UNUSED_EXPRESSION") tick
                Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 6.dp).testTag("height_${tower.height}")) {
                    Text("🧱 ${tower.height} / ${lv.target}", style = Kid.copy(fontSize = 20.sp, color = Ink))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
                .pointerInput(Unit) { detectTapGestures(onPress = { drop() }) }.testTag("stack"), contentAlignment = Alignment.TopCenter) {
                Canvas(Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_EXPRESSION") frame
                    val w = size.width; val h = size.height; val bh = w * BH
                    val ground = h - h * .08f
                    fun yOf(level: Int) = ground - (level + 1) * bh + cam * bh      // top edge of block at [level]
                    sky(t, cam)
                    translate(0f, cam * bh) { drawRect(Color(0xFF7ED36B), Offset(0f, ground), Size(w, h)); drawRect(Color(0xFF5DB65A), Offset(0f, ground), Size(w, h * .015f)) }
                    // the tower
                    val wob = if (done) sin(frame / 90f) * 2f else 0f
                    rotate(wob, Offset(w / 2, ground + cam * bh)) {
                        for ((i, b) in tower.blocks.withIndex()) {
                            val drop = if (i == tower.blocks.lastIndex && i > 0 && land.value < 1f) (1f - land.value) * bh * 2.2f else 0f
                            block(b, Offset(b.cx * w, yOf(i) - drop), b.w * w, bh, i == 0, i)
                        }
                        if (done) { val tb = tower.top; val fx = tb.cx * w; val fy = yOf(tower.blocks.lastIndex)
                            drawLine(Ink, Offset(fx, fy), Offset(fx, fy - bh * 1.4f), w * .008f)
                            drawPath(Path().apply { moveTo(fx, fy - bh * 1.4f); lineTo(fx + bh * (.9f + .1f * sin(frame / 120f)), fy - bh * 1.15f); lineTo(fx, fy - bh * .9f); close() }, Color(0xFFFF4D6D)) }
                    }
                    // the crane and the swinging block
                    if (!done) {
                        val sx = tower.swingX(ms) * w; val sy = yOf(tower.height + 1) - bh * 1.6f
                        val railY = minOf(sy - bh * 2.2f, h * .08f).coerceAtLeast(h * .04f)
                        drawLine(Color(0xFFFFB300), Offset(0f, railY), Offset(w, railY), w * .02f)
                        for (k in 0..10) drawLine(Color(0xFFE09B00), Offset(w * k / 10f, railY - w * .01f), Offset(w * (k + .5f) / 10f, railY + w * .01f), w * .005f)
                        drawRoundRect(Color(0xFF5B6B80), Offset(sx - w * .04f, railY - w * .025f), Size(w * .08f, w * .05f), CornerRadius(w * .01f))
                        if (!busy) {
                            drawLine(Color(0xFF5B6B80), Offset(sx, railY), Offset(sx, sy), w * .006f)
                            block(Block(sx / w, tower.nextW, (tower.blocks.size * 7 + 3) % 6), Offset(sx, sy), tower.nextW * w, bh, false, tower.blocks.size)
                        }
                    }
                }
                // falling pieces each animate on their own
                for (f in falling.toList()) key(f.id) {
                    val a = remember { Animatable(0f) }
                    LaunchedEffect(Unit) { a.animateTo(1f, tween(900, easing = LinearEasing)); falling.remove(f) }
                    Canvas(Modifier.fillMaxSize()) {
                        val w = size.width; val h = size.height; val bh = w * BH; val ground = h - h * .08f
                        val y0 = ground - (f.fromY + 1) * bh + cam * bh
                        val y = y0 + a.value * a.value * h * .9f; val x = f.b.cx * w + f.spin * a.value * w * .15f
                        rotate(f.spin * a.value * 160f, Offset(x, y + bh / 2)) { block(f.b, Offset(x, y), f.b.w * w, bh, false, f.b.face) }
                    }
                }
                word?.let { Text(it, style = Kid.copy(fontSize = 40.sp, color = if (it == "Oops!") Color(0xFFE8333F) else Color.White), modifier = Modifier.align(Alignment.Center).testTag("word_$it")) }
                @Suppress("UNUSED_EXPRESSION") frame
                if (!busy && !done && abs(tower.swingX(ms) - tower.top.cx) <= Tower.PERFECT * tower.top.w * .7f) Box(Modifier.size(1.dp).testTag("aligned"))
                if (done) Box(Modifier.fillMaxSize().testTag("built"))
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("You built it!", "Great tower!", "Super builder!")[tower.stars - 1])
        Stars(tower.stars)
        Text("${tower.perfects} perfect drops" + if (tower.misses > 0) " · ${tower.misses} missed" else "", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next tower", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun DrawScope.sky(t: Float, cam: Float) {
    val w = size.width; val h = size.height
    // the higher the tower, the deeper the sky
    val k = (cam / 20f).coerceIn(0f, 1f)
    fun mix(a: Color, b: Color) = Color(a.red + (b.red - a.red) * k, a.green + (b.green - a.green) * k, a.blue + (b.blue - a.blue) * k)
    drawRect(Brush.verticalGradient(listOf(mix(Color(0xFF8FD8FF), Color(0xFF3B4BA8)), mix(Color(0xFFE3F6FF), Color(0xFF9EC9FF)))))
    if (k > .3f) for (i in 0..20) drawCircle(Color.White.copy(alpha = (k - .3f)), w * .005f, Offset(w * ((i * .37f) % 1f), h * ((i * .21f) % .6f)))
    for (i in 0..2) { val x = ((t + i * .33f) % 1f) * w * 1.4f - w * .2f; val y = h * (.15f + i * .18f) + cam * w * BH * .3f
        drawCircle(Color.White.copy(alpha = .85f), w * .05f, Offset(x, y)); drawCircle(Color.White.copy(alpha = .85f), w * .07f, Offset(x + w * .06f, y - w * .02f)); drawCircle(Color.White.copy(alpha = .85f), w * .05f, Offset(x + w * .12f, y)) }
}

/** A block with an animal face; [c] = top-centre. */
fun DrawScope.block(b: Block, c: Offset, w: Float, h: Float, base: Boolean, i: Int) {
    val col = if (base) Color(0xFF8A6D4F) else BlockColors[i % BlockColors.size]
    val left = c.x - w / 2
    drawRoundRect(Color(0x33000000), Offset(left + h * .06f, c.y + h * .08f), Size(w, h), CornerRadius(h * .2f))
    drawRoundRect(col, Offset(left, c.y), Size(w, h), CornerRadius(h * .2f))
    drawRoundRect(Color.White.copy(alpha = .25f), Offset(left + h * .1f, c.y + h * .1f), Size(w - h * .2f, h * .22f), CornerRadius(h * .1f))
    if (base || w < h * 1.1f) return
    val fc = Offset(c.x, c.y + h * .55f); val r = h * .32f
    when (b.face % 6) {
        0 -> for (s in listOf(-1f, 1f)) drawCircle(col.copy(red = col.red * .8f, green = col.green * .8f, blue = col.blue * .8f), r * .45f, fc + Offset(s * r * 1.1f, -r * .9f))
        1 -> for (s in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(fc.x + s * r * .6f, fc.y - r * .7f); lineTo(fc.x + s * r * 1.2f, fc.y - r * 1.5f); lineTo(fc.x + s * r * 1.3f, fc.y - r * .5f); close() }, col)
        2 -> for (s in listOf(-1f, 1f)) drawCircle(Color.White, r * .5f, fc + Offset(s * r * .7f, -r * .7f))
        else -> {}
    }
    for (s in listOf(-1f, 1f)) { drawCircle(Color.White, r * .32f, fc + Offset(s * r * .65f, -r * .25f)); drawCircle(Ink, r * .17f, fc + Offset(s * r * .68f, -r * .22f)) }
    drawCircle(Color(0xFFFF7A9A).copy(alpha = .4f), r * .22f, fc + Offset(-r * 1.2f, r * .15f)); drawCircle(Color(0xFFFF7A9A).copy(alpha = .4f), r * .22f, fc + Offset(r * 1.2f, r * .15f))
    when (b.face % 6) {
        3 -> drawOval(Color(0xFFFFB3C7), fc + Offset(-r * .35f, -r * .05f), Size(r * .7f, r * .45f))
        4 -> drawPath(Path().apply { moveTo(fc.x - r * .25f, fc.y); lineTo(fc.x + r * .25f, fc.y); lineTo(fc.x, fc.y + r * .3f); close() }, Color(0xFFFF8A3D))
        else -> drawArc(Ink, 20f, 140f, false, fc + Offset(-r * .35f, -r * .1f), Size(r * .7f, r * .5f), style = Stroke(r * .14f, cap = StrokeCap.Round))
    }
}

/** Drawn logo: a little tower of three smiling blocks. */
@Composable
fun LogoTower(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 6.28f, infiniteRepeatable(tween(2_000, easing = LinearEasing)), label = "k")
    Canvas(modifier) {
        val s = size.minDimension; val bh = s * .2f
        for (i in 0..2) block(Block(.5f, .6f - i * .08f, i * 2 + 1), Offset(s / 2 + (if (i == 2) sin(k) * s * .03f else 0f), s * .78f - (i + 1) * bh), (.6f - i * .08f) * s, bh, false, i + 1)
    }
}
