package com.mayank.udhaaros

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.performTextClearance

fun SemanticsNodeInteraction.performTextClearanceCompat() = performTextClearance()

/** Asserts the node's own text (ignores editable/label differences). */
fun SemanticsNodeInteraction.assertTextEqualsCompat(expected: String) {
    val node = fetchSemanticsNode()
    val texts = node.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()
    check(texts.contains(expected)) { "Expected '$expected' but found $texts" }
}
