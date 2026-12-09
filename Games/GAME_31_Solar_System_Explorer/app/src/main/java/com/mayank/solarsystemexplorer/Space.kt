package com.mayank.solarsystemexplorer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val Planet.col get() = Color(color)

/** Background stars: fixed positions, each twinkling at its own pace. */
class StarField(count: Int) {
    private val r = Random(31)
    val pts = List(count) { Triple(Offset(r.nextFloat(), r.nextFloat()), r.nextFloat() * .9f + .3f, r.nextFloat() * 6.28f) }
}

fun DrawScope.starfield(stars: StarField, t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0B0F2E), Color(0xFF1B1550), Color(0xFF2A1450))))
    drawCircle(Brush.radialGradient(listOf(Color(0x335B5BFF), Color.Transparent), Offset(size.width * .85f, size.height * .15f), size.minDimension * .5f), size.minDimension * .5f, Offset(size.width * .85f, size.height * .15f))
    drawCircle(Brush.radialGradient(listOf(Color(0x33FF5BC8), Color.Transparent), Offset(size.width * .1f, size.height * .85f), size.minDimension * .45f), size.minDimension * .45f, Offset(size.width * .1f, size.height * .85f))
    for ((i, s) in stars.pts.withIndex()) {
        val a = .35f + .65f * (.5f + .5f * sin(t * 2 * PI.toFloat() * (1 + i % 4) + s.third))
        drawCircle(Color.White.copy(alpha = a), s.second * density, Offset(s.first.x * size.width, s.first.y * size.height))
    }
}

/** The Sun with a gentle smile and slowly turning rays. */
fun DrawScope.sun(c: Offset, r: Float, t: Float) {
    drawCircle(Brush.radialGradient(listOf(Color(0x88FFC233), Color.Transparent), c, r * 2.3f), r * 2.3f, c)
    rotate(t * 360f, c) {
        for (k in 0 until 12) {
            val a = k * PI.toFloat() / 6; val len = r * (if (k % 2 == 0) 1.45f else 1.3f) + r * .08f * sin(t * 12.56f + k)
            drawLine(Color(0xFFFFB300), c + Offset(cos(a), sin(a)) * r * .9f, c + Offset(cos(a), sin(a)) * len, r * .16f, StrokeCap.Round)
        }
    }
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFC233), Color(0xFFFF8F00)), c - Offset(r * .3f, r * .3f), r * 1.4f), r, c)
    val eye = r * .11f
    for (sx in listOf(-1f, 1f)) drawCircle(Color(0xFF6D3B00), eye, c + Offset(sx * r * .33f, -r * .12f))
    for (sx in listOf(-1f, 1f)) drawCircle(Color(0x66FF5252), r * .14f, c + Offset(sx * r * .55f, r * .15f))
    drawArc(Color(0xFF6D3B00), 20f, 140f, false, c - Offset(r * .35f, r * .1f), Size(r * .7f, r * .5f), style = Stroke(r * .08f, cap = StrokeCap.Round))
}

/** One planet, lit from the Sun's side ([light] points from the planet toward the Sun). */
fun DrawScope.planet(p: Planet, c: Offset, r: Float, t: Float, light: Offset = Offset(-.7f, -.7f), alpha: Float = 1f) {
    val base = p.col
    val hi = c + light * r * .45f
    if (p == Planet.SATURN) ring(c, r, back = true, alpha = alpha)
    if (p == Planet.URANUS) drawOval(Color.White.copy(alpha = .35f * alpha), c - Offset(r * .35f, r * 1.75f), Size(r * .7f, r * 3.5f), style = Stroke(r * .1f))
    drawCircle(Brush.radialGradient(listOf(lerp(base, Color.White, .45f), base, lerp(base, Color.Black, .45f)), hi, r * 2.1f), r, c, alpha = alpha)
    val circle = Path().apply { addOval(Rect(c, r)) }
    clipPath(circle) {
        when (p) {
            Planet.MERCURY -> for ((dx, dy, s) in listOf(Triple(-.3f, -.2f, .22f), Triple(.35f, .25f, .18f), Triple(-.05f, .45f, .14f), Triple(.25f, -.45f, .12f)))
                drawCircle(Color(0xFF7D7268).copy(alpha = .7f * alpha), r * s, c + Offset(dx * r, dy * r))
            Planet.VENUS -> for (k in 0 until 3) drawArc(Color(0xFFFFF0C2).copy(alpha = .55f * alpha), 200f + k * 10, 120f, false,
                c - Offset(r * (1.1f - k * .2f), r * (.9f - k * .45f)), Size(r * (2.2f - k * .4f), r * 1.2f), style = Stroke(r * .14f, cap = StrokeCap.Round))
            Planet.EARTH -> {
                val drift = (t * r * 2) % (r * 4)
                for ((dx, dy, s) in listOf(Triple(-.5f, -.2f, .42f), Triple(.45f, .3f, .36f), Triple(1.5f, -.3f, .4f), Triple(-1.6f, .35f, .38f)))
                    drawOval(Color(0xFF4CAF50).copy(alpha = alpha), c + Offset(dx * r + drift - r * 2, dy * r - s * r * .6f), Size(s * r * 1.6f, s * r * 1.2f))
                drawArc(Color.White.copy(alpha = .8f * alpha), 180f, 180f, true, c - Offset(r * .6f, r * 1.15f), Size(r * 1.2f, r * .5f))
                drawArc(Color.White.copy(alpha = .8f * alpha), 0f, 180f, true, c - Offset(r * .5f, -r * .75f), Size(r * 1f, r * .4f))
            }
            Planet.MARS -> {
                drawOval(Color(0xFF9C3A1F).copy(alpha = .6f * alpha), c + Offset(-r * .6f, -r * .05f), Size(r * .8f, r * .4f))
                drawOval(Color(0xFF9C3A1F).copy(alpha = .5f * alpha), c + Offset(r * .1f, r * .35f), Size(r * .6f, r * .3f))
                drawArc(Color.White.copy(alpha = .9f * alpha), 180f, 180f, true, c - Offset(r * .45f, r * 1.12f), Size(r * .9f, r * .4f))
            }
            Planet.JUPITER -> {
                val bands = listOf(-.62f to 0xFFB5764A, -.3f to 0xFFF3DDB8, -.05f to 0xFFC98A55, .28f to 0xFFF3DDB8, .55f to 0xFFB5764A)
                for ((y, col) in bands) drawRect(Color(col).copy(alpha = .75f * alpha), c + Offset(-r, y * r), Size(r * 2, r * .2f))
                val sx = ((t * .5f) % 1f) * 2 - 1
                drawOval(Color(0xFFD2502C).copy(alpha = alpha), c + Offset(sx * r * .9f - r * .22f, r * .28f), Size(r * .44f, r * .24f))
            }
            Planet.SATURN -> for ((y, col) in listOf(-.45f to 0xFFD8B26A, .05f to 0xFFF6E2B0, .45f to 0xFFD8B26A))
                drawRect(Color(col).copy(alpha = .6f * alpha), c + Offset(-r, y * r), Size(r * 2, r * .22f))
            Planet.URANUS -> drawRect(Color.White.copy(alpha = .15f * alpha), c + Offset(-r * .15f, -r), Size(r * .3f, r * 2))
            Planet.NEPTUNE -> {
                drawOval(Color(0xFF1C2E8C).copy(alpha = .8f * alpha), c + Offset(-r * .45f, -r * .1f), Size(r * .5f, r * .3f))
                drawArc(Color.White.copy(alpha = .6f * alpha), 200f, 60f, false, c - Offset(r * .8f, r * .6f), Size(r * 1.6f, r * .9f), style = Stroke(r * .1f, cap = StrokeCap.Round))
            }
        }
        // the night side, away from the Sun
        drawCircle(Color(0xFF000014).copy(alpha = .35f * alpha), r * 1.05f, c - light * r * .9f)
    }
    if (p == Planet.SATURN) ring(c, r, back = false, alpha = alpha)
}

private fun DrawScope.ring(c: Offset, r: Float, back: Boolean, alpha: Float) {
    val tl = c - Offset(r * 2.1f, r * .62f); val sz = Size(r * 4.2f, r * 1.24f)
    drawArc(Color(0xFFE9D3A0).copy(alpha = .9f * alpha), if (back) 180f else 0f, 180f, false, tl, sz, style = Stroke(r * .32f))
    drawArc(Color(0xFFB79A60).copy(alpha = .8f * alpha), if (back) 180f else 0f, 180f, false, tl + Offset(r * .3f, r * .09f), Size(sz.width - r * .6f, sz.height - r * .18f), style = Stroke(r * .1f))
}
