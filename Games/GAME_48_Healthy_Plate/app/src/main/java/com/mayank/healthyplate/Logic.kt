package com.mayank.healthyplate

import kotlin.random.Random

enum class Group(val title: String, val why: String) {
    VEG("Vegetables", "Vegetables give you vitamins to stay well."),
    FRUIT("Fruit", "Fruit gives you vitamins and natural sweetness."),
    GRAIN("Grains", "Grains give you energy to run and play."),
    PROTEIN("Protein", "Protein helps your muscles grow strong."),
    DAIRY("Dairy", "Dairy has calcium for strong bones and teeth."),
    TREAT("Treats", "Treats are for sometimes, not every day."),
}

/** Foods. Emoji are Unicode 11 or older. */
enum class Food(val title: String, val emoji: String, val group: Group) {
    BROCCOLI("broccoli", "🥦", Group.VEG), CARROT("carrot", "🥕", Group.VEG), CORN("corn", "🌽", Group.VEG), CUCUMBER("cucumber", "🥒", Group.VEG),
    TOMATO("tomato", "🍅", Group.VEG), LETTUCE("lettuce", "🥬", Group.VEG), POTATO("potato", "🥔", Group.VEG),
    APPLE("apple", "🍎", Group.FRUIT), BANANA("banana", "🍌", Group.FRUIT), GRAPES("grapes", "🍇", Group.FRUIT), STRAWBERRY("strawberry", "🍓", Group.FRUIT),
    ORANGE("orange", "🍊", Group.FRUIT), PEAR("pear", "🍐", Group.FRUIT), MELON("watermelon", "🍉", Group.FRUIT),
    BREAD("bread", "🍞", Group.GRAIN), RICE("rice", "🍚", Group.GRAIN), PASTA("pasta", "🍝", Group.GRAIN), CEREAL("cereal", "🥣", Group.GRAIN), BAGUETTE("baguette", "🥖", Group.GRAIN),
    CHICKEN("chicken", "🍗", Group.PROTEIN), EGG("egg", "🥚", Group.PROTEIN), FISH("fish", "🐟", Group.PROTEIN), NUTS("peanuts", "🥜", Group.PROTEIN), BEANS("beans", "🥫", Group.PROTEIN),
    MILK("milk", "🥛", Group.DAIRY), CHEESE("cheese", "🧀", Group.DAIRY),
    DONUT("donut", "🍩", Group.TREAT), CANDY("sweets", "🍬", Group.TREAT), LOLLY("lollipop", "🍭", Group.TREAT), CAKE("cake", "🍰", Group.TREAT),
    CHOC("chocolate", "🍫", Group.TREAT), SODA("fizzy drink", "🥤", Group.TREAT), FRIES("chips", "🍟", Group.TREAT),
}

sealed class Round {
    /** Fill the plate: [need] says how many of each group. [shelf] holds the food to choose from. */
    class Plate(val need: Map<Group, Int>, val shelf: List<Food>) : Round()
    /** Which is the better everyday snack? */
    class Snack(val a: Food, val b: Food) : Round() { val answer get() = if (a.group == Group.TREAT) b else a }
}

class Level(val n: Int, val rounds: List<Round>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 4
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 389 + 17 else n * 5_903L)
        fun pickOf(g: Group) = Food.entries.filter { it.group == g }.random(r)
        val rounds = List(ROUNDS) { i ->
            if (k > 3 && i == 2) {
                val good = Food.entries.filter { it.group != Group.TREAT }.random(r); val bad = pickOf(Group.TREAT)
                if (r.nextBoolean()) Round.Snack(good, bad) else Round.Snack(bad, good)
            } else {
                val need = when {
                    k <= 4 -> mapOf(Group.VEG to 2, Group.FRUIT to 1)
                    k <= 10 -> mapOf(Group.VEG to 2, Group.FRUIT to 1, Group.GRAIN to 1)
                    k <= 18 -> mapOf(Group.VEG to 2, Group.FRUIT to 1, Group.GRAIN to 1, Group.PROTEIN to 1)
                    else -> mapOf(Group.VEG to 2, Group.FRUIT to 1, Group.GRAIN to 1, Group.PROTEIN to 1, Group.DAIRY to 1)
                }
                val shelf = mutableListOf<Food>()
                for ((g, c) in need) { val opts = Food.entries.filter { it.group == g }.shuffled(r); shelf += opts.take(c + 1) }
                val treats = 1 + minOf(3, k / 8)
                shelf += Food.entries.filter { it.group == Group.TREAT }.shuffled(r).take(minOf(treats, 12 - shelf.size))
                Round.Plate(need, shelf.shuffled(r))
            }
        }
        return Level(n, rounds)
    }
}

enum class Add { ADDED, PLATE_DONE, FULL, TREAT, RIGHT, WRONG, IGNORED }

class Kitchen(val level: Level) {
    var round = 0; private set
    var mistakes = 0; private set
    val plate = mutableListOf<Food>()
    val current get() = level.rounds.getOrNull(round)
    val done get() = round >= level.rounds.size
    fun have(g: Group) = plate.count { it.group == g }

    fun add(f: Food): Add {
        val r = current as? Round.Plate ?: return Add.IGNORED
        if (f !in r.shelf) return Add.IGNORED
        if (f.group == Group.TREAT) { mistakes++; return Add.TREAT }
        if (have(f.group) >= (r.need[f.group] ?: 0)) { mistakes++; return Add.FULL }
        plate += f
        return if (r.need.all { (g, c) -> have(g) >= c }) { next(); Add.PLATE_DONE } else Add.ADDED
    }

    fun pick(f: Food): Add {
        val r = current as? Round.Snack ?: return Add.IGNORED
        if (f != r.a && f != r.b) return Add.IGNORED
        if (f != r.answer) { mistakes++; return Add.WRONG }
        next(); return Add.RIGHT
    }

    private fun next() { round++; plate.clear() }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }
}
