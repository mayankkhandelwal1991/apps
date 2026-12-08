package com.mayank.brainykidsacademy

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val TokenColors = listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFFA259FF), Color(0xFFFF8A3D))

/** Draws picture [thing] in [color], centred at [c] with radius [r]. Original artwork drawn from shapes. */
fun DrawScope.drawThing(thing: Int, color: Color, c: Offset, r: Float) {
    val dark = color.darker(0.25f); val light = color.lighter(0.45f)
    when (thing) {
        0 -> { // apple
            drawCircle(Brush.radialGradient(listOf(light, color, dark), c - Offset(r * .3f, r * .3f), r * 1.4f), r * .82f, c + Offset(0f, r * .1f))
            drawLine(Color(0xFF6D4C41), c - Offset(0f, r * .55f), c - Offset(-r * .08f, r * .95f), r * .12f, StrokeCap.Round)
            val leaf = Path().apply { moveTo(c.x + r * .05f, c.y - r * .75f); quadraticTo(c.x + r * .55f, c.y - r * 1.1f, c.x + r * .6f, c.y - r * .7f); quadraticTo(c.x + r * .3f, c.y - r * .55f, c.x + r * .05f, c.y - r * .75f) }
            drawPath(leaf, Color(0xFF43A047))
            drawCircle(Color.White.copy(alpha = .5f), r * .16f, c + Offset(-r * .35f, -r * .2f))
        }
        1 -> { // star
            val p = Path()
            for (i in 0 until 10) {
                val rr = if (i % 2 == 0) r else r * .45f; val a = -PI / 2 + i * PI / 5
                val x = c.x + (rr * cos(a)).toFloat(); val y = c.y + (rr * sin(a)).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close(); drawPath(p, Brush.radialGradient(listOf(light, color, dark), c, r)); drawPath(p, dark, style = Stroke(r * .06f))
        }
        2 -> { // balloon
            drawOval(Brush.radialGradient(listOf(light, color, dark), c - Offset(r * .25f, r * .4f), r * 1.3f), c - Offset(r * .62f, r * .95f), Size(r * 1.24f, r * 1.5f))
            drawLine(Color(0xFF9E9E9E), c + Offset(0f, r * .55f), c + Offset(r * .1f, r * 1f), r * .05f)
            drawCircle(Color.White.copy(alpha = .55f), r * .14f, c + Offset(-r * .3f, -r * .5f))
        }
        3 -> { // fish
            drawOval(Brush.horizontalGradient(listOf(light, color, dark)), c - Offset(r * .8f, r * .5f), Size(r * 1.3f, r))
            val tail = Path().apply { moveTo(c.x + r * .4f, c.y); lineTo(c.x + r * .95f, c.y - r * .45f); lineTo(c.x + r * .95f, c.y + r * .45f); close() }
            drawPath(tail, dark)
            drawCircle(Color.White, r * .15f, c + Offset(-r * .45f, -r * .1f)); drawCircle(Color(0xFF2B2140), r * .08f, c + Offset(-r * .47f, -r * .1f))
        }
        4 -> { // flower
            for (i in 0 until 6) { val a = i * PI / 3; drawCircle(color, r * .36f, c + Offset((r * .5f * cos(a)).toFloat(), (r * .5f * sin(a)).toFloat())) }
            drawCircle(Color(0xFFFFD54F), r * .3f, c); drawCircle(Color(0xFFFFA000), r * .3f, c, style = Stroke(r * .06f))
        }
        5 -> { // car
            drawRoundRect(Brush.verticalGradient(listOf(light, color)), c + Offset(-r * .9f, -r * .15f), Size(r * 1.8f, r * .6f), CornerRadius(r * .2f))
            drawRoundRect(color, c + Offset(-r * .5f, -r * .55f), Size(r, r * .5f), CornerRadius(r * .2f))
            drawRoundRect(Color(0xFFBBDEFB), c + Offset(-r * .38f, -r * .45f), Size(r * .34f, r * .3f), CornerRadius(r * .08f))
            drawRoundRect(Color(0xFFBBDEFB), c + Offset(r * .04f, -r * .45f), Size(r * .34f, r * .3f), CornerRadius(r * .08f))
            for (x in listOf(-.5f, .5f)) { drawCircle(Color(0xFF37474F), r * .24f, c + Offset(r * x, r * .45f)); drawCircle(Color(0xFFB0BEC5), r * .1f, c + Offset(r * x, r * .45f)) }
        }
        6 -> { // heart
            val p = Path().apply {
                moveTo(c.x, c.y + r * .8f)
                cubicTo(c.x - r * 1.3f, c.y - r * .1f, c.x - r * .6f, c.y - r * 1.1f, c.x, c.y - r * .4f)
                cubicTo(c.x + r * .6f, c.y - r * 1.1f, c.x + r * 1.3f, c.y - r * .1f, c.x, c.y + r * .8f)
            }
            drawPath(p, Brush.radialGradient(listOf(light, color, dark), c - Offset(r * .3f, r * .3f), r * 1.4f))
        }
        else -> { // ball
            drawCircle(Brush.radialGradient(listOf(light, color, dark), c - Offset(r * .3f, r * .3f), r * 1.4f), r * .8f, c)
            drawArc(Color.White.copy(alpha = .8f), 200f, 140f, false, c - Offset(r * .8f, r * .3f), Size(r * 1.6f, r * .6f), style = Stroke(r * .1f))
            drawArc(Color.White.copy(alpha = .8f), 20f, 140f, false, c - Offset(r * .8f, r * .3f), Size(r * 1.6f, r * .6f), style = Stroke(r * .1f))
        }
    }
}

/** Owl mood for the mascot. */
enum class Mood { IDLE, HAPPY, OOPS, CHEER }

/**
 * Professor Hoot, the academy owl (original character): blinks, bobs, jumps when happy, tilts when wrong.
 * [beat] changes every answer so the reaction replays.
 */
@Composable
fun Owl(mood: Mood, beat: Int, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "owl")
    val bob by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "bob")
    val blinkT by t.animateFloat(0f, 1f, infiniteRepeatable(tween(3200)), label = "blink")
    val jump = remember { Animatable(0f) }
    val tilt = remember { Animatable(0f) }
    LaunchedEffect(beat, mood) {
        when (mood) {
            Mood.HAPPY, Mood.CHEER -> { jump.snapTo(0f); jump.animateTo(1f, tween(180)); jump.animateTo(0f, spring(0.35f, 300f)) }
            Mood.OOPS -> { tilt.animateTo(-12f, tween(150)); tilt.animateTo(12f, tween(220)); tilt.animateTo(0f, spring(0.4f, 200f)) }
            Mood.IDLE -> {}
        }
    }
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val s = minOf(w / 1.0f, h / 1.15f)
        val c = Offset(w / 2, h / 2 + s * .05f - bob * s * .03f - jump.value * s * .18f)
        val body = Color(0xFF8D6E63); val belly = Color(0xFFF5E1C8); val wing = Color(0xFF6D4C41)
        rotate(tilt.value, c) {
            // wings (flap when happy)
            val flap = if (mood == Mood.HAPPY || mood == Mood.CHEER) jump.value * 35f else 0f
            rotate(-20f - flap, c + Offset(-s * .3f, 0f)) { drawOval(wing, c + Offset(-s * .5f, -s * .1f), Size(s * .3f, s * .5f)) }
            rotate(20f + flap, c + Offset(s * .3f, 0f)) { drawOval(wing, c + Offset(s * .2f, -s * .1f), Size(s * .3f, s * .5f)) }
            // body + belly
            drawOval(Brush.verticalGradient(listOf(body.lighter(0.15f), body), c.y - s * .4f, c.y + s * .45f), c + Offset(-s * .36f, -s * .38f), Size(s * .72f, s * .83f))
            drawOval(belly, c + Offset(-s * .22f, -s * .05f), Size(s * .44f, s * .45f))
            for (i in 0 until 3) drawArc(body.lighter(0.25f), 20f, 140f, false, c + Offset(-s * .12f + i * s * .08f - s * .04f, s * .05f + (i % 2) * s * .08f), Size(s * .1f, s * .08f), style = Stroke(s * .015f))
            // ear tufts
            val tufts = Path().apply { moveTo(c.x - s * .3f, c.y - s * .3f); lineTo(c.x - s * .35f, c.y - s * .5f); lineTo(c.x - s * .15f, c.y - s * .36f); moveTo(c.x + s * .3f, c.y - s * .3f); lineTo(c.x + s * .35f, c.y - s * .5f); lineTo(c.x + s * .15f, c.y - s * .36f) }
            drawPath(tufts, body.darker(0.1f))
            // eyes
            val blink = blinkT > 0.95f
            for (dx in listOf(-1f, 1f)) {
                val e = c + Offset(dx * s * .14f, -s * .18f)
                drawCircle(Color(0xFFFFF8E1), s * .13f, e); drawCircle(Color(0xFFFFB300), s * .13f, e, style = Stroke(s * .02f))
                if (blink || mood == Mood.HAPPY || mood == Mood.CHEER) drawArc(Color(0xFF2B2140), 200f, 140f, false, e - Offset(s * .07f, s * .02f), Size(s * .14f, s * .1f), style = Stroke(s * .025f, cap = StrokeCap.Round))
                else { drawCircle(Color(0xFF2B2140), s * .065f, e + Offset(0f, s * .01f)); drawCircle(Color.White, s * .022f, e + Offset(-s * .02f, -s * .015f)) }
            }
            // beak
            val beak = Path().apply { moveTo(c.x - s * .05f, c.y - s * .1f); lineTo(c.x + s * .05f, c.y - s * .1f); lineTo(c.x, c.y - s * .01f); close() }
            drawPath(beak, Color(0xFFFFA000))
            // feet
            for (dx in listOf(-.1f, .1f)) drawOval(Color(0xFFFFA000), c + Offset(dx * s - s * .06f, s * .42f), Size(s * .12f, s * .06f))
            // graduation cap
            translate(c.x, c.y - s * .42f) {
                val cap = Path().apply { moveTo(-s * .3f, 0f); lineTo(0f, -s * .1f); lineTo(s * .3f, 0f); lineTo(0f, s * .1f); close() }
                drawRect(Color(0xFF263238), Offset(-s * .13f, 0f), Size(s * .26f, s * .09f))
                drawPath(cap, Color(0xFF37474F))
                drawLine(Color(0xFFFFC233), Offset(0f, 0f), Offset(s * .22f, s * .05f), s * .015f)
                drawCircle(Color(0xFFFFC233), s * .03f, Offset(s * .22f, s * .1f))
            }
        }
    }
}
