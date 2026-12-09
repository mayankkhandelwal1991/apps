package com.mayank.dinodig

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }

    /** Rubs across every row of a buried bone with a real finger (twice, for rock). */
    fun dig(shadow: Dig, b: Buried) {
        wait("dig")
        rule.onAllNodesWithTag("dig")[0].performTouchInput {
            val cw = width / Levels.GW.toFloat(); val ch = height / Levels.GH.toFloat()
            repeat(2) {
                for (y in b.y until b.y + b.bone.h) {
                    down(Offset((b.x + .5f) * cw, (y + .5f) * ch))
                    for (x in b.x until b.x + b.bone.w) moveTo(Offset((x + .5f) * cw, (y + .5f) * ch))
                    up()
                }
            }
        }
        rule.waitForIdle()
        repeat(2) { for (y in b.y until b.y + b.bone.h) for (x in b.x until b.x + b.bone.w) shadow.brush(x + .5f, y + .5f) }
    }

    fun digAll(shadow: Dig) { for (b in shadow.level.buried) { if (b.bone !in shadow.found) dig(shadow, b) }; wait("placed_0") }

    fun build(shadow: Dig) { for (b in Bone.entries) if (b !in shadow.placed) { tap("bone_${b.name}"); tap("slot_${b.name}"); shadow.place(b, b) } }
}
