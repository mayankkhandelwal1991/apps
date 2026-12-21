package com.mayank.gamekit

/** Animated backdrop. */
enum class Scene { HILLS, SEA, SPACE, CANDY, CITY, FOREST, DESERT, LAB, PARTY, KITCHEN, SKY, PAPER }

/** How the levels are laid out on the level screen. */
enum class MapStyle { WINDING, TRAIL, HONEY, ISLANDS, TICKETS, TRAIN, SHELF, PLANETS, STEPS }

enum class NodeShape { CIRCLE, HEX, FLOWER, BADGE, GEM, SQUARE, CLOUD, EGG }

enum class HomeStyle { ORBIT, SIGN, STAGE, SHEET, POSTER }

enum class WinStyle { CONFETTI, FIREWORKS, BALLOONS, STARS, BUBBLES, RAIN }

enum class LoseStyle { CLOUD, DIZZY, SLEEPY }

/** The design of one game: with its own palette and logo this makes every game look different.
 *  [decor]: emoji that belong to the game (only old ones, Android 8 must be able to draw them). */
data class Look(
    val scene: Scene, val map: MapStyle, val node: NodeShape, val home: HomeStyle,
    val win: WinStyle, val lose: LoseStyle, val mapName: String, val decor: List<String>,
)

object Looks {
    private val default = Look(Scene.SKY, MapStyle.TRAIL, NodeShape.CIRCLE, HomeStyle.ORBIT, WinStyle.CONFETTI, LoseStyle.CLOUD, "Levels", listOf("⭐", "🎈", "🌟"))

    fun of(pkg: String): Look = table[pkg.removeSuffix(".debug").substringAfterLast('.')] ?: default

    private fun l(s: Scene, m: MapStyle, n: NodeShape, h: HomeStyle, w: WinStyle, o: LoseStyle, name: String, decor: String) =
        Look(s, m, n, h, w, o, name, decor.split(" "))

    internal val table: Map<String, Look> = mapOf(
        "colorsortkids" to l(Scene.LAB, MapStyle.SHELF, NodeShape.CIRCLE, HomeStyle.ORBIT, WinStyle.BUBBLES, LoseStyle.DIZZY, "Colour shelf", "🔴 🔵 💜 💛"),
        "happypetworld" to l(Scene.HILLS, MapStyle.TRAIL, NodeShape.FLOWER, HomeStyle.SHEET, WinStyle.RAIN, LoseStyle.SLEEPY, "Pet park", "🐾 🍖 🎾 💖"),
        "fruitmatchmania" to l(Scene.HILLS, MapStyle.WINDING, NodeShape.BADGE, HomeStyle.STAGE, WinStyle.RAIN, LoseStyle.CLOUD, "Fruit road", "🍓 🍌 🍇 🍊"),
        "brainykidsacademy" to l(Scene.PAPER, MapStyle.SHELF, NodeShape.SQUARE, HomeStyle.SIGN, WinStyle.STARS, LoseStyle.SLEEPY, "Library", "📚 ✏️ 🍎 🎓"),
        "littlecarracing" to l(Scene.CITY, MapStyle.TRAIL, NodeShape.SQUARE, HomeStyle.POSTER, WinStyle.CONFETTI, LoseStyle.DIZZY, "Race track", "🏁 🚗 🚦 🏆"),
        "magicdrawingkids" to l(Scene.PAPER, MapStyle.TICKETS, NodeShape.CLOUD, HomeStyle.SHEET, WinStyle.CONFETTI, LoseStyle.SLEEPY, "Art book", "🎨 🖍️ 🌈 ⭐"),
        "animalrescuepuzzle" to l(Scene.FOREST, MapStyle.WINDING, NodeShape.FLOWER, HomeStyle.SIGN, WinStyle.RAIN, LoseStyle.SLEEPY, "Forest path", "🐾 🌼 🏡 💚"),
        "bubblepopfriends" to l(Scene.SEA, MapStyle.HONEY, NodeShape.CIRCLE, HomeStyle.ORBIT, WinStyle.BUBBLES, LoseStyle.CLOUD, "Bubble bay", "🐤 💙 🐚 💛"),
        "sweetcandysort" to l(Scene.CANDY, MapStyle.SHELF, NodeShape.BADGE, HomeStyle.STAGE, WinStyle.RAIN, LoseStyle.CLOUD, "Candy shop", "🍬 🍭 🍩 🍫"),
        "tinychefworld" to l(Scene.KITCHEN, MapStyle.TICKETS, NodeShape.SQUARE, HomeStyle.SIGN, WinStyle.CONFETTI, LoseStyle.DIZZY, "Order tickets", "🍔 🍕 🍦 🍟"),
        "jigsawpuzzlekids" to l(Scene.PARTY, MapStyle.STEPS, NodeShape.SQUARE, HomeStyle.POSTER, WinStyle.CONFETTI, LoseStyle.SLEEPY, "Puzzle steps", "🖼️ 🌟 🎁 🎈"),
        "babypianomusic" to l(Scene.PARTY, MapStyle.SHELF, NodeShape.CIRCLE, HomeStyle.STAGE, WinStyle.STARS, LoseStyle.SLEEPY, "Song book", "🎵 🎶 🎺 🥁"),
        "abctracing" to l(Scene.PAPER, MapStyle.TRAIN, NodeShape.SQUARE, HomeStyle.SHEET, WinStyle.STARS, LoseStyle.SLEEPY, "Letter train", "✏️ 🍎 🐝 ⭐"),
        "dottodotpictures" to l(Scene.PAPER, MapStyle.TRAIL, NodeShape.CIRCLE, HomeStyle.POSTER, WinStyle.FIREWORKS, LoseStyle.CLOUD, "Dot trail", "✏️ 🌟 🦋 🌙"),
        "hiddenobjectsfun" to l(Scene.CITY, MapStyle.TICKETS, NodeShape.GEM, HomeStyle.ORBIT, WinStyle.STARS, LoseStyle.DIZZY, "Case files", "🔍 🔑 👓 🎩"),
        "spotthedifference" to l(Scene.HILLS, MapStyle.TICKETS, NodeShape.CLOUD, HomeStyle.SHEET, WinStyle.BALLOONS, LoseStyle.DIZZY, "Picture pairs", "👀 🦋 🌻 🐞"),
        "mazeexplorer" to l(Scene.FOREST, MapStyle.STEPS, NodeShape.HEX, HomeStyle.SIGN, WinStyle.STARS, LoseStyle.DIZZY, "Maze map", "🐭 🧀 🌿 🗝️"),
        "dressupfriends" to l(Scene.PARTY, MapStyle.TRAIL, NodeShape.FLOWER, HomeStyle.STAGE, WinStyle.RAIN, LoseStyle.SLEEPY, "Fashion walk", "👗 👒 👠 🎀"),
        "littlegarden" to l(Scene.HILLS, MapStyle.SHELF, NodeShape.FLOWER, HomeStyle.POSTER, WinStyle.RAIN, LoseStyle.CLOUD, "Garden beds", "🌻 🌷 🐝 🌱"),
        "fishingfun" to l(Scene.SEA, MapStyle.ISLANDS, NodeShape.EGG, HomeStyle.SHEET, WinStyle.BUBBLES, LoseStyle.SLEEPY, "Fishing spots", "🐟 🐠 🦀 ⚓"),
        "molepop" to l(Scene.HILLS, MapStyle.HONEY, NodeShape.EGG, HomeStyle.SIGN, WinStyle.STARS, LoseStyle.DIZZY, "Mole meadow", "🐹 🌼 🔨 🥕"),
        "towerstack" to l(Scene.CITY, MapStyle.STEPS, NodeShape.SQUARE, HomeStyle.STAGE, WinStyle.FIREWORKS, LoseStyle.DIZZY, "Building site", "🏗️ 🔨 🏢 🚧"),
        "skyhop" to l(Scene.SKY, MapStyle.WINDING, NodeShape.CLOUD, HomeStyle.ORBIT, WinStyle.BALLOONS, LoseStyle.DIZZY, "Cloud path", "🐤 🎈 🌈 ☁️"),
        "slidepuzzle" to l(Scene.LAB, MapStyle.STEPS, NodeShape.GEM, HomeStyle.SHEET, WinStyle.CONFETTI, LoseStyle.SLEEPY, "Sliding steps", "🖼️ 🔷 🔶 ⭐"),
        "colorecho" to l(Scene.FOREST, MapStyle.TRAIL, NodeShape.EGG, HomeStyle.STAGE, WinStyle.STARS, LoseStyle.SLEEPY, "Song branches", "🐦 🎵 🎶 🌺"),
        "animaldoctor" to l(Scene.CITY, MapStyle.TICKETS, NodeShape.CIRCLE, HomeStyle.ORBIT, WinStyle.RAIN, LoseStyle.SLEEPY, "Waiting room", "🐶 🐱 💊 💖"),
        "shapebuilder" to l(Scene.LAB, MapStyle.HONEY, NodeShape.HEX, HomeStyle.POSTER, WinStyle.CONFETTI, LoseStyle.CLOUD, "Shape wall", "🔺 🔷 🔴 ⭐"),
        "minigolf" to l(Scene.HILLS, MapStyle.ISLANDS, NodeShape.CIRCLE, HomeStyle.SIGN, WinStyle.FIREWORKS, LoseStyle.CLOUD, "Golf course", "⛳ 🏌️ 🌳 🦆"),
        "rocketlander" to l(Scene.SPACE, MapStyle.PLANETS, NodeShape.CIRCLE, HomeStyle.POSTER, WinStyle.FIREWORKS, LoseStyle.DIZZY, "Landing pads", "🚀 🌙 ⭐ 👽"),
        "wordbuilder" to l(Scene.PAPER, MapStyle.STEPS, NodeShape.SQUARE, HomeStyle.ORBIT, WinStyle.STARS, LoseStyle.SLEEPY, "Word blocks", "🔤 🐱 🍎 🚗"),
        "solarsystemexplorer" to l(Scene.SPACE, MapStyle.PLANETS, NodeShape.BADGE, HomeStyle.ORBIT, WinStyle.STARS, LoseStyle.SLEEPY, "Star chart", "🌍 🌙 ☄️ 🛰️"),
        "humanbodylab" to l(Scene.LAB, MapStyle.TICKETS, NodeShape.EGG, HomeStyle.SHEET, WinStyle.BUBBLES, LoseStyle.SLEEPY, "Patient cards", "💪 👂 👃 💙"),
        "animalhomes" to l(Scene.SKY, MapStyle.ISLANDS, NodeShape.CLOUD, HomeStyle.STAGE, WinStyle.BALLOONS, LoseStyle.CLOUD, "Homes map", "🎈 🐧 🦁 🐘"),
        "worldmapexplorer" to l(Scene.SEA, MapStyle.TRAIL, NodeShape.BADGE, HomeStyle.POSTER, WinStyle.CONFETTI, LoseStyle.CLOUD, "Flight plan", "✈️ 🗺️ 🌍 🎒"),
        "dinodig" to l(Scene.DESERT, MapStyle.WINDING, NodeShape.EGG, HomeStyle.SIGN, WinStyle.RAIN, LoseStyle.DIZZY, "Dig sites", "🥚 🌴 🌋 🔨"),
        "sinkorfloat" to l(Scene.SEA, MapStyle.SHELF, NodeShape.CIRCLE, HomeStyle.SHEET, WinStyle.BUBBLES, LoseStyle.CLOUD, "Water tanks", "⚓ 🏀 🔑 🍏"),
        "circuitbuilder" to l(Scene.LAB, MapStyle.TRAIL, NodeShape.HEX, HomeStyle.STAGE, WinStyle.FIREWORKS, LoseStyle.SLEEPY, "Wire board", "💡 🔋 🔌 ⚡"),
        "foodchain" to l(Scene.FOREST, MapStyle.HONEY, NodeShape.FLOWER, HomeStyle.POSTER, WinStyle.STARS, LoseStyle.SLEEPY, "Wild wood", "🦊 🐰 🥕 🦉"),
        "watercycle" to l(Scene.SKY, MapStyle.STEPS, NodeShape.EGG, HomeStyle.ORBIT, WinStyle.BUBBLES, LoseStyle.CLOUD, "River steps", "💧 ☁️ ☀️ 🌊"),
        "timemachine" to l(Scene.SPACE, MapStyle.TRAIN, NodeShape.GEM, HomeStyle.STAGE, WinStyle.FIREWORKS, LoseStyle.DIZZY, "Time line", "⏳ 🏰 🚂 👑"),
        "monumentbuilder" to l(Scene.DESERT, MapStyle.ISLANDS, NodeShape.GEM, HomeStyle.POSTER, WinStyle.FIREWORKS, LoseStyle.CLOUD, "World wonders", "🗽 🗼 🏰 🗿"),
        "clockmaster" to l(Scene.PARTY, MapStyle.TICKETS, NodeShape.BADGE, HomeStyle.SIGN, WinStyle.CONFETTI, LoseStyle.SLEEPY, "Clock tower", "⏰ ⌚ 🌞 🌙"),
        "coinshop" to l(Scene.CITY, MapStyle.SHELF, NodeShape.GEM, HomeStyle.SIGN, WinStyle.STARS, LoseStyle.CLOUD, "Shop shelves", "💰 🛒 🍞 🎁"),
        "numberfrog" to l(Scene.SEA, MapStyle.WINDING, NodeShape.FLOWER, HomeStyle.STAGE, WinStyle.BUBBLES, LoseStyle.CLOUD, "Lily pads", "🐸 🌿 🐞 🌸"),
        "fractionpizza" to l(Scene.KITCHEN, MapStyle.TRAIL, NodeShape.CIRCLE, HomeStyle.ORBIT, WinStyle.RAIN, LoseStyle.DIZZY, "Pizza street", "🍕 🍅 🍄 🧀"),
        "balancescale" to l(Scene.PARTY, MapStyle.HONEY, NodeShape.GEM, HomeStyle.SHEET, WinStyle.CONFETTI, LoseStyle.DIZZY, "Weigh station", "🍎 🐘 🍉 🎁"),
        "recyclehero" to l(Scene.CITY, MapStyle.TRAIN, NodeShape.HEX, HomeStyle.POSTER, WinStyle.STARS, LoseStyle.CLOUD, "Green route", "🌍 🌱 📦 🍃"),
        "healthyplate" to l(Scene.KITCHEN, MapStyle.HONEY, NodeShape.CIRCLE, HomeStyle.SHEET, WinStyle.RAIN, LoseStyle.SLEEPY, "Lunch tables", "🥕 🍎 🍞 🍇"),
        "weathermaker" to l(Scene.SKY, MapStyle.TRAIL, NodeShape.CLOUD, HomeStyle.SIGN, WinStyle.BALLOONS, LoseStyle.CLOUD, "Weather map", "☀️ 🌈 ❄️ ⚡"),
        "gkquiz" to l(Scene.PARTY, MapStyle.WINDING, NodeShape.GEM, HomeStyle.STAGE, WinStyle.FIREWORKS, LoseStyle.DIZZY, "Quiz road", "🎲 🌍 🏆 💡"),
        "wiggleout" to l(Scene.HILLS, MapStyle.TRAIL, NodeShape.EGG, HomeStyle.ORBIT, WinStyle.BUBBLES, LoseStyle.DIZZY, "Garden", "🐛 🍃 🍄 🌼"),
        "quiltpop" to l(Scene.CANDY, MapStyle.TICKETS, NodeShape.SQUARE, HomeStyle.POSTER, WinStyle.STARS, LoseStyle.SLEEPY, "Patchwork", "✂️ 🌸 💗 🎀"),
        "picnictiles" to l(Scene.HILLS, MapStyle.STEPS, NodeShape.FLOWER, HomeStyle.SHEET, WinStyle.RAIN, LoseStyle.CLOUD, "Picnic hill", "🍉 🍓 🍪 🌳"),
        "harborhop" to l(Scene.SEA, MapStyle.TRAIN, NodeShape.CIRCLE, HomeStyle.SIGN, WinStyle.BALLOONS, LoseStyle.CLOUD, "Harbour", "⛵ ⚓ 🐬 🐚"),
        "cosycats" to l(Scene.CITY, MapStyle.SHELF, NodeShape.EGG, HomeStyle.SHEET, WinStyle.RAIN, LoseStyle.SLEEPY, "Cat shelves", "🐱 🐾 🐟 💤"),
        "macaronstacks" to l(Scene.CANDY, MapStyle.STEPS, NodeShape.CIRCLE, HomeStyle.STAGE, WinStyle.CONFETTI, LoseStyle.DIZZY, "Bakery steps", "🍪 🍰 🍩 💗"),
        "wordblossom" to l(Scene.FOREST, MapStyle.HONEY, NodeShape.FLOWER, HomeStyle.ORBIT, WinStyle.RAIN, LoseStyle.CLOUD, "Blossom tree", "🌸 🌺 🌷 🦋"),
        "honeyhive" to l(Scene.HILLS, MapStyle.HONEY, NodeShape.HEX, HomeStyle.STAGE, WinStyle.STARS, LoseStyle.SLEEPY, "Hive", "🐝 🍯 🌻 🌼"),
        "bubblebrigade" to l(Scene.CITY, MapStyle.ISLANDS, NodeShape.CIRCLE, HomeStyle.ORBIT, WinStyle.BUBBLES, LoseStyle.CLOUD, "Clean streets", "🏡 💦 🚿 ✨"),
        "cometkeeper" to l(Scene.SPACE, MapStyle.WINDING, NodeShape.HEX, HomeStyle.SIGN, WinStyle.FIREWORKS, LoseStyle.DIZZY, "Star route", "☄️ ⭐ 🌙 🛰️"),
    )
}
