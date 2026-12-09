package com.mayank.coinshop

import kotlin.random.Random

/** Things in the shop. Emoji are Unicode 11 or older. */
enum class Item(val title: String, val emoji: String) {
    APPLE("apple", "🍎"), BANANA("banana", "🍌"), PEAR("pear", "🍐"), GRAPES("grapes", "🍇"), CARROT("carrot", "🥕"), BREAD("bread", "🍞"),
    CHEESE("cheese", "🧀"), MILK("milk", "🥛"), LOLLY("lollipop", "🍭"), CAKE("cupcake", "🧁"), BALL("ball", "⚽"), BALLOON("balloon", "🎈"),
    TEDDY("teddy bear", "🧸"), BOOK("book", "📕"), CRAYON("crayons", "🖍️"), CAR("toy car", "🚗"), ROBOT("robot", "🤖"), GUITAR("guitar", "🎸"),
}

enum class Customer(val title: String, val emoji: String) { BUNNY("Bunny", "🐰"), BEAR("Bear", "🐻"), CAT("Cat", "🐱"), FOX("Fox", "🦊"), PANDA("Panda", "🐼"), FROG("Frog", "🐸") }

enum class Mode { PAY, CHANGE }

class Order(val item: Item, val price: Int, val mode: Mode, val customer: Customer, val given: Int = 0) { val change get() = given - price }

class Level(val n: Int, val coins: List<Int>, val orders: List<Order>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ORDERS = 5
    fun coins(k: Int) = when { k <= 6 -> listOf(1, 2); k <= 14 -> listOf(1, 2, 5); else -> listOf(1, 2, 5, 10) }
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 211 + 29 else n * 3_779L)
        val coins = coins(k)
        val maxPrice = when { k <= 6 -> 6 + k / 2; k <= 14 -> 15; k <= 22 -> 30; else -> 19 }
        val items = Item.entries.shuffled(r).take(ORDERS)
        val custs = Customer.entries.shuffled(r)
        val orders = items.mapIndexed { i, it ->
            val change = k > 22 && i % 2 == 1
            val price = 2 + r.nextInt(maxPrice - 1)
            if (!change) Order(it, price, Mode.PAY, custs[i % custs.size])
            else { val given = if (price >= 10) 20 else 10; Order(it, price, Mode.CHANGE, custs[i % custs.size], given) }
        }
        return Level(n, coins, orders)
    }
}

enum class Pay { RIGHT, TOO_MUCH, TOO_LITTLE, DONE, IGNORED }

/** The shop: put coins on the counter, then hand them over. */
class Shop(val level: Level) {
    var order = 0; private set
    var mistakes = 0; private set
    var earned = 0; private set
    val counter = mutableListOf<Int>()
    val current get() = level.orders.getOrNull(order)
    val done get() = order >= level.orders.size
    val total get() = counter.sum()
    /** What the counter must add up to: the price, or the change. */
    val want get() = current?.let { if (it.mode == Mode.PAY) it.price else it.change } ?: 0

    fun add(coin: Int): Boolean { if (done || coin !in level.coins || counter.size >= 20) return false; counter += coin; return true }
    fun remove(index: Int): Boolean { if (index !in counter.indices) return false; counter.removeAt(index); return true }

    fun hand(): Pay {
        val o = current ?: return Pay.IGNORED
        if (counter.isEmpty()) return Pay.IGNORED
        if (total > want) { mistakes++; return Pay.TOO_MUCH }
        if (total < want) { mistakes++; return Pay.TOO_LITTLE }
        earned += o.price; counter.clear(); order++
        return if (done) Pay.DONE else Pay.RIGHT
    }

    /** Fewest coins that make [amount] with this level's coins (greedy works for 1, 2, 5, 10). */
    fun fewest(amount: Int): List<Int> { var left = amount; val out = mutableListOf<Int>(); for (c in level.coins.sortedDescending()) while (left >= c) { out += c; left -= c }; return out }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }
}
