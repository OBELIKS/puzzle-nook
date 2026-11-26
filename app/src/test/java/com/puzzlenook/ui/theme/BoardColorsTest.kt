package com.puzzlenook.ui.theme

import androidx.compose.ui.graphics.Color
import com.puzzlenook.settings.ThemePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardColorsTest {
    private fun cases(): List<Triple<String, BoardColors, Boolean>> {
        val out = mutableListOf<Triple<String, BoardColors, Boolean>>()
        for (p in ThemePalette.entries) {
            if (p == ThemePalette.MATERIAL) continue
            if (p == ThemePalette.EINK) {
                out += Triple("EINK", EinkBoardColors, false)
                continue
            }
            for (dark in listOf(false, true)) {
                out += Triple("$p ${if (dark) "dark" else "light"}", boardColorsFor(staticScheme(p, dark), dark), dark)
            }
        }
        return out
    }

    private fun check(name: String, what: String, ratio: Float, min: Float) =
        assertTrue("$name: $what contrast %.2f < $min".format(ratio), ratio >= min)

    @Test
    fun contrastGates() {
        for ((n, c, _) in cases()) {
            check(n, "clue/surface", contrastRatio(c.clue, c.surface), 7f)
            check(n, "entry/surface", contrastRatio(c.entry, c.surface), 4.5f)
            check(n, "onShaded/shaded", contrastRatio(c.onShaded, c.shaded), 4.5f)
            check(n, "onGiven/given", contrastRatio(c.onGiven, c.given), 4.5f)
            check(n, "onBlock/block", contrastRatio(c.onBlock, c.block), 4.5f)
            check(n, "onWrongFill/wrongFill", contrastRatio(c.onWrongFill, c.wrongFill), 4.5f)
            check(n, "path/surface", contrastRatio(c.path, c.surface), 3f)
            check(n, "pieceEdge/surface", contrastRatio(c.pieceEdge, c.surface), 3f)
            check(n, "selection/surface", contrastRatio(c.selection, c.surface), 1.3f)
            val done = contrastRatio(c.clueDone, c.surface)
            check(n, "clueDone/surface", done, 2f)
            assertTrue("$n: clueDone ($done) not below clue", done < contrastRatio(c.clue, c.surface))
        }
    }

    private fun all(c: BoardColors): List<Color> = listOf(
        c.surface, c.frame, c.line, c.faint, c.clue, c.clueDone, c.entry, c.note, c.selection, c.related, c.sameValue,
        c.wrongFill, c.onWrongFill, c.wrongLine, c.shaded, c.onShaded, c.given, c.onGiven, c.block, c.onBlock, c.mark,
        c.path, c.hint, c.area, c.areaGiven, c.pieceBlack, c.pieceWhite, c.pieceEdge, c.water, c.waterTop, c.leaf,
        c.trunk, c.highlight,
    )

    @Test
    fun everyColourIsOpaque() {
        for ((n, c, _) in cases()) for (col in all(c)) assertEquals("$n: $col", 1f, col.alpha, 0f)
    }

    @Test
    fun einkIsGrey() {
        for (col in all(EinkBoardColors)) assertTrue("$col", col.red == col.green && col.green == col.blue)
    }
}
