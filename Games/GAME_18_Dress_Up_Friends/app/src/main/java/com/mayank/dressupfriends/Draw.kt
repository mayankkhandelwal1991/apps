package com.mayank.dressupfriends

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
private val furs = listOf(Color(0xFFC98B55), Color(0xFFF4F0F7), Color(0xFFFFB25C), Color(0xFFF7F7F7))

/** All friends share one body, so every item fits every friend. Units: [u] = friend height / 2, centre [c]. */
fun DrawScope.drawFriend(friend: Int, o: Outfit, c: Offset, u: Float, t: Float, joy: Float = 0f) {
    fun p(x: Float, y: Float) = c + Offset(x * u, y * u)
    val fur = furs[friend]; val dark = if (friend == 3) Ink else fur.copy(red = fur.red * .8f, green = fur.green * .75f, blue = fur.blue * .7f)
    val wave = sin(t * 2 * PI).toFloat()
    val armUp = joy * 50f
    // legs and feet
    for (s in listOf(-1f, 1f)) drawRoundRect(if (friend == 3) Ink else fur, p(s * .2f - .09f, .4f), Size(u * .18f, u * .42f), CornerRadius(u * .08f))
    o.item(Cat.BOTTOM)?.let { bottom(it, ::p, u) }
    o.item(Cat.SHOES)?.let { shoes(it, ::p, u) } ?: run { for (s in listOf(-1f, 1f)) drawOval(dark, p(s * .2f - .13f, .78f), Size(u * .26f, u * .14f)) }
    // arms (behind the body), body
    for (s in listOf(-1f, 1f)) rotate(s * (-20f - armUp - joy * wave * 15f), p(s * .3f, -.05f)) {
        drawRoundRect(if (friend == 3) Ink else fur, p(s * .3f - .07f, -.08f), Size(u * .15f, u * .45f), CornerRadius(u * .08f))
        o.item(Cat.TOP)?.let { top -> if (top.look in listOf(0, 1, 6)) drawRoundRect(Color(top.color), p(s * .3f - .08f, -.08f), Size(u * .17f, u * .32f), CornerRadius(u * .08f)) }
    }
    drawOval(fur, p(-.36f, -.2f), Size(u * .72f, u * .7f))
    if (friend != 1) drawOval(Color.White.copy(alpha = .5f), p(-.2f, -.05f), Size(u * .4f, u * .45f))
    o.item(Cat.TOP)?.let { top(it, ::p, u) }
    // head
    val hc = p(0f, -.55f)
    when (friend) {
        0 -> for (s in listOf(-1f, 1f)) { drawCircle(fur, u * .14f, p(s * .26f, -.8f)); drawCircle(dark, u * .07f, p(s * .26f, -.8f)) }
        1 -> for (s in listOf(-1f, 1f)) rotate(s * (10f + wave * 4f), p(s * .12f, -.75f)) { drawOval(fur, p(s * .12f - .08f, -1.15f), Size(u * .16f, u * .45f)); drawOval(Color(0xFFFFB3C7), p(s * .12f - .04f, -1.08f), Size(u * .08f, u * .32f)) }
        2 -> for (s in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(p(s * .32f, -.6f).x, p(s * .32f, -.6f).y); lineTo(p(s * .3f, -.95f).x, p(s * .3f, -.95f).y); lineTo(p(s * .1f, -.8f).x, p(s * .1f, -.8f).y); close() }, fur)
        else -> for (s in listOf(-1f, 1f)) drawCircle(Ink, u * .12f, p(s * .26f, -.8f))
    }
    drawCircle(fur, u * .34f, hc)
    if (friend == 3) for (s in listOf(-1f, 1f)) drawOval(Ink, p(s * .14f - .08f, -.64f), Size(u * .16f, u * .13f))
    val blink = if ((t * 4f) % 1f > .95f) .2f else 1f
    for (s in listOf(-1f, 1f)) { drawOval(if (friend == 3) Color.White else Ink, p(s * .13f - .04f, -.64f + .05f * (1 - blink)), Size(u * .08f, u * .1f * blink)) }
    if (friend == 3) for (s in listOf(-1f, 1f)) drawCircle(Ink, u * .025f, p(s * .13f, -.6f))
    drawOval(if (friend == 2) Color(0xFFFF8FB1) else Ink, p(-.05f, -.53f), Size(u * .1f, u * .07f))
    drawArc(Ink, 15f, 150f, false, p(-.1f, -.55f), Size(u * .2f, u * (.12f + joy * .08f)), style = Stroke(u * .025f, cap = StrokeCap.Round))
    for (s in listOf(-1f, 1f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .35f), u * .06f, p(s * .22f, -.48f))
    o.item(Cat.HAT)?.let { hat(it, ::p, u, t) }
    o.item(Cat.EXTRA)?.let { extra(it, ::p, u, t) }
}

/** One item on its own, centred at [c], for the wardrobe buttons. */
fun DrawScope.drawItem(it: Item, c: Offset, u: Float, t: Float) {
    val (cx, cy) = when (it.cat) {
        Cat.HAT -> 0f to -.95f; Cat.TOP -> 0f to .12f; Cat.BOTTOM -> 0f to .52f; Cat.SHOES -> 0f to .8f
        Cat.EXTRA -> listOf(.05f to -.08f, .55f to -.5f, 0f to -.64f, .53f to -.45f, .5f to .15f, .55f to .6f, .5f to -.1f, 0f to .18f)[it.look]
    }
    val p = { x: Float, y: Float -> c + Offset((x - cx) * u, (y - cy) * u) }
    when (it.cat) { Cat.HAT -> hat(it, p, u, t); Cat.TOP -> top(it, p, u); Cat.BOTTOM -> bottom(it, p, u); Cat.SHOES -> shoes(it, p, u); Cat.EXTRA -> extra(it, p, u, t) }
}

private fun DrawScope.hat(it: Item, p: (Float, Float) -> Offset, u: Float, t: Float) {
    val col = Color(it.color)
    when (it.look) {
        0 -> { drawArc(col, 180f, 180f, true, p(-.34f, -1f), Size(u * .68f, u * .5f)); drawRoundRect(Color.White, p(-.36f, -.8f), Size(u * .72f, u * .1f), CornerRadius(u * .05f)); drawCircle(Color.White, u * .09f, p(0f, -1f)) }
        1 -> { drawOval(col, p(-.6f, -.86f), Size(u * 1.2f, u * .2f)); drawArc(col, 180f, 180f, true, p(-.3f, -1.05f), Size(u * .6f, u * .45f)); drawRect(Color(0xFFFF6FB5), p(-.3f, -.88f), Size(u * .6f, u * .06f)) }
        2 -> { drawArc(col, 180f, 180f, true, p(-.38f, -1.02f), Size(u * .76f, u * .5f)); drawPath(Path().apply { moveTo(p(-.5f, -.78f).x, p(-.5f, -.78f).y); lineTo(p(.5f, -.78f).x, p(.5f, -.78f).y); lineTo(p(.42f, -.7f).x, p(.42f, -.7f).y); lineTo(p(-.42f, -.7f).x, p(-.42f, -.7f).y); close() }, col) }
        3 -> { drawPath(Path().apply { moveTo(p(-.22f, -.8f).x, p(-.22f, -.8f).y); lineTo(p(0f, -1.3f).x, p(0f, -1.3f).y); lineTo(p(.22f, -.8f).x, p(.22f, -.8f).y); close() }, col)
            for (k in 0..2) drawCircle(Color(0xFFFFC233), u * .03f, p(-.08f + k * .08f, -.92f - k * .1f)); drawCircle(Color(0xFFFF4D6D), u * .06f, p(0f, -1.3f)) }
        4 -> { drawPath(Path().apply { moveTo(p(-.36f, -.78f).x, p(-.36f, -.78f).y); quadraticTo(p(0f, -1.2f).x, p(0f, -1.2f).y, p(.5f, -.95f + sin(t * 6f) * .05f).x, p(.5f, -.95f).y); lineTo(p(.36f, -.78f).x, p(.36f, -.78f).y); close() }, col)
            drawCircle(Color.White, u * .07f, p(.5f, -.95f)) }
        5 -> { drawArc(col, 180f, 180f, true, p(-.34f, -1f), Size(u * .68f, u * .45f)); drawOval(col, p(0f, -.82f), Size(u * .5f, u * .1f)); drawCircle(Color.White, u * .04f, p(0f, -.98f)) }
        6 -> { drawPath(Path().apply { val pts = listOf(-.3f to -.78f, -.3f to -1.05f, -.15f to -.92f, 0f to -1.1f, .15f to -.92f, .3f to -1.05f, .3f to -.78f); pts.forEachIndexed { k, (x, y) -> val q = p(x, y); if (k == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) }; close() }, col)
            for (x in listOf(-.3f, 0f, .3f)) drawCircle(Color(0xFFFF4D6D), u * .035f, p(x, if (x == 0f) -1.1f else -1.05f)) }
        else -> { drawArc(Color(0xFF3CB45A), 200f, 140f, false, p(-.36f, -.95f), Size(u * .72f, u * .4f), style = Stroke(u * .05f)); for (k in 0..4) drawCircle(if (k % 2 == 0) col else Color(0xFFFFC233), u * .07f, p(-.28f + k * .14f, -.9f - sin(k * .8f) * .04f)) }
    }
}

private fun DrawScope.top(it: Item, p: (Float, Float) -> Offset, u: Float) {
    val col = Color(it.color)
    when (it.look) {
        0 -> { drawRoundRect(col, p(-.38f, -.22f), Size(u * .76f, u * .66f), CornerRadius(u * .15f)); for (k in 0..2) drawCircle(Color.White, u * .03f, p(0f, -.1f + k * .14f)); drawRect(Color.White, p(-.38f, .32f), Size(u * .76f, u * .07f)) }
        1 -> { drawRoundRect(col, p(-.38f, -.22f), Size(u * .76f, u * .68f), CornerRadius(u * .12f)); drawLine(Color(0xFFE0A800), p(0f, -.2f), p(0f, .44f), u * .02f); drawArc(col, 180f, 180f, true, p(-.25f, -.32f), Size(u * .5f, u * .2f)) }
        2 -> { drawRoundRect(col, p(-.36f, -.2f), Size(u * .72f, u * .55f), CornerRadius(u * .12f)); drawCircle(Color.White, u * .1f, p(0f, .05f)); drawCircle(col, u * .05f, p(0f, .05f)) }
        3 -> { drawRoundRect(col, p(-.36f, -.2f), Size(u * .72f, u * .55f), CornerRadius(u * .12f)); drawRect(Color.White, p(-.36f, -.05f), Size(u * .72f, u * .06f)); drawRect(Color.White, p(-.36f, .08f), Size(u * .72f, u * .06f)) }
        4 -> { drawPath(Path().apply { moveTo(p(-.25f, -.2f).x, p(-.25f, -.2f).y); lineTo(p(.25f, -.2f).x, p(.25f, -.2f).y); lineTo(p(.5f, .5f).x, p(.5f, .5f).y); lineTo(p(-.5f, .5f).x, p(-.5f, .5f).y); close() }, col)
            for (k in 0..5) drawCircle(Color.White.copy(alpha = .7f), u * .025f, p(-.35f + k * .14f, .38f)) }
        5 -> { drawRoundRect(col, p(-.36f, -.2f), Size(u * .72f, u * .6f), CornerRadius(u * .15f)); for ((x, y) in listOf(-.2f to -.05f, .15f to .1f, -.1f to .25f, .22f to -.12f)) drawCircle(Color(0xFFFFE07A), u * .04f, p(x, y)) }
        6 -> { drawRoundRect(col, p(-.38f, -.22f), Size(u * .76f, u * .62f), CornerRadius(u * .15f)); for (k in 0..3) drawLine(Color.White.copy(alpha = .6f), p(-.3f, -.1f + k * .13f), p(.3f, -.1f + k * .13f), u * .025f) }
        else -> { drawRoundRect(col, p(-.36f, -.2f), Size(u * .72f, u * .58f), CornerRadius(u * .12f)); drawRoundRect(Color(0xFFDDD8E8), p(-.36f, -.2f), Size(u * .72f, u * .58f), CornerRadius(u * .12f), style = Stroke(u * .015f))
            drawPath(Path().apply { moveTo(p(0f, -.12f).x, p(0f, -.12f).y); lineTo(p(-.14f, -.2f).x, p(-.14f, -.2f).y); lineTo(p(-.14f, -.04f).x, p(-.14f, -.04f).y); close() }, Color(0xFFE8333F))
            drawPath(Path().apply { moveTo(p(0f, -.12f).x, p(0f, -.12f).y); lineTo(p(.14f, -.2f).x, p(.14f, -.2f).y); lineTo(p(.14f, -.04f).x, p(.14f, -.04f).y); close() }, Color(0xFFE8333F)) }
    }
}

private fun DrawScope.bottom(it: Item, p: (Float, Float) -> Offset, u: Float) {
    val col = Color(it.color)
    when (it.look) {
        0, 2, 4 -> { drawRoundRect(col, p(-.32f, .28f), Size(u * .64f, u * .2f), CornerRadius(u * .06f)); for (s in listOf(-1f, 1f)) drawRoundRect(col, p(s * .2f - .11f, .35f), Size(u * .22f, u * .42f), CornerRadius(u * .06f))
            if (it.look == 4) for (k in 0..3) drawCircle(Color.White.copy(alpha = .7f), u * .025f, p(-.2f + k * .13f, .5f + (k % 2) * .12f)) }
        3 -> drawPath(Path().apply { moveTo(p(-.3f, .28f).x, p(-.3f, .28f).y); lineTo(p(.3f, .28f).x, p(.3f, .28f).y); lineTo(p(.45f, .62f).x, p(.45f, .62f).y); lineTo(p(-.45f, .62f).x, p(-.45f, .62f).y); close() }, col)
        else -> { drawRoundRect(col, p(-.33f, .28f), Size(u * .66f, u * .22f), CornerRadius(u * .06f)); for (s in listOf(-1f, 1f)) drawRoundRect(col, p(s * .2f - .12f, .35f), Size(u * .24f, u * .2f), CornerRadius(u * .06f))
            if (it.look == 5) drawLine(Color.White, p(-.3f, .32f), p(.3f, .32f), u * .03f) }
    }
}

private fun DrawScope.shoes(it: Item, p: (Float, Float) -> Offset, u: Float) {
    val col = Color(it.color)
    for (s in listOf(-1f, 1f)) when (it.look) {
        0, 1 -> { drawRoundRect(col, p(s * .2f - .12f, .6f), Size(u * .24f, u * .26f), CornerRadius(u * .06f)); drawOval(col, p(s * .2f - .15f, .76f), Size(u * .32f, u * .14f)); if (it.look == 0) drawRect(Color.White, p(s * .2f - .12f, .6f), Size(u * .24f, u * .06f)) }
        2 -> { drawOval(col, p(s * .2f - .14f, .82f), Size(u * .3f, u * .08f)); drawLine(col, p(s * .2f, .84f), p(s * .2f - .06f, .74f), u * .03f); drawLine(col, p(s * .2f, .84f), p(s * .2f + .06f, .74f), u * .03f) }
        3 -> { drawOval(col, p(s * .2f - .15f, .74f), Size(u * .32f, u * .16f)); drawOval(Color(0xFFDDD8E8), p(s * .2f - .15f, .74f), Size(u * .32f, u * .16f), style = Stroke(u * .015f)); drawLine(Color(0xFF3D8BFF), p(s * .2f - .1f, .82f), p(s * .2f + .1f, .82f), u * .025f) }
        4 -> { drawOval(col, p(s * .2f - .14f, .76f), Size(u * .3f, u * .14f)); drawCircle(Color.White.copy(alpha = .7f), u * .025f, p(s * .2f - .04f, .79f)) }
        else -> { drawOval(col, p(s * .2f - .16f, .74f), Size(u * .34f, u * .17f)); drawCircle(Color.White, u * .05f, p(s * .2f + .05f, .78f)) }
    }
}

private fun DrawScope.extra(it: Item, p: (Float, Float) -> Offset, u: Float, t: Float) {
    val col = Color(it.color); val wave = sin(t * 2 * PI).toFloat()
    when (it.look) {
        0 -> { drawRoundRect(col, p(-.3f, -.28f), Size(u * .6f, u * .12f), CornerRadius(u * .06f)); drawRoundRect(col, p(.12f, -.22f), Size(u * .12f, u * .38f + wave * u * .02f), CornerRadius(u * .05f))
            for (k in 0..2) drawLine(Color.White, p(-.2f + k * .15f, -.28f), p(-.2f + k * .15f, -.16f), u * .02f) }
        1 -> { drawLine(Ink, p(.55f, -.9f), p(.55f, .1f), u * .03f); drawArc(col, 180f, 180f, true, p(.15f, -1.1f), Size(u * .8f, u * .45f)); drawArc(Ink, 0f, 180f, false, p(.45f, .05f), Size(u * .1f, u * .1f), style = Stroke(u * .03f)) }
        2 -> { for (s in listOf(-1f, 1f)) drawOval(col, p(s * .14f - .1f, -.69f), Size(u * .2f, u * .13f)); drawLine(col, p(-.04f, -.64f), p(.04f, -.64f), u * .025f) }
        3 -> { val b = p(.6f, -1.05f + wave * .04f); drawLine(Ink, b + Offset(0f, u * .2f), p(.45f, .15f), u * .015f); drawOval(col, b - Offset(u * .16f, u * .2f), Size(u * .32f, u * .4f)); drawOval(Color.White.copy(alpha = .5f), b - Offset(u * .09f, u * .14f), Size(u * .07f, u * .12f)) }
        4 -> { val c = p(.5f, .22f); drawCircle(col, u * .14f, c); drawCircle(col, u * .08f, c + Offset(-u * .1f, -u * .14f)); drawCircle(col, u * .08f, c + Offset(u * .1f, -u * .14f)); drawCircle(Ink, u * .02f, c + Offset(-u * .05f, -u * .02f)); drawCircle(Ink, u * .02f, c + Offset(u * .05f, -u * .02f)) }
        5 -> { val c = p(.55f, .7f - kotlin.math.abs(wave) * .25f); drawCircle(col, u * .14f, c); drawArc(Color.White, -60f, 120f, false, c - Offset(u * .14f, u * .14f), Size(u * .28f, u * .28f), style = Stroke(u * .03f)) }
        6 -> { rotate(-20f + wave * 10f, p(.5f, .25f)) { drawLine(Ink, p(.5f, .25f), p(.5f, -.35f), u * .035f); val s = p(.5f, -.42f); val pth = Path()
                for (k in 0 until 10) { val a = -PI / 2 + k * PI / 5; val rr = if (k % 2 == 0) u * .13f else u * .06f; val q = s + Offset((cos(a) * rr).toFloat(), (sin(a) * rr).toFloat()); if (k == 0) pth.moveTo(q.x, q.y) else pth.lineTo(q.x, q.y) }
                pth.close(); drawPath(pth, col) }
            drawCircle(Color.White.copy(alpha = (wave + 1) / 2), u * .025f, p(.62f, -.55f)) }
        else -> for (s in listOf(-1f, 1f)) drawCircle(col, u * .1f, p(s * .42f, .18f))
    }
}

/** Backdrops: a cosy room for the studio and one for each theme, with weather. */
fun DrawScope.drawStage(theme: Theme?, t: Float) {
    val w = size.width; val h = size.height
    fun r(x: Float) = ((sin(x * 12.9898f) * 43758.547f) % 1f + 1f) % 1f
    when (theme) {
        null, Theme.SLEEP -> { drawRect(if (theme == null) Color(0xFFFFEAF2) else Color(0xFF2E2A66)); drawRect(if (theme == null) Color(0xFFE0B98A) else Color(0xFF4A3A7A), Offset(0f, h * .78f), Size(w, h * .22f))
            if (theme == Theme.SLEEP) { drawCircle(Color(0xFFFFE07A), w * .08f, Offset(w * .8f, h * .15f)); for (k in 0..12) drawCircle(Color.White.copy(alpha = .5f + .5f * sin(t * 6.28f + k)), w * .006f, Offset(w * r(k.toFloat()), h * r(k + .5f) * .6f)) }
            else { drawRoundRect(Color(0xFFBFE4FF), Offset(w * .08f, h * .1f), Size(w * .26f, h * .2f), CornerRadius(w * .02f)); drawRoundRect(Color(0xFFFFD27A), Offset(w * .7f, h * .12f), Size(w * .2f, h * .3f), CornerRadius(w * .02f)) } }
        Theme.SNOW -> { drawRect(Brush.verticalGradient(listOf(Color(0xFFB8D8F5), Color(0xFFEAF4FF)))); drawOval(Color.White, Offset(-w * .2f, h * .74f), Size(w * 1.4f, h * .4f))
            for (k in 0..40) drawCircle(Color.White, w * .008f, Offset(w * ((r(k.toFloat()) + sin(t * 6.28f + k) * .02f) % 1f), h * ((r(k + .3f) + t) % 1f))) }
        Theme.BEACH -> { drawRect(Brush.verticalGradient(listOf(Color(0xFF6CCBFF), Color(0xFFCFF0FF)), 0f, h * .55f)); drawRect(Color(0xFF2F9BEA), Offset(0f, h * .52f), Size(w, h * .14f)); drawRect(Color(0xFFF7DFA4), Offset(0f, h * .66f), Size(w, h * .34f))
            drawCircle(Color(0xFFFFD54F), w * .09f, Offset(w * .82f, h * .14f)) }
        Theme.RAIN -> { drawRect(Brush.verticalGradient(listOf(Color(0xFF8E9BB5), Color(0xFFCBD3E1)))); drawRect(Color(0xFF7FB27A), Offset(0f, h * .78f), Size(w, h * .22f)); drawOval(Color(0xFF6FA0D8), Offset(w * .55f, h * .84f), Size(w * .35f, h * .06f))
            for (k in 0..35) { val x = w * r(k.toFloat()); val y = h * ((r(k + .7f) + t * 2f) % 1f); drawLine(Color(0xFF5B8DEF).copy(alpha = .7f), Offset(x, y), Offset(x - w * .01f, y + h * .03f), w * .005f) } }
        Theme.PARTY -> { drawRect(Color(0xFFFFF0D6)); for (k in 0..8) { val x = w * k / 8f; drawPath(Path().apply { moveTo(x, 0f); lineTo(x + w / 16f, h * .08f); lineTo(x + w / 8f, 0f); close() }, listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF))[k % 4]) }
            drawRect(Color(0xFFE0B98A), Offset(0f, h * .78f), Size(w, h * .22f)); for (k in 0..14) drawRect(listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF3D8BFF))[k % 3], Offset(w * r(k.toFloat()), h * ((r(k + .2f) + t * .5f) % .78f)), Size(w * .012f, h * .012f)) }
        Theme.SPORT -> { drawRect(Brush.verticalGradient(listOf(Color(0xFF8FD8FF), Color(0xFFDDF4FF)), 0f, h * .5f)); drawRect(Color(0xFF7ED36B), Offset(0f, h * .5f), Size(w, h * .5f))
            for (k in 0..3) drawLine(Color.White, Offset(0f, h * (.6f + k * .1f)), Offset(w, h * (.6f + k * .1f)), w * .006f) }
    }
}
