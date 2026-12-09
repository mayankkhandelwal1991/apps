package com.mayank.hiddenobjectsfun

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

private val Ink = Color(0xFF2B2140)

private fun DrawScope.poly(col: Color, a: Offset, b: Offset, c: Offset, d: Offset? = null) =
    drawPath(Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); d?.let { lineTo(it.x, it.y) }; close() }, col)

/** Draws thing [k] centred on [c], fitting a box of half-size [r]. [shadow] = draw as a dark silhouette (the to-find list). */
fun DrawScope.drawThing(k: Int, c: Offset, r: Float, shadow: Boolean = false) {
    fun col(v: Long) = if (shadow) Color(0xFF4A4060) else Color(v)
    fun o(x: Float, y: Float) = c + Offset(x * r, y * r)
    val white = if (shadow) Color(0xFF4A4060) else Color.White
    val ink = if (shadow) Color(0xFF4A4060) else Ink
    when (k) {
        0 -> { drawCircle(col(0xFFFF4D6D), r * .85f, c); if (!shadow) { drawArc(Color(0xFFFFC233), -60f, 120f, true, o(-.85f, -.85f), Size(r * 1.7f, r * 1.7f)); drawArc(Color(0xFF3D8BFF), 120f, 120f, true, o(-.85f, -.85f), Size(r * 1.7f, r * 1.7f)); drawCircle(Color.White.copy(alpha = .5f), r * .18f, o(-.35f, -.4f)) } }
        1 -> { val p = Path(); for (i in 0 until 10) { val a = -PI / 2 + i * PI / 5; val rr = if (i % 2 == 0) r * .95f else r * .42f; val q = c + Offset((cos(a) * rr).toFloat(), (sin(a) * rr).toFloat()); if (i == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y) }
            p.close(); drawPath(p, col(0xFFFFC233)) }
        2 -> { drawOval(col(0xFFFFD84D), o(-.85f, -.1f), Size(r * 1.5f, r * .9f)); drawCircle(col(0xFFFFD84D), r * .45f, o(.3f, -.35f)); poly(col(0xFFFF8A3D), o(.68f, -.4f), o(1f, -.28f), o(.68f, -.18f))
            drawCircle(ink, r * .08f, o(.4f, -.45f)) }
        3 -> { drawCircle(col(0xFFFFB300), r * .38f, o(-.45f, 0f)); drawCircle(if (shadow) Color.Transparent else Color(0xFFFFE9A8), r * .16f, o(-.45f, 0f))
            drawRect(col(0xFFFFB300), o(-.1f, -.1f), Size(r * 1f, r * .2f)); drawRect(col(0xFFFFB300), o(.55f, .1f), Size(r * .14f, r * .25f)); drawRect(col(0xFFFFB300), o(.75f, .1f), Size(r * .14f, r * .18f)) }
        4 -> { drawCircle(col(0xFFE8333F), r * .62f, o(-.22f, .15f)); drawCircle(col(0xFFE8333F), r * .62f, o(.22f, .15f)); drawLine(col(0xFF7A4A24), o(0f, -.4f), o(.08f, -.85f), r * .12f, StrokeCap.Round)
            drawOval(col(0xFF3CB45A), o(.1f, -.9f), Size(r * .45f, r * .22f)) }
        5 -> { val fur = col(0xFFC98B55); drawCircle(fur, r * .28f, o(-.42f, -.55f)); drawCircle(fur, r * .28f, o(.42f, -.55f)); drawCircle(fur, r * .5f, o(0f, -.25f)); drawOval(fur, o(-.5f, .1f), Size(r, r * .85f))
            if (!shadow) { drawCircle(Ink, r * .07f, o(-.17f, -.3f)); drawCircle(Ink, r * .07f, o(.17f, -.3f)); drawOval(Color(0xFFF1D3B0), o(-.18f, -.18f), Size(r * .36f, r * .25f)); drawOval(Color(0xFFF1D3B0), o(-.3f, .25f), Size(r * .6f, r * .5f)) } }
        6 -> { drawRoundRect(col(0xFF3D8BFF), o(-.95f, -.15f), Size(r * 1.9f, r * .6f), CornerRadius(r * .15f)); drawRoundRect(col(0xFF3D8BFF), o(-.5f, -.55f), Size(r * 1f, r * .5f), CornerRadius(r * .15f))
            if (!shadow) drawRoundRect(Color(0xFFBFE4FF), o(-.38f, -.45f), Size(r * .76f, r * .3f), CornerRadius(r * .08f))
            for (x in listOf(-.5f, .5f)) { drawCircle(ink, r * .24f, o(x, .48f)); if (!shadow) drawCircle(Color(0xFFD9D4E4), r * .1f, o(x, .48f)) } }
        7 -> { drawRoundRect(col(0xFFFF8A3D), o(-.9f, .1f), Size(r * 1.8f, r * .45f), CornerRadius(r * .2f)); drawRoundRect(col(0xFFFF8A3D), o(-.9f, -.55f), Size(r * .7f, r * .8f), CornerRadius(r * .2f))
            drawRect(white, o(-.9f, .45f), Size(r * 1.8f, r * .12f)); if (!shadow) for (k2 in 0..2) drawCircle(Color.White, r * .06f, o(-.55f + k2 * .0f, -.35f + k2 * .2f)) }
        8 -> { poly(col(0xFF1EC8C8), o(-.6f, -.6f), o(.6f, -.6f), o(.45f, .75f), o(-.45f, .75f)); drawArc(col(0xFF1EC8C8), -90f, 180f, false, o(.35f, -.35f), Size(r * .55f, r * .6f), style = Stroke(r * .15f))
            if (!shadow) drawRect(Color.White.copy(alpha = .35f), o(-.45f, -.45f), Size(r * .15f, r * 1f)) }
        9 -> { drawRoundRect(col(0xFFA259FF), o(-.8f, -.65f), Size(r * 1.6f, r * 1.3f), CornerRadius(r * .1f)); drawRect(white, o(-.65f, -.55f), Size(r * 1.4f, r * .12f))
            if (!shadow) { drawLine(Color.White, o(0f, -.65f), o(0f, .65f), r * .06f); drawRect(Color(0xFFFFC233), o(-.55f, -.2f), Size(r * .4f, r * .3f)) } }
        10 -> { drawCircle(col(0xFFFF4D6D), r * .85f, c); drawCircle(white, r * .68f, c); drawLine(ink, c, o(0f, -.5f), r * .1f, StrokeCap.Round); drawLine(ink, c, o(.35f, .1f), r * .1f, StrokeCap.Round)
            drawCircle(col(0xFFFF4D6D), r * .2f, o(-.6f, -.75f)); drawCircle(col(0xFFFF4D6D), r * .2f, o(.6f, -.75f)) }
        11 -> { drawArc(col(0xFF2ECC71), 180f, 180f, true, o(-.95f, -.75f), Size(r * 1.9f, r * 1.3f)); drawLine(ink, o(0f, -.1f), o(0f, .75f), r * .1f)
            drawArc(ink, 0f, 180f, false, o(-.3f, .55f), Size(r * .3f, r * .35f), style = Stroke(r * .1f, cap = StrokeCap.Round)) }
        12 -> { poly(col(0xFFFF6FB5), o(0f, -.95f), o(.6f, -.15f), o(0f, .55f), o(-.6f, -.15f)); if (!shadow) poly(Color(0xFFFFC233), o(0f, -.95f), o(.6f, -.15f), o(0f, -.15f))
            drawLine(ink, o(0f, .55f), o(-.3f, .95f), r * .06f) }
        13 -> { drawRoundRect(col(0xFF5B8DEF), o(-.25f, -.9f), Size(r * .5f, r * 1.2f), CornerRadius(r * .1f)); drawRoundRect(col(0xFF5B8DEF), o(-.25f, .05f), Size(r * 1.05f, r * .5f), CornerRadius(r * .25f))
            if (!shadow) for (k2 in 0..2) drawRect(Color.White, o(-.25f, -.75f + k2 * .25f), Size(r * .5f, r * .08f)) }
        14 -> { drawRect(col(0xFFFF4D6D), o(-.9f, -.18f), Size(r * 1.4f, r * .36f)); poly(col(0xFFF4D7A8), o(.5f, -.18f), o(.95f, 0f), o(.5f, .18f)); poly(col(0xFFFF4D6D), o(.82f, -.05f), o(.95f, 0f), o(.82f, .05f))
            if (!shadow) drawRect(Color.White.copy(alpha = .5f), o(-.5f, -.18f), Size(r * .3f, r * .36f)) }
        15 -> { drawPath(Path().apply { moveTo(o(-.7f, .5f).x, o(-.7f, .5f).y); quadraticTo(o(-.6f, -.8f).x, o(-.6f, -.8f).y, o(0f, -.8f).x, o(0f, -.8f).y); quadraticTo(o(.6f, -.8f).x, o(.6f, -.8f).y, o(.7f, .5f).x, o(.7f, .5f).y); close() }, col(0xFFFFC233))
            drawCircle(col(0xFFFF8A3D), r * .18f, o(0f, .65f)); drawCircle(col(0xFFFFC233), r * .12f, o(0f, -.88f)) }
        16 -> { poly(col(0xFFFF8A3D), o(.45f, 0f), o(.95f, -.45f), o(.95f, .45f)); drawOval(col(0xFFFFA24C), o(-.9f, -.45f), Size(r * 1.5f, r * .9f)); drawCircle(ink, r * .09f, o(-.5f, -.1f)) }
        17 -> { for (i in 0 until 5) { val a = i * 2 * PI / 5 - PI / 2; drawCircle(col(0xFFFF6FB5), r * .32f, o((cos(a) * .45).toFloat(), (sin(a) * .45 - .2).toFloat())) }
            drawCircle(col(0xFFFFC233), r * .25f, o(0f, -.2f)); drawLine(col(0xFF3CB45A), o(0f, .25f), o(0f, .95f), r * .1f) }
        18 -> { drawOval(col(0xFF8E6CFF), o(-.95f, .15f), Size(r * 1.9f, r * .45f)); drawRoundRect(col(0xFF8E6CFF), o(-.5f, -.65f), Size(r, r * .95f), CornerRadius(r * .3f)); drawRect(col(0xFFFFC233), o(-.5f, .0f), Size(r, r * .18f)) }
        else -> { drawOval(col(0xFFFF4D8A), o(-.55f, -.95f), Size(r * 1.1f, r * 1.35f)); poly(col(0xFFFF4D8A), o(-.1f, .38f), o(.1f, .38f), o(0f, .5f)); drawLine(ink, o(0f, .5f), o(.1f, .98f), r * .05f)
            if (!shadow) drawOval(Color.White.copy(alpha = .45f), o(-.35f, -.7f), Size(r * .25f, r * .4f)) }
    }
}

/** A gentle shine behind a found thing. */
fun DrawScope.glow(c: Offset, r: Float, a: Float) = drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF59D).copy(alpha = .9f * a), Color.Transparent), c, r.coerceAtLeast(1f)), r.coerceAtLeast(1f), c)
