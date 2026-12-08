package com.mayank.abctracing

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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF24304A)
private val Leaf = Color(0xFF3CB45A)

private fun DrawScope.eyes(c: Offset, r: Float, gap: Float = .3f) {
    for (dx in listOf(-gap, gap)) { drawCircle(Ink, r * .1f, c + Offset(dx * r, 0f)); drawCircle(Color.White, r * .035f, c + Offset(dx * r - r * .03f, -r * .04f)) }
}

private fun DrawScope.smile(c: Offset, r: Float) =
    drawArc(Ink, 20f, 140f, false, c + Offset(-r * .2f, -r * .1f), Size(r * .4f, r * .25f), style = Stroke(r * .06f, cap = StrokeCap.Round))

/** Picture for word [w] (0 = Apple … 25 = Zebra) in a box of radius r around c; [t] 0..1 loops for a little life. */
fun DrawScope.drawWord(w: Int, c: Offset, r: Float, t: Float) {
    val bob = sin(t * 2 * PI).toFloat() * r * .04f
    val cc = c + Offset(0f, bob)
    when (w) {
        0 -> { drawCircle(Color(0xFFE8333F), r * .62f, cc + Offset(-r * .2f, r * .1f)); drawCircle(Color(0xFFE8333F), r * .62f, cc + Offset(r * .2f, r * .1f))
            drawLine(Color(0xFF7A4A24), cc + Offset(0f, -r * .45f), cc + Offset(r * .05f, -r * .8f), r * .08f, StrokeCap.Round)
            drawOval(Leaf, cc + Offset(r * .08f, -r * .85f), Size(r * .4f, r * .2f)); drawOval(Color.White.copy(alpha = .4f), cc + Offset(-r * .55f, -r * .25f), Size(r * .2f, r * .35f)) }
        1 -> { drawCircle(Color(0xFF3D8BFF), r * .75f, cc); rotate(t * 360f, cc) {
            drawArc(Color(0xFFFFC233), -60f, 120f, true, cc - Offset(r * .75f, r * .75f), Size(r * 1.5f, r * 1.5f)); drawArc(Color(0xFFFF4D6D), 120f, 120f, true, cc - Offset(r * .75f, r * .75f), Size(r * 1.5f, r * 1.5f)) }
            drawCircle(Color.White, r * .15f, cc) }
        2 -> { drawRoundRect(Color(0xFFFFB3C7), cc + Offset(-r * .7f, -r * .1f), Size(r * 1.4f, r * .7f), CornerRadius(r * .1f))
            drawRoundRect(Color(0xFFFFF3E0), cc + Offset(-r * .72f, -r * .2f), Size(r * 1.44f, r * .2f), CornerRadius(r * .1f))
            drawRoundRect(Color(0xFFFF8FB1), cc + Offset(-r * .7f, r * .3f), Size(r * 1.4f, r * .1f))
            drawRoundRect(Color(0xFF8FD3FF), cc + Offset(-r * .06f, -r * .65f), Size(r * .12f, r * .45f), CornerRadius(r * .04f))
            drawOval(Color(0xFFFFC233), cc + Offset(-r * .09f, -r * (.92f + .05f * sin(t * 12f))), Size(r * .18f, r * .28f)) }
        3 -> { drawOval(Color(0xFFFFD84D), cc + Offset(-r * .7f, -r * .05f), Size(r * 1.3f, r * .75f)); drawCircle(Color(0xFFFFD84D), r * .38f, cc + Offset(r * .3f, -r * .4f))
            drawPath(Path().apply { moveTo(cc.x + r * .62f, cc.y - r * .45f); lineTo(cc.x + r * .95f, cc.y - r * .35f); lineTo(cc.x + r * .62f, cc.y - r * .28f); close() }, Color(0xFFFF8A3D))
            drawCircle(Ink, r * .06f, cc + Offset(r * .4f, -r * .48f)); drawOval(Color(0xFFF2C230), cc + Offset(-r * .35f, r * .05f), Size(r * .6f, r * .35f)) }
        4 -> { drawOval(Color(0xFFFFF7E8), cc + Offset(-r * .5f, -r * .7f), Size(r, r * 1.35f)); drawOval(Color(0xFFE9DCC7), cc + Offset(-r * .5f, -r * .7f), Size(r, r * 1.35f), style = Stroke(r * .04f))
            drawOval(Color.White, cc + Offset(-r * .3f, -r * .5f), Size(r * .18f, r * .3f)) }
        5 -> { val tail = sin(t * 4 * PI).toFloat() * r * .12f
            drawPath(Path().apply { moveTo(cc.x + r * .4f, cc.y); lineTo(cc.x + r * .85f, cc.y - r * .35f + tail); lineTo(cc.x + r * .85f, cc.y + r * .35f + tail); close() }, Color(0xFFFF8A3D))
            drawOval(Color(0xFFFFA24C), cc + Offset(-r * .75f, -r * .4f), Size(r * 1.3f, r * .8f)); drawCircle(Ink, r * .08f, cc + Offset(-r * .4f, -r * .1f))
            for (k in 0..1) drawArc(Color(0xFFFF8A3D), -60f, 120f, false, cc + Offset(-r * (.1f - k * .3f), -r * .3f), Size(r * .3f, r * .6f), style = Stroke(r * .05f)) }
        6 -> { for ((k, p) in listOf(0f to -.4f, -.25f to -.15f, .25f to -.15f, -.38f to .12f, 0f to .12f, .38f to .12f, -.2f to .4f, .2f to .4f, 0f to .65f).withIndex())
                drawCircle(if (k % 2 == 0) Color(0xFF8E44AD) else Color(0xFFA259FF), r * .22f, cc + Offset(p.first * r, p.second * r))
            drawLine(Color(0xFF7A4A24), cc + Offset(0f, -r * .62f), cc + Offset(r * .1f, -r * .85f), r * .07f); drawOval(Leaf, cc + Offset(r * .05f, -r * .95f), Size(r * .4f, r * .22f)) }
        7 -> { drawOval(Color(0xFFFF4D6D), cc + Offset(-r * .85f, r * .05f), Size(r * 1.7f, r * .4f)); drawRoundRect(Color(0xFFFF4D6D), cc + Offset(-r * .5f, -r * .55f), Size(r, r * .8f), CornerRadius(r * .25f))
            drawRect(Color(0xFFFFC233), cc + Offset(-r * .5f, -r * .05f), Size(r, r * .16f)) }
        8 -> { drawPath(Path().apply { moveTo(cc.x - r * .4f, cc.y - r * .05f); lineTo(cc.x, cc.y + r * .9f); lineTo(cc.x + r * .4f, cc.y - r * .05f); close() }, Color(0xFFE0A45E))
            for (k in 0..3) drawLine(Color(0xFFC9873F), cc + Offset(-r * .3f + k * r * .2f, 0f), cc + Offset(-r * .1f + k * r * .1f, r * .6f), r * .03f)
            drawCircle(Color(0xFFFFB3C7), r * .42f, cc + Offset(0f, -r * .25f)); drawCircle(Color(0xFFFFF3B0), r * .3f, cc + Offset(0f, -r * .62f)); drawCircle(Color(0xFFE8333F), r * .1f, cc + Offset(r * .05f, -r * .95f)) }
        9 -> { drawRoundRect(Color(0xFFFF8FB1).copy(alpha = .85f), cc + Offset(-r * .55f, -r * .45f), Size(r * 1.1f, r * 1.2f), CornerRadius(r * .25f))
            drawRoundRect(Color(0xFFB57A45), cc + Offset(-r * .6f, -r * .7f), Size(r * 1.2f, r * .3f), CornerRadius(r * .08f))
            drawOval(Color.White.copy(alpha = .5f), cc + Offset(-r * .4f, -r * .3f), Size(r * .15f, r * .6f)) }
        10 -> { val sway = sin(t * 2 * PI).toFloat() * 8f
            rotate(sway, cc + Offset(0f, r * .9f)) {
                drawPath(Path().apply { moveTo(cc.x, cc.y - r * .85f); lineTo(cc.x + r * .55f, cc.y - r * .15f); lineTo(cc.x, cc.y + r * .45f); lineTo(cc.x - r * .55f, cc.y - r * .15f); close() }, Color(0xFF1EC8C8))
                drawPath(Path().apply { moveTo(cc.x, cc.y - r * .85f); lineTo(cc.x + r * .55f, cc.y - r * .15f); lineTo(cc.x, cc.y - r * .15f); close() }, Color(0xFFFFC233))
                drawPath(Path().apply { moveTo(cc.x, cc.y + r * .45f); lineTo(cc.x - r * .55f, cc.y - r * .15f); lineTo(cc.x, cc.y - r * .15f); close() }, Color(0xFFFF4D6D))
                drawLine(Ink, cc + Offset(0f, r * .45f), cc + Offset(-r * .2f, r * .95f), r * .03f) } }
        11 -> { rotate(-30f + sin(t * 2 * PI).toFloat() * 6f, cc) { drawOval(Leaf, cc + Offset(-r * .4f, -r * .8f), Size(r * .8f, r * 1.5f)); drawLine(Color(0xFF2A8A44), cc + Offset(0f, -r * .7f), cc + Offset(0f, r * .9f), r * .05f) } }
        12 -> { drawCircle(Color(0xFFFFE07A), r * .7f, cc); drawCircle(Color(0xFFBFE4FF), r * .62f, cc + Offset(r * .4f, -r * .25f)); eyes(cc + Offset(-r * .3f, -r * .05f), r * .6f, .25f) }
        13 -> { for (k in 0..2) drawCircle(listOf(Color(0xFF8FD3FF), Color(0xFF6FC0F5), Color(0xFF8FD3FF))[k], r * .2f, cc + Offset((k - 1) * r * .35f, -r * .1f - (if (k == 1) r * .05f else 0f)))
            drawArc(Color(0xFFB57A45), 0f, 180f, true, cc + Offset(-r * .8f, -r * .5f), Size(r * 1.6f, r * 1.1f))
            for (k in 0..4) drawArc(Color(0xFF8A5530), 10f, 160f, false, cc + Offset(-r * .7f, -r * .3f + k * r * .1f), Size(r * 1.4f, r * .6f), style = Stroke(r * .03f)) }
        14 -> { drawCircle(Color(0xFFFF9A2E), r * .7f, cc + Offset(0f, r * .1f)); for (k in 0..7) { val a = k * PI / 4; drawCircle(Color(0xFFF08A1E), r * .04f, cc + Offset((cos(a) * r * .4).toFloat(), (sin(a) * r * .4).toFloat() + r * .1f)) }
            drawOval(Leaf, cc + Offset(r * .02f, -r * .78f), Size(r * .4f, r * .2f)) }
        15 -> { drawCircle(Color(0xFFB8D94B), r * .55f, cc + Offset(0f, r * .3f)); drawCircle(Color(0xFFB8D94B), r * .35f, cc + Offset(0f, -r * .25f))
            drawLine(Color(0xFF7A4A24), cc + Offset(0f, -r * .55f), cc + Offset(r * .05f, -r * .85f), r * .07f) }
        16 -> { drawPath(Path().apply { moveTo(cc.x - r * .75f, cc.y + r * .4f); lineTo(cc.x - r * .75f, cc.y - r * .45f); lineTo(cc.x - r * .38f, cc.y - r * .05f); lineTo(cc.x, cc.y - r * .6f)
                lineTo(cc.x + r * .38f, cc.y - r * .05f); lineTo(cc.x + r * .75f, cc.y - r * .45f); lineTo(cc.x + r * .75f, cc.y + r * .4f); close() }, Color(0xFFFFC233))
            for ((k, x) in listOf(-.75f, 0f, .75f).withIndex()) drawCircle(listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFF2ECC71))[k], r * .1f, cc + Offset(x * r, -r * (if (k == 1) .6f else .45f)))
            drawRect(Color(0xFFF2A81D), cc + Offset(-r * .75f, r * .25f), Size(r * 1.5f, r * .15f)) }
        17 -> { val cols = listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
            for ((k, col) in cols.withIndex()) { val rr = r * (.9f - k * .1f); drawArc(col, 180f, 180f, false, cc + Offset(-rr, -rr + r * .4f), Size(rr * 2, rr * 2), style = Stroke(r * .1f)) }
            for (x in listOf(-.75f, .75f)) drawCircle(Color.White, r * .2f, cc + Offset(x * r, r * .4f)) }
        18 -> { rotate(t * 90f, cc) { for (k in 0..7) { val a = k * PI / 4; drawLine(Color(0xFFFFB300), cc + Offset((cos(a) * r * .55).toFloat(), (sin(a) * r * .55).toFloat()), cc + Offset((cos(a) * r * .9).toFloat(), (sin(a) * r * .9).toFloat()), r * .1f, StrokeCap.Round) } }
            drawCircle(Color(0xFFFFD54F), r * .5f, cc); eyes(cc - Offset(0f, r * .08f), r * .5f); smile(cc + Offset(0f, r * .12f), r * .5f) }
        19 -> { drawRect(Color(0xFF8A5530), cc + Offset(-r * .12f, r * .1f), Size(r * .24f, r * .8f))
            for ((x, y, s) in listOf(Triple(0f, -.35f, .45f), Triple(-.35f, -.05f, .35f), Triple(.35f, -.05f, .35f), Triple(0f, -.7f, .3f))) drawCircle(Leaf, r * s, cc + Offset(x * r, y * r))
            drawCircle(Color(0xFFE8333F), r * .07f, cc + Offset(-r * .3f, -r * .1f)); drawCircle(Color(0xFFE8333F), r * .07f, cc + Offset(r * .25f, -r * .4f)) }
        20 -> { drawArc(Color(0xFFA259FF), 180f, 180f, true, cc + Offset(-r * .85f, -r * .7f), Size(r * 1.7f, r * 1.2f))
            for (k in 0..2) drawArc(Color(0xFFBF8CFF), 180f, 180f, true, cc + Offset(-r * .85f + k * r * .567f, -r * .2f), Size(r * .567f, r * .3f))
            drawLine(Ink, cc + Offset(0f, -r * .1f), cc + Offset(0f, r * .7f), r * .06f)
            drawArc(Ink, 0f, 180f, false, cc + Offset(-r * .2f, r * .58f), Size(r * .2f, r * .22f), style = Stroke(r * .06f, cap = StrokeCap.Round)) }
        21 -> { drawRoundRect(Color(0xFF2ECC71), cc + Offset(-r * .85f, -r * .45f), Size(r * 1.7f, r * .85f), CornerRadius(r * .2f))
            drawRoundRect(Color(0xFFBFE4FF), cc + Offset(-r * .7f, -r * .35f), Size(r * .5f, r * .3f), CornerRadius(r * .06f)); drawRoundRect(Color(0xFFBFE4FF), cc + Offset(-r * .1f, -r * .35f), Size(r * .5f, r * .3f), CornerRadius(r * .06f))
            for (x in listOf(-.5f, .5f)) { drawCircle(Ink, r * .2f, cc + Offset(x * r, r * .45f)); drawCircle(Color(0xFFD9D4E4), r * .08f, cc + Offset(x * r, r * .45f)) } }
        22 -> { drawArc(Color(0xFF2ECC71), 0f, 180f, true, cc + Offset(-r * .85f, -r * .65f), Size(r * 1.7f, r * 1.5f)); drawArc(Color(0xFFFF5470), 0f, 180f, true, cc + Offset(-r * .72f, -r * .52f), Size(r * 1.44f, r * 1.24f))
            for (k in 0..4) drawOval(Ink, cc + Offset(-r * .45f + k * r * .22f, r * (.2f - (k % 2) * .1f)), Size(r * .07f, r * .12f)) }
        23 -> { for (k in 0..4) drawRoundRect(listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))[k], cc + Offset(-r * .85f + k * r * .35f, -r * (.6f - k * .06f)), Size(r * .28f, r * (1.2f - k * .12f)), CornerRadius(r * .06f))
            rotate(-30f + sin(t * 2 * PI).toFloat() * 15f, cc + Offset(r * .6f, -r * .7f)) { drawLine(Color(0xFFB57A45), cc + Offset(r * .6f, -r * .7f), cc + Offset(r * .1f, r * .1f), r * .05f); drawCircle(Color(0xFFE8333F), r * .1f, cc + Offset(r * .1f, r * .1f)) } }
        24 -> { val drop = (sin(t * 2 * PI).toFloat() + 1f) * r * .35f
            drawLine(Ink, cc + Offset(0f, -r * .9f), cc + Offset(0f, -r * .3f + drop), r * .03f)
            drawCircle(Color(0xFFFF4D6D), r * .38f, cc + Offset(0f, drop)); drawLine(Color(0xFFFFC233), cc + Offset(-r * .38f, drop), cc + Offset(r * .38f, drop), r * .08f) }
        else -> { drawOval(Color.White, cc + Offset(-r * .5f, -r * .75f), Size(r, r * 1.4f)); for (k in 0..4) drawLine(Ink, cc + Offset(-r * .45f, -r * .5f + k * r * .25f), cc + Offset(-r * .1f, -r * .45f + k * r * .25f), r * .08f, StrokeCap.Round)
            for (k in 0..4) drawLine(Ink, cc + Offset(r * .45f, -r * .5f + k * r * .25f), cc + Offset(r * .1f, -r * .45f + k * r * .25f), r * .08f, StrokeCap.Round)
            for (dx in listOf(-.35f, .35f)) drawOval(Color.White, cc + Offset(dx * r - r * .12f, -r * .95f), Size(r * .24f, r * .35f))
            eyes(cc - Offset(0f, r * .2f), r * .7f); drawOval(Ink, cc + Offset(-r * .3f, r * .25f), Size(r * .6f, r * .4f)); for (dx in listOf(-.12f, .12f)) drawCircle(Color.White.copy(alpha = .6f), r * .05f, cc + Offset(dx * r, r * .42f)) }
    }
}

/** Number pictures: [n] bouncing stars (zero: an empty basket). */
fun DrawScope.drawCount(n: Int, c: Offset, r: Float, t: Float) {
    if (n == 0) {
        drawArc(Color(0xFFB57A45), 0f, 180f, true, c + Offset(-r * .7f, -r * .4f), Size(r * 1.4f, r * 1.1f))
        drawArc(Color(0xFF8A5530), 180f, 180f, false, c + Offset(-r * .5f, -r * .75f), Size(r, r * .9f), style = Stroke(r * .08f)); return
    }
    val cols = if (n <= 3) n else if (n <= 6) 3 else 4
    val rows = (n + cols - 1) / cols; val step = r * 1.7f / maxOf(cols, rows)
    for (k in 0 until n) {
        val x = c.x + ((k % cols) - (cols - 1) / 2f) * step
        val y = c.y + ((k / cols) - (rows - 1) / 2f) * step + sin((t + k * .1f) * 2 * PI).toFloat() * step * .08f
        drawStar(Offset(x, y), step * .42f, listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))[k % 5])
    }
}

fun DrawScope.drawStar(c: Offset, r: Float, col: Color) {
    if (r < 1f) return
    val p = Path()
    for (k in 0 until 10) { val a = -PI / 2 + k * PI / 5; val rr = if (k % 2 == 0) r else r * .45f
        val x = c.x + (cos(a) * rr).toFloat(); val y = c.y + (sin(a) * rr).toFloat(); if (k == 0) p.moveTo(x, y) else p.lineTo(x, y) }
    p.close(); drawPath(p, Brush.radialGradient(listOf(Color.White.copy(alpha = .6f), col), c - Offset(r * .2f, r * .3f), r * 1.2f)); drawPath(p, col.copy(alpha = .9f), style = Stroke(r * .08f))
}
