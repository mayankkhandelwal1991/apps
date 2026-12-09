package com.mayank.worldmapexplorer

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
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun mapX(lon: Float, w: Float) = (lon + 180f) / 360f * w
fun mapY(lat: Float, h: Float) = (World.TOP - lat) / (World.TOP - World.BOTTOM) * h
fun lonAt(x: Float, w: Float) = x / w * 360f - 180f
fun latAt(y: Float, h: Float) = World.TOP - y / h * (World.TOP - World.BOTTOM)

/** The whole map: animated sea, continents ([glow] pulses one), found flags. */
fun DrawScope.worldMap(t: Float, glow: Place?, glowA: Float, found: List<Place>) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF1E88E5), Color(0xFF1565C0))))
    // little waves drifting
    for (row in 0 until 9) for (col in 0 until 8) {
        val x = ((col + .5f * (row % 2)) / 8f * w + t * 6f) % w; val y = (row + .5f) / 9f * h
        drawArc(Color.White.copy(alpha = .22f), 200f, 140f, false, Offset(x, y), Size(w * .035f, h * .02f), style = Stroke(2f))
    }
    if (glow != null && glow.ocean) {
        val px = mapX(glow.pin.first, w); val py = mapY(glow.pin.second, h)
        drawCircle(Color(0xFFFFF59D).copy(alpha = .45f * glowA), w * .12f, Offset(px, py))
    }
    for ((place, poly) in World.land) {
        val path = Path()
        poly.forEachIndexed { i, (lon, lat) -> val x = mapX(lon, w); val y = mapY(lat, h); if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
        path.close()
        drawPath(path, Color(0x33000000), style = Stroke(5f))
        val base = Color(place.color)
        val col = if (place == glow) lerp(base, Color.White, .45f * glowA) else base
        drawPath(path, Brush.verticalGradient(listOf(lerp(col, Color.White, .25f), col, lerp(col, Color.Black, .12f))))
        drawPath(path, lerp(base, Color.Black, .35f), style = Stroke(2.2f))
    }
    // drifting clouds
    for (k in 0 until 3) {
        val cx = ((k * .37f + t * .01f) % 1.2f - .1f) * w; val cy = h * (.18f + k * .27f)
        for ((dx, r) in listOf(0f to .028f, .03f to .036f, .062f to .026f)) drawCircle(Color.White.copy(alpha = .75f), w * r, Offset(cx + dx * w, cy))
    }
    // flags where we have been
    for ((i, p) in found.withIndex()) {
        val x = mapX(p.pin.first, w); val y = mapY(p.pin.second, h)
        drawLine(Color(0xFF5D4037), Offset(x, y), Offset(x, y - h * .09f), 3f, StrokeCap.Round)
        val wave = sin(t * 4f + i) * h * .006f
        drawPath(Path().apply { moveTo(x, y - h * .09f); lineTo(x + w * .045f, y - h * .075f + wave); lineTo(x, y - h * .06f); close() }, Color(0xFFE53950))
        drawCircle(Color(0x55000000), 4f, Offset(x, y))
    }
    // compass
    val c = Offset(w * .06f, h * .88f); val r = w * .035f
    drawCircle(Color.White.copy(alpha = .8f), r * 1.1f, c)
    drawPath(Path().apply { moveTo(c.x, c.y - r); lineTo(c.x + r * .3f, c.y); lineTo(c.x - r * .3f, c.y); close() }, Color(0xFFE53950))
    drawPath(Path().apply { moveTo(c.x, c.y + r); lineTo(c.x + r * .3f, c.y); lineTo(c.x - r * .3f, c.y); close() }, Color(0xFF37474F))
}

/** A little red plane pointing at [heading] radians. */
fun DrawScope.plane(c: Offset, s: Float, heading: Float) {
    rotate((heading * 180f / PI.toFloat()) + 90f, c) {
        drawOval(Color(0x33000000), c + Offset(-s * .35f + s * .2f, -s + s * .2f), Size(s * .7f, s * 2f))
        drawPath(Path().apply { moveTo(c.x - s * 1.1f, c.y + s * .1f); lineTo(c.x + s * 1.1f, c.y + s * .1f); lineTo(c.x + s * .2f, c.y - s * .25f); lineTo(c.x - s * .2f, c.y - s * .25f); close() }, Color(0xFFE0E0E0))
        drawPath(Path().apply { moveTo(c.x - s * .5f, c.y + s * .85f); lineTo(c.x + s * .5f, c.y + s * .85f); lineTo(c.x + s * .1f, c.y + s * .6f); lineTo(c.x - s * .1f, c.y + s * .6f); close() }, Color(0xFFE0E0E0))
        drawOval(Color(0xFFE53950), c + Offset(-s * .22f, -s), Size(s * .44f, s * 2f))
        drawCircle(Color(0xFF90CAF9), s * .14f, c + Offset(0f, -s * .6f))
    }
}

/** Small drawings of the landmarks for the question card. */
fun DrawScope.landmark(l: Landmark, t: Float) {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFB3E5FC), Color(0xFFFFF8E1))), cornerRadius = CornerRadius(w * .15f))
    val ground = h * .82f
    when (l) {
        Landmark.PYRAMIDS -> {
            drawCircle(Color(0xFFFFD54F), w * .1f, Offset(w * .78f, h * .22f))
            drawRect(Color(0xFFF6C177), Offset(0f, ground), Size(w, h - ground))
            for ((x, s) in listOf(.3f to .32f, .62f to .26f)) {
                drawPath(Path().apply { moveTo(w * (x - s), ground); lineTo(w * x, ground - h * s * 1.3f); lineTo(w * (x + s), ground); close() }, Color(0xFFE0A85A))
                drawPath(Path().apply { moveTo(w * x, ground - h * s * 1.3f); lineTo(w * (x + s), ground); lineTo(w * (x + s * .3f), ground); close() }, Color(0xFFC98A3D))
            }
        }
        Landmark.EIFFEL -> {
            val g = Color(0xFF6D4C41)
            drawLine(g, Offset(w * .3f, ground), Offset(w * .5f, h * .12f), 4f); drawLine(g, Offset(w * .7f, ground), Offset(w * .5f, h * .12f), 4f)
            drawArc(g, 180f, 180f, false, Offset(w * .36f, ground - h * .12f), Size(w * .28f, h * .2f), style = Stroke(4f))
            for (y in listOf(.62f, .42f)) drawLine(g, Offset(w * (.5f - (y - .12f) * .3f), h * y), Offset(w * (.5f + (y - .12f) * .3f), h * y), 5f)
            for (k in 0 until 6) { val y = h * (.2f + k * .1f); val hw = (y / h - .12f) * .3f * w; drawLine(g.copy(alpha = .6f), Offset(w * .5f - hw, y), Offset(w * .5f + hw, y + h * .1f), 1.5f) }
            drawRect(Color(0xFF8BC34A), Offset(0f, ground), Size(w, h - ground))
        }
        Landmark.GREAT_WALL -> {
            drawPath(Path().apply { moveTo(0f, h * .7f); quadraticTo(w * .3f, h * .35f, w * .55f, h * .55f); quadraticTo(w * .8f, h * .75f, w, h * .45f); lineTo(w, h); lineTo(0f, h); close() }, Color(0xFF66BB6A))
            val wall = Path().apply { moveTo(0f, h * .66f); quadraticTo(w * .3f, h * .3f, w * .55f, h * .5f); quadraticTo(w * .8f, h * .7f, w, h * .4f) }
            drawPath(wall, Color(0xFFBCAAA4), style = Stroke(h * .08f, cap = StrokeCap.Butt))
            for ((x, y) in listOf(.25f to .42f, .75f to .6f)) drawRect(Color(0xFF8D6E63), Offset(w * x - w * .06f, h * y - h * .14f), Size(w * .12f, h * .16f))
        }
        Landmark.LIBERTY -> {
            val g = Color(0xFF4DB6AC)
            drawRect(Color(0xFF90A4AE), Offset(w * .36f, h * .7f), Size(w * .28f, h * .2f))
            drawPath(Path().apply { moveTo(w * .4f, h * .7f); lineTo(w * .46f, h * .34f); lineTo(w * .56f, h * .34f); lineTo(w * .6f, h * .7f); close() }, g)
            drawCircle(g, w * .07f, Offset(w * .51f, h * .28f))
            for (k in 0 until 5) { val a = (-150f + k * 30f) * PI.toFloat() / 180f; drawLine(g, Offset(w * .51f, h * .28f), Offset(w * .51f + cos(a) * w * .13f, h * .28f + sin(a) * w * .13f), 3f) }
            drawLine(g, Offset(w * .56f, h * .38f), Offset(w * .68f, h * .12f), 6f, StrokeCap.Round)
            drawCircle(Color(0xFFFFB300), w * (.04f + .01f * sin(t * 8)), Offset(w * .69f, h * .09f))
        }
        Landmark.OPERA -> {
            drawRect(Color(0xFF29B6F6), Offset(0f, h * .72f), Size(w, h * .28f))
            drawRect(Color(0xFFD7CCC8), Offset(w * .12f, h * .62f), Size(w * .76f, h * .1f))
            for ((x, s) in listOf(.25f to .26f, .45f to .32f, .65f to .24f)) drawArc(Color.White, 180f, 90f, true, Offset(w * x - w * s * .2f, h * .62f - h * s), Size(w * s * 1.2f, h * s * 2f))
        }
        Landmark.MACHU_PICCHU -> {
            drawPath(Path().apply { moveTo(w * .45f, h); lineTo(w * .72f, h * .15f); lineTo(w * 1.0f, h); close() }, Color(0xFF388E3C))
            drawPath(Path().apply { moveTo(0f, h); lineTo(w * .2f, h * .5f); lineTo(w * .6f, h); close() }, Color(0xFF66BB6A))
            for (k in 0 until 4) drawRect(Color(0xFFA1887F), Offset(w * (.1f + k * .05f), h * (.6f + k * .08f)), Size(w * .35f, h * .05f))
        }
        Landmark.TAJ_MAHAL -> {
            drawRect(Color(0xFFF5F5F5), Offset(w * .2f, h * .5f), Size(w * .6f, h * .32f))
            drawCircle(Color.White, w * .16f, Offset(w * .5f, h * .45f)); drawLine(Color(0xFFFFC107), Offset(w * .5f, h * .29f), Offset(w * .5f, h * .2f), 3f)
            drawRoundRect(Color(0xFF8D6E63), Offset(w * .44f, h * .6f), Size(w * .12f, h * .22f), CornerRadius(w * .06f))
            for (x in listOf(.12f, .88f)) drawLine(Color.White, Offset(w * x, ground), Offset(w * x, h * .3f), w * .05f)
            drawRect(Color(0xFF81C784), Offset(0f, ground), Size(w, h - ground))
        }
        Landmark.SOUTH_POLE -> {
            drawRect(Color.White, Offset(0f, h * .7f), Size(w, h * .3f))
            for (k in 0 until 6) drawRect(if (k % 2 == 0) Color(0xFFE53950) else Color.White, Offset(w * .47f, h * (.3f + k * .07f)), Size(w * .06f, h * .07f))
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF90A4AE)), Offset(w * .47f, h * .24f), w * .1f), w * .08f, Offset(w * .5f, h * .26f))
            drawOval(Color(0xFF263238), Offset(w * .68f, h * .58f), Size(w * .14f, h * .22f)); drawOval(Color.White, Offset(w * .705f, h * .64f), Size(w * .09f, h * .14f))
        }
    }
}
