package com.mayank.watercycle

import kotlin.random.Random

enum class Stage(val title: String, val tell: String, val ask: String) {
    EVAPORATION("Evaporation", "The Sun warms the sea. Water turns into invisible vapour and rises up.", "Water is warmed by the Sun, turns into vapour and rises. What is that called?"),
    CONDENSATION("Condensation", "High up it is cold. The vapour cools into tiny drops that make clouds.", "Vapour cools down high in the sky and makes clouds. What is that called?"),
    PRECIPITATION("Precipitation", "The drops join up and get heavy. They fall as rain, or snow when it is cold.", "Water falls from the clouds as rain or snow. What is that called?"),
    MELTING("Melting", "The Sun melts the snow on the mountain into water.", ""),
    COLLECTION("Collection", "The water runs down rivers into lakes and back to the sea.", "Rain water runs into rivers, lakes and the sea. What is that called?"),
}

/** What the child does: tap the Sun, blow the wind, tap the cloud. */
enum class Action { SUN, WIND, CLOUD }

enum class Goal(val title: String, val story: String) {
    LAKE("Duck lake", "The ducks' lake is dry. Help the water cycle fill it up!"),
    FARM("Thirsty farm", "The farmer's plants are thirsty. Bring the rain!"),
    WELL("Village well", "The village well is low. Fill it with fresh water!"),
    FOREST("Dry forest", "The forest needs a drink. Make it rain!"),
}

class Level(val n: Int, val goal: Goal, val cycles: Int, val snow: Boolean, val quiz: Boolean, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val STEPS = 4
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val cycles = when { k <= 5 -> 1; k <= 15 -> 2; else -> 3 }
        return Level(n, Goal.entries[(k - 1) % Goal.entries.size], cycles, snow = k > 8 && k % 3 == 0, quiz = k > 10,
            seed = if (n == DAILY) day * 457 + 3 else n * 1_217L)
    }
}

class Question(val stage: Stage, val choices: List<Stage>)

enum class Act { STEP, STAGE_DONE, CYCLE_DONE, WRONG, IGNORED }

/** One cycle: evaporate (Sun), condense (wind), precipitate (cloud), [melt (Sun) when snowy], collect (automatic). */
class Cycle(val level: Level) {
    private val r = Random(level.seed)
    var stage = Stage.EVAPORATION; private set
    var progress = 0; private set              // steps done in this stage
    var cycles = 0; private set
    var mistakes = 0; private set
    var question: Question? = null; private set
    val done get() = cycles >= level.cycles && question == null
    /** Snow falls on the mountain in a snowy level's last cycle (and every cycle after the first). */
    val snowing get() = level.snow && cycles % 2 == 0

    fun wants(): Action? = when (stage) {
        Stage.EVAPORATION, Stage.MELTING -> Action.SUN
        Stage.CONDENSATION -> Action.WIND
        Stage.PRECIPITATION -> Action.CLOUD
        Stage.COLLECTION -> null
    }

    fun act(a: Action): Act {
        if (done || question != null || stage == Stage.COLLECTION) return Act.IGNORED
        if (a != wants()) { mistakes++; return Act.WRONG }
        progress++
        if (progress < Levels.STEPS) return Act.STEP
        progress = 0
        stage = when (stage) {
            Stage.EVAPORATION -> Stage.CONDENSATION
            Stage.CONDENSATION -> Stage.PRECIPITATION
            Stage.PRECIPITATION -> if (snowing) Stage.MELTING else Stage.COLLECTION
            else -> Stage.COLLECTION
        }
        return Act.STAGE_DONE
    }

    /** Called when the collection animation has finished. */
    fun collected(): Act {
        if (stage != Stage.COLLECTION) return Act.IGNORED
        cycles++; stage = Stage.EVAPORATION; progress = 0
        if (level.quiz) {
            val s = listOf(Stage.EVAPORATION, Stage.CONDENSATION, Stage.PRECIPITATION, Stage.COLLECTION)
            question = Question(s[(cycles - 1 + r.nextInt(4)) % 4], s.shuffled(r))
        }
        return Act.CYCLE_DONE
    }

    fun answer(s: Stage): Boolean? {
        val q = question ?: return null
        if (s != q.stage) { mistakes++; return false }
        question = null; return true
    }

    val stars get() = when { mistakes <= 1 -> 3; mistakes <= 4 -> 2; else -> 1 }
}
