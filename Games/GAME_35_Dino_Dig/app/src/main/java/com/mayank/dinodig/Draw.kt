package com.mayank.dinodig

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
import androidx.compose.ui.graphics.lerp
import kotlin.math.min
import kotlin.math.sin

private val BoneCol = Color(0xFFF5EBDD)
private val BoneLine = Color(0xFFA8916F)
private val Ink = Color(0xFF2B2140)

/** Where each bone sits in the whole-dinosaur picture (fractions of width / height). */
fun anchor(d: Dino, b: Bone): Rect = when {
    d == Dino.BRACHIOSAURUS -> when (b) {
        Bone.BODY -> Rect(.28f, .42f, .66f, .7f); Bone.NECK -> Rect(.6f, .08f, .78f, .5f); Bone.HEAD -> Rect(.7f, .0f, .94f, .16f)
        Bone.TAIL -> Rect(.0f, .42f, .3f, .62f); Bone.LEGS -> Rect(.28f, .62f, .66f, 1f)
    }
    d.biped -> when (b) {
        Bone.BODY -> Rect(.32f, .26f, .66f, .6f); Bone.NECK -> Rect(.6f, .2f, .72f, .38f); Bone.HEAD -> Rect(.64f, .04f, .98f, .32f)
        Bone.TAIL -> Rect(.0f, .24f, .36f, .46f); Bone.LEGS -> Rect(.36f, .52f, .64f, 1f)
    }
    else -> when (b) {
        Bone.BODY -> Rect(.28f, .3f, .7f, .64f); Bone.NECK -> Rect(.66f, .3f, .78f, .46f); Bone.HEAD -> Rect(.72f, .16f, 1f, .5f)
        Bone.TAIL -> Rect(.0f, .32f, .32f, .54f); Bone.LEGS -> Rect(.3f, .56f, .68f, 1f)
    }
}

fun Rect.of(box: Rect) = Rect(box.left + left * box.width, box.top + top * box.height, box.left + right * box.width, box.top + bottom * box.height)
private fun Rect.p(x: Float, y: Float) = Offset(left + x * width, top + y * height)

/** Draws one bone piece of [d] into [r]: as a fossil ([alive] = 0) or as the living animal ([alive] = 1). */
fun DrawScope.piece(d: Dino, b: Bone, r: Rect, alive: Float, t: Float, roar: Float = 0f) {
    val skin = lerp(BoneCol, Color(d.skin), alive)
    val line = lerp(BoneLine, lerp(Color(d.skin), Color.Black, .3f), alive)
    val m = min(r.width, r.height)
    fun bones(from: Offset, to: Offset, n: Int, rad0: Float, rad1: Float) {
        for (k in 0..n) { val f = k / n.toFloat(); val c = from + (to - from) * f; val rr = rad0 + (rad1 - rad0) * f
            drawCircle(BoneCol, rr, c); drawCircle(BoneLine, rr, c, style = Stroke(1.5f)) }
    }
    when (b) {
        Bone.NECK -> {
            val a = if (d == Dino.BRACHIOSAURUS) r.p(.25f, 1f) else r.p(0f, .8f)
            val z = if (d == Dino.BRACHIOSAURUS) r.p(.75f, 0f) else r.p(1f, .2f)
            if (alive < 1f) bones(a, z, 6, m * .14f, m * .1f)
            if (alive > 0f) drawLine(Color(d.skin).copy(alpha = alive), a, z, m * (if (d == Dino.BRACHIOSAURUS) .5f else .62f), StrokeCap.Round)
        }
        Bone.BODY -> {
            if (alive > 0f) {
                drawOval(Color(d.skin).copy(alpha = alive), r.p(0f, .12f), Size(r.width, r.height * .88f))
                drawOval(Color(d.belly).copy(alpha = alive), r.p(.12f, .55f), Size(r.width * .76f, r.height * .42f))
                for (k in 0 until 4) drawCircle(lerp(Color(d.skin), Color.Black, .15f).copy(alpha = alive * .6f), m * .06f, r.p(.25f + k * .17f, .3f + (k % 2) * .08f))
            }
            if (alive < 1f) {
                val a = 1f - alive
                for (k in 0 until 6) { val x = .12f + k * .14f
                    drawArc(BoneCol.copy(alpha = a), 10f, 160f, false, r.p(x - .07f, .2f), Size(r.width * .14f, r.height * .7f), style = Stroke(m * .06f, cap = StrokeCap.Round)) }
                for (k in 0..9) { val c = r.p(.02f + k * .107f, .22f - sin(k / 9f * 3.14f) * .08f); drawCircle(BoneCol.copy(alpha = a), m * .07f, c); drawCircle(BoneLine.copy(alpha = a), m * .07f, c, style = Stroke(1.5f)) }
            }
            when (d) {
                Dino.STEGOSAURUS -> for (k in 0 until 5) { val x = .1f + k * .18f; val hgt = .32f + .1f * sin(k * 1.3f)
                    val col = lerp(BoneCol, Color(0xFFE0603A), alive)
                    drawPath(Path().apply { moveTo(r.p(x - .08f, .2f).x, r.p(x, .2f).y); lineTo(r.p(x, .2f - hgt).x, r.p(x, .2f - hgt).y); lineTo(r.p(x + .08f, .2f).x, r.p(x, .2f).y); close() }, col)
                    drawPath(Path().apply { moveTo(r.p(x - .08f, .2f).x, r.p(x, .2f).y); lineTo(r.p(x, .2f - hgt).x, r.p(x, .2f - hgt).y); lineTo(r.p(x + .08f, .2f).x, r.p(x, .2f).y) }, line, style = Stroke(1.5f)) }
                Dino.ANKYLOSAURUS -> for (k in 0 until 7) drawCircle(lerp(BoneCol, Color(0xFF7A5230), alive), m * .08f, r.p(.08f + k * .14f, .14f))
                Dino.TREX, Dino.PARASAUROLOPHUS -> { // little arms
                    drawLine(skin, r.p(.85f, .55f), r.p(.98f, .72f), m * (.06f + .04f * alive), StrokeCap.Round)
                    drawLine(skin, r.p(.98f, .72f), r.p(1.05f, .68f), m * (.05f + .03f * alive), StrokeCap.Round)
                }
                else -> {}
            }
        }
        Bone.TAIL -> {
            val sw = sin(t * 2f) * .06f * alive
            val root = r.p(1f, .3f); val tip = r.p(0f, .55f + sw)
            if (alive > 0f) drawPath(Path().apply { moveTo(root.x, r.p(1f, .0f).y); quadraticTo(r.p(.5f, .2f + sw).x, r.p(.5f, .2f + sw).y, tip.x, tip.y); quadraticTo(r.p(.5f, .75f + sw).x, r.p(.5f, .75f).y, root.x, r.p(1f, .85f).y); close() }, Color(d.skin).copy(alpha = alive))
            if (alive < 1f) bones(root, tip, 9, m * .14f, m * .05f)
            when (d) {
                Dino.STEGOSAURUS -> for (k in 0 until 2) { val c = r.p(.08f + k * .1f, .5f + sw); drawLine(lerp(BoneCol, Color(0xFFF5F5F5), alive), c, c + Offset(-m * .2f, -m * .35f), m * .06f, StrokeCap.Round); drawLine(lerp(BoneCol, Color(0xFFF5F5F5), alive), c, c + Offset(-m * .25f, m * .25f), m * .06f, StrokeCap.Round) }
                Dino.ANKYLOSAURUS -> { drawOval(lerp(BoneCol, Color(0xFF7A5230), alive), r.p(-.04f, .4f + sw), Size(m * .45f, m * .35f)); drawOval(line, r.p(-.04f, .4f + sw), Size(m * .45f, m * .35f), style = Stroke(1.5f)) }
                else -> {}
            }
        }
        Bone.LEGS -> {
            fun leg(top: Offset, knee: Offset, foot: Offset, wdt: Float) {
                drawLine(skin, top, knee, wdt * (1f + alive * .9f), StrokeCap.Round); drawLine(skin, knee, foot, wdt * (.85f + alive * .8f), StrokeCap.Round)
                drawLine(skin, foot, foot + Offset(m * .2f, 0f), wdt * (.6f + alive * .5f), StrokeCap.Round)
                if (alive < .5f) { drawCircle(BoneLine, wdt * .7f, knee, style = Stroke(1.5f)); drawCircle(BoneLine, wdt * .7f, top, style = Stroke(1.5f)) }
            }
            if (d.biped) {
                leg(r.p(.45f, .02f), r.p(.25f, .5f), r.p(.45f, .95f), m * .12f)
                leg(r.p(.6f, .05f), r.p(.45f, .52f), r.p(.65f, .95f), m * .12f)
            } else {
                leg(r.p(.12f, .0f), r.p(.1f, .5f), r.p(.12f, .95f), m * .1f); leg(r.p(.25f, .0f), r.p(.24f, .5f), r.p(.26f, .95f), m * .1f)
                leg(r.p(.78f, .0f), r.p(.8f, .5f), r.p(.78f, .95f), m * .1f); leg(r.p(.9f, .0f), r.p(.92f, .5f), r.p(.9f, .95f), m * .1f)
            }
        }
        Bone.HEAD -> head(d, r, alive, t, roar)
    }
}

private fun DrawScope.head(d: Dino, r: Rect, alive: Float, t: Float, roar: Float) {
    val skin = lerp(BoneCol, Color(d.skin), alive)
    val line = lerp(BoneLine, lerp(Color(d.skin), Color.Black, .35f), alive)
    val m = min(r.width, r.height)
    fun poly(vararg pts: Float): Path = Path().apply { for (i in pts.indices step 2) { val o = r.p(pts[i], pts[i + 1]); if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) }; close() }
    val eye = when (d) { Dino.TREX -> r.p(.42f, .32f); Dino.TRICERATOPS -> r.p(.62f, .45f); Dino.PARASAUROLOPHUS -> r.p(.6f, .55f); else -> r.p(.55f, .45f) }
    when (d) {
        Dino.TREX -> {
            val jaw = poly(.15f, .55f, .95f, .55f, .9f, .75f, .25f, .8f)
            rotate(roar * 18f, r.p(.18f, .55f)) {
                drawPath(jaw, skin); drawPath(jaw, line, style = Stroke(2f))
                for (k in 0 until 6) { val x = .35f + k * .1f; drawPath(poly(x, .55f, x + .04f, .48f, x + .08f, .55f), Color.White) }
            }
            val top = poly(.0f, .45f, .2f, .12f, .7f, .05f, 1f, .3f, 1f, .55f, .15f, .58f)
            drawPath(top, skin); drawPath(top, line, style = Stroke(2f))
            for (k in 0 until 6) { val x = .35f + k * .1f; drawPath(poly(x, .55f, x + .04f, .63f, x + .08f, .55f), Color.White) }
        }
        Dino.TRICERATOPS -> {
            drawArc(lerp(BoneCol, Color(d.belly), alive), 90f, 180f, true, r.p(.0f, .0f), Size(r.width * .7f, r.height * .95f))
            drawArc(line, 90f, 180f, false, r.p(.0f, .0f), Size(r.width * .7f, r.height * .95f), style = Stroke(2f))
            val face = poly(.3f, .3f, .75f, .3f, 1f, .62f, .85f, .85f, .35f, .85f)
            drawPath(face, skin); drawPath(face, line, style = Stroke(2f))
            val horn = lerp(BoneCol, Color(0xFFFFF8E1), alive)
            for (x in listOf(.5f, .62f)) { drawPath(poly(x, .35f, x + .06f, .35f, x + .3f, -.05f), horn); drawPath(poly(x, .35f, x + .06f, .35f, x + .3f, -.05f), line, style = Stroke(1.5f)) }
            drawPath(poly(.86f, .5f, .93f, .5f, .97f, .3f), horn)
        }
        Dino.PARASAUROLOPHUS -> {
            val crest = Path().apply { moveTo(r.p(.55f, .45f).x, r.p(.55f, .45f).y); quadraticTo(r.p(.3f, .1f).x, r.p(.3f, .1f).y, r.p(0f, .05f).x, r.p(0f, .05f).y) }
            drawPath(crest, skin, style = Stroke(m * .18f, cap = StrokeCap.Round)); drawPath(crest, line, style = Stroke(1.5f))
            rotate(roar * 12f, r.p(.45f, .65f)) { drawOval(skin, r.p(.4f, .62f), Size(r.width * .55f, r.height * .18f)) }
            drawOval(skin, r.p(.4f, .38f), Size(r.width * .6f, r.height * .32f)); drawOval(line, r.p(.4f, .38f), Size(r.width * .6f, r.height * .32f), style = Stroke(2f))
        }
        else -> {
            val tall = if (d == Dino.BRACHIOSAURUS) .2f else 0f
            rotate(roar * 12f, r.p(.3f, .6f)) { drawOval(skin, r.p(.3f, .55f), Size(r.width * .65f, r.height * .25f)) }
            drawOval(skin, r.p(.2f, .3f - tall * .5f), Size(r.width * .78f, r.height * (.4f + tall))); drawOval(line, r.p(.2f, .3f - tall * .5f), Size(r.width * .78f, r.height * (.4f + tall)), style = Stroke(2f))
            if (d == Dino.ANKYLOSAURUS) for (s in listOf(.2f, .3f)) drawPath(poly(s, .4f, s - .15f, .25f, s + .05f, .32f), lerp(BoneCol, Color(0xFF7A5230), alive))
            if (d == Dino.STEGOSAURUS) drawPath(poly(.9f, .5f, 1.02f, .6f, .9f, .66f), line)
        }
    }
    // eye: a hole in the fossil, a bright blinking eye when alive
    if (alive < .5f) drawCircle(Color(0xFF6D5A44), m * .09f, eye)
    else {
        val blink = if ((t * .7f) % 1f < .05f) .2f else 1f
        drawOval(Color.White, eye - Offset(m * .09f, m * .09f * blink), Size(m * .18f, m * .18f * blink))
        drawCircle(Ink, m * .05f * blink, eye + Offset(m * .02f, 0f))
    }
}

/** The whole dinosaur in [box]. [have] says which pieces are in place; ghosts show the empty places. */
fun DrawScope.dino(d: Dino, box: Rect, have: Set<Bone>, alive: Float, t: Float, roar: Float, ghosts: Boolean, breathe: Float = 0f) {
    // draw order: tail, legs, body, neck, head
    for (b in listOf(Bone.TAIL, Bone.LEGS, Bone.BODY, Bone.NECK, Bone.HEAD)) {
        val r = anchor(d, b).of(box)
        if (b in have) {
            val rr = if (b == Bone.BODY && alive > 0f) Rect(r.left, r.top - breathe * r.height * .03f, r.right, r.bottom) else r
            piece(d, b, rr, alive, t, roar)
        } else if (ghosts) {
            drawContext.canvas.saveLayer(androidx.compose.ui.geometry.Rect(Offset.Zero, size), androidx.compose.ui.graphics.Paint().apply { this.alpha = .22f })
            piece(d, b, r, 0f, t); drawContext.canvas.restore()
        }
    }
}

/** The ground the bones are buried in: layered soil with pebbles. */
fun DrawScope.soil(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFC79A63), Color(0xFFA9753F), Color(0xFF8A5A2E))))
    for (k in 0 until 4) drawRect(Color(0x22000000), Offset(0f, size.height * (.22f + k * .22f)), Size(size.width, 3f))
    for (k in 0 until 30) { val x = (k * 73 % 100) / 100f * size.width; val y = (k * 37 % 100) / 100f * size.height
        drawOval(Color(0x33FFFFFF), Offset(x, y), Size(size.width * .03f, size.width * .02f)) }
}
