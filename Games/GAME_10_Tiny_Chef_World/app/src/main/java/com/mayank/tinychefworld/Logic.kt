package com.mayank.tinychefworld

import kotlin.random.Random

enum class Dish(val label: String) { BURGER("Burger"), PIZZA("Pizza"), SUNDAE("Ice cream") }

/** Ingredients. [cook] = a short cooking step (grill) plays before it lands. */
enum class Ing(val label: String, val dish: Dish, val cook: Boolean = false) {
    BUN_BOTTOM("Bun", Dish.BURGER), PATTY("Patty", Dish.BURGER, cook = true), CHEESE("Cheese", Dish.BURGER),
    LETTUCE("Lettuce", Dish.BURGER), TOMATO("Tomato", Dish.BURGER), ONION("Onion", Dish.BURGER), BUN_TOP("Top bun", Dish.BURGER),

    DOUGH("Dough", Dish.PIZZA), SAUCE("Sauce", Dish.PIZZA), MOZZARELLA("Cheese", Dish.PIZZA),
    PEPPERONI("Pepperoni", Dish.PIZZA), MUSHROOM("Mushroom", Dish.PIZZA), OLIVE("Olives", Dish.PIZZA), PEPPER("Pepper", Dish.PIZZA),

    CONE("Cone", Dish.SUNDAE), STRAWBERRY("Strawberry", Dish.SUNDAE), VANILLA("Vanilla", Dish.SUNDAE), CHOCOLATE("Chocolate", Dish.SUNDAE),
    MINT("Mint", Dish.SUNDAE), SYRUP("Syrup", Dish.SUNDAE), SPRINKLES("Sprinkles", Dish.SUNDAE), CHERRY("Cherry", Dish.SUNDAE);

    companion object { fun of(d: Dish) = entries.filter { it.dish == d } }
}

data class Order(val dish: Dish, val layers: List<Ing>, val customer: Int)

object Kitchen {
    const val COUNT = 30
    const val DAILY = 0
    val BURGER_EXTRAS = listOf(Ing.CHEESE, Ing.LETTUCE, Ing.TOMATO, Ing.ONION)
    val TOPPINGS = listOf(Ing.PEPPERONI, Ing.MUSHROOM, Ing.OLIVE, Ing.PEPPER)
    val SCOOPS = listOf(Ing.STRAWBERRY, Ing.VANILLA, Ing.CHOCOLATE, Ing.MINT)

    /** Which dishes a level can ask for: one new dish every 5 levels, then all three mixed. */
    fun dishes(level: Int): List<Dish> = when {
        level in 1..5 -> listOf(Dish.BURGER)
        level in 6..10 -> listOf(Dish.PIZZA)
        level in 11..15 -> listOf(Dish.SUNDAE)
        else -> Dish.entries
    }

    fun orderCount(level: Int) = if (level == DAILY) 5 else (3 + (level - 1) / 6).coerceAtMost(6)

    /** How many free choices (extras / toppings / scoops) an order has at this level. */
    private fun extras(level: Int, r: Random): Int {
        val step = if (level == DAILY) 3 else ((level - 1) % 5) + (level - 1) / 10
        return (1 + step / 2 + r.nextInt(2)).coerceIn(1, 4)
    }

    fun order(dish: Dish, level: Int, r: Random, customer: Int): Order {
        val n = extras(level, r)
        val layers = when (dish) {
            Dish.BURGER -> listOf(Ing.BUN_BOTTOM, Ing.PATTY) + List(n) { BURGER_EXTRAS[r.nextInt(BURGER_EXTRAS.size)] }
                .let { e -> if (n >= 3 && r.nextBoolean()) e.take(1) + Ing.PATTY + e.drop(1) else e } + Ing.BUN_TOP
            Dish.PIZZA -> listOf(Ing.DOUGH, Ing.SAUCE, Ing.MOZZARELLA) + TOPPINGS.shuffled(r).take(n.coerceAtMost(3))
            Dish.SUNDAE -> listOf(Ing.CONE) + List(n.coerceAtMost(3)) { SCOOPS[r.nextInt(SCOOPS.size)] } +
                listOf(Ing.SYRUP, Ing.SPRINKLES).filter { r.nextBoolean() } + Ing.CHERRY
        }
        return Order(dish, layers, customer)
    }

    /** The orders of a level ([DAILY] with the date as [day]); always the same for the same level / day. */
    fun level(level: Int, day: Long = 0): List<Order> {
        val r = Random(if (level == DAILY) day * 31 + 7 else level * 7919L)
        val ds = if (level == DAILY) Dish.entries else dishes(level)
        var last = -1
        return List(orderCount(level)) { i ->
            var c = r.nextInt(Customers.COUNT); if (c == last) c = (c + 1) % Customers.COUNT; last = c
            order(if (ds.size == 1) ds[0] else ds[(i + r.nextInt(ds.size)) % ds.size], level, r, c)
        }
    }

    /** 3 stars with no wrong taps, 2 with at most one per order, else 1 (a shift always ends with stars). */
    fun stars(mistakes: Int, orders: Int) = when { mistakes == 0 -> 3; mistakes <= orders -> 2; else -> 1 }
}

object Customers { const val COUNT = 6; val names = listOf("Bear", "Kitty", "Bunny", "Panda", "Fox", "Froggy") }

/** One shift of orders. The child can never fail: wrong taps only bounce off and count as a mistake. */
class Shift(val orders: List<Order>) {
    var index = 0; private set
    val built = mutableListOf<Ing>()
    var mistakes = 0; private set
    var coins = 0; private set

    enum class Tap { ADDED, WRONG, ORDER_DONE, SHIFT_DONE }

    val order get() = orders[index]
    val next: Ing? get() = order.layers.getOrNull(built.size)
    val finished get() = index >= orders.size

    fun tap(ing: Ing): Tap {
        if (finished || ing != next) { mistakes++; return Tap.WRONG }
        built += ing
        if (built.size < order.layers.size) return Tap.ADDED
        coins += 5 + order.layers.size
        built.clear(); index++
        return if (finished) Tap.SHIFT_DONE else Tap.ORDER_DONE
    }

    val stars get() = Kitchen.stars(mistakes, orders.size)
}
