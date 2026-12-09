package com.mayank.animalhomes

import kotlin.random.Random

enum class Home(val title: String, val why: String) {
    OCEAN("ocean", "salty sea water"),
    RAINFOREST("rainforest", "warm, wet trees"),
    DESERT("desert", "hot, dry sand"),
    ICE("polar ice", "ice and snow"),
    SAVANNA("savanna", "wide grassy plains"),
    POND("pond", "fresh water and reeds"),
}

/** Emoji are from Unicode 11 or older so they show on Android 9+. The polar bear is drawn (no old emoji). */
enum class Animal(val title: String, val emoji: String, val home: Home, val fact: String) {
    OCTOPUS("octopus", "🐙", Home.OCEAN, "An octopus has eight arms."),
    DOLPHIN("dolphin", "🐬", Home.OCEAN, "Dolphins breathe air through a hole on top of their head."),
    SHARK("shark", "🦈", Home.OCEAN, "Sharks have many rows of teeth."),
    WHALE("whale", "🐳", Home.OCEAN, "The blue whale is the biggest animal that has ever lived."),
    CRAB("crab", "🦀", Home.OCEAN, "Crabs walk sideways."),
    MONKEY("monkey", "🐒", Home.RAINFOREST, "Monkeys use their long tails to help them climb."),
    GORILLA("gorilla", "🦍", Home.RAINFOREST, "Gorillas are the biggest apes. They eat leaves and fruit."),
    PARROT("parrot", "🦜", Home.RAINFOREST, "Parrots can copy sounds, even words!"),
    TIGER("tiger", "🐅", Home.RAINFOREST, "Every tiger has its very own pattern of stripes."),
    CAMEL("camel", "🐪", Home.DESERT, "Camels store fat in their humps for long trips."),
    SCORPION("scorpion", "🦂", Home.DESERT, "A scorpion has a stinger at the end of its tail."),
    LIZARD("lizard", "🦎", Home.DESERT, "Lizards warm up by lying in the sun."),
    SNAKE("snake", "🐍", Home.DESERT, "Snakes smell with their tongues."),
    PENGUIN("penguin", "🐧", Home.ICE, "Penguins cannot fly, but they swim very fast."),
    POLAR_BEAR("polar bear", "", Home.ICE, "Polar bears have thick fur and fat to keep warm."),
    REINDEER("reindeer", "🦌", Home.ICE, "Reindeer dig in the snow to find food."),
    LION("lion", "🦁", Home.SAVANNA, "Lions live in family groups called prides."),
    GIRAFFE("giraffe", "🦒", Home.SAVANNA, "Giraffes are the tallest animals in the world."),
    ZEBRA("zebra", "🦓", Home.SAVANNA, "No two zebras have the same stripes."),
    ELEPHANT("elephant", "🐘", Home.SAVANNA, "Elephants use their trunks to smell, drink and pick things up."),
    FROG("frog", "🐸", Home.POND, "Frogs start life as tadpoles in the water."),
    DUCK("duck", "🦆", Home.POND, "Ducks have waterproof feathers."),
    SWAN("swan", "🦢", Home.POND, "Swans can sleep floating on the water."),
}

class Level(val n: Int, val homes: List<Home>, val animals: List<Animal>, val names: Boolean)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 613 + 11 else n * 5_261L)
        val homeCount = when { k <= 5 -> 3; k <= 10 -> 4; k <= 15 -> 5; else -> 6 }
        val homes = if (k <= 2) listOf(Home.OCEAN, Home.DESERT, Home.ICE) else Home.entries.shuffled(r).take(homeCount)
        val pool = Animal.entries.filter { it.home in homes }.shuffled(r)
        // every home gets at least one animal before any gets two
        val first = homes.map { h -> pool.first { it.home == h } }
        val rest = pool.filter { it !in first }
        val count = when { k <= 5 -> 4; k <= 15 -> 5; else -> 6 }
        val animals = (first + rest).take(count).shuffled(r)
        return Level(n, homes, animals, names = k <= 10)
    }
}

enum class Drop { RIGHT, WRONG, ALL_DONE, IGNORED }

/** The balloon carries the animals one by one; dropping one over its home delivers it. */
class Trip(val level: Level) {
    var index = 0; private set
    var mistakes = 0; private set
    val delivered = mutableListOf<Animal>()
    val animal get() = level.animals.getOrNull(index)
    val done get() = index >= level.animals.size

    fun drop(h: Home): Drop {
        val a = animal ?: return Drop.IGNORED
        if (h !in level.homes) return Drop.IGNORED
        if (a.home != h) { mistakes++; return Drop.WRONG }
        delivered += a; index++
        return if (done) Drop.ALL_DONE else Drop.RIGHT
    }

    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
