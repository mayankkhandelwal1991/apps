package com.mayank.humanbodylab

import kotlin.random.Random

enum class View { ORGANS, BONES }

/** An ellipse in body coordinates: x in 0..1 of the body width, y in 0..1 of the body height. */
class Spot(val x: Float, val y: Float, val rx: Float, val ry: Float) {
    fun has(px: Float, py: Float): Boolean { val dx = (px - x) / rx; val dy = (py - y) / ry; return dx * dx + dy * dy <= 1f }
}

/** Things to find inside the body. Spots are checked smallest first so the heart wins over the lungs around it. */
enum class Part(val title: String, val view: View, val spots: List<Spot>, val clue: String, val fact: String) {
    BRAIN("brain", View.ORGANS, listOf(Spot(.5f, .095f, .16f, .055f)), "Find what helps you think.", "Your brain helps you think, learn and remember. It tells your body what to do."),
    HEART("heart", View.ORGANS, listOf(Spot(.53f, .345f, .07f, .03f)), "Find what pumps your blood.", "Your heart is a strong muscle. It pumps blood all around your body."),
    LUNGS("lungs", View.ORGANS, listOf(Spot(.38f, .315f, .1f, .065f), Spot(.64f, .305f, .09f, .05f)), "Find what helps you breathe.", "Your lungs fill up with air when you breathe in."),
    LIVER("liver", View.ORGANS, listOf(Spot(.4f, .415f, .11f, .028f)), "Find what cleans your blood.", "Your liver cleans your blood and helps your body use food."),
    STOMACH("stomach", View.ORGANS, listOf(Spot(.62f, .425f, .08f, .03f)), "Find where food gets mixed.", "Your stomach squishes and mixes your food into a soft mush."),
    INTESTINES("intestines", View.ORGANS, listOf(Spot(.5f, .5f, .17f, .04f)), "Find the long food tubes.", "Your intestines are long, curly tubes. They take the goodness out of food."),
    SKULL("skull", View.BONES, listOf(Spot(.5f, .1f, .2f, .085f)), "Find the helmet bone for your brain.", "Your skull is a hard helmet that keeps your brain safe."),
    RIBS("ribs", View.BONES, listOf(Spot(.5f, .33f, .2f, .07f)), "Find the bones that guard your heart.", "Your ribs make a cage that keeps your heart and lungs safe."),
    SPINE("spine", View.BONES, listOf(Spot(.5f, .475f, .045f, .065f)), "Find your backbone.", "Your spine is your backbone. It is made of many small bones."),
    PELVIS("hip bones", View.BONES, listOf(Spot(.5f, .575f, .17f, .03f)), "Find the bones that join your legs.", "Your hip bones hold up your body and join your legs to it."),
    ARM("arm bones", View.BONES, listOf(Spot(.19f, .4f, .07f, .12f), Spot(.81f, .4f, .07f, .12f)), "Find the bones you hug with.", "Your arm has three long bones. They help you lift, throw and hug."),
    LEG("thigh bone", View.BONES, listOf(Spot(.39f, .7f, .07f, .1f), Spot(.61f, .7f, .07f, .1f)), "Find the longest bone in your body.", "Your thigh bone is the longest bone in your body.");

    fun has(px: Float, py: Float) = spots.any { it.has(px, py) }
    val centre get() = spots.first().let { it.x to it.y }
    val area get() = spots.sumOf { (it.rx * it.ry).toDouble() }
}

object Body {
    /** The part under a body point in [view], or null. */
    fun partAt(view: View, x: Float, y: Float): Part? = Part.entries.filter { it.view == view }.sortedBy { it.area }.firstOrNull { it.has(x, y) }
}

class Level(val n: Int, val targets: List<Part>, val clueByUse: Boolean, val lens: Float, val kid: Int)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 4
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 409 + 7 else n * 4_027L)
        val organs = Part.entries.filter { it.view == View.ORGANS }; val bones = Part.entries.filter { it.view == View.BONES }
        val pool = when { k <= 5 -> organs.take(3) + bones.take(2); k <= 10 -> organs + bones.take(3); else -> Part.entries }
        return Level(n, pool.shuffled(r).take(ROUNDS), clueByUse = k > 10, lens = when { k <= 10 -> .3f; k <= 20 -> .25f; else -> .21f }, kid = r.nextInt(4))
    }
}

/** Find each target by moving the X-ray lens over it. Hints show where to look; they cost stars. */
class Scan(val level: Level) {
    var round = 0; private set
    var hints = 0; private set
    val target get() = level.targets[round.coerceAtMost(level.targets.size - 1)]
    val view get() = target.view
    val done get() = round >= level.targets.size

    /** Is the lens at body point (x, y) on the target? Advances to the next round if so. */
    fun look(x: Float, y: Float): Boolean {
        if (done || Body.partAt(view, x, y) != target) return false
        round++; return true
    }

    fun hint() { if (!done) hints++ }
    val stars get() = when { hints == 0 -> 3; hints == 1 -> 2; else -> 1 }
}
