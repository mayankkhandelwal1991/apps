package com.mayank.slidepuzzle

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

private val Ink = Color(0xFF2B2140)

private fun DrawScope.face(c: Offset, r: Float, eyes: Color = Ink) {
    for (s in listOf(-1f, 1f)) { drawCircle(eyes, r * .12f, c + Offset(s * r * .35f, -r * .15f)); drawCircle(Color.White, r * .04f, c + Offset(s * r * .35f + r * .04f, -r * .2f)) }
    drawArc(Ink, 20f, 140f, false, c + Offset(-r * .25f, -r * .05f), Size(r * .5f, r * .35f), style = Stroke(r * .07f, cap = StrokeCap.Round))
    for (s in listOf(-1f, 1f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .4f), r * .12f, c + Offset(s * r * .6f, r * .15f))
}
private fun DrawScope.poly(col: Color, vararg xy: Float) {
    val p = Path(); p.moveTo(xy[0], xy[1]); var i = 2; while (i < xy.size) { p.lineTo(xy[i], xy[i + 1]); i += 2 }; p.close(); drawPath(p, col)
}

/** Draws picture [i] filling the whole draw area. [t] 0..1 loops: everything moves gently. */
fun DrawScope.drawPicture(i: Int, t: Float, w: Float = size.width, h: Float = size.height) {
    val tau = (t * 2 * PI).toFloat()
    when (i % Levels.PICTURES) {
        0 -> { // lion in the savanna
            drawRect(Brush.verticalGradient(listOf(Color(0xFFFFD27A), Color(0xFFFFF1C9)), 0f, h * .6f), size = Size(w, h)); drawRect(Color(0xFFE0B055), Offset(0f, h * .65f), Size(w, h * .35f))
            drawCircle(Color(0xFFFF8A3D), w * .1f, Offset(w * .82f, h * .15f))
            val c = Offset(w * .5f, h * .55f)
            for (k in 0 until 16) { val a = k * PI / 8 + sin(tau) * .05; drawCircle(Color(0xFFB8642A), w * .1f, c + Offset((cos(a) * w * .22).toFloat(), (sin(a) * w * .22).toFloat())) }
            drawCircle(Color(0xFFF2B630), w * .24f, c); for (s in listOf(-1f, 1f)) drawCircle(Color(0xFFF2B630), w * .07f, c + Offset(s * w * .18f, -w * .18f))
            face(c, w * .2f); drawOval(Color(0xFF8A5530), Offset(c.x - w * .04f, c.y + w * .01f), Size(w * .08f, w * .05f))
            drawRect(Color(0xFF3CB45A), Offset(w * .05f, h * .62f), Size(w * .04f, h * .1f)); drawCircle(Color(0xFF3CB45A), w * .07f, Offset(w * .07f, h * .6f)) }
        1 -> { // rocket in space
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1B1446), Color(0xFF4A3A9A)), 0f, h), size = Size(w, h))
            for (k in 0..30) drawCircle(Color.White.copy(alpha = .4f + .6f * ((sin(tau + k) + 1) / 2)), w * .006f, Offset(w * ((k * .37f) % 1f), h * ((k * .61f) % 1f)))
            drawCircle(Color(0xFFFF8A3D), w * .14f, Offset(w * .18f, h * .78f)); drawArc(Color(0xFFFFC233), 160f, 220f, false, Offset(w * .0f, h * .72f), Size(w * .36f, h * .1f), style = Stroke(w * .02f))
            val bob = sin(tau) * h * .02f; val cx = w * .58f
            for (k in 0..2) drawCircle(listOf(Color(0xFFFFC233), Color(0xFFFF8A3D), Color(0xFFFF4D6D))[k], w * (.07f - k * .015f), Offset(cx, h * (.8f + k * .05f) + bob + sin(tau * 3) * h * .01f))
            poly(Color(0xFFE8333F), cx - w * .15f, h * .7f + bob, cx - w * .1f, h * .5f + bob, cx - w * .1f, h * .7f + bob)
            poly(Color(0xFFE8333F), cx + w * .15f, h * .7f + bob, cx + w * .1f, h * .5f + bob, cx + w * .1f, h * .7f + bob)
            drawRoundRect(Color(0xFFF4F4F8), Offset(cx - w * .1f, h * .25f + bob), Size(w * .2f, h * .5f), CornerRadius(w * .1f))
            poly(Color(0xFFE8333F), cx - w * .1f, h * .32f + bob, cx, h * .12f + bob, cx + w * .1f, h * .32f + bob)
            drawCircle(Color(0xFF3D8BFF), w * .06f, Offset(cx, h * .42f + bob)); drawCircle(Color.White, w * .06f, Offset(cx, h * .42f + bob), style = Stroke(w * .012f)) }
        2 -> { // fish tank
            drawRect(Brush.verticalGradient(listOf(Color(0xFF7FD6FF), Color(0xFF1E88E5)), 0f, h), size = Size(w, h)); drawRect(Color(0xFFF2D49B), Offset(0f, h * .88f), Size(w, h * .12f))
            for (k in 0..3) { val x = w * (.12f + k * .26f); drawPath(Path().apply { moveTo(x, h); quadraticTo(x + sin(tau + k) * w * .04f, h * .75f, x, h * .6f) }, Color(0xFF2E9E5B), style = Stroke(w * .03f, cap = StrokeCap.Round)) }
            for ((k, col) in listOf(Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFFFF4D6D)).withIndex()) {
                val x = w * (((t + k * .33f) % 1f) * 1.2f - .1f); val y = h * (.25f + k * .2f); val r = w * (.09f - k * .015f)
                poly(col, x - r * .8f, y, x - r * 1.5f, y - r * .5f, x - r * 1.5f, y + r * .5f); drawOval(col, Offset(x - r, y - r * .6f), Size(r * 2, r * 1.2f))
                drawCircle(Color.White, r * .22f, Offset(x + r * .45f, y - r * .12f)); drawCircle(Ink, r * .11f, Offset(x + r * .5f, y - r * .12f)) }
            for (k in 0..6) drawCircle(Color.White.copy(alpha = .6f), w * .015f, Offset(w * (.7f + (k % 2) * .04f), h * (1f - ((t + k * .15f) % 1f))), style = Stroke(w * .005f)) }
        3 -> { // castle
            drawRect(Brush.verticalGradient(listOf(Color(0xFFFFB3D9), Color(0xFFFFF0F8)), 0f, h), size = Size(w, h)); drawRect(Color(0xFF8BD66F), Offset(0f, h * .8f), Size(w, h * .2f))
            for (x in listOf(.15f, .65f)) { drawRect(Color(0xFFB9B3E0), Offset(w * x, h * .3f), Size(w * .2f, h * .52f)); poly(Color(0xFFA259FF), w * x - w * .02f, h * .3f, w * (x + .1f), h * .12f, w * (x + .22f), h * .3f)
                drawLine(Ink, Offset(w * (x + .1f), h * .12f), Offset(w * (x + .1f), h * .04f), w * .006f); poly(Color(0xFFFF4D6D), w * (x + .1f), h * .04f, w * (x + .1f + .07f + sin(tau) * .01f), h * .06f, w * (x + .1f), h * .08f) }
            drawRect(Color(0xFFCFC9F0), Offset(w * .3f, h * .45f), Size(w * .4f, h * .37f))
            for (k in 0..3) drawRect(Color(0xFFCFC9F0), Offset(w * (.3f + k * .11f), h * .41f), Size(w * .07f, h * .05f))
            drawArc(Color(0xFF8A5530), 180f, 180f, true, Offset(w * .42f, h * .6f), Size(w * .16f, h * .16f)); drawRect(Color(0xFF8A5530), Offset(w * .42f, h * .68f), Size(w * .16f, h * .14f))
            for (x in listOf(.21f, .71f)) drawRoundRect(Color(0xFFFFE07A), Offset(w * x, h * .45f), Size(w * .08f, h * .1f), CornerRadius(w * .04f)) }
        4 -> { // hot-air balloon
            drawRect(Brush.verticalGradient(listOf(Color(0xFF8FD8FF), Color(0xFFE3F6FF)), 0f, h), size = Size(w, h)); drawOval(Color(0xFF8BD66F), Offset(-w * .2f, h * .82f), Size(w * 1.4f, h * .4f))
            for (k in 0..2) { val x = ((t + k * .4f) % 1f) * w * 1.3f - w * .2f; drawCircle(Color.White, w * .06f, Offset(x, h * (.12f + k * .25f))); drawCircle(Color.White, w * .08f, Offset(x + w * .07f, h * (.1f + k * .25f))) }
            val c = Offset(w * .5f, h * .38f + sin(tau) * h * .03f); val r = w * .26f
            for (k in 0 until 6) drawArc(listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF8A3D))[k], 90f + k * 30f - 90f, 30f, true, Offset(c.x - r, c.y - r), Size(r * 2, r * 2.2f))
            for (k in 0 until 6) drawArc(listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF8A3D))[k], 180f + k * 30f, 30f, true, Offset(c.x - r, c.y - r), Size(r * 2, r * 2.2f))
            for (s in listOf(-1f, 1f)) drawLine(Color(0xFF8A5530), c + Offset(s * r * .5f, r * .95f), c + Offset(s * r * .25f, r * 1.4f), w * .006f)
            drawRoundRect(Color(0xFFB57A45), Offset(c.x - r * .3f, c.y + r * 1.4f), Size(r * .6f, r * .4f), CornerRadius(w * .02f)); face(c + Offset(0f, r * 1.3f), r * .25f) }
        5 -> { // turtle on the beach
            drawRect(Brush.verticalGradient(listOf(Color(0xFF6CCBFF), Color(0xFFCFF0FF)), 0f, h * .45f), size = Size(w, h)); drawRect(Color(0xFF2F9BEA), Offset(0f, h * .42f), Size(w, h * .15f)); drawRect(Color(0xFFF7DFA4), Offset(0f, h * .55f), Size(w, h * .45f))
            drawCircle(Color(0xFFFFD54F), w * .08f, Offset(w * .85f, h * .12f))
            val c = Offset(w * (.5f + sin(tau) * .03f), h * .72f)
            for ((x, y) in listOf(-.25f to .1f, .25f to .1f, -.2f to -.05f, .2f to -.05f)) drawOval(Color(0xFF7ED36B), Offset(c.x + x * w - w * .05f, c.y + y * w - w * .03f), Size(w * .1f, w * .06f))
            drawCircle(Color(0xFF7ED36B), w * .08f, c + Offset(w * .3f, -w * .05f)); face(c + Offset(w * .3f, -w * .05f), w * .07f)
            drawArc(Color(0xFF2E9E5B), 180f, 180f, true, Offset(c.x - w * .25f, c.y - w * .2f), Size(w * .5f, w * .4f))
            for ((x, y) in listOf(-.12f to -.08f, .0f to -.13f, .12f to -.08f)) drawCircle(Color(0xFF7ED36B), w * .045f, c + Offset(x * w, y * w)) }
        6 -> { // ice cream
            drawRect(Color(0xFFFFF0F6), size = Size(w, h)); for (k in 0..9) drawCircle(listOf(Color(0xFFFF8FB1), Color(0xFF8FD3FF), Color(0xFFFFE07A))[k % 3], w * .02f, Offset(w * ((k * .31f) % 1f), h * ((k * .47f + t * .1f) % 1f)))
            val c = Offset(w * .5f, h * .5f)
            poly(Color(0xFFE6A85C), c.x - w * .16f, c.y, c.x + w * .16f, c.y, c.x, c.y + h * .42f)
            for (k in 0..3) drawLine(Color(0xFFC98B3D), Offset(c.x - w * .14f + k * w * .07f, c.y), Offset(c.x - w * .02f + k * w * .03f, c.y + h * .3f), w * .008f)
            for ((k, col) in listOf(Color(0xFFFF8FB1), Color(0xFF8FD3FF), Color(0xFFFFF3B0)).withIndex()) drawCircle(col, w * .17f, Offset(c.x + (k - 1) * w * .05f, c.y - h * (.04f + k * .13f)))
            face(Offset(c.x, c.y - h * .1f), w * .13f); drawCircle(Color(0xFFE8333F), w * .045f, Offset(c.x + w * .02f, c.y - h * .4f + sin(tau) * h * .01f)) }
        7 -> { // train
            drawRect(Brush.verticalGradient(listOf(Color(0xFFBDEBFF), Color(0xFFF2FBFF)), 0f, h), size = Size(w, h)); drawRect(Color(0xFF8BD66F), Offset(0f, h * .72f), Size(w, h * .28f))
            drawRect(Color(0xFF8A6D4F), Offset(0f, h * .78f), Size(w, h * .015f)); for (k in 0..10) drawRect(Color(0xFF8A6D4F), Offset(w * k / 10f, h * .77f), Size(w * .02f, h * .04f))
            val x0 = w * (.08f + sin(tau) * .01f)
            for ((k, col) in listOf(Color(0xFFE8333F), Color(0xFF3D8BFF), Color(0xFFFFC233)).withIndex()) {
                val x = x0 + k * w * .3f
                drawRoundRect(col, Offset(x, h * .52f), Size(w * .26f, h * .2f), CornerRadius(w * .03f))
                for (s in 0..1) { drawCircle(Ink, w * .045f, Offset(x + w * (.06f + s * .14f), h * .74f)); rotate(t * 720f, Offset(x + w * (.06f + s * .14f), h * .74f)) { drawLine(Color.White, Offset(x + w * (.06f + s * .14f) - w * .03f, h * .74f), Offset(x + w * (.06f + s * .14f) + w * .03f, h * .74f), w * .008f) } }
                if (k == 0) { drawRect(col, Offset(x + w * .02f, h * .38f), Size(w * .1f, h * .15f)); drawRect(Ink, Offset(x + w * .16f, h * .42f), Size(w * .05f, h * .1f)); face(Offset(x + w * .07f, h * .6f), w * .06f)
                    for (k2 in 0..2) drawCircle(Color.White.copy(alpha = .8f), w * (.03f + k2 * .015f), Offset(x + w * .185f + k2 * w * .05f, h * .36f - k2 * h * .06f - ((t * 3) % 1f) * h * .03f)) }
            } }
        8 -> { // flower garden
            drawRect(Brush.verticalGradient(listOf(Color(0xFFA8E6FF), Color(0xFFE8F8FF)), 0f, h * .4f), size = Size(w, h)); drawRect(Color(0xFF7ED36B), Offset(0f, h * .4f), Size(w, h * .6f))
            for (k in 0 until 7) { val x = w * (.1f + k * .135f); val y = h * (.55f + (k % 2) * .15f); val sw = sin(tau + k) * w * .01f
                drawLine(Color(0xFF2E9E5B), Offset(x, h), Offset(x + sw, y), w * .015f)
                for (p in 0 until 5) { val a = p * 2 * PI / 5; drawCircle(listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFFA259FF), Color(0xFFFF8FB1))[k % 4], w * .035f, Offset(x + sw + (cos(a) * w * .04f).toFloat(), y + (sin(a) * w * .04f).toFloat())) }
                drawCircle(Color(0xFFFFE07A), w * .025f, Offset(x + sw, y)) }
            val bx = w * (.3f + sin(tau) * .2f); val by = h * (.25f + cos(tau * 2) * .05f)
            for (s in listOf(-1f, 1f)) drawOval(Color(0xFFFF8A3D), Offset(bx + (if (s < 0) -w * .07f else 0f), by - w * .04f), Size(w * .07f * (.6f + .4f * kotlin.math.abs(sin(tau * 4))), w * .07f))
            drawOval(Ink, Offset(bx - w * .01f, by - w * .04f), Size(w * .02f, w * .08f)) }
        else -> { // owl at night
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1B1446), Color(0xFF3B4BA8)), 0f, h), size = Size(w, h))
            for (k in 0..20) drawCircle(Color.White.copy(alpha = .4f + .6f * ((sin(tau + k * 1.7f) + 1) / 2)), w * .005f, Offset(w * ((k * .37f) % 1f), h * ((k * .23f) % .5f)))
            drawCircle(Color(0xFFFFF3B0), w * .12f, Offset(w * .78f, h * .2f)); drawCircle(Color(0xFF1B1446), w * .1f, Offset(w * .73f, h * .17f))
            drawRect(Color(0xFF5D4037), Offset(0f, h * .7f), Size(w, h * .05f))
            val c = Offset(w * .45f, h * .5f)
            drawOval(Color(0xFF8D6E63), Offset(c.x - w * .17f, c.y - h * .17f), Size(w * .34f, h * .38f))
            drawOval(Color(0xFFD7B79E), Offset(c.x - w * .1f, c.y), Size(w * .2f, h * .18f))
            for (s in listOf(-1f, 1f)) { poly(Color(0xFF8D6E63), c.x + s * w * .15f, c.y - h * .12f, c.x + s * w * .12f, c.y - h * .22f, c.x + s * w * .05f, c.y - h * .14f)
                drawCircle(Color.White, w * .07f, c + Offset(s * w * .075f, -h * .07f)); val blink = if ((t * 2) % 1f > .92f) .2f else 1f
                drawOval(Ink, Offset(c.x + s * w * .075f - w * .035f, c.y - h * .07f - w * .035f * blink), Size(w * .07f, w * .07f * blink)) }
            poly(Color(0xFFFFB300), c.x - w * .025f, c.y - h * .03f, c.x + w * .025f, c.y - h * .03f, c.x, c.y + h * .01f) }
    }
}
