package com.mayank.fruitmatchmania

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter

/** Fruit colours: strawberry, orange, lemon, grapes, green apple, blueberry. */
val FruitColors = listOf(Color(0xFFFF3B5C), Color(0xFFFF8F1F), Color(0xFFFFD23F), Color(0xFF9B4DFF), Color(0xFF6BD43B), Color(0xFF3D7BFF))
private val Leaf = Color(0xFF2FAE4E)
private val Seed = Color(0xFFFFF3B0)
private val Face = Color(0xFF3A2340)

private fun DrawScope.shine(c: Offset, r: Float) =
    drawOval(Color.White.copy(alpha = .55f), c + Offset(-r * .55f, -r * .62f), Size(r * .38f, r * .26f))

/** Cute face; [happy] gives closed smiling eyes (used when the fruit is selected or popping). */
private fun DrawScope.face(c: Offset, r: Float, happy: Boolean) {
    for (dx in listOf(-.28f, .28f)) {
        val e = c + Offset(dx * r, -r * .02f)
        if (happy) drawArc(Face, 200f, 140f, false, e - Offset(r * .11f, r * .06f), Size(r * .22f, r * .16f), style = Stroke(r * .07f, cap = StrokeCap.Round))
        else { drawCircle(Face, r * .1f, e); drawCircle(Color.White, r * .035f, e + Offset(-r * .03f, -r * .035f)) }
    }
    drawArc(Face, 20f, 140f, false, c + Offset(-r * .16f, r * .08f), Size(r * .32f, r * .22f), style = Stroke(r * .07f, cap = StrokeCap.Round))
    for (dx in listOf(-.45f, .45f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .45f), r * .1f, c + Offset(dx * r, r * .16f))
}

/** Draws fruit [kind] centred at [c] with radius [r]. Original artwork. */
fun DrawScope.drawFruit(kind: Int, c: Offset, r: Float, happy: Boolean = false) {
    val col = FruitColors[kind]
    val body = Brush.radialGradient(listOf(col.lighter(0.4f), col, col.darker(0.18f)), c - Offset(r * .35f, r * .4f), r * 1.5f)
    when (kind) {
        0 -> { // strawberry
            val p = Path().apply {
                moveTo(c.x, c.y + r * .95f)
                cubicTo(c.x - r * .7f, c.y + r * .6f, c.x - r * 1.05f, c.y - r * .2f, c.x - r * .7f, c.y - r * .62f)
                quadraticTo(c.x, c.y - r * .9f, c.x + r * .7f, c.y - r * .62f)
                cubicTo(c.x + r * 1.05f, c.y - r * .2f, c.x + r * .7f, c.y + r * .6f, c.x, c.y + r * .95f)
            }
            drawPath(p, body)
            for ((sx, sy) in listOf(-.5f to -.35f, .5f to -.35f, -.6f to .15f, .6f to .15f, -.3f to .55f, .3f to .55f, 0f to .75f))
                drawOval(Seed, c + Offset(sx * r - r * .05f, sy * r - r * .07f), Size(r * .1f, r * .14f))
            val leaf = Path().apply { moveTo(c.x - r * .55f, c.y - r * .68f); lineTo(c.x - r * .2f, c.y - r * .98f); lineTo(c.x, c.y - r * .78f); lineTo(c.x + r * .2f, c.y - r * .98f); lineTo(c.x + r * .55f, c.y - r * .68f); lineTo(c.x, c.y - r * .55f); close() }
            drawPath(leaf, Leaf)
            shine(c, r); face(c + Offset(0f, r * .08f), r * .9f, happy)
        }
        1 -> { // orange
            drawCircle(body, r * .9f, c + Offset(0f, r * .05f))
            for (k in 0 until 6) drawCircle(col.darker(0.12f).copy(alpha = .35f), r * .03f, c + Offset(r * (.5f - k * .2f), r * (.55f - (k % 2) * .9f)))
            drawCircle(Color(0xFFB2600F), r * .07f, c + Offset(0f, -r * .82f))
            val leaf = Path().apply { moveTo(c.x + r * .02f, c.y - r * .84f); quadraticTo(c.x + r * .45f, c.y - r * 1.2f, c.x + r * .65f, c.y - r * .9f); quadraticTo(c.x + r * .3f, c.y - r * .7f, c.x + r * .02f, c.y - r * .84f) }
            drawPath(leaf, Leaf)
            shine(c, r); face(c + Offset(0f, r * .1f), r, happy)
        }
        2 -> { // lemon
            drawOval(body, c + Offset(-r * .95f, -r * .68f), Size(r * 1.9f, r * 1.42f))
            drawOval(col, c + Offset(r * .78f, -r * .14f), Size(r * .28f, r * .28f))
            drawOval(col, c + Offset(-r * 1.06f, -r * .14f), Size(r * .28f, r * .28f))
            shine(c, r); face(c + Offset(0f, r * .05f), r, happy)
        }
        3 -> { // grapes
            val g = listOf(-.42f to -.42f, 0f to -.48f, .42f to -.42f, -.62f to .02f, -.21f to .02f, .21f to .02f, .62f to .02f, -.3f to .45f, .3f to .45f, 0f to .82f)
            for ((gx, gy) in g) {
                val o = c + Offset(gx * r, gy * r * .95f)
                drawCircle(Brush.radialGradient(listOf(col.lighter(0.45f), col, col.darker(0.2f)), o - Offset(r * .1f, r * .1f), r * .42f), r * .27f, o)
            }
            drawLine(Color(0xFF6D4C41), c + Offset(0f, -r * .7f), c + Offset(r * .12f, -r * 1.02f), r * .09f, StrokeCap.Round)
            val leaf = Path().apply { moveTo(c.x + r * .1f, c.y - r * .8f); quadraticTo(c.x + r * .55f, c.y - r * 1.15f, c.x + r * .75f, c.y - r * .8f); quadraticTo(c.x + r * .4f, c.y - r * .62f, c.x + r * .1f, c.y - r * .8f) }
            drawPath(leaf, Leaf)
            face(c + Offset(0f, -r * .02f), r * .85f, happy)
        }
        4 -> { // green apple
            val p = Path().apply {
                moveTo(c.x, c.y - r * .62f)
                cubicTo(c.x - r * .55f, c.y - r * 1.0f, c.x - r * 1.15f, c.y - r * .4f, c.x - r * .85f, c.y + r * .35f)
                cubicTo(c.x - r * .65f, c.y + r * .95f, c.x - r * .2f, c.y + r * .95f, c.x, c.y + r * .8f)
                cubicTo(c.x + r * .2f, c.y + r * .95f, c.x + r * .65f, c.y + r * .95f, c.x + r * .85f, c.y + r * .35f)
                cubicTo(c.x + r * 1.15f, c.y - r * .4f, c.x + r * .55f, c.y - r * 1.0f, c.x, c.y - r * .62f)
            }
            drawPath(p, body)
            drawLine(Color(0xFF6D4C41), c + Offset(0f, -r * .58f), c + Offset(r * .1f, -r * .98f), r * .1f, StrokeCap.Round)
            val leaf = Path().apply { moveTo(c.x + r * .1f, c.y - r * .85f); quadraticTo(c.x + r * .5f, c.y - r * 1.15f, c.x + r * .62f, c.y - r * .78f); quadraticTo(c.x + r * .35f, c.y - r * .66f, c.x + r * .1f, c.y - r * .85f) }
            drawPath(leaf, Leaf)
            shine(c, r); face(c + Offset(0f, r * .12f), r, happy)
        }
        else -> { // blueberry
            drawCircle(body, r * .86f, c + Offset(0f, r * .04f))
            val crown = Path().apply { moveTo(c.x - r * .28f, c.y - r * .7f); lineTo(c.x - r * .12f, c.y - r * .5f); lineTo(c.x, c.y - r * .72f); lineTo(c.x + r * .12f, c.y - r * .5f); lineTo(c.x + r * .28f, c.y - r * .7f); lineTo(c.x + r * .2f, c.y - r * .4f); lineTo(c.x - r * .2f, c.y - r * .4f); close() }
            drawPath(crown, col.darker(0.4f))
            shine(c, r); face(c + Offset(0f, r * .12f), r, happy)
        }
    }
}

/** Striped overlay (row / column clear) and the rainbow fruit. */
fun DrawScope.drawSpecial(special: Special, kind: Int, c: Offset, r: Float, spin: Float) {
    when (special) {
        Special.ROW, Special.COL -> {
            val clip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r * .95f)) }
            clipPath(clip) {
                for (k in -3..3) {
                    val d = k * r * .34f
                    if (special == Special.ROW) drawLine(Color.White.copy(alpha = .7f), Offset(c.x - r, c.y + d), Offset(c.x + r, c.y + d), r * .1f)
                    else drawLine(Color.White.copy(alpha = .7f), Offset(c.x + d, c.y - r), Offset(c.x + d, c.y + r), r * .1f)
                }
            }
            drawCircle(Color.White, r * .98f, c, style = Stroke(r * .08f))
        }
        Special.RAINBOW -> {
            drawCircle(Brush.sweepGradient(listOf(FruitColors[0], FruitColors[1], FruitColors[2], FruitColors[4], FruitColors[5], FruitColors[3], FruitColors[0]), c), r * .9f, c)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color.White.copy(alpha = 0f)), c, r * .7f), r * .7f, c)
            for (k in 0 until 4) {
                val a = Math.toRadians((spin + k * 90).toDouble())
                val o = c + Offset((r * .62f * kotlin.math.cos(a)).toFloat(), (r * .62f * kotlin.math.sin(a)).toFloat())
                drawCircle(Color.White, r * .09f, o)
            }
            drawCircle(Color.White, r * .9f, c, style = Stroke(r * .07f))
        }
        Special.NONE -> {}
    }
}
