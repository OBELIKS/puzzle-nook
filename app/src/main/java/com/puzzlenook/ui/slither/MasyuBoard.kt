package com.puzzlenook.ui.slither

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.puzzlenook.nonogram.Mark
import com.puzzlenook.slither.BLACK_PEARL
import com.puzzlenook.slither.MasyuState
import com.puzzlenook.slither.NO_PEARL
import com.puzzlenook.ui.theme.LocalBoardColors
import com.puzzlenook.ui.theme.LocalEink
import com.puzzlenook.ui.theme.blend
import com.puzzlenook.ui.theme.boardLines
import com.puzzlenook.ui.theme.drawBoardFrame

/** Margin around the cells, in cells. */
private const val MARGIN = 0.1f

/**
 * Masyu board: a faint cell grid, pearls (black filled, white ringed), the loop you draw through the
 * cell centres and your ✕ marks. Tap near the middle of an edge between two cells to toggle it; drag
 * from cell to cell to draw (or erase) a run of edges.
 */
@Composable
fun MasyuBoard(
    state: MasyuState,
    lineColor: Color?,
    onTap: (Int) -> Unit,
    onDragStart: () -> Unit,
    onDragEdge: (Int) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bc = LocalBoardColors.current
    val lines = boardLines()
    val eink = LocalEink.current
    val n = state.n
    val grid = state.grid

    Canvas(
        modifier
            .aspectRatio(1f)
            .edgeGestures(grid, n, MARGIN, 0.5f, true, onTap, onDragStart, onDragEdge, onDragEnd)
    ) {
        val cs = size.width / (n + 2 * MARGIN)
        val o = MARGIN * cs
        fun centre(d: Int) = Offset(o + (d % n + 0.5f) * cs, o + (d / n + 0.5f) * cs)
        val line = lineColor ?: bc.path
        val wrongColor = bc.wrongLine
        val crossColor = bc.mark
        // The board colour covers the grid only; the margin around keeps the page background.
        drawRect(bc.surface, Offset(o, o), androidx.compose.ui.geometry.Size(n * cs, n * cs))

        // Cell grid and outer frame.
        val thin = lines.thin.toPx()
        for (k in 1 until n) {
            drawLine(bc.faint, Offset(o + k * cs, o), Offset(o + k * cs, o + n * cs), thin)
            drawLine(bc.faint, Offset(o, o + k * cs), Offset(o + n * cs, o + k * cs), thin)
        }
        drawBoardFrame(bc.frame, lines.frame.toPx(), Offset(o, o), androidx.compose.ui.geometry.Size(n * cs, n * cs))

        // Hint (first press): a soft band over the edge.
        state.activeHintEdge?.let { e ->
            val (a, b) = grid.edgeDots[e]
            drawLine(
                bc.hint,
                centre(a), centre(b), cs * 0.34f, cap = StrokeCap.Round,
            )
        }

        val lineWidth = maxOf(lines.path.toPx(), cs * 0.12f)
        for (e in 0 until grid.edges) {
            val (a, b) = grid.edgeDots[e]
            val pa = centre(a)
            val pb = centre(b)
            val wrong = state.shownWrong(e)
            when (state.marks[e]) {
                Mark.FILLED -> drawLine(if (wrong) wrongColor else line, pa, pb, lineWidth, cap = StrokeCap.Round, pathEffect = wrongDash(eink, wrong, cs))
                Mark.CROSSED -> {
                    val m = Offset((pa.x + pb.x) / 2, (pa.y + pb.y) / 2)
                    val k = cs * (if (wrong) 0.13f else 0.09f)
                    val w = (if (wrong) 2.5f else 1.5f).dp.toPx()
                    val c = if (wrong) wrongColor else crossColor
                    drawLine(c, Offset(m.x - k, m.y - k), Offset(m.x + k, m.y + k), w)
                    drawLine(c, Offset(m.x + k, m.y - k), Offset(m.x - k, m.y + k), w)
                }
                Mark.NONE -> {}
            }
        }

        // Pearls on top of the lines; a pearl whose rule your lines meet turns pale.
        val radius = cs * 0.3f
        val ring = maxOf(2.dp.toPx(), cs * 0.05f)
        for (i in 0 until n * n) {
            val kind = state.pearls[i]
            if (kind == NO_PEARL) continue
            val broken = state.showWrong && state.pearlBroken(i)
            val done = state.pearlDone(i)
            val c = centre(i)
            // Black and white pearls stay literally black and white in every theme; a ring marks the edge.
            val edge = when {
                broken -> wrongColor
                done -> blend(bc.pieceEdge, bc.surface, .4f)
                else -> bc.pieceEdge
            }
            if (kind == BLACK_PEARL) {
                val fill = when {
                    broken -> wrongColor
                    done -> blend(bc.pieceBlack, bc.surface, .4f)
                    else -> bc.pieceBlack
                }
                drawCircle(fill, radius, c)
                drawCircle(edge, radius, c, style = Stroke(ring))
            } else {
                drawCircle(bc.pieceWhite, radius, c)
                drawCircle(edge, radius, c, style = Stroke(ring))
            }
        }
    }
}
