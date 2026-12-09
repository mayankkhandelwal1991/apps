package com.mayank.fractionpizza

import kotlin.random.Random

enum class Topping(val title: String) { PEPPERONI("pepperoni"), MUSHROOM("mushrooms"), OLIVE("olives"), PEPPER("peppers"), TOMATO("tomatoes") }

data class Frac(val n: Int, val d: Int) {
    val value get() = n.toFloat() / d
    fun words(): String {
        val names = mapOf(2 to "half", 3 to "third", 4 to "quarter", 6 to "sixth", 8 to "eighth")
        val base = names.getValue(d)
        return if (n == 1) (if (d == 2) "one half" else "one $base") else "$n ${if (d == 2) "halves" else base + "s"}"
    }
    override fun toString() = "$n/$d"
}

sealed class Order(val customer: Int) {
    /** Cut the pizza into [frac].d equal slices first, then top [frac] of it. */
    class CutAndTop(val frac: Frac, val topping: Topping, customer: Int) : Order(customer)
    /** The pizza is already cut into [cut] slices; top [frac] of it ([cut] may be a multiple of frac.d). */
    class Top(val frac: Frac, val cut: Int, val topping: Topping, customer: Int) : Order(customer)
    /** Which pizza has more topping? */
    class Compare(val a: Frac, val b: Frac, val topping: Topping, customer: Int) : Order(customer) { val bigger get() = if (a.value > b.value) a else b }
}

class Level(val n: Int, val orders: List<Order>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ORDERS = 5
    val CUTS = listOf(2, 3, 4, 6, 8)
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 857 + 13 else n * 7_717L)
        val dens = when { k <= 6 -> listOf(2, 4); k <= 14 -> listOf(2, 3, 4, 6); else -> listOf(3, 4, 6, 8) }
        fun frac(): Frac { val d = dens.random(r); return Frac(1 + r.nextInt(d - 1), d) }
        val orders = List(ORDERS) { i ->
            val top = Topping.entries[(i + k) % Topping.entries.size]
            when {
                k > 14 && i == 4 -> { var a: Frac; var b: Frac; do { a = frac(); b = frac() } while (a.value == b.value); Order.Compare(a, b, top, i) }
                k > 20 && i == 2 -> { val f = listOf(Frac(1, 2), Frac(1, 3), Frac(1, 4), Frac(3, 4), Frac(2, 3)).random(r); Order.Top(f, f.d * 2, top, i) }
                i % 2 == 0 -> Order.CutAndTop(frac(), top, i)
                else -> { val f = frac(); Order.Top(f, f.d, top, i) }
            }
        }
        return Level(n, orders)
    }
}

enum class Step { CUT_OK, WRONG_CUT, SERVED, WRONG_AMOUNT, RIGHT, WRONG, IGNORED }

class Kitchen(val level: Level) {
    var index = 0; private set
    var mistakes = 0; private set
    var slices = 1; private set                  // how the pizza on the board is cut right now (1 = whole)
    val topped = mutableSetOf<Int>()
    val order get() = level.orders.getOrNull(index)
    val done get() = index >= level.orders.size
    /** Slices that should be topped for the current order. */
    val need get() = when (val o = order) { is Order.CutAndTop -> o.frac.n; is Order.Top -> o.frac.n * o.cut / o.frac.d; else -> 0 }

    init { prepare() }

    private fun prepare() { topped.clear(); slices = when (val o = order) { is Order.Top -> o.cut; else -> 1 } }

    fun cut(into: Int): Step {
        val o = order as? Order.CutAndTop ?: return Step.IGNORED
        if (slices != 1) return Step.IGNORED
        if (into != o.frac.d) { mistakes++; return Step.WRONG_CUT }
        slices = into; return Step.CUT_OK
    }

    fun toggle(slice: Int): Boolean {
        if (order is Order.Compare || slices == 1 || slice !in 0 until slices) return false
        if (!topped.remove(slice)) topped += slice
        return true
    }

    fun serve(): Step {
        if (order is Order.Compare || slices == 1) return Step.IGNORED
        if (topped.size != need) { mistakes++; return Step.WRONG_AMOUNT }
        next(); return Step.SERVED
    }

    fun pick(f: Frac): Step {
        val o = order as? Order.Compare ?: return Step.IGNORED
        if (f != o.a && f != o.b) return Step.IGNORED
        if (f != o.bigger) { mistakes++; return Step.WRONG }
        next(); return Step.RIGHT
    }

    private fun next() { index++; prepare() }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }
}
