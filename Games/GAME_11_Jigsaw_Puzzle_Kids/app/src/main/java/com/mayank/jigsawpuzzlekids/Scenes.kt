package com.mayank.jigsawpuzzlekids

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 12 original pictures, drawn in code. Each fills the whole draw area; [t] (seconds) animates the finished picture. */
object Scenes {
    const val COUNT = 12
    val names = listOf("Sunny Farm", "Under the Sea", "Space Trip", "Jungle Friends", "Fairy Castle", "Rainbow Park",
        "Snowy Day", "Beach Fun", "Dino Valley", "Choo-Choo Train", "Balloon Ride", "Night Camp")
}

private val Ink = Color(0xFF2B2140)

fun DrawScope.drawScene(i: Int, t: Float = 0f) {
    val w = size.width; val h = size.height; val u = minOf(w, h) / 100f
    fun sky(top: Long, bottom: Long) = drawRect(Brush.verticalGradient(listOf(Color(top), Color(bottom))))
    fun hill(y: Float, col: Long, bump: Float = 8f) = drawPath(Path().apply {
        moveTo(0f, h * y); for (k in 0..20) { val x = w * k / 20f; lineTo(x, h * y - sin(k * .7f + y * 9f) * bump * u) }; lineTo(w, h); lineTo(0f, h); close()
    }, Color(col))
    fun sun(c: Offset, r: Float) { for (k in 0 until 10) { val a = k * PI.toFloat() / 5 + t * .3f; drawLine(Color(0xFFFFC233), c + Offset(cos(a), sin(a)) * r * 1.2f, c + Offset(cos(a), sin(a)) * r * 1.6f, r * .18f, StrokeCap.Round) }; drawCircle(Color(0xFFFFD54F), r, c); face(c, r) }
    fun cloud(c: Offset, r: Float) { for ((dx, rr) in listOf(-1f to .7f, 0f to 1f, 1f to .75f)) drawCircle(Color.White, r * rr, c + Offset(dx * r, (1 - rr) * r)) }
    fun tree(x: Float, y: Float, s: Float) { drawRect(Color(0xFF8D5A3B), Offset(x - s * .12f, y - s * .2f), Size(s * .24f, s * .7f)); drawCircle(Color(0xFF3FA552), s * .55f, Offset(x, y - s * .55f)); drawCircle(Color(0xFF55C46A), s * .35f, Offset(x - s * .2f, y - s * .75f)) }
    when (i) {
        0 -> { // farm
            sky(0xFF8FD3FF, 0xFFCFF0FF); sun(Offset(w * .82f, h * .16f), 9 * u); cloud(Offset(w * .3f, h * .14f), 7 * u)
            hill(.55f, 0xFF7ED36B); hill(.7f, 0xFF5DBE58, 5f)
            drawRect(Color(0xFFD8433A), Offset(w * .1f, h * .38f), Size(w * .3f, h * .25f)); drawPath(Path().apply { moveTo(w * .07f, h * .4f); lineTo(w * .25f, h * .26f); lineTo(w * .43f, h * .4f); close() }, Color(0xFF9C2A23))
            drawRect(Color.White, Offset(w * .2f, h * .5f), Size(w * .1f, h * .13f)); drawLine(Color(0xFFD8433A), Offset(w * .2f, h * .5f), Offset(w * .3f, h * .63f), 2 * u); drawLine(Color(0xFFD8433A), Offset(w * .3f, h * .5f), Offset(w * .2f, h * .63f), 2 * u)
            // cow
            val c = Offset(w * .66f, h * .72f)
            drawOval(Color.White, c - Offset(14 * u, 7 * u), Size(28 * u, 15 * u)); drawCircle(Ink, 4 * u, c + Offset(-4 * u, -1 * u)); drawCircle(Ink, 3 * u, c + Offset(7 * u, 2 * u))
            for (dx in listOf(-10f, -4f, 5f, 10f)) drawRect(Color.White, c + Offset(dx * u, 6 * u), Size(3 * u, 7 * u))
            drawCircle(Color.White, 7 * u, c + Offset(15 * u, -6 * u)); drawOval(Color(0xFFFFB3C7), c + Offset(11 * u, -4 * u), Size(9 * u, 5 * u)); face(c + Offset(15 * u, -8 * u), 5 * u)
            tree(w * .9f, h * .62f, 16 * u)
            for (k in 0 until 6) drawCircle(listOf(Color(0xFFFF8FB1), Color(0xFFFFE45C))[k % 2], 1.6f * u, Offset(w * (.08f + k * .15f), h * .9f))
        }
        1 -> { // sea
            sky(0xFF4FC3F7, 0xFF1565C0)
            for (k in 0 until 6) { val y = (h * (1f - ((t * .12f + k / 6f) % 1f))); drawCircle(Color.White.copy(alpha = .5f), 2 * u, Offset(w * (.15f + k * .14f), y)) }
            hill(.85f, 0xFFF2D28F, 3f)
            for (k in 0 until 4) { val x = w * (.1f + k * .26f); drawLine(Color(0xFF2E9E57), Offset(x, h), Offset(x + sin(t + k) * 4 * u, h * .62f), 3 * u, StrokeCap.Round) }
            fun fish(c: Offset, s: Float, col: Long) { drawOval(Color(col), c - Offset(s, s * .6f), Size(s * 2, s * 1.2f)); drawPath(Path().apply { moveTo(c.x - s * .9f, c.y); lineTo(c.x - s * 1.6f, c.y - s * .6f); lineTo(c.x - s * 1.6f, c.y + s * .6f); close() }, Color(col)); drawCircle(Color.White, s * .25f, c + Offset(s * .5f, -s * .15f)); drawCircle(Ink, s * .12f, c + Offset(s * .55f, -s * .15f)) }
            fish(Offset(w * .3f + sin(t) * 3 * u, h * .3f), 8 * u, 0xFFFF8A3D); fish(Offset(w * .7f, h * .5f + cos(t) * 2 * u), 6 * u, 0xFFFFE45C); fish(Offset(w * .45f, h * .7f), 5 * u, 0xFFFF5C8A)
            // octopus
            val o = Offset(w * .78f, h * .78f)
            for (k in 0 until 5) drawLine(Color(0xFFA259FF), o, o + Offset((k - 2) * 5 * u, 12 * u), 3 * u, StrokeCap.Round)
            drawCircle(Color(0xFFA259FF), 9 * u, o); face(o, 7 * u)
            drawPath(Path().apply { moveTo(w * .12f, h * .88f); lineTo(w * .17f, h * .76f); lineTo(w * .22f, h * .88f); close() }, Color(0xFFFF8FB1))
        }
        2 -> { // space
            sky(0xFF1C1640, 0xFF3B2A7A)
            for (k in 0 until 30) drawCircle(Color.White.copy(alpha = .4f + .6f * ((sin(t * 2 + k) + 1) / 2)), .8f * u, Offset((k * 37 % 100) / 100f * w, (k * 61 % 100) / 100f * h))
            drawCircle(Color(0xFFFF8A3D), 14 * u, Offset(w * .78f, h * .25f)); drawOval(Color(0xFFFFC233), Offset(w * .78f - 22 * u, h * .25f - 3 * u), Size(44 * u, 6 * u), style = Stroke(1.5f * u))
            drawCircle(Color(0xFF7FB8FF), 9 * u, Offset(w * .15f, h * .75f)); drawCircle(Color(0xFF4FA8E0), 3 * u, Offset(w * .13f, h * .73f))
            // rocket
            val r = Offset(w * .45f, h * .55f)
            drawPath(Path().apply { moveTo(r.x, r.y - 22 * u); cubicTo(r.x + 10 * u, r.y - 12 * u, r.x + 9 * u, r.y + 8 * u, r.x + 7 * u, r.y + 12 * u); lineTo(r.x - 7 * u, r.y + 12 * u); cubicTo(r.x - 9 * u, r.y + 8 * u, r.x - 10 * u, r.y - 12 * u, r.x, r.y - 22 * u) }, Color.White)
            drawCircle(Color(0xFF4FC3F7), 4 * u, r - Offset(0f, 6 * u)); drawCircle(Color(0xFF3D8BFF), 4 * u, r - Offset(0f, 6 * u), style = Stroke(u))
            for (dx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(r.x + dx * 7 * u, r.y + 2 * u); lineTo(r.x + dx * 14 * u, r.y + 14 * u); lineTo(r.x + dx * 6 * u, r.y + 12 * u); close() }, Color(0xFFFF4D4D))
            val fl = 1f + .25f * sin(t * 12f); drawPath(Path().apply { moveTo(r.x - 5 * u, r.y + 12 * u); lineTo(r.x, r.y + 12 * u + 12 * u * fl); lineTo(r.x + 5 * u, r.y + 12 * u); close() }, Color(0xFFFFC233))
        }
        3 -> { // jungle
            sky(0xFFB8F0C8, 0xFF8FD9A8); sun(Offset(w * .15f, h * .14f), 7 * u)
            for (k in 0 until 5) tree(w * (.05f + k * .23f), h * .6f, (18 + k % 2 * 6) * u)
            hill(.68f, 0xFF4CAF50, 4f)
            // monkey on a vine
            drawLine(Color(0xFF3E7D2B), Offset(w * .55f, 0f), Offset(w * .55f + sin(t) * 4 * u, h * .35f), 1.5f * u)
            val m = Offset(w * .55f + sin(t) * 4 * u, h * .42f)
            for (dx in listOf(-1f, 1f)) drawCircle(Color(0xFF8D5A3B), 4 * u, m + Offset(dx * 8 * u, -2 * u))
            drawCircle(Color(0xFF8D5A3B), 8 * u, m); drawOval(Color(0xFFF2D0A8), m - Offset(6 * u, 3 * u), Size(12 * u, 10 * u)); face(m, 7 * u)
            // parrot
            val p = Offset(w * .2f, h * .35f)
            drawOval(Color(0xFFFF4D4D), p - Offset(4 * u, 6 * u), Size(8 * u, 13 * u)); drawOval(Color(0xFF3D8BFF), p + Offset(-6 * u, 0f), Size(6 * u, 9 * u))
            drawPath(Path().apply { moveTo(p.x + 3 * u, p.y - 4 * u); lineTo(p.x + 7 * u, p.y - 2 * u); lineTo(p.x + 3 * u, p.y); close() }, Color(0xFFFFC233)); drawCircle(Ink, u, p + Offset(1 * u, -3.5f * u))
            // elephant
            val e = Offset(w * .78f, h * .8f)
            drawOval(Color(0xFF9AA5B8), e - Offset(14 * u, 8 * u), Size(26 * u, 16 * u)); drawCircle(Color(0xFF9AA5B8), 8 * u, e + Offset(-14 * u, -6 * u))
            drawOval(Color(0xFFB8C2D3), e + Offset(-12 * u, -13 * u), Size(8 * u, 11 * u)); drawLine(Color(0xFF9AA5B8), e + Offset(-20 * u, -4 * u), e + Offset(-22 * u, 6 * u), 3 * u, StrokeCap.Round); face(e + Offset(-15 * u, -8 * u), 5 * u)
        }
        4 -> { // castle
            sky(0xFFFFD6E8, 0xFFC79BFF); for (k in 0 until 3) cloud(Offset(w * (.15f + k * .35f), h * (.12f + k % 2 * .08f)), 5 * u)
            hill(.75f, 0xFF7ED36B, 3f)
            val c = Offset(w * .5f, h * .72f)
            drawRect(Color(0xFFF3E9FF), Offset(c.x - 20 * u, c.y - 26 * u), Size(40 * u, 26 * u))
            for (dx in listOf(-24f, 18f)) { drawRect(Color(0xFFE8D9FF), Offset(c.x + dx * u, c.y - 38 * u), Size(10 * u, 38 * u)); drawPath(Path().apply { moveTo(c.x + (dx - 2) * u, c.y - 38 * u); lineTo(c.x + (dx + 5) * u, c.y - 52 * u); lineTo(c.x + (dx + 12) * u, c.y - 38 * u); close() }, Color(0xFFFF6FA5)) }
            drawRect(Color(0xFFE8D9FF), Offset(c.x - 6 * u, c.y - 44 * u), Size(12 * u, 18 * u)); drawPath(Path().apply { moveTo(c.x - 8 * u, c.y - 44 * u); lineTo(c.x, c.y - 60 * u); lineTo(c.x + 8 * u, c.y - 44 * u); close() }, Color(0xFFA259FF))
            drawLine(Ink, Offset(c.x, c.y - 60 * u), Offset(c.x, c.y - 68 * u), .8f * u); drawPath(Path().apply { moveTo(c.x, c.y - 68 * u); lineTo(c.x + 6 * u + sin(t * 3) * u, c.y - 66 * u); lineTo(c.x, c.y - 64 * u); close() }, Color(0xFFFFC233))
            drawArc(Color(0xFF8D5A3B), 180f, 180f, true, Offset(c.x - 6 * u, c.y - 14 * u), Size(12 * u, 12 * u)); drawRect(Color(0xFF8D5A3B), Offset(c.x - 6 * u, c.y - 8 * u), Size(12 * u, 8 * u))
            for (dx in listOf(-14f, 9f)) drawRoundRect(Color(0xFF7FB8FF), Offset(c.x + dx * u, c.y - 22 * u), Size(5 * u, 7 * u), CornerRadius(2 * u))
            for (k in 0 until 5) drawStar(Offset(w * (.1f + k * .2f), h * (.3f + (k % 2) * .1f)), (1.5f + sin(t * 2 + k)) * u, Color.White)
        }
        5 -> { // rainbow park
            sky(0xFF9FE3FF, 0xFFE0F7FF)
            for ((k, col) in listOf(0xFFFF4D6D, 0xFFFF8A3D, 0xFFFFC233, 0xFF2ECC71, 0xFF3D8BFF, 0xFFA259FF).withIndex())
                drawArc(Color(col), 180f, 180f, false, Offset(w * .1f + k * 3 * u, h * .2f + k * 3 * u), Size(w * .8f - k * 6 * u, w * .8f - k * 6 * u), style = Stroke(3 * u))
            hill(.62f, 0xFF7ED36B, 4f)
            // swing
            drawLine(Color(0xFFFF6B6B), Offset(w * .2f, h * .55f), Offset(w * .2f, h * .85f), 2 * u); drawLine(Color(0xFFFF6B6B), Offset(w * .45f, h * .55f), Offset(w * .45f, h * .85f), 2 * u); drawLine(Color(0xFFFF6B6B), Offset(w * .18f, h * .55f), Offset(w * .47f, h * .55f), 2.5f * u)
            val sw = sin(t * 2) * 5 * u; drawLine(Ink, Offset(w * .3f, h * .55f), Offset(w * .3f + sw, h * .76f), .6f * u); drawLine(Ink, Offset(w * .36f, h * .55f), Offset(w * .36f + sw, h * .76f), .6f * u); drawRect(Color(0xFFFFC233), Offset(w * .29f + sw, h * .76f), Size(w * .08f, 2 * u))
            // slide
            drawLine(Color(0xFF3D8BFF), Offset(w * .62f, h * .58f), Offset(w * .62f, h * .85f), 2 * u); drawLine(Color(0xFF3D8BFF), Offset(w * .62f, h * .58f), Offset(w * .9f, h * .86f), 3 * u, StrokeCap.Round)
            for (k in 0 until 5) drawLine(Color(0xFF3D8BFF), Offset(w * .58f, h * (.62f + k * .05f)), Offset(w * .62f, h * (.62f + k * .05f)), u)
            drawLine(Color(0xFF3D8BFF), Offset(w * .58f, h * .58f), Offset(w * .58f, h * .85f), 2 * u)
            for (k in 0 until 8) drawCircle(listOf(Color(0xFFFF8FB1), Color(0xFFFFE45C), Color.White)[k % 3], 1.8f * u, Offset(w * (.05f + k * .12f), h * (.9f + (k % 2) * .04f)))
        }
        6 -> { // snow
            sky(0xFFB3D9FF, 0xFFE8F4FF); hill(.6f, 0xFFFFFFFF, 5f)
            tree(w * .15f, h * .58f, 14 * u); drawCircle(Color.White, 7 * u, Offset(w * .15f, h * .58f - 12 * u))
            val s = Offset(w * .55f, h * .74f)
            drawCircle(Color.White, 14 * u, s); drawCircle(Color(0xFFDCE8F5), 14 * u, s, style = Stroke(.6f * u)); drawCircle(Color.White, 10 * u, s - Offset(0f, 20 * u)); drawCircle(Color(0xFFDCE8F5), 10 * u, s - Offset(0f, 20 * u), style = Stroke(.6f * u))
            face(s - Offset(0f, 21 * u), 8 * u); drawPath(Path().apply { moveTo(s.x, s.y - 20 * u); lineTo(s.x + 8 * u, s.y - 18 * u); lineTo(s.x, s.y - 17 * u); close() }, Color(0xFFFF8A3D))
            drawRect(Color(0xFFD8433A), Offset(s.x - 10 * u, s.y - 12 * u), Size(20 * u, 3.5f * u)); drawRect(Color(0xFF2B2140), Offset(s.x - 7 * u, s.y - 38 * u), Size(14 * u, 8 * u)); drawRect(Color(0xFF2B2140), Offset(s.x - 10 * u, s.y - 31 * u), Size(20 * u, 2 * u))
            for (k in 0 until 3) drawCircle(Ink, 1.2f * u, s + Offset(0f, (-6 + k * 5) * u))
            for (k in 0 until 25) { val x = (k * 41 % 100) / 100f * w + sin(t + k) * 2 * u; val y = ((k * 23 % 100) / 100f * h + t * 8 * u) % h; drawCircle(Color.White, (1 + k % 2) * u, Offset(x, y)) }
        }
        7 -> { // beach
            sky(0xFF8FD3FF, 0xFFE0F7FF); sun(Offset(w * .8f, h * .15f), 8 * u)
            drawRect(Color(0xFF3FA9E0), Offset(0f, h * .45f), Size(w, h * .2f))
            for (k in 0 until 5) drawArc(Color.White.copy(alpha = .7f), 0f, 180f, false, Offset(w * (k * .22f) + (t * 5 * u) % (w * .22f), h * .5f), Size(w * .12f, 3 * u), style = Stroke(.8f * u))
            hill(.65f, 0xFFF7D9A0, 2f)
            // umbrella
            drawLine(Color.White, Offset(w * .25f, h * .55f), Offset(w * .25f, h * .85f), 1.5f * u)
            for (k in 0 until 4) drawArc(listOf(Color(0xFFFF4D6D), Color.White)[k % 2], 180f + k * 45f, 45f, true, Offset(w * .25f - 18 * u, h * .5f), Size(36 * u, 22 * u))
            // crab
            val c = Offset(w * .7f, h * .82f)
            for (dx in listOf(-1f, 1f)) { drawLine(Color(0xFFFF6B3D), c + Offset(dx * 6 * u, 0f), c + Offset(dx * 12 * u, -6 * u), 1.6f * u, StrokeCap.Round); drawCircle(Color(0xFFFF6B3D), 3 * u, c + Offset(dx * 13 * u, -8 * u)) }
            drawOval(Color(0xFFFF6B3D), c - Offset(8 * u, 5 * u), Size(16 * u, 10 * u)); face(c, 6 * u)
            // sandcastle + ball
            drawRect(Color(0xFFE6C17A), Offset(w * .42f, h * .78f), Size(14 * u, 10 * u)); for (k in 0 until 3) drawRect(Color(0xFFE6C17A), Offset(w * .42f + k * 5 * u, h * .76f), Size(3 * u, 3 * u))
            val b = Offset(w * .88f, h * .72f - kotlin.math.abs(sin(t * 2)) * 6 * u); for (k in 0 until 4) drawArc(listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF3D8BFF), Color.White)[k], k * 90f, 90f, true, b - Offset(5 * u, 5 * u), Size(10 * u, 10 * u))
        }
        8 -> { // dinos
            sky(0xFFFFE6B3, 0xFFFFC98A); drawCircle(Color(0xFFFF8A3D), 10 * u, Offset(w * .8f, h * .2f))
            drawPath(Path().apply { moveTo(w * .1f, h * .6f); lineTo(w * .25f, h * .3f); lineTo(w * .4f, h * .6f); close() }, Color(0xFF8D6E63)); drawPath(Path().apply { moveTo(w * .21f, h * .38f); lineTo(w * .25f, h * .3f); lineTo(w * .29f, h * .38f); close() }, Color(0xFFFF6B3D))
            for (k in 0 until 3) drawCircle(Color(0xFF9E9E9E).copy(alpha = .6f), (3 + k * 1.5f + (t % 1) * 2) * u, Offset(w * .25f + k * 2 * u, h * .26f - k * 5 * u - (t * 4 % 8) * u))
            hill(.62f, 0xFF8BC34A, 4f)
            val d = Offset(w * .6f, h * .75f)
            drawPath(Path().apply { moveTo(d.x - 16 * u, d.y); quadraticTo(d.x - 26 * u, d.y - 2 * u, d.x - 30 * u, d.y + 4 * u); lineTo(d.x - 14 * u, d.y + 6 * u); close() }, Color(0xFF2ECC71))
            drawOval(Color(0xFF2ECC71), d - Offset(16 * u, 9 * u), Size(30 * u, 18 * u))
            for (k in 0 until 4) drawPath(Path().apply { moveTo(d.x - 10 * u + k * 6 * u, d.y - 8 * u); lineTo(d.x - 7 * u + k * 6 * u, d.y - 14 * u); lineTo(d.x - 4 * u + k * 6 * u, d.y - 8 * u); close() }, Color(0xFFFFC233))
            drawLine(Color(0xFF2ECC71), d + Offset(10 * u, -4 * u), d + Offset(16 * u, -20 * u), 6 * u, StrokeCap.Round); drawCircle(Color(0xFF2ECC71), 7 * u, d + Offset(18 * u, -22 * u)); face(d + Offset(19 * u, -23 * u), 6 * u)
            for (dx in listOf(-10f, 6f)) drawRect(Color(0xFF27AE60), d + Offset(dx * u, 6 * u), Size(5 * u, 8 * u))
            drawOval(Color.White, Offset(w * .2f, h * .8f), Size(9 * u, 11 * u)); drawLine(Color(0xFFBDBDBD), Offset(w * .2f + 2 * u, h * .85f), Offset(w * .2f + 7 * u, h * .84f), .6f * u)
        }
        9 -> { // train
            sky(0xFF9FE3FF, 0xFFE0F7FF); cloud(Offset(w * .2f, h * .15f), 6 * u); cloud(Offset(w * .7f, h * .1f), 5 * u)
            hill(.55f, 0xFF7ED36B, 6f); hill(.72f, 0xFF5DBE58, 3f)
            drawRect(Color(0xFF8D6E63), Offset(0f, h * .8f), Size(w, 1.5f * u)); for (k in 0 until 12) drawRect(Color(0xFF6D4C41), Offset(k * w / 11f, h * .8f), Size(2 * u, 3 * u))
            val x0 = w * .12f + sin(t) * u; val y0 = h * .78f
            for ((k, col) in listOf(0xFF3D8BFF, 0xFFFFC233, 0xFF2ECC71).withIndex()) { val x = x0 + 26 * u + k * 20 * u; drawRoundRect(Color(col), Offset(x, y0 - 12 * u), Size(18 * u, 12 * u), CornerRadius(2 * u)); for (dx in listOf(4f, 14f)) drawCircle(Ink, 2.5f * u, Offset(x + dx * u, y0)) }
            drawRoundRect(Color(0xFFD8433A), Offset(x0, y0 - 14 * u), Size(24 * u, 14 * u), CornerRadius(2 * u)); drawRect(Color(0xFFD8433A), Offset(x0 + 12 * u, y0 - 24 * u), Size(12 * u, 10 * u)); drawRect(Color(0xFF7FB8FF), Offset(x0 + 14 * u, y0 - 22 * u), Size(8 * u, 6 * u))
            drawRect(Ink, Offset(x0 + 3 * u, y0 - 22 * u), Size(5 * u, 8 * u)); for (dx in listOf(5f, 18f)) drawCircle(Ink, 3.5f * u, Offset(x0 + dx * u, y0))
            for (k in 0 until 3) drawCircle(Color.White.copy(alpha = .8f - k * .2f), (3 + k * 2) * u, Offset(x0 + 5 * u - k * 6 * u - (t * 6 % 6) * u, y0 - 26 * u - k * 6 * u))
            face(Offset(x0 + 8 * u, y0 - 7 * u), 5 * u)
        }
        10 -> { // balloons
            sky(0xFFFFC0D9, 0xFF9FD7FF); for (k in 0 until 3) cloud(Offset(w * (.2f + k * .3f), h * (.75f + k % 2 * .08f)), 6 * u)
            hill(.88f, 0xFF7ED36B, 2f)
            for ((k, col) in listOf(0xFFFF4D6D, 0xFFFFC233, 0xFF3D8BFF, 0xFFA259FF).withIndex()) {
                val c = Offset(w * (.18f + k * .22f), h * (.3f + (k % 2) * .18f) + sin(t + k) * 2 * u); val r = (9 + k % 2 * 3) * u
                drawCircle(Color(col), r, c); drawArc(Color.White.copy(alpha = .35f), 180f, 180f, true, c - Offset(r * .5f, r), Size(r, r * 2))
                drawLine(Ink, c + Offset(-r * .5f, r * .8f), c + Offset(-r * .3f, r * 1.6f), .4f * u); drawLine(Ink, c + Offset(r * .5f, r * .8f), c + Offset(r * .3f, r * 1.6f), .4f * u)
                drawRect(Color(0xFF8D5A3B), c + Offset(-r * .35f, r * 1.6f), Size(r * .7f, r * .5f))
            }
            for (k in 0 until 5) drawCircle(Color.White, .8f * u, Offset(w * (.1f + k * .2f), h * .1f))
        }
        else -> { // night camp
            sky(0xFF1C1F4A, 0xFF3B3F8F); drawCircle(Color(0xFFFFF3B0), 8 * u, Offset(w * .8f, h * .15f)); drawCircle(Color(0xFF2A2E6B), 7 * u, Offset(w * .77f, h * .13f))
            for (k in 0 until 20) drawStar(Offset((k * 37 % 100) / 100f * w, (k * 19 % 45) / 100f * h), (.8f + .6f * ((sin(t * 3 + k) + 1) / 2)) * u, Color.White)
            hill(.62f, 0xFF2E5E3A, 5f)
            for (k in 0 until 4) { val x = w * (.05f + k * .3f); drawPath(Path().apply { moveTo(x - 7 * u, h * .62f); lineTo(x, h * .38f); lineTo(x + 7 * u, h * .62f); close() }, Color(0xFF1E4A2A)) }
            drawPath(Path().apply { moveTo(w * .15f, h * .88f); lineTo(w * .35f, h * .6f); lineTo(w * .55f, h * .88f); close() }, Color(0xFFFF8A3D)); drawPath(Path().apply { moveTo(w * .3f, h * .88f); lineTo(w * .35f, h * .7f); lineTo(w * .4f, h * .88f); close() }, Color(0xFF5C2E0E))
            val f = Offset(w * .75f, h * .85f)
            for (dx in listOf(-1f, 1f)) drawLine(Color(0xFF6D4C41), f + Offset(dx * 8 * u, 2 * u), f + Offset(-dx * 8 * u, -2 * u), 2 * u, StrokeCap.Round)
            val fl = 1f + .2f * sin(t * 10f); drawPath(Path().apply { moveTo(f.x - 6 * u, f.y); quadraticTo(f.x, f.y - 18 * u * fl, f.x + 6 * u, f.y); close() }, Color(0xFFFF8A3D)); drawPath(Path().apply { moveTo(f.x - 3 * u, f.y); quadraticTo(f.x, f.y - 10 * u * fl, f.x + 3 * u, f.y); close() }, Color(0xFFFFE45C))
            for (k in 0 until 4) drawCircle(Color(0xFFFFE45C).copy(alpha = .8f), .7f * u, Offset(w * (.55f + k * .1f) + sin(t * 2 + k) * 3 * u, h * (.5f + cos(t + k) * .05f)))
        }
    }
}

private fun DrawScope.face(c: Offset, r: Float) {
    for (dx in listOf(-.35f, .35f)) drawCircle(Ink, r * .12f, c + Offset(dx * r, -r * .1f))
    drawArc(Ink, 20f, 140f, false, c + Offset(-r * .3f, -r * .05f), Size(r * .6f, r * .4f), style = Stroke(r * .08f, cap = StrokeCap.Round))
    for (dx in listOf(-.6f, .6f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .4f), r * .13f, c + Offset(dx * r, r * .15f))
}

fun DrawScope.drawStar(c: Offset, r: Float, col: Color) {
    if (r <= 0f) return
    val p = Path()
    for (i in 0 until 10) { val rr = if (i % 2 == 0) r else r * .45f; val a = -PI / 2 + i * PI / 5; val x = c.x + (rr * cos(a)).toFloat(); val y = c.y + (rr * sin(a)).toFloat(); if (i == 0) p.moveTo(x, y) else p.lineTo(x, y) }
    p.close(); drawPath(p, col)
}
