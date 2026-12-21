package com.mayank.gamekit

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val TAU = (2 * PI).toFloat()

/** Fixed pseudo-random number 0..1, so a scene looks the same on every frame. */
private fun rnd(i: Int, k: Int = 0): Float { val v = sin(i * 127.1f + k * 311.7f) * 43758.547f; return v - kotlin.math.floor(v) }

/** Draws the moving backdrop. [t] runs 0..1 and loops without a jump; [a] = strength (weak behind the gameplay). */
internal fun DrawScope.drawScene(scene: Scene, p: Palette, t: Float, a: Float) {
    val w = size.width; val h = size.height; val u = 1.dp.toPx()
    fun wave(k: Int, o: Float = 0f) = sin((t * k + o) * TAU)
    fun ridge(base: Float, amp: Float, freq: Float, off: Float, c: Color) {
        val path = Path().apply {
            moveTo(0f, h)
            var x = 0f
            while (x <= w + 8 * u) { lineTo(x, h * base + sin(x / w * TAU * freq + off * TAU) * h * amp); x += 8 * u }
            lineTo(w, h); close()
        }
        drawPath(path, c)
    }
    fun cloud(x: Float, y: Float, s: Float, c: Color) {
        drawOval(c, Offset(x - s * 1.5f, y - s * .35f), Size(s * 3f, s * .8f))
        drawCircle(c, s * .62f, Offset(x - s * .5f, y - s * .3f)); drawCircle(c, s * .78f, Offset(x + s * .35f, y - s * .42f))
    }
    fun clouds(n: Int, alpha: Float) {
        for (i in 0 until n) {
            val x = ((rnd(i) + t * (1 + i % 2)) % 1f) * (w + 200 * u) - 100 * u
            cloud(x, h * (.06f + .4f * rnd(i, 1)), (20 + 18 * rnd(i, 2)) * u, Color.White.copy(alpha = alpha * a))
        }
    }
    fun rays(c: Offset, n: Int, col: Color) {
        rotate(t * 360f / n * 4, c) {
            for (i in 0 until n step 2) {
                val a0 = i * TAU / n; val a1 = (i + 1) * TAU / n; val r = w + h
                drawPath(Path().apply { moveTo(c.x, c.y); lineTo(c.x + cos(a0) * r, c.y + sin(a0) * r); lineTo(c.x + cos(a1) * r, c.y + sin(a1) * r); close() }, col)
            }
        }
    }
    fun sun(x: Float, y: Float, r: Float) {
        val c = Offset(x, y)
        drawCircle(Color(0xFFFFF3B0).copy(alpha = .35f * a), r * (1.5f + .1f * wave(4)), c)
        drawCircle(Color(0xFFFFE27A).copy(alpha = .9f * a), r, c)
    }
    when (scene) {
        Scene.HILLS -> {
            sun(w * .82f, h * .12f, 34 * u); clouds(5, .55f)
            ridge(.74f, .035f, 1.2f, .1f, p.skyBottom.lighter(.35f).copy(alpha = .8f * a))
            ridge(.82f, .03f, 1.6f, .5f, p.primary.lighter(.2f).copy(alpha = .8f * a))
            ridge(.91f, .02f, 2f, .2f, p.primary.darker(.08f).copy(alpha = .85f * a))
            for (i in 0 until 12) {   // flowers swaying in the front
                val x = w * (i + rnd(i)) / 12f; val y = h * (.93f + .05f * rnd(i, 3)); val sw = wave(6, rnd(i)) * 3 * u
                val c = listOf(Color.White, p.accent, Color(0xFFFF8FB1))[i % 3].copy(alpha = a)
                drawLine(p.primary.darker(.3f).copy(alpha = a), Offset(x, y + 14 * u), Offset(x + sw, y), 2 * u)
                for (k in 0 until 5) drawCircle(c, 3.2f * u, Offset(x + sw + cos(k * TAU / 5) * 4 * u, y + sin(k * TAU / 5) * 4 * u))
                drawCircle(Color(0xFFFFB300).copy(alpha = a), 2.6f * u, Offset(x + sw, y))
            }
        }
        Scene.SEA -> {
            clouds(3, .5f)
            for (i in 0..2) ridge(.62f + i * .12f, .012f, 2f + i, t * (if (i % 2 == 0) 2 else -2) + i * .3f, p.skyBottom.darker(.06f + i * .1f).copy(alpha = .75f * a))
            for (i in 0 until 16) {
                val y = h * (1f - (rnd(i) + t * (2 + i % 3)) % 1f * .4f); val x = w * rnd(i, 1) + wave(5, rnd(i, 2)) * 8 * u
                drawCircle(Color.White.copy(alpha = .5f * a), (3 + 6 * rnd(i, 3)) * u, Offset(x, y), style = Stroke(1.5f * u))
            }
            for (i in 0 until 4) {   // little fish swimming by
                val dir = if (i % 2 == 0) 1 else -1; val f = (rnd(i, 5) + t * (1 + i % 2)) % 1f
                val x = (if (dir > 0) f else 1 - f) * (w + 80 * u) - 40 * u; val y = h * (.78f + .05f * i) + wave(8, rnd(i)) * 5 * u; val s = 11 * u
                val c = listOf(p.accent, p.secondary)[i % 2].copy(alpha = .8f * a)
                drawOval(c, Offset(x - s, y - s * .6f), Size(2 * s, 1.2f * s))
                drawPath(Path().apply { moveTo(x - dir * s * .8f, y); lineTo(x - dir * s * 1.7f, y - s * .6f); lineTo(x - dir * s * 1.7f, y + s * .6f); close() }, c)
                drawCircle(Color.White.copy(alpha = a), s * .2f, Offset(x + dir * s * .5f, y - s * .15f))
            }
        }
        Scene.SPACE -> {
            for (i in 0 until 70) drawCircle(Color.White.copy(alpha = (.35f + .6f * abs(wave(3 + i % 5, rnd(i)))) * a), (.8f + 1.6f * rnd(i, 1)) * u, Offset(w * rnd(i, 2), h * rnd(i, 3)))
            val c1 = Offset(w * .86f, h * .16f + wave(1) * 6 * u); drawCircle(p.accent.copy(alpha = .75f * a), 34 * u, c1); drawCircle(p.accent.darker(.15f).copy(alpha = .6f * a), 9 * u, c1 + Offset(-10 * u, 8 * u))
            rotate(-18f, c1) { drawOval(Color.White.copy(alpha = .5f * a), c1 - Offset(56 * u, 11 * u), Size(112 * u, 22 * u), style = Stroke(4 * u)) }
            val c2 = Offset(w * .1f, h * .72f - wave(1) * 8 * u); drawCircle(p.secondary.copy(alpha = .6f * a), 24 * u, c2); drawCircle(p.secondary.lighter(.3f).copy(alpha = .5f * a), 7 * u, c2 - Offset(8 * u, 7 * u))
            val f = (t * 5) % 1f
            if (f < .35f) { val g = f / .35f; val o = Offset(w * (1.05f - g * 1.1f), h * (.08f + g * .32f)); drawLine(Color.White.copy(alpha = (1 - g) * a), o, o + Offset(70 * u, -28 * u), 3 * u, StrokeCap.Round) }
        }
        Scene.CANDY -> {
            clouds(4, .5f)
            ridge(.78f, .03f, 1.3f, .2f, Color(0xFFFFD6E8).copy(alpha = .8f * a)); ridge(.88f, .025f, 1.8f, .6f, p.primary.lighter(.45f).copy(alpha = .9f * a))
            for (i in 0 until 6) {   // lollipops
                val x = w * (i + .5f) / 6f; val y = h * (.72f + .1f * rnd(i)); val r = (15 + 9 * rnd(i, 1)) * u; val c = Offset(x + wave(2, rnd(i)) * 3 * u, y)
                drawLine(Color.White.copy(alpha = a), Offset(x, h), c, 5 * u)
                drawCircle(listOf(p.accent, p.secondary, Color(0xFFFFC233))[i % 3].copy(alpha = a), r, c)
                rotate(t * 360f * 2, c) { for (k in 0 until 3) drawArc(Color.White.copy(alpha = .75f * a), k * 120f, 70f, false, c - Offset(r * .6f, r * .6f), Size(r * 1.2f, r * 1.2f), style = Stroke(r * .22f, cap = StrokeCap.Round)) }
            }
            for (i in 0 until 26) { val c = Offset(w * rnd(i, 4), h * ((rnd(i, 5) + t * (1 + i % 2)) % 1f)); rotate(rnd(i) * 360 + t * 360, c) { drawRoundRect(listOf(p.accent, Color.White, Color(0xFFFFE27A))[i % 3].copy(alpha = .6f * a), c, Size(9 * u, 3.5f * u), CornerRadius(2 * u)) } }
        }
        Scene.CITY -> {
            sun(w * .2f, h * .13f, 28 * u); clouds(4, .55f)
            for (layer in 0..1) {
                val n = 7 + layer * 2; val col = (if (layer == 0) p.skyBottom.lighter(.3f) else p.primary.darker(.12f)).copy(alpha = (.6f + .25f * layer) * a)
                for (i in 0 until n) {
                    val bw = w / n; val top = h * (.62f + .1f * layer + .12f * rnd(i, layer + 7))
                    drawRoundRect(col, Offset(i * bw + 2 * u, top), Size(bw - 4 * u, h - top + 10 * u), CornerRadius(6 * u))
                    if (layer == 1) { var y = top + 12 * u; var r = 0; while (y < h - 10 * u) { for (k in 0..1) { val on = sin((t * 6 + rnd(i * 9 + r, k)) * TAU) > -.3f
                        drawRoundRect((if (on) Color(0xFFFFE27A) else Color.White).copy(alpha = (if (on) .85f else .25f) * a), Offset(i * bw + bw * (.24f + .32f * k), y), Size(bw * .2f, 8 * u), CornerRadius(2 * u)) }; y += 19 * u; r++ } }
                }
            }
        }
        Scene.FOREST -> {
            for (i in 0..4) { val x = w * i / 4f; drawPath(Path().apply { moveTo(x, 0f); lineTo(x + w * .12f, 0f); lineTo(x - w * .12f + wave(1) * 20 * u, h); lineTo(x - w * .3f + wave(1) * 20 * u, h); close() }, Color.White.copy(alpha = .08f * a)) }
            for (layer in 0..1) for (i in 0 until 6 + layer) {
                val x = w * (i + .5f * layer) / (5f + layer); val y = h * (.8f + .1f * layer); val s = (54 + 30 * rnd(i, layer)) * u
                val c = (if (layer == 0) p.primary.lighter(.25f) else p.primary.darker(.15f)).copy(alpha = (.55f + .3f * layer) * a); val sw = wave(2, rnd(i)) * 3 * u
                drawRect(Color(0xFF6D4C41).copy(alpha = .8f * a), Offset(x - 5 * u, y), Size(10 * u, h - y))
                for (k in 0..2) drawPath(Path().apply { val yy = y - k * s * .42f; val r = s * (.62f - k * .13f); moveTo(x - r, yy + 6 * u); lineTo(x + sw, yy - s * .75f); lineTo(x + r, yy + 6 * u); close() }, c)
            }
            for (i in 0 until 18) drawCircle(Color(0xFFFFF59D).copy(alpha = (.2f + .7f * abs(wave(4 + i % 3, rnd(i)))) * a), 3 * u, Offset(w * rnd(i, 1) + wave(2, rnd(i, 2)) * 14 * u, h * (.3f + .6f * rnd(i, 3)) + wave(3, rnd(i)) * 10 * u))
        }
        Scene.DESERT -> {
            sun(w * .78f, h * .14f, 40 * u); clouds(2, .4f)
            ridge(.72f, .04f, .9f, .1f, p.accent.lighter(.45f).copy(alpha = .45f * a)); ridge(.8f, .035f, 1.2f, .55f, Color(0xFFF3C77B).copy(alpha = .85f * a)); ridge(.9f, .02f, 1.7f, .2f, Color(0xFFD99A4A).copy(alpha = .9f * a))
            for (i in 0 until 4) { val x = w * (i + .4f) / 4f; val b = h * (.86f + .05f * rnd(i)); val g = Color(0xFF4E9F5B).copy(alpha = a); val s = (24 + 14 * rnd(i, 2)) * u
                drawLine(g, Offset(x, b), Offset(x, b - s * 1.6f), s * .42f, StrokeCap.Round); drawLine(g, Offset(x, b - s * .7f), Offset(x + s * .6f, b - s * .7f), s * .26f, StrokeCap.Round); drawLine(g, Offset(x + s * .6f, b - s * .7f), Offset(x + s * .6f, b - s * 1.2f), s * .26f, StrokeCap.Round) }
        }
        Scene.LAB -> {
            val g = 34 * u; val off = t * 4 % 1f * g; var x = -g + off; while (x < w) { drawLine(Color.White.copy(alpha = .1f * a), Offset(x, 0f), Offset(x, h), u); x += g }; var y = -g + off; while (y < h) { drawLine(Color.White.copy(alpha = .1f * a), Offset(0f, y), Offset(w, y), u); y += g }
            for (i in 0 until 12) {
                val c = Offset(w * rnd(i) + wave(1 + i % 2, rnd(i, 1)) * 16 * u, h * rnd(i, 2) + wave(2, rnd(i, 3)) * 16 * u); val r = (12 + 18 * rnd(i, 4)) * u; val col = listOf(p.accent, p.secondary, Color.White)[i % 3].copy(alpha = .28f * a)
                rotate(t * 360f * (if (i % 2 == 0) 1 else -1), c) { when (i % 4) { 0 -> drawCircle(col, r, c); 1 -> drawRoundRect(col, c - Offset(r, r), Size(2 * r, 2 * r), CornerRadius(r * .3f)); 2 -> drawPath(Path().apply { moveTo(c.x, c.y - r); lineTo(c.x + r, c.y + r * .8f); lineTo(c.x - r, c.y + r * .8f); close() }, col); else -> drawCircle(col, r, c, style = Stroke(5 * u)) } }
            }
        }
        Scene.PARTY -> {
            rays(Offset(w / 2, h * .24f), 20, Color.White.copy(alpha = .1f * a))
            val cols = listOf(p.accent, p.secondary, Color.White, Color(0xFFFFE27A))
            for (row in 0..1) { val y0 = h * (.02f + .05f * row); for (i in 0..11) { val f = i / 11f; val y = y0 + sin(f * PI.toFloat()) * 34 * u + wave(3, f) * 2 * u; val x = w * f; val s = 12 * u; drawPath(Path().apply { moveTo(x - s, y); lineTo(x + s, y); lineTo(x, y + s * 1.7f); close() }, cols[(i + row) % 4].copy(alpha = .75f * a)) } }
            for (i in 0 until 22) { val c = Offset(w * rnd(i) + wave(3, rnd(i, 1)) * 8 * u, h * ((rnd(i, 2) + t * (1 + i % 3)) % 1f)); rotate(t * 720 + i * 40, c) { drawRoundRect(cols[i % 4].copy(alpha = .55f * a), c, Size(10 * u, 6 * u), CornerRadius(2 * u)) } }
        }
        Scene.KITCHEN -> {
            val s = w / 8f; val top = h * .8f; var y = top; var r = 0
            while (y < h) { for (k in 0 until 8) drawRect((if ((k + r) % 2 == 0) Color.White else p.primary.lighter(.2f)).copy(alpha = .5f * a), Offset(k * s, y), Size(s, s)); y += s; r++ }
            drawRect(Color(0xFF8D5A3B).copy(alpha = .75f * a), Offset(0f, top - 12 * u), Size(w, 12 * u))
            for (i in 0 until 9) { val x = w * i / 8f; val c = (if (i % 2 == 0) p.accent else Color.White).copy(alpha = .85f * a); drawRect(c, Offset(x, 0f), Size(w / 8f, 26 * u)); drawArc(c, 0f, 180f, true, Offset(x, 26 * u - w / 16f), Size(w / 8f, w / 8f)) }
            for (i in 0 until 7) { val f = (rnd(i) + t * (2 + i % 2)) % 1f; drawCircle(Color.White.copy(alpha = .35f * (1 - f) * a), (10 + 22 * f) * u, Offset(w * (.12f + .13f * i) + wave(4, rnd(i, 1)) * 10 * u, top - f * h * .35f)) }
        }
        Scene.SKY -> {
            sun(w * .16f, h * .13f, 32 * u)
            val c = Offset(w * .62f, h * .5f); listOf(0xFFFF6B6B, 0xFFFFB347, 0xFFFFE66D, 0xFF6BCB77, 0xFF4D96FF).forEachIndexed { i, k -> val r = w * .62f - i * 11 * u; drawArc(Color(k).copy(alpha = .32f * a), 180f, 180f, false, c - Offset(r, r), Size(2 * r, 2 * r), style = Stroke(11 * u)) }
            clouds(8, .7f); for (i in 0..5) cloud(w * i / 5f + wave(1, i * .2f) * 10 * u, h * .97f, 44 * u, Color.White.copy(alpha = .75f * a))
        }
        Scene.PAPER -> {
            var y = h * .1f; while (y < h) { drawLine(Color.White.copy(alpha = .22f * a), Offset(0f, y), Offset(w, y), 1.5f * u); y += 30 * u }
            drawLine(p.accent.copy(alpha = .5f * a), Offset(26 * u, 0f), Offset(26 * u, h), 2 * u)
            for (i in 0 until 9) {   // crayon squiggles that draw themselves
                val x0 = w * (.1f + .75f * rnd(i)); val y0 = h * rnd(i, 1); val f = abs(wave(1 + i % 2, rnd(i, 2))); val c = listOf(p.accent, p.secondary, Color.White)[i % 3].copy(alpha = .5f * a)
                val path = Path().apply { moveTo(x0, y0); var k = 0f; while (k < f) { lineTo(x0 + k * 80 * u, y0 + sin(k * TAU * 2.5f) * 10 * u); k += .03f } }
                drawPath(path, c, style = Stroke(4 * u, cap = StrokeCap.Round))
            }
        }
    }
}

/** Outline of a level button. */
internal fun nodePath(shape: NodeShape, c: Offset, r: Float): Path = Path().apply {
    fun poly(n: Int, rot: Float) { for (i in 0 until n) { val a = rot + i * TAU / n; val x = c.x + cos(a) * r; val y = c.y + sin(a) * r; if (i == 0) moveTo(x, y) else lineTo(x, y) }; close() }
    fun scallop(n: Int, depth: Float) { val steps = n * 12; for (i in 0..steps) { val a = i * TAU / steps - TAU / 4; val k = r * (1 - depth + depth * abs(sin(a * n / 2))); val x = c.x + cos(a) * k; val y = c.y + sin(a) * k; if (i == 0) moveTo(x, y) else lineTo(x, y) }; close() }
    fun oval(x: Float, y: Float, rx: Float, ry: Float) = addOval(androidx.compose.ui.geometry.Rect(x - rx, y - ry, x + rx, y + ry))
    when (shape) {
        NodeShape.CIRCLE -> oval(c.x, c.y, r, r)
        NodeShape.HEX -> poly(6, TAU / 12)
        NodeShape.GEM -> poly(8, TAU / 16)
        NodeShape.FLOWER -> scallop(6, .2f)
        NodeShape.BADGE -> scallop(14, .1f)
        NodeShape.SQUARE -> { val q = r * .92f; addRoundRect(androidx.compose.ui.geometry.RoundRect(c.x - q, c.y - q, c.x + q, c.y + q, CornerRadius(r * .34f))) }
        NodeShape.EGG -> { moveTo(c.x, c.y - r); cubicTo(c.x + r * .75f, c.y - r, c.x + r * 1.0f, c.y + r * .05f, c.x + r * .92f, c.y + r * .35f); cubicTo(c.x + r * .8f, c.y + r * 1.18f, c.x - r * .8f, c.y + r * 1.18f, c.x - r * .92f, c.y + r * .35f); cubicTo(c.x - r * 1.0f, c.y + r * .05f, c.x - r * .75f, c.y - r, c.x, c.y - r); close() }
        NodeShape.CLOUD -> { val all = Path(); listOf(floatArrayOf(-.45f, .15f, .55f), floatArrayOf(.45f, .15f, .55f), floatArrayOf(0f, -.25f, .7f), floatArrayOf(0f, .25f, .68f)).forEach { (x, y, q) -> all.op(all, Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(c.x + x * r, c.y + y * r), q * r)) }, androidx.compose.ui.graphics.PathOperation.Union) }; addPath(all) }
    }
}
