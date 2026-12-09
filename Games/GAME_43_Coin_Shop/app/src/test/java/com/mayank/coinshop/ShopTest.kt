package com.mayank.coinshop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopTest {
    @Test fun everyLevelCanBePaidExactly() {
        for (n in 0..Levels.COUNT) {
            val s = Shop(Levels.level(n, 6))
            assertEquals(Levels.ORDERS, s.level.orders.size)
            for (o in s.level.orders) { assertTrue(o.price >= 2); if (o.mode == Mode.CHANGE) assertTrue("level $n change", o.change in 1..18) }
            while (!s.done) { val w = s.want; for (c in s.fewest(w)) s.add(c); assertEquals(w, s.total); s.hand() }
            assertEquals(3, s.stars); assertEquals(s.level.orders.sumOf { it.price }, s.earned)
        }
    }

    @Test fun tooMuchAndTooLittleAreMistakes() {
        val s = Shop(Levels.level(2))
        val p = s.want
        repeat(p + 1) { s.add(1) }; assertEquals(Pay.TOO_MUCH, s.hand())
        s.remove(0); s.remove(0); assertEquals(Pay.TOO_LITTLE, s.hand())
        s.add(1); assertEquals(Pay.RIGHT, s.hand()); assertEquals(2, s.mistakes); assertEquals(2, s.stars)
        assertTrue(s.counter.isEmpty()); assertFalse(s.add(10)); assertEquals(Pay.IGNORED, s.hand())
    }

    @Test fun changeOrdersOnlyLate() {
        assertTrue(Levels.level(10).orders.all { it.mode == Mode.PAY })
        val late = Levels.level(27).orders
        assertEquals(2, late.count { it.mode == Mode.CHANGE })
        for (o in late.filter { it.mode == Mode.CHANGE }) assertTrue(o.given > o.price)
        assertEquals(listOf(10, 5, 2, 1), Shop(Levels.level(20)).fewest(18))
    }
}
