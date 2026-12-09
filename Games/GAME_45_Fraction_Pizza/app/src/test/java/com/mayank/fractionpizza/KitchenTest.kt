package com.mayank.fractionpizza

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KitchenTest {
    private fun solve(k: Kitchen) {
        while (!k.done) when (val o = k.order!!) {
            is Order.Compare -> k.pick(o.bigger)
            is Order.CutAndTop -> { k.cut(o.frac.d); repeat(k.need) { k.toggle(it) }; assertEquals(Step.SERVED, k.serve()) }
            is Order.Top -> { repeat(k.need) { k.toggle(it) }; assertEquals(Step.SERVED, k.serve()) }
        }
    }

    @Test fun everyLevelCanBeServedPerfectly() {
        for (n in 0..Levels.COUNT) { val k = Kitchen(Levels.level(n, 3)); assertEquals(Levels.ORDERS, k.level.orders.size); solve(k); assertEquals(3, k.stars) }
    }

    @Test fun fractionWords() {
        assertEquals("one half", Frac(1, 2).words()); assertEquals("3 quarters", Frac(3, 4).words()); assertEquals("2 thirds", Frac(2, 3).words())
        assertEquals("5 eighths", Frac(5, 8).words())
    }

    @Test fun wrongCutsAndAmountsAreMistakes() {
        val k = Kitchen(Levels.level(1))
        val o = k.order as Order.CutAndTop
        assertEquals(Step.IGNORED, k.serve())
        assertEquals(Step.WRONG_CUT, k.cut(if (o.frac.d == 2) 4 else 2)); assertEquals(Step.CUT_OK, k.cut(o.frac.d))
        assertEquals(Step.IGNORED, k.cut(o.frac.d))
        repeat(k.need + 1) { k.toggle(it) }; assertEquals(Step.WRONG_AMOUNT, k.serve())
        k.toggle(k.need); assertEquals(Step.SERVED, k.serve()); assertEquals(2, k.stars)
    }

    @Test fun equivalentFractionsAndCompareLate() {
        val lv = Levels.level(23)
        val eq = lv.orders[2] as Order.Top; assertEquals(eq.frac.d * 2, eq.cut)
        val k = Kitchen(lv); repeat(2) { val o = k.order!!; if (o is Order.CutAndTop) k.cut(o.frac.d); repeat(k.need) { k.toggle(it) }; k.serve() }
        assertEquals(eq.frac.n * 2, k.need)
        assertTrue(lv.orders[4] is Order.Compare)
    }
}
