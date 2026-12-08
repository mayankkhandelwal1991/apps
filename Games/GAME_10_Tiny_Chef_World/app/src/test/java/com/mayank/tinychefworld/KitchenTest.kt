package com.mayank.tinychefworld

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KitchenTest {
    private val all = (1..Kitchen.COUNT).associateWith { Kitchen.level(it) }

    @Test fun levelsAreTheSameEveryTime() {
        for (n in 1..Kitchen.COUNT) assertEquals(Kitchen.level(n), Kitchen.level(n))
        assertEquals(Kitchen.level(Kitchen.DAILY, 20_000), Kitchen.level(Kitchen.DAILY, 20_000))
        assertTrue(Kitchen.level(Kitchen.DAILY, 20_000) != Kitchen.level(Kitchen.DAILY, 20_001))
    }

    @Test fun dishesAreBuiltTheRightWay() {
        for ((n, orders) in all) for (o in orders) {
            assertTrue("level $n uses its dishes", o.dish in Kitchen.dishes(n))
            assertTrue(o.layers.all { it.dish == o.dish })
            when (o.dish) {
                Dish.BURGER -> { assertEquals(Ing.BUN_BOTTOM, o.layers.first()); assertEquals(Ing.BUN_TOP, o.layers.last()); assertTrue(Ing.PATTY in o.layers) }
                Dish.PIZZA -> { assertEquals(listOf(Ing.DOUGH, Ing.SAUCE, Ing.MOZZARELLA), o.layers.take(3)); assertEquals("toppings differ", o.layers.size, o.layers.toSet().size) }
                Dish.SUNDAE -> { assertEquals(Ing.CONE, o.layers.first()); assertEquals(Ing.CHERRY, o.layers.last()); assertTrue(o.layers.any { it in Kitchen.SCOOPS }) }
            }
            assertTrue("level $n order size ${o.layers.size}", o.layers.size in 4..8)
        }
    }

    @Test fun shiftsGetLongerAndIntroduceDishesSlowly() {
        assertEquals(3, all[1]!!.size); assertEquals(6, all[30]!!.size)
        assertTrue(all.values.zipWithNext().all { (a, b) -> b.size >= a.size })
        assertEquals(setOf(Dish.BURGER), (1..5).flatMap { all[it]!! }.map { it.dish }.toSet())
        assertEquals(Dish.entries.toSet(), (16..30).flatMap { all[it]!! }.map { it.dish }.toSet())
        val avg = { r: IntRange -> r.flatMap { all[it]!! }.map { it.layers.size }.average() }
        assertTrue("later burgers are bigger", avg(16..30) >= avg(1..2))
    }

    @Test fun neighboursAreDifferentCustomers() {
        for (orders in all.values) assertTrue(orders.zipWithNext().all { (a, b) -> a.customer != b.customer })
    }

    @Test fun shiftCountsMistakesAndNeverFails() {
        val s = Shift(Kitchen.level(1))
        assertEquals(Shift.Tap.WRONG, s.tap(Ing.BUN_TOP)); assertEquals(1, s.mistakes)
        var last = Shift.Tap.ADDED
        while (!s.finished) last = s.tap(s.next!!)
        assertEquals(Shift.Tap.SHIFT_DONE, last)
        assertEquals(2, s.stars)
        assertEquals(Kitchen.level(1).sumOf { 5 + it.layers.size }, s.coins)
        assertEquals(Shift.Tap.WRONG, s.tap(Ing.CONE))
    }

    @Test fun stars() {
        assertEquals(3, Kitchen.stars(0, 4)); assertEquals(2, Kitchen.stars(4, 4)); assertEquals(1, Kitchen.stars(5, 4))
    }
}
