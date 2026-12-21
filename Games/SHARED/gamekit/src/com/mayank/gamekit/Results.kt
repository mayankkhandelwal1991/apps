package com.mayank.gamekit

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val TAU = (2 * PI).toFloat()
private fun rnd(i: Int, k: Int = 0): Float { val v = sin(i * 91.7f + k * 47.3f) * 43758.547f; return v - kotlin.math.floor(v) }

@Composable
internal fun rememberDecor(decor: List<String>, size: Int): List<TextLayoutResult> {
    val m = rememberTextMeasurer()
    return remember(decor, size) { decor.map { m.measure(it, TextStyle(fontSize = size.sp)) } }
}

/**
 * Full-screen end of a level: the mascot celebrates (or rests), the scene fits the game's [Look], and [content]
 * (title, stars, buttons) sits on the card. [won] = false is the game-over version.
 */
@Composable
fun ResultPanel(won: Boolean, content: @Composable ColumnScope.() -> Unit) {
    Dialog({}, DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)) { ResultScene(won, content) }
}

@Composable
internal fun ResultScene(won: Boolean, content: @Composable ColumnScope.() -> Unit) {
    val kit = LocalKit.current; val p = kit.p; val look = kit.look
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(if (won) .55f else .75f, if (won) 220f else 160f)) }
    val t = rememberInfiniteTransition(label = "result")
    val f = t.animateFloat(0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "f")
    val bob = t.animateFloat(0f, 1f, infiniteRepeatable(tween(if (won) 420 else 1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val decor = rememberDecor(look.decor, 30)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val e = enter.value.coerceIn(0f, 1f)
            if (won) {
                drawRect(Brush.radialGradient(listOf(p.skyTop.copy(alpha = .75f * e), p.primary.darker(.5f).copy(alpha = .88f * e)), Offset(size.width / 2, size.height * .3f), size.maxDimension * .7f))
                val c = Offset(size.width / 2, size.height * .28f)
                rotate(f.value * 360f / 16 * 4, c) { for (i in 0 until 16 step 2) { val a = i * TAU / 16; val b = (i + 1) * TAU / 16; val r = size.maxDimension * e; drawPath(Path().apply { moveTo(c.x, c.y); lineTo(c.x + cos(a) * r, c.y + sin(a) * r); lineTo(c.x + cos(b) * r, c.y + sin(b) * r); close() }, Color.White.copy(alpha = .13f)) } }
                celebrate(look.win, p, f.value, decor)
            } else {
                // the game's own scene at dusk
                drawRect(Brush.verticalGradient(listOf(lerp(Color(0xFF39406B), p.primary, .3f).copy(alpha = .93f * e), lerp(Color(0xFF1C2040), p.primary, .22f).copy(alpha = .95f * e))))
                drawScene(look.scene, p, f.value, .3f * e)
            }
        }
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 20.dp).widthIn(max = 420.dp).graphicsLayer {
                val e = enter.value; val h = 700 * density
                if (!won) { translationY = (1 - e) * -h * .4f; rotationZ = sin(e * 3 * TAU) * 4 * (1 - e) }
                else when (look.win) {
                    WinStyle.CONFETTI -> translationY = (1 - e) * -h
                    WinStyle.FIREWORKS -> { scaleX = e; scaleY = e }
                    WinStyle.BALLOONS -> translationY = (1 - e) * h
                    WinStyle.STARS -> { scaleX = e; scaleY = e; rotationZ = (1 - e) * -200 }
                    WinStyle.BUBBLES -> { scaleX = e * (2 - e).coerceIn(.8f, 1.3f); scaleY = e }
                    WinStyle.RAIN -> { rotationX = (1 - e) * 90; cameraDistance = 14 * density; alpha = e.coerceIn(0f, 1f) }
                }
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(190.dp, 124.dp), contentAlignment = Alignment.Center) {
                if (won) {
                    Box(Modifier.graphicsLayer { translationY = (8 - 20 * bob.value) * density; scaleY = .96f + .07f * bob.value; rotationZ = (bob.value - .5f) * 10 }) { Logo(108) }
                    Text("👑", fontSize = 34.sp, modifier = Modifier.align(Alignment.TopCenter).graphicsLayer { translationY = (-8 - 24 * bob.value) * density; rotationZ = (bob.value - .5f) * 16 })
                } else {
                    Box(Modifier.graphicsLayer { translationY = 12 * density; rotationZ = -10 + 8 * bob.value }) { Logo(98) }
                    Canvas(Modifier.fillMaxSize()) { sad(look.lose, f.value, lerp(Color(0xFF343A64), p.primary, .28f)) }
                    if (look.lose == LoseStyle.SLEEPY) for (k in 0..2) Text("z", style = Kid.copy(color = Color.White, fontSize = (18 + 6 * k).sp), modifier = Modifier.graphicsLayer { val g = (f.value * 3 + k / 3f) % 1f; translationX = (46 + 26 * g) * density; translationY = (-14 - 42 * g) * density; alpha = 1 - g })
                }
            }
            val shape = RoundedCornerShape(32.dp)
            Column(
                Modifier.fillMaxWidth().background(if (won) p.accent else Color(0xFF8E97C4), shape).padding(6.dp).background(Color.White, RoundedCornerShape(27.dp))
                    .border(2.dp, (if (won) p.accent else Color(0xFF8E97C4)).darker(.12f).copy(alpha = .3f), RoundedCornerShape(27.dp)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(13.dp), content = content,
            )
        }
    }
}

/** The celebration behind (and around) the card. [f] loops 0..1. */
internal fun DrawScope.celebrate(style: WinStyle, p: Palette, f: Float, decor: List<TextLayoutResult>) {
    val w = size.width; val h = size.height; val u = 1.dp.toPx()
    val cols = listOf(p.accent, p.secondary, Color.White, Color(0xFFFFE27A), Color(0xFFFF7AA8), Color(0xFF7FD8FF))
    fun emoji(i: Int, x: Float, y: Float, rot: Float, a: Float = 1f) { val l = decor[i % decor.size]; val o = Offset(x - l.size.width / 2f, y - l.size.height / 2f); rotate(rot, Offset(x, y)) { drawText(l, topLeft = o, alpha = a) } }
    when (style) {
        WinStyle.CONFETTI -> for (i in 0 until 80) {
            val y = ((rnd(i) + f * (2 + i % 3)) % 1f) * (h + 40 * u) - 20 * u; val c = Offset(w * rnd(i, 1) + sin((f * 4 + rnd(i, 2)) * TAU) * 14 * u, y)
            rotate((f * (3 + i % 4) * 360) + i * 30, c) { drawRoundRect(cols[i % 6], c, Size(12 * u, 7 * u), CornerRadius(2 * u)) }
        }
        WinStyle.FIREWORKS -> for (b in 0 until 7) {
            val g = (f * 3 + b / 7f) % 1f; val c = Offset(w * (.12f + .76f * rnd(b, 3)), h * (.08f + .7f * rnd(b, 4))); val r = 105 * u * (1 - (1 - g) * (1 - g))
            for (k in 0 until 18) { val a = k * TAU / 18; val d = Offset(cos(a), sin(a)); drawLine(cols[(b + k % 2) % 6].copy(alpha = 1 - g), c + d * (r * .72f) + Offset(0f, g * g * 26 * u), c + d * r + Offset(0f, g * g * 26 * u), 4 * u, StrokeCap.Round) }
        }
        WinStyle.BALLOONS -> for (i in 0 until 14) {
            val g = (rnd(i) + f * (1 + i % 2)) % 1f; val r = (20 + 12 * rnd(i, 1)) * u; val c = Offset(w * ((i + .5f) / 14f) + sin((f * 3 + rnd(i, 2)) * TAU) * 10 * u, h * 1.1f - g * h * 1.3f)
            drawLine(Color.White.copy(alpha = .7f), c + Offset(0f, r), c + Offset(sin(f * 4 * TAU + i) * 5 * u, r * 2.6f), 2 * u); drawOval(cols[i % 6], c - Offset(r * .85f, r), Size(r * 1.7f, r * 2.1f)); drawOval(Color.White.copy(alpha = .5f), c - Offset(r * .5f, r * .7f), Size(r * .4f, r * .6f))
        }
        WinStyle.STARS -> for (i in 0 until 30) {
            val g = (rnd(i) + f * 2) % 1f; val a = rnd(i, 1) * TAU; val c = Offset(w / 2, h * .3f) + Offset(cos(a), sin(a)) * (g * h * .75f); val r = (6 + 16 * g) * u
            rotate(f * 720 + i * 30, c) { drawPath(Path().apply { for (k in 0 until 10) { val b = k * TAU / 10; val q = if (k % 2 == 0) r else r * .48f; if (k == 0) moveTo(c.x + cos(b) * q, c.y + sin(b) * q) else lineTo(c.x + cos(b) * q, c.y + sin(b) * q) }; close() }, cols[listOf(3, 2, 0)[i % 3]].copy(alpha = (1.1f - g).coerceAtMost(1f))) }
        }
        WinStyle.BUBBLES -> for (i in 0 until 34) {
            val g = (rnd(i) + f * (1 + i % 3)) % 1f; val r = (8 + 22 * rnd(i, 1)) * u; val c = Offset(w * rnd(i, 2) + sin((f * 4 + rnd(i, 3)) * TAU) * 12 * u, h * 1.08f - g * h * 1.2f)
            drawCircle(cols[i % 6].copy(alpha = .35f), r, c); drawCircle(Color.White.copy(alpha = .8f), r, c, style = Stroke(2 * u)); drawCircle(Color.White.copy(alpha = .9f), r * .2f, c - Offset(r * .4f, r * .4f))
        }
        WinStyle.RAIN -> for (i in 0 until 30) emoji(i, w * rnd(i, 1) + sin((f * 2 + rnd(i, 2)) * TAU) * 12 * u, ((rnd(i) + f * (1 + i % 3)) % 1f) * (h + 80 * u) - 40 * u, sin((f * 3 + rnd(i, 3)) * TAU) * 30)
    }
}

/** What happens round the mascot when a level is lost: gentle, never scary. */
private fun DrawScope.sad(style: LoseStyle, f: Float, night: Color) {
    val u = 1.dp.toPx(); val c = Offset(size.width / 2, size.height / 2)
    when (style) {
        LoseStyle.CLOUD -> {
            for (i in 0 until 9) { val g = (f * 6 + rnd(i)) % 1f; val x = c.x + (i - 4) * 12 * u; val y = 22 * u + g * 92 * u; drawLine(Color(0xFF8FD3FF).copy(alpha = 1 - g), Offset(x, y), Offset(x - 2 * u, y + 9 * u), 3 * u, StrokeCap.Round) }
            val x = c.x + sin(f * TAU) * 5 * u; val y = 14 * u; val col = Color(0xFFE4E9F7)
            drawOval(col, Offset(x - 56 * u, y - 8 * u), Size(112 * u, 28 * u)); drawCircle(col, 20 * u, Offset(x - 18 * u, y - 6 * u)); drawCircle(col, 25 * u, Offset(x + 14 * u, y - 10 * u))
        }
        LoseStyle.DIZZY -> for (i in 0 until 5) {
            val a = (f * 3 + i / 5f) * TAU; val o = Offset(c.x + cos(a) * 62 * u, 16 * u + sin(a) * 13 * u); val r = (8 + 2.5f * sin(a)) * u
            drawPath(Path().apply { for (k in 0 until 10) { val b = k * TAU / 10 - TAU / 4; val q = if (k % 2 == 0) r else r * .45f; if (k == 0) moveTo(o.x + cos(b) * q, o.y + sin(b) * q) else lineTo(o.x + cos(b) * q, o.y + sin(b) * q) }; close() }, Color(0xFFFFE27A))
        }
        LoseStyle.SLEEPY -> { val m = Offset(c.x - 70 * u, 26 * u); drawCircle(Color(0xFFFFF3B0), 20 * u, m); drawCircle(night, 17 * u, m + Offset(9 * u, -5 * u))
            for (i in 0 until 6) drawCircle(Color.White.copy(alpha = .3f + .6f * abs(sin((f * 2 + rnd(i)) * TAU))), 2 * u, Offset(size.width * rnd(i, 1), 60 * u * rnd(i, 2))) }
    }
}
