package com.mayank.happypetworld

import kotlin.math.roundToInt

/** Hats and room colours the pet can get with coins. Index 0 of each is free and owned from the start. */
object Shop {
    data class Item(val id: String, val name: String, val price: Int, val level: Int)
    val hats = listOf(
        Item("hat_none", "No hat", 0, 1), Item("hat_party", "Party hat", 15, 1), Item("hat_bow", "Pink bow", 20, 2),
        Item("hat_cap", "Sun cap", 30, 3), Item("hat_flower", "Flower", 35, 4), Item("hat_crown", "Crown", 60, 5),
    )
    val rooms = listOf(
        Item("room_sky", "Sky blue", 0, 1), Item("room_peach", "Peach", 20, 2), Item("room_mint", "Mint", 25, 3),
        Item("room_lilac", "Lilac", 30, 4), Item("room_night", "Starry", 50, 5),
    )
    val all = hats + rooms
    fun item(id: String) = all.first { it.id == id }
}

object Foods {
    data class Food(val name: String, val fill: Int)
    val all = listOf(Food("Apple", 20), Food("Carrot", 20), Food("Treat", 15), Food("Cookie", 10))
}

/**
 * The pet. Needs are 0..100 and drop slowly while time passes, but never below [FLOOR]: the pet only gets hungry,
 * sleepy or a bit muddy, it never falls ill. Caring gives love points (levels) and coins.
 */
data class Pet(
    val kind: Int = 0, val name: String = "Buddy",
    val hunger: Int = 80, val clean: Int = 80, val fun_: Int = 80, val energy: Int = 80,
    val coins: Int = 10, val love: Int = 0,
    val owned: Set<String> = setOf("hat_none", "room_sky"), val hat: String = "hat_none", val room: String = "room_sky",
    val updated: Long = 0L, val giftDay: Long = -1L,
) {
    companion object {
        const val FLOOR = 10
        const val LOVE_PER_LEVEL = 40
        /** Points lost per hour away. */
        const val HUNGER_H = 8; const val CLEAN_H = 5; const val FUN_H = 7; const val ENERGY_H = 4

        fun decode(s: String): Pet? = runCatching {
            val m = s.split(";").associate { it.substringBefore("=") to it.substringAfter("=") }
            Pet(m.getValue("kind").toInt(), m.getValue("name"), m.getValue("hunger").toInt(), m.getValue("clean").toInt(),
                m.getValue("fun").toInt(), m.getValue("energy").toInt(), m.getValue("coins").toInt(), m.getValue("love").toInt(),
                m.getValue("owned").split(",").filter { it.isNotBlank() }.toSet(), m.getValue("hat"), m.getValue("room"),
                m.getValue("updated").toLong(), m.getValue("gift").toLong())
        }.getOrNull()
    }

    fun encode() = "kind=$kind;name=$name;hunger=$hunger;clean=$clean;fun=$fun_;energy=$energy;coins=$coins;love=$love;" +
        "owned=${owned.joinToString(",")};hat=$hat;room=$room;updated=$updated;gift=$giftDay"

    val level get() = 1 + love / LOVE_PER_LEVEL
    val mood get() = (hunger + clean + fun_ + energy) / 4
    /** The need the pet would like help with most, or null when all are fine. */
    val wish: String? get() = listOf("hungry" to hunger, "muddy" to clean, "bored" to fun_, "sleepy" to energy).minBy { it.second }.takeIf { it.second < 45 }?.first

    private fun c(v: Int) = v.coerceIn(FLOOR, 100)

    /** Needs after [now] (ms); time going backwards (clock change) is ignored. */
    fun passTime(now: Long): Pet {
        if (updated == 0L || now <= updated) return copy(updated = now)
        val h = (now - updated) / 3_600_000.0
        if (h < 0.25) return this                       // short visits: keep the clock running from the old time
        fun d(v: Int, perHour: Int) = c(v - (perHour * h).roundToInt())
        return copy(hunger = d(hunger, HUNGER_H), clean = d(clean, CLEAN_H), fun_ = d(fun_, FUN_H), energy = d(energy, ENERGY_H), updated = now)
    }

    private fun reward(needBefore: Int, coins: Int, love: Int) = if (needBefore < 95) copy(coins = this.coins + coins, love = this.love + love) else this

    fun feed(food: Foods.Food): Pet = reward(hunger, 1, 2).copy(hunger = c(hunger + food.fill))
    fun washed(): Pet = reward(clean, 3, 5).copy(clean = 100)
    fun caught(): Pet = reward(fun_, 1, 2).copy(fun_ = c(fun_ + 12), energy = c(energy - 3))
    fun rest(points: Int): Pet = copy(energy = c(energy + points))
    fun woke(): Pet = if (energy >= 90) copy(love = love + 4, coins = coins + 2) else this
    fun petted(): Pet = copy(fun_ = c(fun_ + 2))

    fun canBuy(id: String) = id !in owned && coins >= Shop.item(id).price && level >= Shop.item(id).level
    fun buy(id: String): Pet = if (canBuy(id)) copy(coins = coins - Shop.item(id).price, owned = owned + id) else this
    fun wear(id: String): Pet = if (id !in owned) this else if (id.startsWith("hat")) copy(hat = id) else copy(room = id)

    fun giftReady(day: Long) = giftDay != day
    fun openGift(day: Long): Pet = if (giftReady(day)) copy(coins = coins + 10, giftDay = day) else this
}

object Pets {
    val kinds = listOf("Puppy", "Kitten", "Bunny")
    val names = listOf("Buddy", "Luna", "Coco", "Max", "Mimi", "Pip", "Bella", "Teddy")
}
