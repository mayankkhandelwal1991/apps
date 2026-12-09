package com.mayank.humanbodylab

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.PI
import kotlin.math.sin

private val Skins = listOf(Color(0xFFF1C27D), Color(0xFFC68642), Color(0xFF8D5524), Color(0xFFFFDBAC))
private val Hairs = listOf(Color(0xFF5A3A1E), Color(0xFF1E1A18), Color(0xFF2B1B12), Color(0xFFD4672A))
private val Shirts = listOf(Color(0xFF3D8BFF), Color(0xFFFF6B81), Color(0xFF2ECC71), Color(0xFFFFB82E))
private val Shorts = listOf(Color(0xFF2B3A8C), Color(0xFF6A4BC4), Color(0xFF1F6F5C), Color(0xFFB0402A))
private val Ink = Color(0xFF2B2140)
private val Glow = Color(0xFF7FD8FF)

/** Maps body coordinates (0..1 of width, 0..1 of height) into [b]. */
private fun Rect.p(x: Float, y: Float) = Offset(left + x * width, top + y * height)
private fun Rect.sz(w: Float, h: Float) = Size(w * width, h * height)

/** Body outline pieces, shared by the dressed kid and the X-ray silhouette. */
private fun DrawScope.silhouette(b: Rect, skin: Color, shirt: Color, short: Color, shoe: Color, xray: Boolean) {
    val w = b.width
    val limb = w * .12f
    // legs
    for (x in listOf(.39f, .61f)) drawLine(skin, b.p(x, .58f), b.p(x, .93f), limb * 1.15f, StrokeCap.Round)
    for (x in listOf(.37f, .63f)) drawOval(shoe, b.p(x - .1f, .925f), b.sz(.2f, .045f))
    // arms
    drawLine(skin, b.p(.27f, .26f), b.p(.13f, .52f), limb, StrokeCap.Round)
    drawLine(skin, b.p(.73f, .26f), b.p(.87f, .52f), limb, StrokeCap.Round)
    drawCircle(skin, limb * .75f, b.p(.12f, .535f)); drawCircle(skin, limb * .75f, b.p(.88f, .535f))
    // shorts, shirt, neck, head
    drawRoundRect(short, b.p(.27f, .5f), b.sz(.46f, .14f), CornerRadius(w * .06f))
    drawRoundRect(shirt, b.p(.24f, .215f), b.sz(.52f, .335f), CornerRadius(w * .12f))
    drawRoundRect(shirt, b.p(.2f, .22f), b.sz(.16f, .1f), CornerRadius(w * .06f)); drawRoundRect(shirt, b.p(.64f, .22f), b.sz(.16f, .1f), CornerRadius(w * .06f))
    drawRect(skin, b.p(.44f, .18f), b.sz(.12f, .05f))
    drawCircle(skin, w * .21f, b.p(.5f, .105f))
    if (xray) for (r in listOf(w * .21f)) drawCircle(Glow.copy(alpha = .6f), r, b.p(.5f, .105f), style = Stroke(w * .012f))
}

/** The dressed child (outside the lens). */
fun DrawScope.kid(b: Rect, kid: Int, t: Float) {
    val w = b.width
    drawOval(Color(0x33000000), b.p(.2f, .94f), b.sz(.6f, .04f))
    silhouette(b, Skins[kid], Shirts[kid], Shorts[kid], Color(0xFF3B2A20), false)
    val c = b.p(.5f, .105f)
    // hair
    drawArc(Hairs[kid], 180f, 180f, true, c - Offset(w * .22f, w * .23f), Size(w * .44f, w * .3f))
    if (kid % 2 == 1) { drawCircle(Hairs[kid], w * .07f, c + Offset(-w * .2f, -w * .02f)); drawCircle(Hairs[kid], w * .07f, c + Offset(w * .2f, -w * .02f)) }
    // face
    val blink = if ((t * 5f) % 1f < .06f) .15f else 1f
    for (sx in listOf(-1f, 1f)) {
        drawOval(Ink, c + Offset(sx * w * .075f - w * .025f, -w * .01f - w * .03f * blink), Size(w * .05f, w * .06f * blink))
        drawCircle(Color(0x55FF5252), w * .035f, c + Offset(sx * w * .13f, w * .06f))
    }
    drawArc(Ink, 20f, 140f, false, c + Offset(-w * .07f, w * .02f), Size(w * .14f, w * .1f), style = Stroke(w * .018f, cap = StrokeCap.Round))
    // a little heart on the shirt
    heartShape(b.p(.5f, .31f), w * .05f, Color.White.copy(alpha = .8f))
}

private fun DrawScope.heartShape(c: Offset, s: Float, col: Color) {
    val path = Path().apply {
        moveTo(c.x, c.y + s * .9f)
        cubicTo(c.x - s * 1.4f, c.y - s * .1f, c.x - s * .7f, c.y - s * 1.2f, c.x, c.y - s * .45f)
        cubicTo(c.x + s * .7f, c.y - s * 1.2f, c.x + s * 1.4f, c.y - s * .1f, c.x, c.y + s * .9f)
        close()
    }
    drawPath(path, col)
}

/** The X-ray picture of the same child: organs or bones, alive (heart beats, lungs breathe). [hi] glows. */
fun DrawScope.xray(b: Rect, view: View, t: Float, hi: Part? = null, back: Boolean = true) {
    val w = b.width
    if (back) drawRect(Brush.verticalGradient(listOf(Color(0xFF0A2340), Color(0xFF0E3A5C))))
    val ghost = Color(0xFF2E6E9E).copy(alpha = .55f)
    silhouette(b, ghost, ghost, ghost, ghost, true)
    val beat = 1f + .09f * maxOf(0f, sin(t * 2 * PI.toFloat() * 1.2f))
    val breath = 1f + .07f * sin(t * 2 * PI.toFloat() * .3f)
    fun glow(p: Part) { if (p == hi) for (s in p.spots) drawOval(Color(0xFFFFF59D).copy(alpha = .45f), b.p(s.x - s.rx * 1.25f, s.y - s.ry * 1.25f), b.sz(s.rx * 2.5f, s.ry * 2.5f)) }
    if (view == View.ORGANS) {
        Part.entries.filter { it.view == View.ORGANS }.forEach { glow(it) }
        // brain with folds and sparkles
        val bc = b.p(.5f, .095f)
        drawOval(Color(0xFFFF9EBB), bc - Offset(w * .16f, b.height * .052f), Size(w * .32f, b.height * .104f))
        for (k in 0 until 4) drawArc(Color(0xFFD9668A), 200f + k * 15, 120f, false, bc + Offset(-w * .13f + k * w * .06f, -b.height * .035f), Size(w * .09f, b.height * .05f), style = Stroke(w * .012f))
        drawLine(Color(0xFFD9668A), bc - Offset(0f, b.height * .05f), bc + Offset(0f, b.height * .04f), w * .012f)
        for (k in 0 until 3) { val a = t * 6f + k * 2.1f; drawCircle(Color(0xFFFFF59D).copy(alpha = .5f + .5f * sin(a)), w * .012f, bc + Offset(sin(a) * w * .12f, sin(a * 1.3f) * b.height * .03f)) }
        // windpipe and lungs (breathing)
        drawLine(Color(0xFFE0E6F0), b.p(.5f, .2f), b.p(.5f, .28f), w * .03f, StrokeCap.Round)
        scale(1f, breath, b.p(.5f, .27f)) {
            drawOval(Color(0xFFFF7A8A), b.p(.28f, .25f), b.sz(.2f, .13f)); drawOval(Color(0xFFFF7A8A), b.p(.55f, .255f), b.sz(.18f, .1f))
            drawOval(Color(0x33FFFFFF), b.p(.31f, .26f), b.sz(.08f, .05f))
        }
        // heart (beating)
        scale(beat, beat, b.p(.53f, .345f)) { heartShape(b.p(.53f, .345f), w * .065f, Color(0xFFE53950)) }
        // liver, stomach, intestines
        drawOval(Color(0xFFA8432E), b.p(.29f, .387f), b.sz(.22f, .056f))
        rotate(-15f + 4f * sin(t * 4f), b.p(.62f, .425f)) { drawOval(Color(0xFFFFA07A), b.p(.54f, .395f), b.sz(.16f, .06f)) }
        val ip = Path(); val wig = sin(t * 3f) * w * .01f
        ip.moveTo(b.p(.36f, .47f).x, b.p(.36f, .47f).y)
        for (k in 0 until 6) { val y = .47f + k * .012f; val x1 = if (k % 2 == 0) .64f else .36f; ip.quadraticTo(b.p(.5f, y - .012f).x + wig, b.p(.5f, y - .012f).y, b.p(x1, y + .006f).x, b.p(x1, y + .006f).y) }
        drawPath(ip, Color(0xFFFFB38A), style = Stroke(w * .04f, cap = StrokeCap.Round))
    } else {
        Part.entries.filter { it.view == View.BONES }.forEach { glow(it) }
        val bone = Color(0xFFF3F6FA); val shade = Color(0xFFB8C7D9)
        // skull
        val sc = b.p(.5f, .1f)
        drawCircle(bone, w * .19f, sc); drawRoundRect(bone, sc + Offset(-w * .11f, w * .08f), Size(w * .22f, w * .12f), CornerRadius(w * .05f))
        for (sx in listOf(-1f, 1f)) drawOval(Color(0xFF173A5C), sc + Offset(sx * w * .075f - w * .045f, -w * .03f), Size(w * .09f, w * .08f))
        drawOval(Color(0xFF173A5C), sc + Offset(-w * .02f, w * .06f), Size(w * .04f, w * .04f))
        // spine
        for (k in 0 until 16) drawRoundRect(if (k % 2 == 0) bone else shade, b.p(.475f, .2f + k * .023f), b.sz(.05f, .018f), CornerRadius(w * .01f))
        // ribs
        for (k in 0 until 5) {
            val y = .26f + k * .028f; val wd = .38f - k * .02f
            drawArc(bone, 200f, 140f, false, b.p(.5f - wd / 2, y), b.sz(wd, .05f), style = Stroke(w * .022f, cap = StrokeCap.Round))
        }
        // hips
        drawOval(bone, b.p(.33f, .555f), b.sz(.16f, .045f)); drawOval(bone, b.p(.51f, .555f), b.sz(.16f, .045f))
        // arms
        for ((s, e, h) in listOf(Triple(.27f to .26f, .2f to .4f, .13f to .53f), Triple(.73f to .26f, .8f to .4f, .87f to .53f))) {
            drawLine(bone, b.p(s.first, s.second), b.p(e.first, e.second), w * .035f, StrokeCap.Round)
            drawLine(bone, b.p(e.first, e.second), b.p(h.first, h.second), w * .028f, StrokeCap.Round)
            drawCircle(shade, w * .025f, b.p(e.first, e.second))
        }
        // legs
        for (x in listOf(.39f, .61f)) {
            drawLine(bone, b.p(x, .59f), b.p(x, .78f), w * .05f, StrokeCap.Round); drawCircle(shade, w * .035f, b.p(x, .785f))
            drawLine(bone, b.p(x, .79f), b.p(x, .93f), w * .04f, StrokeCap.Round)
        }
    }
}
