package com.mayank.dressupfriends

import kotlin.random.Random

enum class Cat { HAT, TOP, BOTTOM, SHOES, EXTRA }
enum class Theme(val label: String, val ask: String) {
    SNOW("Snow day", "It's snowing! Get warm clothes on."),
    BEACH("Beach day", "Sunny beach day! What should we wear?"),
    RAIN("Rainy day", "It's raining! Let's stay dry."),
    PARTY("Party", "Party time! Let's look fancy."),
    SLEEP("Bedtime", "Time for bed! Pyjamas on."),
    SPORT("Sports day", "Sports day! Ready, steady, go!"),
}

/** A piece of clothing. [look] picks the drawing in Wardrobe.kt; [fits] says for which themes it is right. */
data class Item(val id: Int, val cat: Cat, val name: String, val look: Int, val color: Long, val fits: Set<Theme>)

object Wardrobe {
    private var next = 0
    private fun i(cat: Cat, name: String, look: Int, color: Long, vararg fits: Theme) = Item(next++, cat, name, look, color, fits.toSet())
    val items = listOf(
        // hats
        i(Cat.HAT, "Woolly hat", 0, 0xFFFF4D6D, Theme.SNOW), i(Cat.HAT, "Sun hat", 1, 0xFFFFD27A, Theme.BEACH), i(Cat.HAT, "Rain hat", 2, 0xFFFFC233, Theme.RAIN),
        i(Cat.HAT, "Party hat", 3, 0xFFA259FF, Theme.PARTY), i(Cat.HAT, "Night cap", 4, 0xFF5B8DEF, Theme.SLEEP), i(Cat.HAT, "Sports cap", 5, 0xFF2ECC71, Theme.SPORT, Theme.BEACH),
        i(Cat.HAT, "Crown", 6, 0xFFFFC233, Theme.PARTY), i(Cat.HAT, "Flower band", 7, 0xFFFF8FB1, Theme.PARTY, Theme.BEACH),
        // tops
        i(Cat.TOP, "Winter coat", 0, 0xFF3D8BFF, Theme.SNOW), i(Cat.TOP, "Raincoat", 1, 0xFFFFC233, Theme.RAIN), i(Cat.TOP, "T-shirt", 2, 0xFFFF8A3D, Theme.BEACH, Theme.SPORT),
        i(Cat.TOP, "Sports top", 3, 0xFF2ECC71, Theme.SPORT), i(Cat.TOP, "Party dress", 4, 0xFFFF6FB5, Theme.PARTY), i(Cat.TOP, "Pyjama top", 5, 0xFF8FD3FF, Theme.SLEEP),
        i(Cat.TOP, "Jumper", 6, 0xFFE8333F, Theme.SNOW), i(Cat.TOP, "Bow tie shirt", 7, 0xFFFFFFFF, Theme.PARTY),
        // bottoms
        i(Cat.BOTTOM, "Snow trousers", 0, 0xFF5B3FD6, Theme.SNOW), i(Cat.BOTTOM, "Shorts", 1, 0xFF1EC8C8, Theme.BEACH, Theme.SPORT), i(Cat.BOTTOM, "Jeans", 2, 0xFF3F6FB5, Theme.RAIN),
        i(Cat.BOTTOM, "Party skirt", 3, 0xFFA259FF, Theme.PARTY), i(Cat.BOTTOM, "Pyjama trousers", 4, 0xFF8FD3FF, Theme.SLEEP), i(Cat.BOTTOM, "Swim shorts", 5, 0xFFFF8A3D, Theme.BEACH),
        // shoes
        i(Cat.SHOES, "Snow boots", 0, 0xFF8A5530, Theme.SNOW), i(Cat.SHOES, "Wellies", 1, 0xFF2ECC71, Theme.RAIN), i(Cat.SHOES, "Flip-flops", 2, 0xFFFF6FB5, Theme.BEACH),
        i(Cat.SHOES, "Trainers", 3, 0xFFFFFFFF, Theme.SPORT), i(Cat.SHOES, "Shiny shoes", 4, 0xFFE8333F, Theme.PARTY), i(Cat.SHOES, "Slippers", 5, 0xFFFFB3C7, Theme.SLEEP),
        // extras
        i(Cat.EXTRA, "Scarf", 0, 0xFFFF4D6D, Theme.SNOW), i(Cat.EXTRA, "Umbrella", 1, 0xFFA259FF, Theme.RAIN), i(Cat.EXTRA, "Sunglasses", 2, 0xFF2B2140, Theme.BEACH),
        i(Cat.EXTRA, "Balloon", 3, 0xFFFF4D6D, Theme.PARTY), i(Cat.EXTRA, "Teddy", 4, 0xFFC98B55, Theme.SLEEP), i(Cat.EXTRA, "Ball", 5, 0xFFFF8A3D, Theme.SPORT, Theme.BEACH),
        i(Cat.EXTRA, "Magic wand", 6, 0xFFFFC233, Theme.PARTY), i(Cat.EXTRA, "Mittens", 7, 0xFF3D8BFF, Theme.SNOW),
    )
    fun of(cat: Cat) = items.filter { it.cat == cat }
    fun byId(id: Int) = items[id]
}

/** What a friend is wearing: one item (or nothing) per category. */
class Outfit(private val worn: MutableMap<Cat, Int> = mutableMapOf()) {
    fun item(c: Cat) = worn[c]?.let { Wardrobe.byId(it) }
    /** Puts [it] on, or takes it off if it is already worn. Returns true if it is now worn. */
    fun toggle(it: Item): Boolean = if (worn[it.cat] == it.id) { worn.remove(it.cat); false } else { worn[it.cat] = it.id; true }
    fun clear() = worn.clear()
    val count get() = worn.size
    fun surprise(r: Random) { worn.clear(); for (c in Cat.entries) if (c != Cat.EXTRA || r.nextBoolean()) worn[c] = Wardrobe.of(c).random(r).id }
    fun encode() = Cat.entries.joinToString(",") { (worn[it] ?: -1).toString() }
    companion object {
        fun decode(s: String) = Outfit().also { o -> s.split(",").mapNotNull { it.toIntOrNull() }.forEachIndexed { k, id -> if (id >= 0 && k < Cat.entries.size && Wardrobe.items.getOrNull(id)?.cat == Cat.entries[k]) o.worn[Cat.entries[k]] = id } }
    }
}

/** A dress-for-the-day challenge. */
class Challenge(val n: Int, val friend: Int, val theme: Theme, val needs: List<Cat>) {
    /** Categories still not right for the theme. */
    fun missing(o: Outfit) = needs.filter { o.item(it)?.fits?.contains(theme) != true }
    fun done(o: Outfit) = missing(o).isEmpty()
}

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    val friends = listOf("Benny Bear", "Bella Bunny", "Kiki Kitty", "Pip Panda")

    fun challenge(n: Int, day: Long = 0): Challenge {
        val k = if (n == DAILY) (day % 26).toInt() + 5 else n
        val r = Random(if (n == DAILY) day * 17 + 1 else n * 53L)
        val theme = Theme.entries[(k - 1) % Theme.entries.size]
        // 2 things to get right at first, up to all 5
        val count = minOf(5, 2 + (k - 1) / 7)
        val cats = Cat.entries.filter { c -> Wardrobe.of(c).any { theme in it.fits } }.shuffled(r).take(count)
        return Challenge(n, (k - 1) % friends.size, theme, cats.sortedBy { it.ordinal })
    }
    /** Stars from hints used. */
    fun stars(hints: Int) = when (hints) { 0 -> 3; 1 -> 2; else -> 1 }
}
