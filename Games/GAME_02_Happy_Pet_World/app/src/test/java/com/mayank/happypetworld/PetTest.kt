package com.mayank.happypetworld

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PetTest {
    private val h = 3_600_000L

    @Test fun needsDropOverTimeButNeverBelowTheFloor() {
        val p = Pet(updated = 1_000L).passTime(1_000L + 2 * h)
        assertEquals(80 - 16, p.hunger); assertEquals(80 - 10, p.clean); assertEquals(80 - 14, p.fun_); assertEquals(80 - 8, p.energy)
        val away = Pet(updated = 1_000L).passTime(1_000L + 30 * 24 * h)
        assertEquals(listOf(Pet.FLOOR, Pet.FLOOR, Pet.FLOOR, Pet.FLOOR), listOf(away.hunger, away.clean, away.fun_, away.energy))
    }

    @Test fun reopeningSoonLosesNothing() {
        val p = Pet(hunger = 30, updated = 1_000L)
        val again = p.passTime(1_000L + 60_000L)
        assertEquals(30, again.hunger); assertEquals("the clock keeps the old start", 1_000L, again.updated)
        assertEquals(30 - 4, again.passTime(1_000L + h / 2).hunger)
    }

    @Test fun clockGoingBackDoesNothing() {
        val p = Pet(updated = 10 * h)
        assertEquals(p.hunger, p.passTime(5 * h).hunger)
    }

    @Test fun careFillsNeedsAndGivesCoinsOnlyWhenNeeded() {
        val p = Pet(hunger = 40, clean = 30, fun_ = 50, energy = 50, coins = 0)
        val fed = p.feed(Foods.all[0]); assertEquals(60, fed.hunger); assertEquals(1, fed.coins)
        val full = Pet(hunger = 98, coins = 0).feed(Foods.all[0]); assertEquals(100, full.hunger); assertEquals(0, full.coins)
        val clean = p.washed(); assertEquals(100, clean.clean); assertEquals(3, clean.coins)
        val played = p.caught(); assertEquals(62, played.fun_); assertEquals(47, played.energy)
        assertEquals(100, Pet(energy = 95).rest(20).energy)
    }

    @Test fun wishShowsTheLowestNeed() {
        assertEquals("hungry", Pet(hunger = 20).wish)
        assertEquals("sleepy", Pet(energy = 15, hunger = 30).wish)
        assertNull(Pet().wish)
    }

    @Test fun shopNeedsCoinsAndLevel() {
        val poor = Pet(coins = 5)
        assertFalse(poor.canBuy("hat_party"))
        val rich = Pet(coins = 100)
        assertTrue(rich.canBuy("hat_party")); assertFalse("crown needs level 5", rich.canBuy("hat_crown"))
        val bought = rich.buy("hat_party").wear("hat_party")
        assertEquals(85, bought.coins); assertEquals("hat_party", bought.hat)
        assertEquals(bought, bought.buy("hat_party"))                       // cannot buy twice
        assertEquals("hat_none", Pet().wear("hat_crown").hat)                // cannot wear what you do not own
        val lv5 = Pet(coins = 100, love = 4 * Pet.LOVE_PER_LEVEL); assertEquals(5, lv5.level); assertTrue(lv5.canBuy("hat_crown"))
    }

    @Test fun dailyGiftOncePerDay() {
        val p = Pet(coins = 0).openGift(100)
        assertEquals(10, p.coins); assertFalse(p.giftReady(100)); assertEquals(10, p.openGift(100).coins)
        assertEquals(20, p.openGift(101).coins)
    }

    @Test fun saveAndLoad() {
        val p = Pet(2, "Luna", 33, 44, 55, 66, 77, 88, setOf("hat_none", "room_sky", "hat_bow"), "hat_bow", "room_sky", 123L, 5L)
        assertEquals(p, Pet.decode(p.encode()))
        assertNull(Pet.decode("garbage"))
    }
}
