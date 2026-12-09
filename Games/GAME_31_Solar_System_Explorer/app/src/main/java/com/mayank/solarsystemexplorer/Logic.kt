package com.mayank.solarsystemexplorer

import kotlin.random.Random

/** The eight planets, in order from the Sun. [size] is the drawn radius in dp (not to scale: Jupiter would not fit). */
enum class Planet(val title: String, val color: Long, val size: Float, val fact: String) {
    MERCURY("Mercury", 0xFFB0A49A, 4.5f, "Mercury is the closest planet to the Sun, and the smallest."),
    VENUS("Venus", 0xFFF2C46D, 6.5f, "Venus is the hottest planet. Thick clouds trap the heat."),
    EARTH("Earth", 0xFF3D8BFF, 7f, "Earth is our home. It has water, air and life."),
    MARS("Mars", 0xFFE0603A, 5.5f, "Mars is the red planet. Its dust is rusty, like old iron."),
    JUPITER("Jupiter", 0xFFD9A066, 12f, "Jupiter is the biggest planet. Its red spot is a giant storm."),
    SATURN("Saturn", 0xFFEBCB82, 10f, "Saturn has bright rings made of ice and rock."),
    URANUS("Uranus", 0xFF8FE3E8, 8f, "Uranus spins on its side, like a rolling ball."),
    NEPTUNE("Neptune", 0xFF3F5FD9, 8f, "Neptune is the farthest planet. It has the strongest winds.");

    /** Orbit number, 0 = closest to the Sun. */
    val orbit get() = ordinal
}

class Question(val text: String, val answer: Planet, val choices: List<Planet>)

object Questions {
    private val bank = listOf(
        "Which planet do we live on?" to Planet.EARTH,
        "Which planet is closest to the Sun?" to Planet.MERCURY,
        "Which is the biggest planet?" to Planet.JUPITER,
        "Which planet has bright rings?" to Planet.SATURN,
        "Which is the red planet?" to Planet.MARS,
        "Which is the hottest planet?" to Planet.VENUS,
        "Which planet is farthest from the Sun?" to Planet.NEPTUNE,
        "Which planet spins on its side?" to Planet.URANUS,
        "Which is the smallest planet?" to Planet.MERCURY,
        "Which planet has a giant red storm?" to Planet.JUPITER,
        "Which planet comes after Earth?" to Planet.MARS,
        "Which planet comes before Earth?" to Planet.VENUS,
    )
    fun pick(r: Random, count: Int): List<Question> =
        bank.shuffled(r).distinctBy { it.second }.take(count).map { (q, a) ->
            Question(q, a, (Planet.entries.filter { it != a }.shuffled(r).take(2) + a).shuffled(r))
        }
}

class Level(
    val n: Int,
    val toPlace: List<Planet>,        // in the tray, in a mixed order
    val shown: Set<Planet>,           // already circling, as a guide
    val ghosts: Boolean,              // faint outline of the right planet on each empty orbit
    val numbers: Boolean,             // orbit numbers 1-8
    val questions: List<Question>,
)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 977 + 5 else n * 7_919L)
        val count = when { k <= 5 -> 3; k <= 10 -> 4; k <= 20 -> 6; else -> 8 }
        val pool = when { k <= 3 -> Planet.entries.take(5); else -> Planet.entries }
        val place = pool.shuffled(r).take(count)
        val shown = if (k <= 20) Planet.entries.filter { it !in place }.toSet() else emptySet()
        val qs = when { k <= 5 -> 0; k <= 15 -> 2; else -> 3 }
        return Level(n, place.shuffled(r), shown, ghosts = k <= 5, numbers = k <= 15, questions = Questions.pick(r, qs))
    }
}

enum class Phase { PLACE, QUIZ, DONE }
enum class Result { RIGHT, WRONG, PHASE_DONE, ALL_DONE, IGNORED }

/** One mission: put each tray planet on its orbit, then answer the questions. Wrong tries count as mistakes. */
class Mission(val level: Level) {
    val placed = mutableSetOf<Planet>().apply { addAll(level.shown) }
    var question = 0; private set
    var mistakes = 0; private set
    val phase get() = when {
        level.toPlace.any { it !in placed } -> Phase.PLACE
        question < level.questions.size -> Phase.QUIZ
        else -> Phase.DONE
    }
    val tray get() = level.toPlace.filter { it !in placed }
    val current get() = level.questions.getOrNull(question)

    fun place(p: Planet, orbit: Int): Result {
        if (phase != Phase.PLACE || p !in level.toPlace || p in placed) return Result.IGNORED
        if (orbit != p.orbit) { mistakes++; return Result.WRONG }
        placed += p
        return when (phase) { Phase.PLACE -> Result.RIGHT; Phase.QUIZ -> Result.PHASE_DONE; Phase.DONE -> Result.ALL_DONE }
    }

    fun answer(p: Planet): Result {
        val q = current
        if (phase != Phase.QUIZ || q == null || p !in q.choices) return Result.IGNORED
        if (p != q.answer) { mistakes++; return Result.WRONG }
        question++
        return if (phase == Phase.DONE) Result.ALL_DONE else Result.RIGHT
    }

    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
