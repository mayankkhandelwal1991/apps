package com.mayank.dinodig

import kotlin.random.Random

enum class Dino(val title: String, val fact: String, val biped: Boolean, val skin: Long, val belly: Long) {
    TREX("Tyrannosaurus rex", "T. rex had teeth as long as bananas, and tiny arms.", true, 0xFF6B8E23, 0xFFC5D86D),
    TRICERATOPS("Triceratops", "Triceratops had three horns and a big bony frill.", false, 0xFF4F86C6, 0xFFB3D4F5),
    STEGOSAURUS("Stegosaurus", "Stegosaurus had big plates on its back and spikes on its tail.", false, 0xFF5BA05B, 0xFFE8D27A),
    BRACHIOSAURUS("Brachiosaurus", "Brachiosaurus had a very long neck to reach the highest leaves.", false, 0xFF8E7CC3, 0xFFD9D0F2),
    ANKYLOSAURUS("Ankylosaurus", "Ankylosaurus was covered in armour and had a club on its tail.", false, 0xFFB07A44, 0xFFE9C79A),
    PARASAUROLOPHUS("Parasaurolophus", "Parasaurolophus had a long crest on its head and could make loud calls.", true, 0xFFE07B39, 0xFFF6D3A8),
}

enum class Bone(val title: String, val w: Int, val h: Int) {
    HEAD("skull", 3, 2), NECK("neck", 3, 2), BODY("ribs", 4, 3), TAIL("tail", 4, 2), LEGS("legs", 3, 3)
}

/** Where a bone lies buried: cell rectangle in the dig grid. */
class Buried(val bone: Bone, val x: Int, val y: Int) {
    fun has(cx: Int, cy: Int) = cx in x until x + bone.w && cy in y until y + bone.h
}

class Level(val n: Int, val dino: Dino, val buried: List<Buried>, val deep: Set<Int>, val ghosts: Boolean)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val GW = 10
    const val GH = 12
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 389 + 17 else n * 6_997L)
        val dino = if (n == DAILY) Dino.entries[(day % Dino.entries.size).toInt()] else Dino.entries[(k - 1) % Dino.entries.size]
        val placed = mutableListOf<Buried>()
        for (b in Bone.entries.sortedByDescending { it.w * it.h }) {
            var tries = 0
            fun hit(c: Buried, o: Buried, gap: Int) = c.x < o.x + o.bone.w + gap && o.x < c.x + c.bone.w + gap && c.y < o.y + o.bone.h + gap && o.y < c.y + c.bone.h + gap
            while (true) {
                val c = Buried(b, r.nextInt(GW - b.w + 1), r.nextInt(GH - b.h + 1))
                if (placed.any { hit(c, it, 0) }) continue
                if (placed.any { hit(c, it, 1) } && ++tries < 400) continue      // prefer a little space between bones
                placed += c; break
            }
        }
        // deeper levels: some cells are hard rock that needs two brushes
        val rockShare = when { k <= 6 -> 0f; k <= 18 -> .3f; else -> .6f }
        val deep = (0 until GW * GH).filter { r.nextFloat() < rockShare }.toSet()
        return Level(n, dino, placed, deep, ghosts = k <= 12)
    }
}

enum class Fit { RIGHT, WRONG, ALL_DONE, IGNORED }

/** Dig, then build. Dirt depth per cell; a bone pops out when most of it is uncovered. */
class Dig(val level: Level) {
    val dirt = IntArray(Levels.GW * Levels.GH) { if (it in level.deep) 2 else 1 }
    val found = mutableListOf<Bone>()
    val placed = mutableSetOf<Bone>()
    var mistakes = 0; private set
    val digging get() = found.size < Bone.entries.size
    val done get() = placed.size == Bone.entries.size

    fun cleared(b: Buried): Float {
        var n = 0; var c = 0
        for (y in b.y until b.y + b.bone.h) for (x in b.x until b.x + b.bone.w) { n++; if (dirt[y * Levels.GW + x] == 0) c++ }
        return c.toFloat() / n
    }

    /** Brushes the cells within [radius] of (cx, cy) in cell units; returns bones that just came free. */
    fun brush(cx: Float, cy: Float, radius: Float = .9f): List<Bone> {
        if (!digging) return emptyList()
        for (y in 0 until Levels.GH) for (x in 0 until Levels.GW) {
            val dx = x + .5f - cx; val dy = y + .5f - cy
            if (dx * dx + dy * dy <= radius * radius && dirt[y * Levels.GW + x] > 0) dirt[y * Levels.GW + x]--
        }
        val fresh = level.buried.filter { it.bone !in found && cleared(it) >= .75f }.map { it.bone }
        found += fresh
        return fresh
    }

    fun place(b: Bone, slot: Bone): Fit {
        if (digging || b !in found || b in placed) return Fit.IGNORED
        if (b != slot) { mistakes++; return Fit.WRONG }
        placed += b
        return if (done) Fit.ALL_DONE else Fit.RIGHT
    }

    val tray get() = found.filter { it !in placed }
    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
