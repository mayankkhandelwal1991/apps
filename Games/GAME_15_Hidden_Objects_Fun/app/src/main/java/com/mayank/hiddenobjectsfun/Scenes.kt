package com.mayank.hiddenobjectsfun

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin

/** Busy, cheerful backgrounds (all drawn in code). [t] 0..1 loops for small movements. */
fun DrawScope.drawScene(i: Int, t: Float) {
    val w = size.width; val h = size.height
    fun at(x: Float, y: Float) = Offset(x * w, y * h)
    fun sz(x: Float, y: Float) = Size(x * w, y * h)
    val wave = sin(t * 2 * PI).toFloat()
    when (i) {
        0 -> { // bedroom
            drawRect(Color(0xFFFFE3EC)); for (y in 0..12) for (x in 0..9) drawCircle(Color(0xFFFFC2D4), w * .008f, at(x * .11f + (y % 2) * .055f, y * .055f))
            drawRect(Color(0xFFC98B55), at(0f, .62f), sz(1f, .38f)); for (k in 0..6) drawLine(Color(0xFFB07A4F), at(0f, .62f + k * .06f), at(1f, .62f + k * .06f), w * .004f)
            drawOval(Color(0xFF8FD3FF), at(.15f, .72f), sz(.7f, .22f)); drawOval(Color(0xFFBFE4FF), at(.22f, .75f), sz(.56f, .16f))
            drawRoundRect(Color(0xFF7FC8FF), at(.62f, .08f), sz(.3f, .25f), CornerRadius(w * .02f)); drawRect(Color(0xFFFFF7D6), at(.64f, .1f), sz(.26f, .21f))
            drawCircle(Color(0xFFFFD54F), w * .04f, at(.72f, .17f)); drawRoundRect(Color(0xFFA259FF), at(.05f, .38f), sz(.4f, .26f), CornerRadius(w * .03f)); drawRoundRect(Color.White, at(.07f, .4f), sz(.12f, .08f), CornerRadius(w * .02f))
            for (k in 0..3) drawRect(Color(0xFFFFF0F5), at(.2f + k * .06f, .45f), sz(.04f, .19f)) }
        1 -> { // kitchen
            drawRect(Color(0xFFFFF7D6)); for (y in 0..9) for (x in 0..7) drawRect(if ((x + y) % 2 == 0) Color(0xFFE8F6FF) else Color(0xFFFFFFFF), at(x * .125f, .18f + y * .045f), sz(.125f, .045f))
            drawRoundRect(Color(0xFF2ECC71), at(0f, 0f), sz(1f, .16f)); for (k in 0..4) drawRoundRect(Color(0xFF27AE60), at(.02f + k * .2f, .02f), sz(.16f, .12f), CornerRadius(w * .015f))
            drawRect(Color(0xFFE0A45E), at(0f, .6f), sz(1f, .4f)); for (k in 0..4) drawRoundRect(Color(0xFFC9873F), at(.03f + k * .2f, .66f), sz(.16f, .3f), CornerRadius(w * .02f), style = Stroke(w * .006f))
            drawRect(Color(0xFFB9C4D6), at(0f, .58f), sz(1f, .03f)); drawCircle(Color(0xFFFF8A3D), w * .05f, at(.85f, .5f)); drawRect(Color(0xFF8A5530), at(.84f, .44f), sz(.02f, .03f)) }
        2 -> { // garden
            drawRect(Brush.verticalGradient(listOf(Color(0xFF8FD8FF), Color(0xFFD6F1FF)), 0f, h * .45f)); drawRect(Color(0xFF7ED36B), at(0f, .4f), sz(1f, .6f))
            for (k in 0..2) drawOval(Color.White, at(((.1f + k * .35f + t * .1f) % 1.1f) - .1f, .05f + k * .04f), sz(.2f, .07f))
            for (y in 0..5) for (x in 0..8) { val p = at(x * .12f + (y % 2) * .06f, .45f + y * .1f); drawLine(Color(0xFF4FAE44), p, p + Offset(w * .01f, -h * .03f), w * .006f); drawLine(Color(0xFF4FAE44), p, p + Offset(-w * .012f, -h * .025f), w * .006f) }
            drawRect(Color(0xFFB57A45), at(0f, .36f), sz(1f, .04f)); for (k in 0..10) drawRoundRect(Color(0xFFD9A066), at(k * .1f, .3f), sz(.05f, .12f), CornerRadius(w * .02f)) }
        3 -> { // beach
            drawRect(Brush.verticalGradient(listOf(Color(0xFF5BC8FF), Color(0xFFBFEFFF)), 0f, h * .35f)); drawRect(Color(0xFF2F9BEA), at(0f, .3f), sz(1f, .15f))
            for (k in 0..5) drawArc(Color.White.copy(alpha = .7f), 180f, 180f, false, at(k * .2f + wave * .02f, .4f), sz(.2f, .04f), style = Stroke(w * .006f))
            drawRect(Color(0xFFF7DFA4), at(0f, .44f), sz(1f, .56f)); for (k in 0..40) drawCircle(Color(0xFFE6C47F), w * .005f, at((k * .37f) % 1f, .48f + (k * .13f) % .5f))
            drawCircle(Color(0xFFFFD54F), w * .07f, at(.85f, .1f)); drawLine(Color(0xFF8A5530), at(.12f, .2f), at(.15f, .6f), w * .012f); drawArc(Color(0xFFFF4D6D), 180f, 180f, true, at(-.02f, .15f), sz(.3f, .14f)) }
        4 -> { // toy shop
            drawRect(Color(0xFFFFF0D6)); for (k in 0..4) drawRect(if (k % 2 == 0) Color(0xFFFF8FB1) else Color.White, at(k * .2f, 0f), sz(.2f, .1f))
            for (r in 0..3) { drawRect(Color(0xFFB57A45), at(0f, .28f + r * .19f), sz(1f, .02f)); drawRect(Color(0xFFD9A066).copy(alpha = .35f), at(0f, .12f + r * .19f), sz(1f, .16f)) }
            for (k in 0..7) drawRoundRect(listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFFFFC233), Color(0xFF2ECC71))[k % 4].copy(alpha = .4f), at(.03f + k * .12f, .2f + (k % 3) * .19f), sz(.08f, .07f), CornerRadius(w * .01f)) }
        5 -> { // forest
            drawRect(Brush.verticalGradient(listOf(Color(0xFFBFF0D8), Color(0xFF8ED7A8)), 0f, h)); drawRect(Color(0xFF5DB36B), at(0f, .6f), sz(1f, .4f))
            for (k in 0..6) { val x = k * .16f; drawRect(Color(0xFF8A5530), at(x + .05f, .3f), sz(.04f, .35f)); drawCircle(Color(0xFF3CB45A).copy(alpha = .9f), w * .1f, at(x + .07f, .25f + (k % 2) * .05f)) }
            for (k in 0..14) drawCircle(Color(0xFF4FAE44), w * .03f, at((k * .29f) % 1f, .62f + (k * .17f) % .35f))
            for (k in 0..5) drawCircle(Color(0xFFFFF59D).copy(alpha = .5f + .5f * sin(t * 6.28f + k).coerceAtLeast(0f)), w * .006f, at((k * .31f) % 1f, .45f + (k * .07f) % .2f)) }
        6 -> { // space
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1B1446), Color(0xFF3A2C8A)), 0f, h))
            for (k in 0..50) drawCircle(Color.White.copy(alpha = .4f + .6f * ((sin(t * 6.28f + k) + 1) / 2)), w * (.002f + (k % 3) * .002f), at((k * .37f) % 1f, (k * .23f) % 1f))
            drawCircle(Color(0xFFFF8A3D), w * .12f, at(.8f, .2f)); drawOval(Color(0xFFFFC233), at(.64f, .18f), sz(.32f, .04f), style = Stroke(w * .01f))
            drawCircle(Color(0xFF6FC0F5), w * .09f, at(.15f, .85f)); drawCircle(Color(0xFFD9D4E4), w * .2f, at(.5f, 1.12f)); for (k in 0..4) drawCircle(Color(0xFFB9B3C9), w * .03f, at(.35f + k * .08f, .93f + (k % 2) * .03f)) }
        else -> { // under the sea
            drawRect(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF1565C0)), 0f, h)); drawRect(Color(0xFFF0D392), at(0f, .82f), sz(1f, .18f))
            for (k in 0..5) { val x = .08f + k * .17f; val p = Path().apply { moveTo(x * w, h * .85f); for (s in 1..8) lineTo((x + sin(t * 6.28f + s * .8f + k) * .015f) * w, h * (.85f - s * .05f)) }
                drawPath(p, Color(0xFF2E9E57), style = Stroke(w * .014f)) }
            for (k in 0..10) drawCircle(Color.White.copy(alpha = .35f), w * (.006f + (k % 3) * .004f), at((k * .29f) % 1f, ((k * .17f) - t * .3f + 1f) % 1f))
            for (k in 0..3) drawCircle(Color(0xFFFF8FB1), w * .025f, at(.15f + k * .25f, .86f)) }
    }
}
