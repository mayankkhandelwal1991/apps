package com.mayank.spotthedifference

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
/** Six clearly different colours, so a colour change is easy to see. */
val Paints = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF8A3D))

private fun DrawScope.tri(col: Color, a: Offset, b: Offset, c: Offset) = drawPath(Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close() }, col)

/** Draws [e] in a picture of width [w] and height [h]. [t] 0..1 loops for gentle movement. */
fun DrawScope.drawElem(e: Elem, w: Float, h: Float, t: Float) {
    val c = Offset(e.x * w, e.y * h); val r = e.size * w / 2
    val col = Paints[e.color]
    fun o(x: Float, y: Float) = c + Offset(x * r, y * r)
    val bob = sin((t + e.x) * 2 * PI).toFloat()
    scale(if (e.flip) -1f else 1f, 1f, c) {
        when (e.kind) {
            0 -> { drawRect(Color(0xFF8A5530), o(-.13f, .1f), Size(r * .26f, r * .9f)); drawCircle(col, r * .55f, o(0f, -.35f)); drawCircle(col, r * .42f, o(-.38f, 0f)); drawCircle(col, r * .42f, o(.38f, 0f)) }
            1 -> { drawLine(Color(0xFF3CB45A), o(0f, 0f), o(0f, 1f), r * .1f); for (i in 0 until 5) { val a = i * 2 * PI / 5 + bob * .1; drawCircle(col, r * .28f, o((cos(a) * .38).toFloat(), (sin(a) * .38 - .2).toFloat())) }
                drawCircle(Color(0xFFFFE07A), r * .2f, o(0f, -.2f)) }
            2 -> { val dx = bob * .08f; drawCircle(Color.White, r * .4f, o(-.4f + dx, .1f)); drawCircle(Color.White, r * .5f, o(0f + dx, -.1f)); drawCircle(Color.White, r * .38f, o(.45f + dx, .12f))
                drawRect(Color.White, o(-.4f + dx, .1f), Size(r * .85f, r * .38f)); drawCircle(col.copy(alpha = .35f), r * .12f, o(-.1f + dx, .05f)) }
            3 -> { for (i in 0 until 8) { val a = i * PI / 4 + t * PI / 2; drawLine(col, o((cos(a) * .55).toFloat(), (sin(a) * .55).toFloat()), o((cos(a) * .9).toFloat(), (sin(a) * .9).toFloat()), r * .12f, StrokeCap.Round) }
                drawCircle(col, r * .5f, c); drawCircle(Ink, r * .06f, o(-.18f, -.08f)); drawCircle(Ink, r * .06f, o(.18f, -.08f)) }
            4 -> { drawRect(col, o(-.7f, -.2f), Size(r * 1.4f, r * 1.1f)); tri(Color(0xFFB23A55), o(-.85f, -.15f), o(0f, -.9f), o(.85f, -.15f))
                drawRoundRect(Color(0xFF8A5530), o(-.15f, .35f), Size(r * .3f, r * .55f), CornerRadius(r * .08f)); drawRect(Color(0xFFBFE4FF), o(-.55f, 0f), Size(r * .3f, r * .25f)); drawRect(Color(0xFFBFE4FF), o(.25f, 0f), Size(r * .3f, r * .25f)) }
            5 -> { drawRoundRect(col, o(-.95f, -.1f), Size(r * 1.9f, r * .55f), CornerRadius(r * .15f)); drawRoundRect(col, o(-.55f, -.5f), Size(r * .9f, r * .5f), CornerRadius(r * .15f))
                drawRoundRect(Color(0xFFBFE4FF), o(-.45f, -.42f), Size(r * .3f, r * .3f), CornerRadius(r * .06f)); drawRoundRect(Color(0xFFBFE4FF), o(-.08f, -.42f), Size(r * .32f, r * .3f), CornerRadius(r * .06f))
                drawCircle(Color(0xFFFFE07A), r * .1f, o(.85f, .05f)); for (x in listOf(-.5f, .5f)) { drawCircle(Ink, r * .22f, o(x, .48f)); drawCircle(Color(0xFFD9D4E4), r * .08f, o(x, .48f)) } }
            6 -> { val flap = bob * .25f; drawOval(col, o(-.55f, -.25f), Size(r * 1.1f, r * .6f)); drawCircle(col, r * .3f, o(.45f, -.3f))
                tri(Color(0xFFFF8A3D), o(.7f, -.35f), o(.98f, -.25f), o(.7f, -.18f)); drawCircle(Ink, r * .07f, o(.52f, -.36f))
                tri(col.copy(alpha = .8f), o(-.3f, -.1f), o(.15f, -.1f), o(-.15f, -.75f + flap)) }
            7 -> { val y = bob * .06f; drawOval(col, o(-.45f, -.95f + y), Size(r * .9f, r * 1.1f)); tri(col, o(-.08f, .13f + y), o(.08f, .13f + y), o(0f, .22f + y))
                drawLine(Ink, o(0f, .22f + y), o(.1f, .95f), r * .05f); drawOval(Color.White.copy(alpha = .45f), o(-.3f, -.75f + y), Size(r * .2f, r * .35f)) }
            8 -> { val wag = bob * .15f; tri(col, o(.45f, 0f), o(.95f, -.4f + wag), o(.95f, .4f + wag)); drawOval(col, o(-.9f, -.45f), Size(r * 1.5f, r * .9f))
                drawCircle(Color.White, r * .14f, o(-.5f, -.1f)); drawCircle(Ink, r * .07f, o(-.47f, -.1f)); drawArc(col.copy(alpha = .6f), -60f, 120f, false, o(-.2f, -.35f), Size(r * .4f, r * .7f), style = Stroke(r * .07f)) }
            9 -> { val tilt = bob * .05f; drawPath(Path().apply { moveTo(o(-.95f, .2f).x, o(-.95f, .2f).y); lineTo(o(.95f, .2f).x, o(.95f, .2f).y); lineTo(o(.65f, .65f).x, o(.65f, .65f).y); lineTo(o(-.65f, .65f).x, o(-.65f, .65f).y); close() }, Color(0xFF8A5530))
                drawLine(Ink, o(-.1f, .2f), o(-.1f, -.9f), r * .06f); tri(col, o(-.05f, -.85f + tilt), o(.75f, .1f), o(-.05f, .1f)) }
            10 -> { val f = .6f + .4f * kotlin.math.abs(bob); scale(f, 1f, c) { drawOval(col, o(-.95f, -.75f), Size(r * .9f, r * .85f)); drawOval(col, o(.05f, -.75f), Size(r * .9f, r * .85f))
                    drawOval(col.copy(alpha = .8f), o(-.8f, .05f), Size(r * .75f, r * .65f)); drawOval(col.copy(alpha = .8f), o(.05f, .05f), Size(r * .75f, r * .65f)) }
                drawOval(Ink, o(-.08f, -.7f), Size(r * .16f, r * 1.3f)) }
            else -> { drawRoundRect(Color(0xFFFFF3E0), o(-.25f, -.1f), Size(r * .5f, r * .9f), CornerRadius(r * .15f)); drawArc(col, 180f, 180f, true, o(-.85f, -.75f), Size(r * 1.7f, r * 1.3f))
                for ((x, y) in listOf(-.45f to -.3f, .1f to -.5f, .45f to -.25f)) drawCircle(Color.White, r * .13f, o(x, y)) }
        }
    }
}

/** Backgrounds for the six scenes. */
fun DrawScope.drawBackdrop(scene: Int, t: Float) {
    val w = size.width; val h = size.height
    when (scene) {
        0 -> { drawRect(Brush.verticalGradient(listOf(Color(0xFF8FD8FF), Color(0xFFDDF4FF)), 0f, h * .45f)); drawRect(Color(0xFF9BE08A), Offset(0f, h * .42f), Size(w, h * .58f))
            drawOval(Color(0xFF7ED36B), Offset(-w * .2f, h * .35f), Size(w * .8f, h * .2f)); drawOval(Color(0xFF86D877), Offset(w * .4f, h * .37f), Size(w * .9f, h * .18f)) }
        1 -> { drawRect(Brush.verticalGradient(listOf(Color(0xFF6CCBFF), Color(0xFFCFF0FF)), 0f, h * .45f)); drawRect(Color(0xFF2F9BEA), Offset(0f, h * .42f), Size(w, h * .3f))
            for (k in 0..5) drawArc(Color.White.copy(alpha = .6f), 180f, 180f, false, Offset(w * (k * .2f + sin(t * 6.28f) * .02f), h * .48f), Size(w * .2f, h * .04f), style = Stroke(w * .006f))
            drawRect(Color(0xFFF7DFA4), Offset(0f, h * .72f), Size(w, h * .28f)) }
        2 -> { drawRect(Brush.verticalGradient(listOf(Color(0xFF1B1446), Color(0xFF4A3A9A)), 0f, h)); drawRect(Color(0xFF2E7D5B), Offset(0f, h * .7f), Size(w, h * .3f))
            for (k in 0..30) drawCircle(Color.White.copy(alpha = .4f + .6f * ((sin(t * 6.28f + k) + 1) / 2)), w * .004f, Offset(w * ((k * .37f) % 1f), h * ((k * .19f) % .6f))) }
        3 -> { drawRect(Brush.verticalGradient(listOf(Color(0xFFB8D8F5), Color(0xFFEAF4FF)), 0f, h * .5f)); drawRect(Color.White, Offset(0f, h * .45f), Size(w, h * .55f))
            for (k in 0..24) drawCircle(Color.White, w * .006f, Offset(w * ((k * .41f) % 1f), h * (((k * .13f) + t * .2f) % .45f))) }
        4 -> { drawRect(Brush.verticalGradient(listOf(Color(0xFFFFD6A8), Color(0xFFFFF1DD)), 0f, h * .5f)); drawRect(Color(0xFF9AA5B8), Offset(0f, h * .62f), Size(w, h * .2f))
            for (k in 0..6) drawRect(Color.White, Offset(w * (k * .16f), h * .71f), Size(w * .08f, h * .015f)); drawRect(Color(0xFFC9D2DF), Offset(0f, h * .82f), Size(w, h * .18f)); drawRect(Color(0xFF9BE08A), Offset(0f, h * .42f), Size(w, h * .2f)) }
        else -> { drawRect(Brush.verticalGradient(listOf(Color(0xFFFFE3F0), Color(0xFFFFF7FB)), 0f, h * .45f)); drawRect(Color(0xFF86D877), Offset(0f, h * .42f), Size(w, h * .58f))
            for (k in 0..8) drawRoundRect(Color(0xFFD9A066), Offset(w * k * .12f, h * .33f), Size(w * .06f, h * .12f), CornerRadius(w * .02f)); drawRect(Color(0xFFB57A45), Offset(0f, h * .38f), Size(w, h * .02f)) }
    }
}
