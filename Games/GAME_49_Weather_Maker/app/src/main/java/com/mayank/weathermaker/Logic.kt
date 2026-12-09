package com.mayank.weathermaker

import kotlin.random.Random

enum class Weather(val title: String, val emoji: String, val needs: String, val fact: String) {
    SUNNY("sunny", "☀️", "Sunny weather needs no clouds and a calm sky.", "The Sun warms the land and the sea."),
    CLOUDY("cloudy", "☁️", "Cloudy weather needs a few clouds and not too much wind.", "Clouds are made of tiny drops of water."),
    RAIN("rainy", "🌧️", "Rain needs lots of clouds and warm enough air.", "When cloud drops join up and get heavy, they fall as rain."),
    SNOW("snowy", "🌨️", "Snow needs lots of clouds and very cold air.", "Snow is rain that freezes into ice crystals. No two snowflakes are the same!"),
    STORM("stormy", "⛈️", "A storm needs lots of clouds, warm air and strong wind.", "Lightning is a giant spark. Thunder is the sound it makes."),
    WINDY("windy", "🌬️", "Windy weather needs strong wind and only a few clouds.", "Wind is air moving from one place to another."),
    FOG("foggy", "🌫️", "Fog needs a little cloud, cold air and no wind at all.", "Fog is a cloud sitting right down on the ground."),
    RAINBOW("rainbow", "🌈", "A rainbow needs some clouds for rain and lots of sunshine.", "Sunlight shining through raindrops splits into seven colours."),
}

/** Three dials, each 0..4. */
data class Dials(val heat: Int, val clouds: Int, val wind: Int)

object Sky {
    const val MAX = 4
    fun weather(d: Dials): Weather = when {
        d.clouds >= 3 && d.heat <= 1 -> Weather.SNOW
        d.clouds >= 3 && d.wind >= 3 -> Weather.STORM
        d.clouds >= 3 -> Weather.RAIN
        d.clouds == 2 && d.heat >= 3 && d.wind <= 2 -> Weather.RAINBOW
        d.clouds in 1..2 && d.heat <= 1 && d.wind == 0 -> Weather.FOG
        d.wind >= 3 -> Weather.WINDY
        d.clouds in 1..2 -> Weather.CLOUDY
        else -> Weather.SUNNY
    }
}

/** What to take for the weather. Emoji are Unicode 11 or older. */
enum class Gear(val title: String, val emoji: String, val goodFor: Weather) {
    SUNGLASSES("sunglasses and sun cream", "🕶️", Weather.SUNNY), UMBRELLA("an umbrella", "☂️", Weather.RAIN), SCARF("a scarf and gloves", "🧣", Weather.SNOW),
    HOUSE("stay safe indoors", "🏠", Weather.STORM), TORCH("a torch and bright clothes", "🔦", Weather.FOG), COAT("a coat to keep the wind out", "🧥", Weather.WINDY),
}

sealed class Task {
    class Make(val target: Weather, val start: Dials) : Task()
    class Wear(val weather: Weather, val options: List<Gear>) : Task() { val answer get() = options.first { it.goodFor == weather } }
}

class Level(val n: Int, val tasks: List<Task>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val TASKS = 5
    fun pool(k: Int) = when {
        k <= 5 -> listOf(Weather.SUNNY, Weather.CLOUDY, Weather.RAIN)
        k <= 12 -> listOf(Weather.SUNNY, Weather.CLOUDY, Weather.RAIN, Weather.SNOW, Weather.WINDY)
        k <= 20 -> listOf(Weather.RAIN, Weather.SNOW, Weather.WINDY, Weather.STORM, Weather.FOG, Weather.CLOUDY)
        else -> Weather.entries.filter { it != Weather.SUNNY }
    }
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 18 else n
        val r = Random(if (n == DAILY) day * 523 + 3 else n * 4_421L)
        val pool = pool(k)
        val gearWeathers = Gear.entries.map { it.goodFor }.filter { it in pool || k > 6 }
        val tasks = mutableListOf<Task>()
        var last: Weather? = null
        for (i in 0 until TASKS) {
            if (k > 3 && i % 2 == 1) {
                val w = gearWeathers.random(r)
                val right = Gear.entries.first { it.goodFor == w }
                val opts = (listOf(right) + Gear.entries.filter { it != right }.shuffled(r).take(2)).shuffled(r)
                tasks += Task.Wear(w, opts)
            } else {
                var w: Weather; do { w = pool.random(r) } while (w == last); last = w
                val start = if (Sky.weather(Dials(2, 0, 1)) != w) Dials(2, 0, 1) else Dials(2, 3, 1)
                tasks += Task.Make(w, start)
            }
        }
        return Level(n, tasks)
    }
}

enum class Check { RIGHT, WRONG, IGNORED }

class Studio(val level: Level) {
    var index = 0; private set
    var mistakes = 0; private set
    var dials = (level.tasks.first() as? Task.Make)?.start ?: Dials(2, 0, 1); private set
    val task get() = level.tasks.getOrNull(index)
    val done get() = index >= level.tasks.size
    val weather get() = Sky.weather(dials)

    fun set(heat: Int = dials.heat, clouds: Int = dials.clouds, wind: Int = dials.wind) {
        if (task !is Task.Make) return
        dials = Dials(heat.coerceIn(0, Sky.MAX), clouds.coerceIn(0, Sky.MAX), wind.coerceIn(0, Sky.MAX))
    }

    fun check(): Check {
        val t = task as? Task.Make ?: return Check.IGNORED
        if (weather != t.target) { mistakes++; return Check.WRONG }
        next(); return Check.RIGHT
    }

    fun wear(g: Gear): Check {
        val t = task as? Task.Wear ?: return Check.IGNORED
        if (g !in t.options) return Check.IGNORED
        if (g != t.answer) { mistakes++; return Check.WRONG }
        next(); return Check.RIGHT
    }

    private fun next() { index++; (task as? Task.Make)?.let { dials = it.start } }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }

    companion object {
        /** A dial setting that makes [w], for hints and tests. */
        fun recipe(w: Weather): Dials = when (w) {
            Weather.SUNNY -> Dials(3, 0, 1); Weather.CLOUDY -> Dials(2, 2, 1); Weather.RAIN -> Dials(2, 4, 1); Weather.SNOW -> Dials(0, 4, 1)
            Weather.STORM -> Dials(3, 4, 4); Weather.WINDY -> Dials(2, 1, 4); Weather.FOG -> Dials(0, 2, 0); Weather.RAINBOW -> Dials(4, 2, 1)
        }
    }
}
