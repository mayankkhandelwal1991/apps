package com.mayank.foodchain

import kotlin.random.Random

enum class Role(val title: String) { SUN("Energy"), PRODUCER("Producer"), CONSUMER("Consumer"), TOP("Top predator") }

/** Living things (and the Sun). Emoji are Unicode 11 or older. */
enum class Being(val title: String, val emoji: String, val eats: String) {
    SUN("Sun", "☀️", "Gives light to plants."),
    WHEAT("wheat", "🌾", "Makes its own food from sunlight."),
    CARROT("carrot plant", "🥕", "Makes its own food from sunlight."),
    SEAWEED("seaweed", "🌿", "Makes its own food from sunlight, under the sea."),
    WATER_PLANT("pond plant", "🌱", "Makes its own food from sunlight."),
    LEAF("leafy plant", "🍃", "Makes its own food from sunlight."),
    SUNFLOWER("sunflower", "🌻", "Makes its own food and sweet nectar."),
    TREE("acacia tree", "🌳", "Makes its own food from sunlight."),
    MOUSE("mouse", "🐭", "Eats seeds and grain."),
    RABBIT("rabbit", "🐇", "Eats carrots, leaves and grass."),
    SHRIMP("shrimp", "🦐", "Eats tiny bits of seaweed."),
    CRICKET("cricket", "🦗", "Eats plants."),
    SNAIL("snail", "🐌", "Eats leaves."),
    BEE("bee", "🐝", "Drinks nectar from flowers."),
    GIRAFFE("giraffe", "🦒", "Eats leaves from tall trees."),
    FISH("fish", "🐟", "Eats shrimp."),
    FROG("frog", "🐸", "Catches insects with its sticky tongue."),
    HEDGEHOG("hedgehog", "🦔", "Eats snails, slugs and bugs."),
    BIRD("bird", "🐦", "Catches insects."),
    SNAKE("snake", "🐍", "Eats frogs and mice."),
    OWL("owl", "🦉", "Hunts mice at night."),
    FOX("fox", "🦊", "Hunts rabbits."),
    SHARK("shark", "🦈", "Hunts fish."),
    EAGLE("eagle", "🦅", "Hunts snakes and other animals."),
    LION("lion", "🦁", "Hunts big animals like giraffes."),
}

enum class Habitat(val title: String, val chain: List<Being>, val fact: String) {
    FIELD("Wheat field", listOf(Being.SUN, Being.WHEAT, Being.MOUSE, Being.OWL), "Owls help farmers by eating mice that eat the grain."),
    MEADOW("Meadow", listOf(Being.SUN, Being.CARROT, Being.RABBIT, Being.FOX), "Plants are called producers because they make food from sunlight."),
    GARDEN("Garden", listOf(Being.SUN, Being.LEAF, Being.SNAIL, Being.HEDGEHOG), "Hedgehogs are a gardener's friend: they eat the snails that eat the plants."),
    FLOWERS("Flower bed", listOf(Being.SUN, Being.SUNFLOWER, Being.BEE, Being.BIRD), "Animals that eat other animals are called predators."),
    SAVANNA("Savanna", listOf(Being.SUN, Being.TREE, Being.GIRAFFE, Being.LION), "Every food chain starts with the Sun's energy."),
    OCEAN("Ocean", listOf(Being.SUN, Being.SEAWEED, Being.SHRIMP, Being.FISH, Being.SHARK), "Sea food chains start with tiny plants and seaweed."),
    POND("Pond", listOf(Being.SUN, Being.WATER_PLANT, Being.CRICKET, Being.FROG, Being.SNAKE, Being.EAGLE), "Energy passes from one living thing to the next along a food chain."),
}

fun Habitat.role(b: Being): Role = when (val i = chain.indexOf(b)) { 0 -> Role.SUN; 1 -> Role.PRODUCER; chain.size - 1 -> Role.TOP; else -> if (i < 0) Role.CONSUMER else Role.CONSUMER }

/** A card in the scene: [x],[y] are fractions of the scene. */
class Card(val being: Being, val x: Float, val y: Float)

class Level(val n: Int, val habitat: Habitat, val cards: List<Card>, val labels: Boolean)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    private val easy = listOf(Habitat.FIELD, Habitat.MEADOW, Habitat.GARDEN, Habitat.FLOWERS, Habitat.SAVANNA)
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 613 + 11 else n * 2_909L)
        val habitat = when {
            k <= 10 -> easy[(k - 1) % easy.size]
            k <= 20 -> (easy + Habitat.OCEAN)[(k - 11) % 6]
            else -> Habitat.entries[(k - 21) % Habitat.entries.size]
        }
        val extras = when { k <= 5 -> 0; k <= 15 -> 1; else -> 2 }
        val others = Habitat.entries.filter { it != habitat }.flatMap { it.chain.drop(2) }.filter { it !in habitat.chain }.distinct().shuffled(r).take(extras)
        val beings = habitat.chain + others
        // scatter on a 3 x 3 (or 3 x 4) grid of spots, jittered, sun always top-left-ish
        val spots = (0 until 12).map { (it % 3) to (it / 3) }.drop(1).shuffled(r)
        val rows = if (beings.size > 6) 4 else 3
        val cards = beings.mapIndexed { i, b ->
            val (cx, cy) = if (i == 0) 0 to 0 else spots.filter { it.second < rows }[i - 1]
            Card(b, (.18f + cx * .32f + (r.nextFloat() - .5f) * .08f), (.14f + cy * (.74f / (rows - 1)) + (r.nextFloat() - .5f) * .05f).coerceAtMost(.88f))
        }
        return Level(n, habitat, cards, labels = k > 10)
    }
}

enum class Link { RIGHT, WRONG, IGNORED, DONE }

/** Build the chain one arrow at a time: from the last linked thing to what eats it. */
class Chain(val level: Level) {
    val habitat = level.habitat
    var linked = 1; private set          // the Sun is always the start
    var mistakes = 0; private set
    val end get() = habitat.chain[linked - 1]
    val next get() = habitat.chain.getOrNull(linked)
    val done get() = linked == habitat.chain.size

    fun link(from: Being, to: Being): Link {
        if (done || from == to) return Link.IGNORED
        if (from != end) return Link.IGNORED          // arrows always grow from the end of the chain
        if (to != next) { mistakes++; return Link.WRONG }
        linked++
        return if (done) Link.DONE else Link.RIGHT
    }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }
}
