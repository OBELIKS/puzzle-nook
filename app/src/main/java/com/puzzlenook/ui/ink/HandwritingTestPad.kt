package com.puzzlenook.ui.ink

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.puzzlenook.R
import com.puzzlenook.ink.HandwritingRecognizer
import com.puzzlenook.ink.InkPoint
import com.puzzlenook.ink.isSmallWriting
import com.puzzlenook.ink.writingSizePercent
import com.puzzlenook.settings.InkColor
import com.puzzlenook.ui.theme.LocalBoardColors
import com.puzzlenook.ui.theme.boardLines
import com.puzzlenook.ui.theme.resolveInkColor
import kotlinx.coroutines.launch

private const val PAD_CELLS = 9

/** What the pad shows in one square: a digit read as an answer or a note, and how big it was written. */
private data class PadEntry(val digit: Int, val asNote: Boolean, val sizePercent: Int)

/**
 * Practice squares for the pen: write digits and see whether each is read as an answer or a note.
 * With [smallNotes] on, a dashed square in every cell marks the note size limit ([noteSizePercent]).
 * Never teaches the recogniser.
 */
@OptIn(ExperimentalComposeUiApi::class) // PointerInputChange.historical: full-rate pen samples
@Composable
fun HandwritingTestPad(
    recognizer: HandwritingRecognizer,
    smallNotes: Boolean,
    noteSizePercent: Int,
    answerColor: InkColor,
    noteColor: InkColor,
    modifier: Modifier = Modifier,
) {
    val b = LocalBoardColors.current
    val lines = boardLines()
    val measurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()
    val entries = remember { mutableStateMapOf<Int, PadEntry>() }
    // null = nothing written yet; digit -1 = could not be read.
    var last by remember { mutableStateOf<PadEntry?>(null) }
    val answerInk = resolveInkColor(answerColor) ?: b.entry
    val noteInk = resolveInkColor(noteColor) ?: b.note

    val ink = rememberInkController(
        onTap = {},
        onCharacter = { cell, strokes, cs ->
            scope.launch {
                val result = recognizer.recognize(strokes, cs, cs)
                when {
                    result == null -> last = PadEntry(-1, false, 0)
                    result.digit == 0 -> entries.remove(cell)
                    else -> {
                        val entry = PadEntry(
                            result.digit,
                            smallNotes && isSmallWriting(strokes, cs, noteSizePercent / 100f),
                            writingSizePercent(strokes, cs),
                        )
                        entries[cell] = entry
                        last = entry
                    }
                }
            }
        },
    )

    Column(modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .aspectRatio(PAD_CELLS.toFloat())
                .onSizeChanged {
                    ink.boardSize = it.width.toFloat()
                    ink.cells = PAD_CELLS
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (down.type != PointerType.Stylus && down.type != PointerType.Eraser) {
                            // Fingers are left alone so the settings list still scrolls.
                            return@awaitEachGesture
                        }
                        if (down.type == PointerType.Eraser) {
                            ink.clear()
                            waitForUpOrCancellation()
                            return@awaitEachGesture
                        }
                        down.consume()
                        ink.begin(down.position.x, down.position.y, down.uptimeMillis)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            change.historical.forEach { ink.move(it.position.x, it.position.y, it.uptimeMillis) }
                            ink.move(change.position.x, change.position.y, change.uptimeMillis)
                            change.consume()
                            if (!change.pressed) break
                        }
                        ink.end()
                    }
                }
        ) {
            val cs = size.width / PAD_CELLS
            ink.cells = PAD_CELLS
            drawRect(b.surface)

            val thin = lines.thin.toPx()
            if (smallNotes) {
                val side = cs * noteSizePercent / 100f
                val dash = PathEffect.dashPathEffect(floatArrayOf(thin * 3f, thin * 2f))
                for (i in 0 until PAD_CELLS) {
                    if (entries[i]?.asNote == false) continue // keep answers readable
                    drawRect(
                        color = b.note,
                        topLeft = Offset(i * cs + (cs - side) / 2, (size.height - side) / 2),
                        size = Size(side, side),
                        style = Stroke(width = thin, pathEffect = dash),
                    )
                }
            }

            for ((i, e) in entries) {
                val x = i * cs
                if (e.asNote) {
                    val style = TextStyle(fontSize = (cs * 0.24f).toSp(), color = noteInk)
                    val sub = cs / 3f
                    val layout = measurer.measure(e.digit.toString(), style)
                    val nx = x + ((e.digit - 1) % 3) * sub
                    val ny = ((e.digit - 1) / 3) * sub
                    drawText(layout, topLeft = Offset(nx + (sub - layout.size.width) / 2, ny + (sub - layout.size.height) / 2))
                } else {
                    val style = TextStyle(fontSize = (cs * 0.56f).toSp(), color = answerInk)
                    val layout = measurer.measure(e.digit.toString(), style)
                    drawText(layout, topLeft = Offset(x + (cs - layout.size.width) / 2, (size.height - layout.size.height) / 2))
                }
            }

            for (k in 1 until PAD_CELLS) {
                val p = k * cs
                drawLine(b.line, Offset(p, 0f), Offset(p, size.height), thin)
            }
            drawRect(b.frame, style = Stroke(width = lines.frame.toPx()))

            val width = lines.thick.toPx()
            ink.strokes.forEach { drawPadInk(it.points, answerInk, width) }
            drawPadInk(ink.current, answerInk, width)
        }

        val l = last
        Text(
            text = when {
                l == null -> stringResource(if (smallNotes) R.string.test_pad_hint else R.string.test_pad_hint_no_notes)
                l.digit < 0 -> stringResource(R.string.test_pad_unreadable)
                l.asNote -> stringResource(R.string.test_pad_note, l.digit, l.sizePercent)
                else -> stringResource(R.string.test_pad_answer, l.digit, l.sizePercent)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = {
            entries.clear()
            last = null
            ink.clear()
        }) { Text(stringResource(R.string.test_pad_clear)) }
    }
}

private fun DrawScope.drawPadInk(points: List<InkPoint>, color: Color, width: Float) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(color, width / 2, Offset(points[0].x, points[0].y))
        return
    }
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (k in 1 until points.size) lineTo(points[k].x, points[k].y)
    }
    drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
