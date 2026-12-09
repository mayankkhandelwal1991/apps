package com.mayank.gkquiz

import kotlin.random.Random

enum class Topic(val title: String, val emoji: String) {
    SCIENCE("Science", "🔬"), NATURE("Nature", "🌿"), SPACE("Space", "🚀"), GEOGRAPHY("Geography", "🌍"), HISTORY("History", "🏛️")
}

/** A question; the first option is always the right one (they are shuffled for display). [tier] 1 easy .. 3 hard. */
class Q(val id: Int, val topic: Topic, val tier: Int, val text: String, val options: List<String>) { val answer get() = options[0] }

private var nextId = 0
private fun q(t: Topic, tier: Int, text: String, vararg o: String) = Q(nextId++, t, tier, text, o.toList())

val BANK: List<Q> = listOf(
    // science
    q(Topic.SCIENCE, 1, "What do plants need from the sky to grow?", "Sunlight", "Moonlight", "Rainbows"),
    q(Topic.SCIENCE, 1, "Ice is water that is...", "Frozen", "Boiling", "Dry"),
    q(Topic.SCIENCE, 1, "Which sense uses your nose?", "Smell", "Taste", "Hearing"),
    q(Topic.SCIENCE, 1, "What do bees make?", "Honey", "Milk", "Silk"),
    q(Topic.SCIENCE, 2, "Which gas do we breathe in to live?", "Oxygen", "Helium", "Smoke"),
    q(Topic.SCIENCE, 2, "A magnet pulls on things made of...", "Iron", "Wood", "Plastic"),
    q(Topic.SCIENCE, 2, "Which part of your body pumps blood?", "Heart", "Lungs", "Stomach"),
    q(Topic.SCIENCE, 2, "Water boils at...", "100 °C", "50 °C", "10 °C"),
    q(Topic.SCIENCE, 3, "What is H₂O?", "Water", "Salt", "Air"),
    q(Topic.SCIENCE, 3, "Plants make their food by...", "Photosynthesis", "Digestion", "Evaporation"),
    q(Topic.SCIENCE, 3, "Which force pulls things down to the ground?", "Gravity", "Magnetism", "Friction"),
    q(Topic.SCIENCE, 3, "Which blood cells fight germs?", "White cells", "Red cells", "Blue cells"),
    q(Topic.SCIENCE, 3, "About how many bones does a grown-up have?", "206", "50", "1,000"),
    // nature
    q(Topic.NATURE, 1, "A baby frog is called a...", "Tadpole", "Cub", "Chick"),
    q(Topic.NATURE, 1, "Which animal has a trunk?", "Elephant", "Giraffe", "Zebra"),
    q(Topic.NATURE, 1, "How many legs does a spider have?", "8", "6", "4"),
    q(Topic.NATURE, 1, "Which bird cannot fly?", "Penguin", "Eagle", "Parrot"),
    q(Topic.NATURE, 2, "Which is the tallest animal?", "Giraffe", "Elephant", "Horse"),
    q(Topic.NATURE, 2, "What does a caterpillar turn into?", "Butterfly", "Bee", "Bird"),
    q(Topic.NATURE, 2, "Which of these is a mammal?", "Whale", "Shark", "Octopus"),
    q(Topic.NATURE, 2, "Which is the fastest land animal?", "Cheetah", "Lion", "Horse"),
    q(Topic.NATURE, 3, "Bats find their way in the dark using...", "Echoes", "Smell", "Light"),
    q(Topic.NATURE, 3, "Which is the largest animal ever known?", "Blue whale", "Elephant", "T. rex"),
    q(Topic.NATURE, 3, "How many hearts does an octopus have?", "3", "1", "8"),
    q(Topic.NATURE, 3, "An animal that eats only plants is a...", "Herbivore", "Carnivore", "Predator"),
    // space
    q(Topic.SPACE, 1, "Which planet do we live on?", "Earth", "Mars", "Jupiter"),
    q(Topic.SPACE, 1, "The Sun is a...", "Star", "Planet", "Moon"),
    q(Topic.SPACE, 1, "What seems to change shape in the night sky each month?", "The Moon", "The Sun", "A rainbow"),
    q(Topic.SPACE, 2, "Which planet is called the Red Planet?", "Mars", "Venus", "Jupiter"),
    q(Topic.SPACE, 2, "Which is the biggest planet?", "Jupiter", "Earth", "Mars"),
    q(Topic.SPACE, 2, "Who was the first person to walk on the Moon?", "Neil Armstrong", "Yuri Gagarin", "Isaac Newton"),
    q(Topic.SPACE, 2, "How long does Earth take to go round the Sun?", "One year", "One day", "One month"),
    q(Topic.SPACE, 3, "Which planet has the most famous rings?", "Saturn", "Mercury", "Mars"),
    q(Topic.SPACE, 3, "Which planet is closest to the Sun?", "Mercury", "Venus", "Earth"),
    q(Topic.SPACE, 3, "A group of stars that makes a picture is a...", "Constellation", "Comet", "Crater"),
    q(Topic.SPACE, 3, "Sunlight reaches Earth in about...", "8 minutes", "8 seconds", "8 days"),
    // geography
    q(Topic.GEOGRAPHY, 1, "A very big, high hill is a...", "Mountain", "Valley", "River"),
    q(Topic.GEOGRAPHY, 1, "Where is it coldest on Earth?", "At the poles", "At the equator", "In a desert"),
    q(Topic.GEOGRAPHY, 1, "What is a large area of sand with very little rain?", "Desert", "Forest", "Lake"),
    q(Topic.GEOGRAPHY, 2, "Which is the biggest ocean?", "Pacific", "Atlantic", "Indian"),
    q(Topic.GEOGRAPHY, 2, "How many continents are there?", "7", "5", "9"),
    q(Topic.GEOGRAPHY, 2, "What is the capital of India?", "New Delhi", "Mumbai", "Kolkata"),
    q(Topic.GEOGRAPHY, 2, "What is the capital of France?", "Paris", "Rome", "Madrid"),
    q(Topic.GEOGRAPHY, 2, "Which river flows through Egypt?", "Nile", "Amazon", "Danube"),
    q(Topic.GEOGRAPHY, 3, "Which is the highest mountain above sea level?", "Mount Everest", "Kilimanjaro", "Mont Blanc"),
    q(Topic.GEOGRAPHY, 3, "What is the capital of Australia?", "Canberra", "Sydney", "Melbourne"),
    q(Topic.GEOGRAPHY, 3, "What is the capital of Japan?", "Tokyo", "Beijing", "Seoul"),
    q(Topic.GEOGRAPHY, 3, "Which imaginary line runs round the middle of Earth?", "The equator", "The North Pole", "The date line"),
    q(Topic.GEOGRAPHY, 3, "Which is the largest hot desert?", "Sahara", "Gobi", "Thar"),
    // history
    q(Topic.HISTORY, 1, "Long ago, knights lived in...", "Castles", "Skyscrapers", "Igloos"),
    q(Topic.HISTORY, 1, "Before electric lights, people lit their homes with...", "Candles", "Phones", "Televisions"),
    q(Topic.HISTORY, 1, "Which giant reptiles lived millions of years ago?", "Dinosaurs", "Dragons", "Robots"),
    q(Topic.HISTORY, 2, "Who built the Great Pyramids?", "Ancient Egyptians", "Romans", "Vikings"),
    q(Topic.HISTORY, 2, "Who was the first person to fly into space?", "Yuri Gagarin", "Neil Armstrong", "Amelia Earhart"),
    q(Topic.HISTORY, 2, "The Wright brothers built and flew the first...", "Powered aeroplane", "Car", "Train"),
    q(Topic.HISTORY, 2, "The Great Wall was built in...", "China", "Egypt", "Peru"),
    q(Topic.HISTORY, 2, "Mahatma Gandhi led India's peaceful struggle for...", "Independence", "The Olympics", "Space travel"),
    q(Topic.HISTORY, 3, "Who painted the Mona Lisa?", "Leonardo da Vinci", "Pablo Picasso", "Vincent van Gogh"),
    q(Topic.HISTORY, 3, "Which people built Machu Picchu?", "The Inca", "The Aztecs", "The Romans"),
    q(Topic.HISTORY, 3, "The Olympic Games began in ancient...", "Greece", "China", "Egypt"),
    q(Topic.HISTORY, 3, "Who was the first woman to win a Nobel Prize?", "Marie Curie", "Florence Nightingale", "Rosa Parks"),
)

enum class Square { START, QUESTION, BOOST, FINISH }

class Level(val n: Int, val squares: List<Square>, val topics: List<Topic?>, val maxTier: Int, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val SIZE = 30
    const val COLS = 5
    const val ROWS = 6
    const val BOOST = 3
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 18 else n
        val seed = if (n == DAILY) day * 677 + 41 else n * 8_101L
        val r = Random(seed)
        val tier = when { k <= 8 -> 1; k <= 18 -> 2; else -> 3 }
        val squares = List(SIZE) { i ->
            when { i == 0 -> Square.START; i == SIZE - 1 -> Square.FINISH; i % 6 == 4 && i < SIZE - 5 -> Square.BOOST; else -> Square.QUESTION }
        }
        val topics = squares.mapIndexed { i, s -> if (s == Square.QUESTION) Topic.entries[(i + r.nextInt(5)) % 5] else null }
        return Level(n, squares, topics, tier, seed)
    }
}

enum class Step { MOVED, ASK, BOOSTED, FINISHED, RIGHT, WRONG, IGNORED }

class Trip(val level: Level) {
    private val dice = Random(level.seed * 31 + 7)
    private val asked = mutableSetOf<Int>()
    private val qr = Random(level.seed * 17 + 3)
    var pos = 0; private set
    var lastRoll = 0; private set
    var question: Q? = null; private set
    var right = 0; private set
    var wrong = 0; private set
    var rolls = 0; private set
    val done get() = pos == Levels.SIZE - 1 && question == null

    /** Rolls the die and moves; returns what the landing square does. */
    fun roll(): Step {
        if (question != null || done) return Step.IGNORED
        lastRoll = 1 + dice.nextInt(6); rolls++
        pos = minOf(pos + lastRoll, Levels.SIZE - 1)
        return land()
    }

    private fun land(): Step = when (level.squares[pos]) {
        Square.QUESTION -> { question = pick(level.topics[pos]!!); Step.ASK }
        Square.BOOST -> { pos = minOf(pos + Levels.BOOST, Levels.SIZE - 1); if (level.squares[pos] == Square.QUESTION) { question = pick(level.topics[pos]!!); Step.ASK } else Step.BOOSTED }
        Square.FINISH -> Step.FINISHED
        Square.START -> Step.MOVED
    }

    private fun pick(t: Topic): Q {
        val fits = BANK.filter { it.topic == t && it.tier <= level.maxTier && it.id !in asked }
        val pool = fits.filter { it.tier == level.maxTier }.ifEmpty { fits }.ifEmpty { BANK.filter { it.topic == t && it.tier <= level.maxTier } }
        return pool[qr.nextInt(pool.size)].also { asked += it.id }
    }

    fun answer(choice: String): Step {
        val q = question ?: return Step.IGNORED
        question = null
        return if (choice == q.answer) { right++; Step.RIGHT } else { wrong++; Step.WRONG }
    }

    val stars get() = (right + wrong).let { t -> if (t == 0) 3 else when { right * 10 >= t * 9 -> 3; right * 10 >= t * 6 -> 2; else -> 1 } }
}
