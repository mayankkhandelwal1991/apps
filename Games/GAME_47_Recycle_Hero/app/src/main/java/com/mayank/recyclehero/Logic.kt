package com.mayank.recyclehero

import kotlin.random.Random

enum class Bin(val title: String, val emoji: String) {
    PAPER("Paper", "📄"), PLASTIC("Plastic", "🧴"), GLASS("Glass", "🍾"), FOOD("Compost", "🍂"), METAL("Metal", "🥫")
}

/** Rubbish to sort. Emoji are Unicode 11 or older. */
enum class Junk(val title: String, val emoji: String, val bin: Bin, val fact: String) {
    NEWSPAPER("newspaper", "📰", Bin.PAPER, "Old newspapers can be turned into new paper and egg boxes."),
    BOX("cardboard box", "📦", Bin.PAPER, "Flattened boxes take up less space in the bin."),
    LETTER("envelope", "✉️", Bin.PAPER, "Recycling paper saves trees."),
    NOTEBOOK("old notebook", "📓", Bin.PAPER, "Paper can be recycled about five to seven times."),
    BOTTLE("plastic bottle", "🧴", Bin.PLASTIC, "Plastic bottles can become fleece jumpers!"),
    CUP("plastic cup", "🥤", Bin.PLASTIC, "Plastic can take hundreds of years to break down in nature."),
    TOY("broken plastic toy", "🧸", Bin.PLASTIC, "Some plastic gets melted and made into new things."),
    JAR("glass jar", "🍯", Bin.GLASS, "Glass can be recycled again and again forever."),
    WINE("glass bottle", "🍾", Bin.GLASS, "Recycled glass melts at a lower heat, which saves energy."),
    GLASSCUP("cracked glass", "🥛", Bin.GLASS, "New jars are often made from old jars."),
    APPLE("apple core", "🍎", Bin.FOOD, "Food scraps turn into compost that helps plants grow."),
    BANANA("banana peel", "🍌", Bin.FOOD, "Worms love eating banana peels in a compost heap."),
    EGG("egg shells", "🥚", Bin.FOOD, "Crushed egg shells add goodness to soil."),
    LEAVES("leaves", "🍂", Bin.FOOD, "Leaves rot down into rich soil called leaf mould."),
    CAN("drink can", "🥫", Bin.METAL, "A recycled can can be back on the shelf in about 60 days."),
    TIN("food tin", "🥫", Bin.METAL, "Metal can be recycled forever without getting worse."),
    KEY("old key", "🔑", Bin.METAL, "Old metal is melted and made into new metal things."),
    FORK("bent fork", "🍴", Bin.METAL, "Steel is the most recycled material in the world."),
}

class Level(val n: Int, val bins: List<Bin>, val items: List<Junk>, val speedMs: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 211 + 5 else n * 9_973L)
        val binCount = when { k <= 5 -> 2; k <= 12 -> 3; k <= 20 -> 4; else -> 5 }
        val bins = Bin.entries.shuffled(r).take(binCount).sortedBy { it.ordinal }
        val pool = Junk.entries.filter { it.bin in bins }
        val count = 8 + (k - 1) / 5 * 2
        val items = List(count) { pool.random(r) }
        // the belt starts slow and speeds up; never so fast a child cannot read the item
        val speed = (5_000L - (k - 1) * 90).coerceAtLeast(2_400)
        return Level(n, bins, items, speed)
    }
}

enum class Toss { RIGHT, WRONG, MISSED, IGNORED }

class Yard(val level: Level) {
    var index = 0; private set
    var right = 0; private set
    var wrong = 0; private set
    var missed = 0; private set
    var streak = 0; private set
    var best = 0; private set
    val item get() = level.items.getOrNull(index)
    val done get() = index >= level.items.size

    fun toss(bin: Bin?): Toss {
        val it = item ?: return Toss.IGNORED
        val res = when (bin) { null -> Toss.MISSED; it.bin -> Toss.RIGHT; else -> Toss.WRONG }
        when (res) {
            Toss.RIGHT -> { right++; streak++; best = maxOf(best, streak) }
            Toss.WRONG -> { wrong++; streak = 0 }
            Toss.MISSED -> { missed++; streak = 0 }
            else -> {}
        }
        index++; return res
    }

    val stars get() = (wrong + missed).let { when { it == 0 -> 3; it <= 2 -> 2; else -> 1 } }
}
