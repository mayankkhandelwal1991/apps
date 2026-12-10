package com.mayank.honeyhive

import org.junit.Assert.*
import org.junit.Test

class HiveTest {
    /** Someone who taps every pot and buys whatever pays back fastest. Returns the seconds at which things happened. */
    private fun play(h: Hive, max: Int, stop: (Hive) -> Boolean): Int {
        for (t in 0 until max * 2) {
            for (i in 0 until Hive.N) h.start(i)
            h.step(.5)
            repeat(20) {
                val i = (0 until Hive.N).filter { !h.helper[it] && h.level[it] > 0 && h.helperPrice(it) <= h.honey }.minOrNull()
                if (i != null) h.hire(i) else {
                    val j = (0 until Hive.N).filter { h.open(it) && h.canBuy(it) > 0 }.minByOrNull { h.price(it, 1) / (.6 * Math.pow(8.0, it.toDouble()) * Math.pow(2.0, h.doubled(h.level[it]).toDouble())) }
                    if (j != null) h.buy(j, 1)
                }
            }
            if (stop(h)) return t / 2
        }
        return -1
    }
    @Test fun theGameKeepsMoving() {
        val h = Hive(); val at = mutableListOf<Int>()
        for (i in 1 until Hive.N) { val s = play(h, 60 * 3600) { it.level[i] > 0 }; assertTrue("never reached $i", s >= 0); at += s }
        println("seconds between new places: $at")
        assertTrue("slow start $at", at[0] in 5..120); assertTrue("first day too slow", at.take(6).sum() < 2 * 3600); assertTrue("over too soon", at.sum() > 3600)
    }
    @Test fun queensMakeTheNextHiveFaster() {
        val a = Hive(); val t1 = play(a, 40 * 3600) { it.newQueens() >= 5 }; assertTrue("t1 $t1", t1 > 0)
        assertTrue(a.swarm()); assertEquals(0, a.level.sum()); val t2 = play(a, 40 * 3600) { it.newQueens() >= 5 }; println("swarm $t1 then $t2"); assertTrue(t2 in 1 until t1)
    }
    @Test fun saveAndLoad() { val h = Hive(); play(h, 900) { false }; val g = Hive.load(h.save()); assertEquals(h.honey, g.honey, 1e-6); assertArrayEquals(h.level, g.level); assertArrayEquals(h.helper, g.helper); assertEquals(h.goals, g.goals); assertEquals(5.0, Hive.load("junk").honey, 0.0) }
    @Test fun buyingManyCostsTheSameAsOneByOne() { val a = Hive(); a.honey = 1e6; val b = Hive(); b.honey = 1e6; a.buy(0, 30); repeat(30) { b.buy(0, 1) }; assertEquals(a.honey, b.honey, 1e-3); val m = a.canBuy(1); assertTrue(a.open(1)); assertTrue(a.price(1, m) <= a.honey && a.price(1, m + 1) > a.honey) }
    @Test fun awayIsCappedAndNeedsHelpers() { val h = Hive(); h.level[0] = 10; assertEquals(0.0, h.away(1e6), 0.0); h.helper[0] = true; assertEquals(h.rate() * 8 * 3600, h.away(1e9), 1e-6) }
    @Test fun numbersAreShort() { assertEquals("999", Hive.show(999.4)); assertEquals("1.50K", Hive.show(1500.0)); assertEquals("2.00M", Hive.show(2e6)); assertEquals("0.6", Hive.show(.6)) }
}
