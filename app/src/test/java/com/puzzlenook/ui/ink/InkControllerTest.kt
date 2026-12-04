package com.puzzlenook.ui.ink

import com.puzzlenook.ink.InkPoint
import com.puzzlenook.ink.InkStroke
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class InkControllerTest {
    /** A vertical line in board pixels (cells of 100 px). */
    private fun line(x: Float, y0: Float, y1: Float) =
        InkStroke(listOf(InkPoint(x, y0), InkPoint(x, (y0 + y1) / 2), InkPoint(x, y1)))

    private fun controller(scope: CoroutineScope, got: MutableList<Int>) =
        InkController(scope, onTap = {}, onCharacter = { cell, _, _ -> got += cell }).apply {
            boardSize = 900f
            cells = 9
        }

    @Test
    fun strokeInAnotherCellHandsOverThePendingNumberAtOnce() = runBlocking {
        val got = mutableListOf<Int>()
        val ink = controller(this, got)
        ink.addStroke(line(50f, 20f, 80f))    // cell 0
        ink.addStroke(line(250f, 20f, 80f))   // cell 2, before the pause ends
        assertEquals(listOf(0), got)
        assertEquals(1, ink.strokes.size)
        ink.clear()
    }

    @Test
    fun strokesOfOneNumberStayTogether() = runBlocking {
        val got = mutableListOf<Int>()
        val ink = controller(this, got)
        ink.addStroke(line(50f, 20f, 80f))    // first digit in cell 0
        ink.addStroke(line(110f, 20f, 80f))   // second digit spilling over the edge into cell 1
        assertEquals(emptyList<Int>(), got)
        assertEquals(2, ink.strokes.size)
        ink.clear()
    }
}
