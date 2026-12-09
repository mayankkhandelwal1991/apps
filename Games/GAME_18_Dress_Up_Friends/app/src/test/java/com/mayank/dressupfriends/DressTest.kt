package com.mayank.dressupfriends

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DressTest {
    @Test fun wardrobeHasSomethingForEveryThemeInEveryCategoryAsked() {
        for (n in 0..Levels.COUNT) {
            val c = Levels.challenge(n, 12)
            assertTrue(c.needs.isNotEmpty())
            for (cat in c.needs) assertTrue("level $n ${c.theme} $cat", Wardrobe.of(cat).any { c.theme in it.fits })
        }
        for (t in Theme.entries) assertTrue(t.name, Cat.entries.count { cat -> Wardrobe.of(cat).any { t in it.fits } } >= 4)
        assertEquals(Wardrobe.items.size, Wardrobe.items.map { it.id }.toSet().size)
    }

    @Test fun challengesGrowAndCycleThemes() {
        assertEquals(2, Levels.challenge(1).needs.size); assertTrue(Levels.challenge(Levels.COUNT).needs.size >= 5)
        assertEquals(Theme.entries.toSet(), (1..6).map { Levels.challenge(it).theme }.toSet())
    }

    @Test fun dressingRightFinishesAChallenge() {
        val c = Levels.challenge(9); val o = Outfit()
        assertEquals(c.needs, c.missing(o))
        for (cat in c.needs) { val wrong = Wardrobe.of(cat).firstOrNull { c.theme !in it.fits }; if (wrong != null) { o.toggle(wrong); assertFalse(c.done(o)) } }
        for (cat in c.needs) o.toggle(Wardrobe.of(cat).first { c.theme in it.fits })
        assertTrue(c.done(o))
    }

    @Test fun toggleWearsAndRemoves() {
        val o = Outfit(); val hat = Wardrobe.of(Cat.HAT)[0]; val hat2 = Wardrobe.of(Cat.HAT)[1]
        assertTrue(o.toggle(hat)); assertEquals(hat, o.item(Cat.HAT)); assertTrue(o.toggle(hat2)); assertEquals(hat2, o.item(Cat.HAT))
        assertFalse(o.toggle(hat2)); assertEquals(null, o.item(Cat.HAT))
    }

    @Test fun outfitsSaveAndLoad() {
        val o = Outfit(); o.surprise(Random(3)); val back = Outfit.decode(o.encode())
        for (c in Cat.entries) assertEquals(o.item(c), back.item(c))
        assertEquals(0, Outfit.decode("garbage,,99,-1").count)
    }

    @Test fun stars() { assertEquals(3, Levels.stars(0)); assertEquals(2, Levels.stars(1)); assertEquals(1, Levels.stars(4)) }
}
