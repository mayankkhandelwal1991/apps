package com.mayank.animaldoctor

import kotlin.random.Random

enum class Tool(val emoji: String, val word: String) {
    SPONGE("🧽", "sponge"), LOTION("🧴", "cream"), BANDAGE("🩹", "plaster"), THERMOMETER("🌡️", "thermometer"),
    MEDICINE("💊", "medicine"), ICE("🧊", "ice pack"), STETHOSCOPE("🩺", "stethoscope"),
}

enum class Spot { HEAD, MOUTH, CHEST, BELLY, PAW, LEG }

class Step(val tool: Tool, val spot: Spot, val taps: Int = 1)

enum class Problem(val say: String, val steps: List<Step>) {
    MUD("is all muddy", listOf(Step(Tool.SPONGE, Spot.BELLY, 3))),
    BITE("has an itchy bug bite", listOf(Step(Tool.LOTION, Spot.PAW, 2))),
    CUT("has a cut on the leg", listOf(Step(Tool.SPONGE, Spot.LEG), Step(Tool.BANDAGE, Spot.LEG))),
    FEVER("feels hot", listOf(Step(Tool.THERMOMETER, Spot.MOUTH), Step(Tool.MEDICINE, Spot.MOUTH), Step(Tool.ICE, Spot.HEAD))),
    COUGH("has a cough", listOf(Step(Tool.STETHOSCOPE, Spot.CHEST), Step(Tool.MEDICINE, Spot.MOUTH))),
    BUMP("bumped the head", listOf(Step(Tool.ICE, Spot.HEAD), Step(Tool.BANDAGE, Spot.HEAD))),
}

enum class Pick { RIGHT, WRONG, IGNORED }
enum class Apply { SCRUB, STEP_DONE, PROBLEM_DONE, ALL_DONE, NO_TOOL, WRONG_SPOT, IGNORED }

class Level(val n: Int, val animal: Int, val problems: List<Problem>, val guided: Boolean)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    val animals = listOf("Puppy", "Kitten", "Bunny", "Bear", "Piglet", "Lamb")
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 14 else n
        val r = Random(if (n == DAILY) day * 131 + 7 else n * 7_919L)
        val count = when { k <= 8 -> 1; k <= 20 -> 2; else -> 3 }
        val probs = if (k <= 6) listOf(Problem.entries[(k - 1) % Problem.entries.size]) else Problem.entries.shuffled(r).take(count)
        return Level(n, animal = if (n == DAILY) (day % animals.size).toInt() else (k - 1) % animals.size, problems = probs, guided = k <= 10)
    }
}

/** One patient: the problems are treated in order, each one step by step: pick the tool, then use it on the spot. */
class Visit(val level: Level) {
    val steps = level.problems.flatMap { p -> p.steps.map { p to it } }
    var at = 0; private set
    var held: Tool? = null; private set
    var scrubs = 0; private set
    var mistakes = 0; private set
    val done get() = at >= steps.size
    val step get() = steps.getOrNull(at)?.second
    val problem get() = steps.getOrNull(at)?.first
    fun cured(p: Problem) = steps.indexOfLast { it.first == p } < at

    fun pick(t: Tool): Pick {
        if (done) return Pick.IGNORED
        if (t != step!!.tool) { mistakes++; held = null; return Pick.WRONG }
        held = t; return Pick.RIGHT
    }

    fun use(s: Spot): Apply {
        if (done) return Apply.IGNORED
        val st = step!!
        if (held == null) return Apply.NO_TOOL
        if (s != st.spot) return Apply.WRONG_SPOT           // not a mistake: just try another place
        scrubs++
        if (scrubs < st.taps) return Apply.SCRUB
        val p = problem!!; scrubs = 0; held = null; at++
        return when { done -> Apply.ALL_DONE; problem != p -> Apply.PROBLEM_DONE; else -> Apply.STEP_DONE }
    }

    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
