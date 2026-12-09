package com.mayank.timemachine

import kotlin.random.Random

/** Moments in history, oldest first. [ago] is roughly how many years ago (from the 2020s). Emoji are Unicode 11 or older. */
enum class Moment(val title: String, val emoji: String, val ago: Long, val `when`: String, val fact: String, val sky: Long) {
    DINOSAURS("Dinosaurs rule the Earth", "🦕", 66_000_000, "66 million years ago", "Dinosaurs lived for over 150 million years, long before any people.", 0xFF8BC34A),
    CAVE_ART("People paint in caves", "🎨", 40_000, "about 40,000 years ago", "Early people painted animals on cave walls using coloured earth and charcoal.", 0xFF8D6E63),
    FARMS("The first farms", "🌾", 12_000, "about 12,000 years ago", "People learned to plant seeds and keep animals, so they could stay in one place.", 0xFFFFCA28),
    WRITING("Writing is invented", "✍️", 5_200, "about 5,200 years ago", "The first writing was pressed into clay tablets in Mesopotamia.", 0xFFBCAAA4),
    PYRAMIDS("The Great Pyramid is built", "🔺", 4_500, "about 4,500 years ago", "The Great Pyramid of Giza in Egypt was the tallest building in the world for thousands of years.", 0xFFFFB74D),
    OLYMPICS("The first Olympic Games", "🏅", 2_800, "about 2,800 years ago", "The first Olympic Games were held in Greece. The main race was a sprint.", 0xFF4FC3F7),
    PAPER("Paper is invented", "📜", 1_900, "about 1,900 years ago", "Paper was invented in China, made from tree bark, old rags and fishing nets.", 0xFFFFF59D),
    PRINTING("The printing press", "📖", 585, "in 1440", "The printing press made books quick to copy, so many more people could read.", 0xFFA1887F),
    TAJ_MAHAL("The Taj Mahal is finished", "🕌", 370, "in 1653", "The Taj Mahal in India is made of white marble that changes colour with the light.", 0xFFF8BBD0),
    TRAIN("The first steam train", "🚂", 220, "in 1804", "The first steam trains puffed along on iron rails, faster than a horse.", 0xFF90A4AE),
    BULB("The electric light bulb", "💡", 145, "in 1879", "Electric light bulbs meant people no longer needed candles at night.", 0xFFFFEE58),
    PLANE("The first aeroplane flight", "✈️", 121, "in 1903", "The Wright brothers' first flight lasted just 12 seconds.", 0xFF81D4FA),
    SPACE("The first person in space", "🚀", 63, "in 1961", "Yuri Gagarin flew all the way around the Earth in about 108 minutes.", 0xFF283593),
    MOON("People walk on the Moon", "🌕", 55, "in 1969", "Neil Armstrong and Buzz Aldrin walked on the Moon. Their footprints are still there.", 0xFF37474F),
    WEB("The World Wide Web", "💻", 33, "in 1991", "The World Wide Web lets people share pages with anyone on the internet.", 0xFF26A69A),
    PHONE("Touch-screen smartphones", "📱", 18, "in 2007", "Smartphones put a camera, a map and a computer in your pocket.", 0xFFAB47BC),
}

class Level(val n: Int, val moments: List<Moment>, val start: Moment, val years: Boolean)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 919 + 41 else n * 4_441L)
        val count = when { k <= 5 -> 4; k <= 12 -> 5; k <= 20 -> 6; else -> 7 }
        val spread = when { k <= 8 -> 3; k <= 18 -> 2; else -> 1 }
        val all = Moment.entries
        var pick: List<Moment>
        do {
            pick = all.shuffled(r).take(count).sortedBy { -it.ago }
        } while (pick.zipWithNext().any { (a, b) -> b.ordinal - a.ordinal < spread })
        val start = pick[r.nextInt(pick.size)]
        val order = (pick - start).shuffled(r)
        return Level(n, listOf(start) + order, start, years = k <= 10)
    }
}

enum class Fit { RIGHT, TOO_EARLY, TOO_LATE, DONE, IGNORED }

/** Insert each moment into the right gap of a growing timeline (oldest at the top). */
class Timeline(val level: Level) {
    val placed = mutableListOf(level.start)
    private var next = 1
    var mistakes = 0; private set
    val current get() = level.moments.getOrNull(next)
    val done get() = current == null

    /** [gap] 0 = before the first placed moment, placed.size = after the last. */
    fun place(gap: Int): Fit {
        val m = current ?: return Fit.IGNORED
        if (gap !in 0..placed.size) return Fit.IGNORED
        val before = placed.getOrNull(gap - 1); val after = placed.getOrNull(gap)
        if (before != null && before.ago < m.ago) { mistakes++; return Fit.TOO_LATE }    // put after something newer
        if (after != null && after.ago > m.ago) { mistakes++; return Fit.TOO_EARLY }      // put before something older
        placed.add(gap, m); next++
        return if (done) Fit.DONE else Fit.RIGHT
    }

    fun rightGap(): Int = placed.indexOfFirst { it.ago < current!!.ago }.let { if (it < 0) placed.size else it }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }
}
