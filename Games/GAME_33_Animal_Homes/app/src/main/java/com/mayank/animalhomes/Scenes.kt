package com.mayank.animalhomes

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

/** Where animals stand in each home, as a fraction of the scene height (the ground line). */
fun groundY(h: Home) = when (h) { Home.OCEAN -> .78f; Home.POND -> .74f; else -> .8f }

val Home.chip get() = when (this) {
    Home.OCEAN -> Color(0xFF1E88E5); Home.RAINFOREST -> Color(0xFF2E7D32); Home.DESERT -> Color(0xFFF4A23A)
    Home.ICE -> Color(0xFF90CAF9); Home.SAVANNA -> Color(0xFFD4A017); Home.POND -> Color(0xFF66BB6A)
}

private fun DrawScope.sky(top: Color, bottom: Color, horizon: Float) =
    drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, size.height * horizon), size = Size(size.width, size.height * horizon))

/** Draws one home filling this scope. [t] is seconds, for the gentle motion. */
fun DrawScope.scene(h: Home, t: Float) {
    val w = size.width; val ht = size.height
    val tau = 2 * PI.toFloat()
    when (h) {
        Home.OCEAN -> {
            sky(Color(0xFF8FD3FF), Color(0xFFD6F1FF), .3f)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1E88E5), Color(0xFF0D47A1)), ht * .3f, ht), Offset(0f, ht * .3f), Size(w, ht * .7f))
            for (k in 0 until 3) {
                val p = Path(); val y0 = ht * (.3f + k * .015f)
                p.moveTo(0f, y0)
                var x = 0f
                while (x <= w) { p.lineTo(x, y0 + sin(x / w * tau * 3 + t * 1.5f + k) * ht * .008f); x += w / 40 }
                drawPath(p, Color.White.copy(alpha = .5f - k * .12f), style = Stroke(3f))
            }
            for (k in 0 until 3) { val x = w * (.15f + k * .3f); val sway = sin(t * 1.2f + k) * w * .03f
                drawLine(Color(0xFF2E7D32), Offset(x, ht), Offset(x + sway, ht * .72f), w * .025f, StrokeCap.Round)
                drawLine(Color(0xFF43A047), Offset(x + w * .04f, ht), Offset(x + w * .04f - sway, ht * .78f), w * .02f, StrokeCap.Round) }
            drawOval(Color(0xFFF2D7A0), Offset(-w * .1f, ht * .9f), Size(w * 1.2f, ht * .2f))
            for (k in 0 until 6) { val y = ht * (1f - ((t * .12f + k / 6f) % 1f) * .65f); drawCircle(Color.White.copy(alpha = .5f), w * .012f, Offset(w * (.1f + k * .16f) + sin(t + k) * 8f, y), style = Stroke(2f)) }
        }
        Home.RAINFOREST -> {
            sky(Color(0xFF9ED9A0), Color(0xFFDFF5C8), 1f)
            for ((x, col) in listOf(.05f to 0xFF1B5E20, .38f to 0xFF2E7D32, .72f to 0xFF1B5E20)) {
                drawRect(Color(0xFF5D4037), Offset(w * (x + .08f), ht * .25f), Size(w * .07f, ht * .75f))
                drawCircle(Color(col), w * .22f, Offset(w * (x + .11f), ht * .22f)); drawCircle(Color(col).copy(alpha = .9f), w * .16f, Offset(w * (x + .2f), ht * .3f))
            }
            for (k in 0 until 4) { val x = w * (.18f + k * .22f); val sway = sin(t * .9f + k) * w * .02f
                drawLine(Color(0xFF388E3C), Offset(x, 0f), Offset(x + sway, ht * (.35f + k % 2 * .12f)), 4f)
                drawCircle(Color(0xFF66BB6A), w * .015f, Offset(x + sway, ht * (.35f + k % 2 * .12f))) }
            drawRect(Brush.verticalGradient(listOf(Color(0xFF33691E), Color(0xFF1B5E20)), ht * .8f, ht), Offset(0f, ht * .8f), Size(w, ht * .2f))
            for (k in 0 until 7) { val x = w * k / 6f; drawOval(Color(0xFF43A047), Offset(x - w * .08f, ht * .74f), Size(w * .16f, ht * .1f)) }
            for ((k, c) in listOf(0xFFFF4081, 0xFFFFC107, 0xFFFF7043).withIndex()) drawCircle(Color(c), w * .02f, Offset(w * (.2f + k * .3f), ht * .77f))
        }
        Home.DESERT -> {
            sky(Color(0xFFFFB74D), Color(0xFFFFE0B2), .6f)
            drawCircle(Color(0xFFFFF176), w * .1f, Offset(w * .78f, ht * .16f)); drawCircle(Color(0x55FFF176), w * .15f + sin(t * 2) * 4f, Offset(w * .78f, ht * .16f))
            for ((k, col) in listOf(0xFFF6C177, 0xFFEFAF5A, 0xFFE89B45).withIndex()) {
                val p = Path(); val y0 = ht * (.55f + k * .1f); p.moveTo(0f, ht)
                var x = 0f
                while (x <= w) { p.lineTo(x, y0 + sin(x / w * PI.toFloat() * 2 + k * 1.3f) * ht * .04f); x += w / 30 }
                p.lineTo(w, ht); p.close(); drawPath(p, Color(col))
            }
            // cactus
            val cx = w * .22f; val g = Color(0xFF43A047)
            drawLine(g, Offset(cx, ht * .8f), Offset(cx, ht * .55f), w * .06f, StrokeCap.Round)
            drawLine(g, Offset(cx, ht * .68f), Offset(cx - w * .06f, ht * .66f), w * .04f, StrokeCap.Round); drawLine(g, Offset(cx - w * .06f, ht * .66f), Offset(cx - w * .06f, ht * .6f), w * .04f, StrokeCap.Round)
            drawLine(g, Offset(cx, ht * .64f), Offset(cx + w * .06f, ht * .62f), w * .04f, StrokeCap.Round); drawLine(g, Offset(cx + w * .06f, ht * .62f), Offset(cx + w * .06f, ht * .56f), w * .04f, StrokeCap.Round)
            for (k in 0 until 3) drawLine(Color.White.copy(alpha = .25f), Offset(w * (.45f + k * .15f), ht * .5f + sin(t * 3 + k) * 3f), Offset(w * (.55f + k * .15f), ht * .5f + sin(t * 3 + k + 1) * 3f), 2f)
        }
        Home.ICE -> {
            sky(Color(0xFF1A237E), Color(0xFF7986CB), .55f)
            for (k in 0 until 3) {
                val p = Path(); p.moveTo(0f, ht * (.1f + k * .05f))
                var x = 0f
                while (x <= w) { p.lineTo(x, ht * (.1f + k * .05f) + sin(x / w * tau + t * .6f + k) * ht * .03f); x += w / 30 }
                drawPath(p, listOf(Color(0x8869F0AE), Color(0x6680D8FF), Color(0x55B388FF))[k], style = Stroke(ht * .025f, cap = StrokeCap.Round))
            }
            drawPath(Path().apply { moveTo(w * .05f, ht * .62f); lineTo(w * .22f, ht * .36f); lineTo(w * .4f, ht * .62f); close() }, Color(0xFFE3F2FD))
            drawPath(Path().apply { moveTo(w * .55f, ht * .62f); lineTo(w * .78f, ht * .3f); lineTo(w * 1f, ht * .62f); close() }, Color(0xFFBBDEFB))
            drawRect(Brush.verticalGradient(listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC)), ht * .6f, ht), Offset(0f, ht * .6f), Size(w, ht * .4f))
            for (k in 0 until 14) { val x = (w * (k * .0731f % 1f) + sin(t + k) * 10f); val y = ht * ((t * .08f + k * .071f) % 1f)
                drawCircle(Color.White.copy(alpha = .85f), w * .008f, Offset(x, y)) }
        }
        Home.SAVANNA -> {
            sky(Color(0xFFFFCC80), Color(0xFFFFF3E0), .65f)
            drawCircle(Color(0xFFFF8F00).copy(alpha = .8f), w * .16f, Offset(w * .3f, ht * .45f))
            drawRect(Brush.verticalGradient(listOf(Color(0xFFE6C15A), Color(0xFFC9A227)), ht * .6f, ht), Offset(0f, ht * .6f), Size(w, ht * .4f))
            // acacia tree
            val tx = w * .72f
            drawLine(Color(0xFF5D4037), Offset(tx, ht * .75f), Offset(tx, ht * .42f), w * .035f)
            drawLine(Color(0xFF5D4037), Offset(tx, ht * .5f), Offset(tx - w * .08f, ht * .4f), w * .02f)
            drawOval(Color(0xFF558B2F), Offset(tx - w * .2f, ht * .33f), Size(w * .4f, ht * .09f))
            for (k in 0 until 24) { val x = w * k / 23f; val sway = sin(t * 2 + k * .7f) * 4f
                drawLine(Color(0xFFB8901F), Offset(x, ht * .82f), Offset(x + sway, ht * .76f), 3f) }
            for (k in 0 until 2) { val bx = (w * (.1f + k * .2f) + t * 12f) % w; drawArc(Color(0xFF5D4037), 200f, 70f, false, Offset(bx, ht * .2f), Size(w * .04f, ht * .02f), style = Stroke(2f)); drawArc(Color(0xFF5D4037), 270f, 70f, false, Offset(bx + w * .035f, ht * .2f), Size(w * .04f, ht * .02f), style = Stroke(2f)) }
        }
        Home.POND -> {
            sky(Color(0xFF81D4FA), Color(0xFFE1F5FE), .4f)
            drawRect(Color(0xFF8BC34A), Offset(0f, ht * .4f), Size(w, ht * .6f))
            drawOval(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1)), ht * .55f, ht * .95f), Offset(w * .05f, ht * .55f), Size(w * .9f, ht * .38f))
            for (k in 0 until 3) drawOval(Color.White.copy(alpha = .3f), Offset(w * (.25f + k * .2f) + sin(t + k) * 6f, ht * (.65f + k * .06f)), Size(w * .12f, ht * .012f))
            for ((x, y) in listOf(.25f to .7f, .62f to .82f, .75f to .64f)) { drawArc(Color(0xFF388E3C), 30f, 300f, true, Offset(w * x, ht * y), Size(w * .12f, ht * .05f)) }
            drawCircle(Color(0xFFF48FB1), w * .02f, Offset(w * .68f, ht * .835f))
            for (k in 0 until 5) { val x = w * (.02f + k * .04f); val sway = sin(t * 1.5f + k) * 5f
                drawLine(Color(0xFF558B2F), Offset(x, ht * .75f), Offset(x + sway, ht * (.45f + k % 2 * .06f)), 4f)
                if (k % 2 == 0) drawLine(Color(0xFF6D4C41), Offset(x + sway, ht * (.45f + k % 2 * .06f)), Offset(x + sway, ht * (.52f + k % 2 * .06f)), 9f, StrokeCap.Round) }
            val dx = w * (.5f + .3f * cos(t * .7f)); val dy = ht * (.45f + .05f * sin(t * 1.4f))
            drawLine(Color(0xFF00897B), Offset(dx - 12f, dy), Offset(dx + 12f, dy), 4f)
            drawOval(Color(0x88B2EBF2), Offset(dx - 8f, dy - 10f), Size(8f, 9f)); drawOval(Color(0x88B2EBF2), Offset(dx, dy - 10f), Size(8f, 9f))
        }
    }
}

/** A drawn polar bear (there is no old polar-bear emoji). Centre [c], height about 2.2 * [s]. */
fun DrawScope.polarBear(c: Offset, s: Float) {
    val fur = Color(0xFFF7F9FC); val shade = Color(0xFFDCE3EC); val ink = Color(0xFF2B2140)
    drawOval(shade, c + Offset(-s * 1.1f, -s * .2f), Size(s * 2.2f, s * 1.3f))
    for (x in listOf(-.8f, -.3f, .35f, .8f)) drawRoundRect(fur, c + Offset(x * s - s * .2f, s * .6f), Size(s * .4f, s * .55f), androidx.compose.ui.geometry.CornerRadius(s * .15f))
    drawOval(fur, c + Offset(-s * 1.05f, -s * .3f), Size(s * 2.1f, s * 1.2f))
    val hc = c + Offset(s * .95f, -s * .45f)
    drawCircle(fur, s * .55f, hc); drawCircle(fur, s * .18f, hc + Offset(-s * .32f, -s * .42f)); drawCircle(fur, s * .18f, hc + Offset(s * .32f, -s * .42f))
    drawOval(shade, hc + Offset(s * .05f, s * .02f), Size(s * .45f, s * .32f))
    drawCircle(ink, s * .09f, hc + Offset(s * .42f, s * .12f)); drawCircle(ink, s * .065f, hc + Offset(-s * .05f, -s * .12f)); drawCircle(ink, s * .065f, hc + Offset(s * .25f, -s * .14f))
}
