package com.mayank.monumentbuilder

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** A point in the monument's box: x 0..1 left to right, y 0..1 top to ground. */
data class P(val x: Float, val y: Float)

class Part(val title: String, val poly: List<P>, val color: Long, val needs: List<Int> = emptyList()) {
    val cx get() = poly.map { it.x }.average().toFloat()
    val cy get() = poly.map { it.y }.average().toFloat()
    val minX get() = poly.minOf { it.x }; val maxX get() = poly.maxOf { it.x }
    val minY get() = poly.minOf { it.y }; val maxY get() = poly.maxOf { it.y }
}

private fun rect(x1: Float, y1: Float, x2: Float, y2: Float) = listOf(P(x1, y1), P(x2, y1), P(x2, y2), P(x1, y2))
private fun onion(cx: Float, base: Float, w: Float, h: Float): List<P> {
    val right = (0..10).map { k -> val u = k / 10f; P(cx + w / 2 * (1 + .3f * sin(PI.toFloat() * u)) * (1 - u).let { if (it < 0f) 0f else it }.let { Math.pow(it.toDouble(), .7).toFloat() }, base - u * h) }
    return right + right.dropLast(1).reversed().map { P(2 * cx - it.x, it.y) }
}
private fun teeth(x1: Float, x2: Float, y: Float, n: Int, hgt: Float): List<P> = buildList {
    val w = (x2 - x1) / (2 * n - 1)
    add(P(x1, y + hgt))
    for (k in 0 until 2 * n - 1) { val x = x1 + k * w; if (k % 2 == 0) { add(P(x, y)); add(P(x + w, y)) } else { add(P(x, y + hgt * .5f)); add(P(x + w, y + hgt * .5f)) } }
    add(P(x2, y + hgt))
}

/** Famous monuments as stacks of parts. [needs] lists the parts that must be built first (they hold it up). */
enum class Monument(val title: String, val country: String, val flag: String, val fact: String, val parts: List<Part>) {
    PYRAMID("Great Pyramid", "Egypt", "🇪🇬", "The Great Pyramid was built from more than two million stone blocks, about 4,500 years ago.", listOf(
        Part("bottom layer", listOf(P(.05f, 1f), P(.95f, 1f), P(.84f, .78f), P(.16f, .78f)), 0xFFE0B55B),
        Part("second layer", listOf(P(.16f, .78f), P(.84f, .78f), P(.73f, .56f), P(.27f, .56f)), 0xFFD9A84E, listOf(0)),
        Part("third layer", listOf(P(.27f, .56f), P(.73f, .56f), P(.62f, .34f), P(.38f, .34f)), 0xFFD09C45, listOf(1)),
        Part("golden top", listOf(P(.38f, .34f), P(.62f, .34f), P(.5f, .1f)), 0xFFFFD54F, listOf(2)),
    )),
    EIFFEL("Eiffel Tower", "France", "🇫🇷", "The Eiffel Tower in Paris is made of iron and gets a fresh coat of paint every seven years.", listOf(
        Part("four legs", listOf(P(.1f, 1f), P(.3f, 1f), P(.42f, .84f), P(.58f, .84f), P(.7f, 1f), P(.9f, 1f), P(.68f, .64f), P(.32f, .64f)), 0xFF8D6E63),
        Part("first floor", rect(.26f, .58f, .74f, .64f), 0xFF6D4C41, listOf(0)),
        Part("middle tower", listOf(P(.34f, .58f), P(.66f, .58f), P(.57f, .36f), P(.43f, .36f)), 0xFF8D6E63, listOf(1)),
        Part("second floor", rect(.39f, .32f, .61f, .36f), 0xFF6D4C41, listOf(2)),
        Part("tall spire", listOf(P(.43f, .32f), P(.57f, .32f), P(.5f, .04f)), 0xFFA1887F, listOf(3)),
    )),
    TAJ("Taj Mahal", "India", "🇮🇳", "The Taj Mahal in Agra was built by Emperor Shah Jahan, of white marble that glows pink at sunrise.", listOf(
        Part("marble base", rect(.04f, .9f, .96f, 1f), 0xFFE0E0E0),
        Part("main hall", rect(.26f, .56f, .74f, .9f), 0xFFFAFAFA, listOf(0)),
        Part("left tower", rect(.07f, .34f, .13f, .9f), 0xFFF5F5F5, listOf(0)),
        Part("right tower", rect(.87f, .34f, .93f, .9f), 0xFFF5F5F5, listOf(0)),
        Part("great dome", onion(.5f, .56f, .34f, .3f), 0xFFFFFFFF, listOf(1)),
        Part("left little dome", onion(.32f, .56f, .1f, .1f), 0xFFEEEEEE, listOf(1)),
        Part("right little dome", onion(.68f, .56f, .1f, .1f), 0xFFEEEEEE, listOf(1)),
        Part("golden top", listOf(P(.485f, .27f), P(.515f, .27f), P(.5f, .16f)), 0xFFFFD54F, listOf(4)),
    )),
    PISA("Leaning Tower of Pisa", "Italy", "🇮🇹", "The Tower of Pisa began to lean while it was being built, because the ground under it is soft.", List(6) { i ->
        val y2 = 1f - i * .13f; val y1 = y2 - .13f; val w = if (i == 5) .26f else .36f; val c = .42f + i * .028f
        Part(listOf("ground floor", "second floor", "third floor", "fourth floor", "fifth floor", "bell tower")[i],
            listOf(P(c - w / 2, y2), P(c + w / 2, y2), P(c + w / 2 + .028f, y1), P(c - w / 2 + .028f, y1)), if (i % 2 == 0) 0xFFFFF8E1 else 0xFFF5ECD7, if (i == 0) emptyList() else listOf(i - 1))
    }),
    BIG_BEN("Big Ben", "United Kingdom", "🇬🇧", "Big Ben is really the name of the giant bell inside the clock tower in London.", listOf(
        Part("tower", rect(.36f, .56f, .64f, 1f), 0xFFD7B47A),
        Part("clock", rect(.33f, .38f, .67f, .56f), 0xFFC9A465, listOf(0)),
        Part("bell room", rect(.37f, .27f, .63f, .38f), 0xFFD7B47A, listOf(1)),
        Part("pointed roof", listOf(P(.36f, .27f), P(.64f, .27f), P(.5f, .03f)), 0xFF5D6B7A, listOf(2)),
    )),
    GREAT_WALL("Great Wall", "China", "🇨🇳", "The Great Wall of China winds over mountains for thousands of kilometres.", listOf(
        Part("left wall", listOf(P(0f, 1f), P(.37f, 1f), P(.37f, .66f), P(0f, .74f)), 0xFFA1887F),
        Part("right wall", listOf(P(.63f, 1f), P(1f, 1f), P(1f, .72f), P(.63f, .66f)), 0xFFA1887F),
        Part("watchtower", rect(.35f, .44f, .65f, 1f), 0xFF8D6E63),
        Part("tower roof", listOf(P(.3f, .44f), P(.7f, .44f), P(.6f, .3f), P(.4f, .3f)), 0xFFC62828, listOf(2)),
        Part("left battlements", teeth(0f, .37f, .56f, 4, .1f).map { P(it.x, it.y + .08f * (1 - it.x / .37f)) }, 0xFF8D6E63, listOf(0)),
        Part("right battlements", teeth(.63f, 1f, .56f, 4, .1f).map { P(it.x, it.y + .06f * ((it.x - .63f) / .37f)) }, 0xFF8D6E63, listOf(1)),
    )),
    OPERA("Sydney Opera House", "Australia", "🇦🇺", "The roof of the Sydney Opera House looks like white sails on the harbour.", listOf(
        Part("platform", rect(0f, .82f, 1f, 1f), 0xFFBCAAA4),
        Part("big sail", listOf(P(.36f, .82f), P(.7f, .82f), P(.62f, .5f), P(.5f, .3f), P(.44f, .26f)), 0xFFFFFFFF, listOf(0)),
        Part("middle sail", listOf(P(.12f, .82f), P(.42f, .82f), P(.36f, .56f), P(.24f, .4f), P(.18f, .38f)), 0xFFF5F5F5, listOf(0)),
        Part("small sail", listOf(P(.66f, .82f), P(.94f, .82f), P(.88f, .6f), P(.78f, .48f), P(.72f, .46f)), 0xFFEEEEEE, listOf(0)),
    )),
    GATEWAY("Gateway of India", "India", "🇮🇳", "The Gateway of India in Mumbai stands right by the sea, facing the harbour.", listOf(
        Part("steps", rect(.06f, .92f, .94f, 1f), 0xFFE6C89C),
        Part("left side", rect(.1f, .42f, .36f, .92f), 0xFFD9B382, listOf(0)),
        Part("right side", rect(.64f, .42f, .9f, .92f), 0xFFD9B382, listOf(0)),
        Part("arch top", listOf(P(.36f, .42f), P(.64f, .42f), P(.64f, .62f), P(.58f, .56f), P(.5f, .53f), P(.42f, .56f), P(.36f, .62f)), 0xFFCFA870, listOf(1, 2)),
        Part("roof band", rect(.07f, .34f, .93f, .42f), 0xFFC49A60, listOf(1, 2, 3)),
        Part("left little tower", onion(.17f, .34f, .1f, .12f), 0xFFE6C89C, listOf(4)),
        Part("right little tower", onion(.83f, .34f, .1f, .12f), 0xFFE6C89C, listOf(4)),
    ));
}

class Level(val n: Int, val monument: Monument, val numbers: Boolean, val quiz: Boolean, val decoy: Part?, val tray: List<Int>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val DECOY = -1
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 389 + 5 else n * 6_007L)
        val m = Monument.entries[(k - 1) % Monument.entries.size]
        val decoy = if (k > 20) Monument.entries.filter { it != m }.random(r).parts.drop(1).random(r) else null
        val tray = (m.parts.indices.toList() + if (decoy != null) listOf(DECOY) else emptyList()).shuffled(r)
        return Level(n, m, numbers = k <= 8, quiz = k > 10, decoy = decoy, tray = tray)
    }
}

enum class Put { RIGHT, NEEDS_SUPPORT, WRONG_SPOT, DECOY, DONE, IGNORED }

class Build(val level: Level) {
    val m = level.monument
    val placed = mutableSetOf<Int>()
    var decoyGone = false; private set
    var mistakes = 0; private set
    var quizDone = !level.quiz
    val built get() = placed.size == m.parts.size
    val done get() = built && quizDone
    val tray get() = level.tray.filter { (it == Levels.DECOY && !decoyGone) || (it >= 0 && it !in placed) }

    fun canPlace(i: Int) = m.parts[i].needs.all { it in placed }

    /** Puts tray piece [piece] (a part index or DECOY) into slot [slot]. */
    fun put(piece: Int, slot: Int): Put {
        if (built || slot !in m.parts.indices || slot in placed) return Put.IGNORED
        if (piece == Levels.DECOY) { if (decoyGone) return Put.IGNORED; decoyGone = true; mistakes++; return Put.DECOY }
        if (piece in placed) return Put.IGNORED
        if (piece != slot) { mistakes++; return Put.WRONG_SPOT }
        if (!canPlace(piece)) { mistakes++; return Put.NEEDS_SUPPORT }
        placed += piece
        return if (built) Put.DONE else Put.RIGHT
    }

    /** The country quiz: three countries, one right. */
    fun choices(seed: Long): List<String> {
        val r = Random(seed)
        val others = Monument.entries.map { it.country }.distinct().filter { it != m.country }.shuffled(r).take(2)
        return (others + m.country).shuffled(r)
    }
    fun answer(country: String): Boolean { if (country == m.country) { quizDone = true; return true }; mistakes++; return false }

    /** A building order that always works: parts whose needs are met, in index order. */
    fun nextBuildable(): Int? = m.parts.indices.firstOrNull { it !in placed && canPlace(it) }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }
}

val flags by lazy { Monument.entries.associate { it.country to it.flag } }
