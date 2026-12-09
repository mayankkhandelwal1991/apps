package com.mayank.healthyplate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KitchenTest {
    fun solve(k: Kitchen) {
        while (!k.done) when (val r = k.current!!) {
            is Round.Snack -> assertEquals(Add.RIGHT, k.pick(r.answer))
            is Round.Plate -> for ((g, c) in r.need) r.shelf.filter { it.group == g }.take(c).forEach { k.add(it) }
        }
    }

    @Test fun everyLevelCanBeFilledPerfectly() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 2)
            for (r in lv.rounds) if (r is Round.Plate) { for ((g, c) in r.need) assertTrue(r.shelf.count { it.group == g } >= c); assertTrue(r.shelf.any { it.group == Group.TREAT }) }
            val k = Kitchen(lv); solve(k); assertEquals(3, k.stars)
        }
    }

    @Test fun treatsAndOverfillingAreMistakes() {
        val k = Kitchen(Levels.level(5)); val r = k.current as Round.Plate
        assertEquals(Add.TREAT, k.add(r.shelf.first { it.group == Group.TREAT }))
        val fruit = r.shelf.filter { it.group == Group.FRUIT }
        assertEquals(Add.ADDED, k.add(fruit[0])); assertEquals(Add.FULL, k.add(fruit[1]))
        assertEquals(2, k.mistakes); assertEquals(1, k.have(Group.FRUIT))
    }

    @Test fun snackRound() {
        val k = Kitchen(Levels.level(6)); solveTwo(k)
        val s = k.current as Round.Snack; assertTrue(s.answer.group != Group.TREAT)
        assertEquals(Add.WRONG, k.pick(if (s.answer == s.a) s.b else s.a)); assertEquals(Add.RIGHT, k.pick(s.answer))
    }

    private fun solveTwo(k: Kitchen) { repeat(2) { val r = k.current as Round.Plate; for ((g, c) in r.need) r.shelf.filter { it.group == g }.take(c).forEach { k.add(it) } } }
}
