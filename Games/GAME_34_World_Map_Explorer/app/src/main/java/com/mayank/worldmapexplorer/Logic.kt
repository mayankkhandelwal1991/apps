package com.mayank.worldmapexplorer

import kotlin.random.Random

/** A place on the map. Continents are land polygons (lon, lat pairs); oceans are whatever water is left. */
enum class Place(val title: String, val color: Long, val pin: Pair<Float, Float>, val fact: String, val ocean: Boolean = false) {
    NORTH_AMERICA("North America", 0xFFFF8A65, -100f to 45f, "North America goes from the icy Arctic to warm sunny beaches."),
    SOUTH_AMERICA("South America", 0xFF9CCC65, -60f to -12f, "South America has the Amazon, the biggest rainforest in the world."),
    EUROPE("Europe", 0xFFBA68C8, 15f to 50f, "Europe has lots of countries close together."),
    AFRICA("Africa", 0xFFFFD54F, 20f to 5f, "Africa has the biggest hot desert, the Sahara."),
    ASIA("Asia", 0xFFFF7043, 95f to 45f, "Asia is the biggest continent, and the most people live there."),
    AUSTRALIA("Australia", 0xFF4DD0E1, 134f to -25f, "Australia is a continent and a country too."),
    ANTARCTICA("Antarctica", 0xFFECEFF1, 20f to -78f, "Antarctica is the coldest place on Earth."),
    PACIFIC("Pacific Ocean", 0, -140f to 0f, "The Pacific is the biggest and deepest ocean.", true),
    ATLANTIC("Atlantic Ocean", 0, -35f to 20f, "The Atlantic Ocean lies between the Americas and Europe and Africa.", true),
    INDIAN("Indian Ocean", 0, 75f to -20f, "The Indian Ocean is the warmest ocean.", true),
    ARCTIC("Arctic Ocean", 0, -10f to 76f, "The Arctic Ocean is the smallest ocean, and it is often frozen.", true),
    SOUTHERN("Southern Ocean", 0, -100f to -63f, "The Southern Ocean goes all the way around Antarctica.", true);
}

object World {
    const val TOP = 84f; const val BOTTOM = -82f
    private fun p(vararg v: Int) = v.toList().chunked(2).map { it[0].toFloat() to it[1].toFloat() }
    val land: List<Pair<Place, List<Pair<Float, Float>>>> = listOf(
        Place.NORTH_AMERICA to p(-167, 65, -157, 71, -130, 70, -110, 73, -90, 72, -80, 64, -62, 60, -55, 52, -66, 44, -76, 35, -80, 32, -80, 25, -82, 27, -84, 30, -90, 29, -97, 26, -97, 20, -88, 15, -83, 9, -78, 8, -86, 14, -92, 15, -105, 20, -110, 24, -117, 32, -124, 40, -124, 48, -135, 58, -150, 60, -165, 60),
        Place.NORTH_AMERICA to p(-73, 78, -45, 83, -20, 82, -20, 70, -42, 60, -55, 65, -70, 76),
        Place.SOUTH_AMERICA to p(-78, 8, -72, 12, -62, 10, -50, 2, -35, -5, -38, -14, -48, -26, -58, -38, -65, -42, -68, -55, -74, -50, -73, -38, -71, -18, -80, -5, -80, 2),
        Place.EUROPE to p(-10, 36, -9, 43, -1, 46, -4, 48, 2, 51, 8, 54, 8, 57, 5, 61, 14, 68, 26, 71, 40, 68, 60, 68, 60, 50, 50, 46, 40, 42, 28, 41, 26, 38, 22, 36, 18, 40, 12, 44, 8, 44, 3, 42, 0, 38, -5, 36),
        Place.EUROPE to p(-5, 50, 1, 51, -2, 56, -5, 58, -6, 55),
        Place.AFRICA to p(-17, 21, -13, 28, -6, 36, 10, 37, 20, 32, 32, 31, 34, 28, 43, 12, 51, 12, 42, -2, 40, -15, 35, -24, 28, -33, 20, -35, 17, -29, 12, -18, 13, -6, 9, 4, -8, 4, -15, 10, -17, 15),
        Place.AFRICA to p(44, -25, 50, -15, 48, -25),
        Place.ASIA to p(60, 68, 80, 73, 105, 78, 140, 72, 180, 68, 178, 62, 162, 58, 140, 54, 140, 46, 132, 42, 128, 35, 121, 31, 121, 24, 110, 20, 108, 12, 104, 9, 100, 13, 101, 3, 98, 8, 98, 16, 92, 22, 88, 22, 80, 15, 77, 8, 73, 18, 67, 24, 58, 23, 52, 17, 43, 13, 39, 21, 34, 28, 35, 33, 36, 36, 28, 41, 40, 42, 50, 46, 60, 50),
        Place.ASIA to p(130, 31, 141, 36, 142, 43, 140, 41, 135, 34),
        Place.ASIA to p(95, 5, 105, -6, 115, -8, 120, -9, 110, -3, 100, 2),
        Place.ASIA to p(109, 1, 117, 7, 119, 1, 114, -4),
        Place.AUSTRALIA to p(114, -22, 122, -18, 130, -12, 137, -12, 142, -11, 146, -19, 153, -26, 150, -37, 140, -38, 132, -32, 118, -35, 115, -33),
        Place.AUSTRALIA to p(131, -1, 141, -3, 150, -10, 141, -9),
        Place.AUSTRALIA to p(172, -35, 178, -38, 174, -41, 168, -46, 171, -44),
        Place.ANTARCTICA to p(-180, -70, -120, -73, -60, -64, -30, -75, 20, -69, 80, -67, 140, -66, 180, -70, 180, -90, -180, -90),
    )

    private fun inside(poly: List<Pair<Float, Float>>, x: Float, y: Float): Boolean {
        var c = false; var j = poly.size - 1
        for (i in poly.indices) {
            val (xi, yi) = poly[i]; val (xj, yj) = poly[j]
            if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) c = !c
            j = i
        }
        return c
    }

    fun ocean(lon: Float, lat: Float): Place = when {
        lat > 66 -> Place.ARCTIC
        lat < -58 -> Place.SOUTHERN
        (lon in 20f..120f && lat < 25) || (lon in 120f..147f && lat < -12) -> Place.INDIAN
        (lat >= 30 && lon in -80f..20f) || (lat in 8f..30f && lon in -90f..20f) || (lat < 8 && lon in -68f..20f) -> Place.ATLANTIC
        else -> Place.PACIFIC
    }

    /** What is at this longitude / latitude: a continent, or the ocean there. */
    fun at(lon: Float, lat: Float): Place = land.firstOrNull { inside(it.second, lon, lat) }?.first ?: ocean(lon, lat)
}

enum class Kind { NAME, ANIMAL, LANDMARK }

/** A question: find [answer]. [emoji] / [landmark] give the picture for animal and landmark questions. */
class Question(val kind: Kind, val answer: Place, val text: String, val emoji: String = "", val landmark: Landmark? = null)

enum class Landmark(val title: String, val place: Place) {
    PYRAMIDS("the Pyramids of Giza", Place.AFRICA), EIFFEL("the Eiffel Tower", Place.EUROPE), GREAT_WALL("the Great Wall of China", Place.ASIA),
    LIBERTY("the Statue of Liberty", Place.NORTH_AMERICA), OPERA("the Sydney Opera House", Place.AUSTRALIA), MACHU_PICCHU("Machu Picchu", Place.SOUTH_AMERICA),
    TAJ_MAHAL("the Taj Mahal", Place.ASIA), SOUTH_POLE("the South Pole", Place.ANTARCTICA),
}

object Questions {
    val animals = listOf("🦘" to ("kangaroos" to Place.AUSTRALIA), "🐨" to ("koalas" to Place.AUSTRALIA), "🐼" to ("giant pandas" to Place.ASIA),
        "🦒" to ("giraffes" to Place.AFRICA), "🦓" to ("zebras" to Place.AFRICA), "🦙" to ("llamas" to Place.SOUTH_AMERICA),
        "🦝" to ("raccoons" to Place.NORTH_AMERICA), "🐧" to ("emperor penguins" to Place.ANTARCTICA))
    fun name(p: Place) = Question(Kind.NAME, p, "Where is ${if (p.ocean) "the " else ""}${p.title}?")
    fun animal(i: Int) = animals[i].let { (e, a) -> Question(Kind.ANIMAL, a.second, "Where do wild ${a.first} live?", e) }
    fun landmark(l: Landmark) = Question(Kind.LANDMARK, l.place, "Where is ${l.title}?", landmark = l)
}

class Level(val n: Int, val questions: List<Question>, val labels: Boolean)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 5
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 151 + 13 else n * 2_939L)
        val continents = Place.entries.filter { !it.ocean }; val oceans = Place.entries.filter { it.ocean }
        val pool: List<Question> = when {
            k <= 5 -> continents.map { Questions.name(it) }
            k <= 10 -> (continents + oceans.take(3)).map { Questions.name(it) } + Questions.animals.indices.map { Questions.animal(it) }
            k <= 20 -> (continents + oceans).map { Questions.name(it) } + Questions.animals.indices.map { Questions.animal(it) } + Landmark.entries.map { Questions.landmark(it) }
            else -> oceans.map { Questions.name(it) } + Questions.animals.indices.map { Questions.animal(it) } + Landmark.entries.map { Questions.landmark(it) }
        }
        val qs = pool.shuffled(r).distinctBy { it.text }.take(ROUNDS)
        return Level(n, qs, labels = k <= 3)
    }
}

enum class Tap { RIGHT, WRONG, ALL_DONE, IGNORED }

/** Tap the map to answer each question. Each right answer stamps the passport. */
class Trip(val level: Level) {
    var round = 0; private set
    var mistakes = 0; private set
    val stamps = mutableListOf<Place>()
    val question get() = level.questions.getOrNull(round)
    val done get() = round >= level.questions.size

    fun tap(lon: Float, lat: Float): Pair<Tap, Place> {
        val at = World.at(lon, lat)
        val q = question ?: return Tap.IGNORED to at
        if (at != q.answer) { mistakes++; return Tap.WRONG to at }
        stamps += at; round++
        return (if (done) Tap.ALL_DONE else Tap.RIGHT) to at
    }

    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
