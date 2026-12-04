package com.puzzlenook.ink

import org.junit.Assert.assertEquals
import org.junit.Test

class InkSizeTest {
    @Test
    fun sizePercentUsesLargerSide() {
        val stroke = InkStroke(listOf(InkPoint(10f, 10f), InkPoint(50f, 30f)))
        assertEquals(40, writingSizePercent(listOf(stroke), 100f))
    }

    @Test
    fun emptyIsZero() {
        assertEquals(0, writingSizePercent(emptyList(), 100f))
    }
}
