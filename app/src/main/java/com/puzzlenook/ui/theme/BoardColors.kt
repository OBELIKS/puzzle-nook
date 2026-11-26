package com.puzzlenook.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Colours every puzzle board draws with, provided by `PuzzleNookTheme` as [LocalBoardColors].
 * All colours are opaque (blends are computed with [blend], never `copy(alpha)` at draw time).
 * Boards are neutral (clues, grid); the theme's accents appear only on player input.
 *
 * Roles:
 * - [surface] cell background, [frame] outer frame and thick region borders, [line] thin grid lines,
 *   [faint] Slither dots/lines and Killer cell lines under cages.
 * - [clue] / [clueDone] given numbers and symbols / satisfied clue. [entry] / [note] player digits and notes
 *   (the user's `InkColor` overrides them).
 * - [selection] selected cell, [related] peers and Hidato neighbours, [sameValue] cells with the same digit.
 * - [wrongFill] / [onWrongFill] / [wrongLine] wrong cell background, its digit, wrong lines and marks.
 * - [shaded] / [onShaded] player-shaded cells (Light Up walls too) and text on them.
 * - [given] / [onGiven] pre-filled cells (Takuzu givens, Yajilin clues, number cells).
 * - [block] / [onBlock] Kakuro blocks and their clues. [mark] dots and crosses.
 * - [path] player loops, bridges, Galaxies walls, Hidato links. [hint] hint band.
 * - [area] / [areaGiven] Shikaku rectangles and Galaxies tint / fixed areas.
 * - [pieceBlack], [pieceWhite], [pieceEdge] Masyu pearls, Kropki dots, Takuzu circles: literally black and
 *   white in every theme, with an edge ring.
 * - [water], [waterTop], [leaf], [trunk] Aquarium and Tents. [highlight] clue-row highlight in Shade boards.
 */
data class BoardColors(
    val surface: Color,
    val frame: Color,
    val line: Color,
    val faint: Color,
    val clue: Color,
    val clueDone: Color,
    val entry: Color,
    val note: Color,
    val selection: Color,
    val related: Color,
    val sameValue: Color,
    val wrongFill: Color,
    val onWrongFill: Color,
    val wrongLine: Color,
    val shaded: Color,
    val onShaded: Color,
    val given: Color,
    val onGiven: Color,
    val block: Color,
    val onBlock: Color,
    val mark: Color,
    val path: Color,
    val hint: Color,
    val area: Color,
    val areaGiven: Color,
    val pieceBlack: Color,
    val pieceWhite: Color,
    val pieceEdge: Color,
    val water: Color,
    val waterTop: Color,
    val leaf: Color,
    val trunk: Color,
    val highlight: Color,
)

/** Mixes [fg] over [bg]: `amount` 0 gives [bg], 1 gives [fg]. The result is opaque. */
fun blend(fg: Color, bg: Color, amount: Float): Color = Color(
    red = fg.red * amount + bg.red * (1 - amount),
    green = fg.green * amount + bg.green * (1 - amount),
    blue = fg.blue * amount + bg.blue * (1 - amount),
    alpha = 1f,
)

/** WCAG contrast ratio of two opaque colours. */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

private fun readableOn(bg: Color): Color =
    if (contrastRatio(Color.White, bg) >= contrastRatio(Color.Black, bg)) Color.White else Color.Black

private fun grey(v: Int) = Color(0xFF000000 or (v.toLong() shl 16) or (v.toLong() shl 8) or v.toLong())

/** Colour palettes (everything except E-ink), derived from a Material colour scheme. */
fun boardColorsFor(scheme: ColorScheme, dark: Boolean): BoardColors {
    val surface = if (dark) scheme.surface else scheme.surfaceContainerLowest
    val fg = scheme.onSurface
    val block = if (dark) blend(fg, surface, .25f) else blend(fg, surface, .80f)
    return BoardColors(
        surface = surface,
        frame = fg,
        line = if (dark) blend(fg, surface, .30f) else scheme.outlineVariant,
        faint = blend(fg, surface, .18f),
        clue = fg,
        clueDone = blend(fg, surface, .40f),
        entry = scheme.tertiary,
        note = scheme.onSurfaceVariant,
        selection = blend(scheme.primary, surface, .32f),
        related = blend(scheme.primary, surface, .08f),
        sameValue = blend(scheme.secondary, surface, .30f),
        wrongFill = blend(scheme.error, surface, .14f),
        onWrongFill = scheme.error,
        wrongLine = scheme.error,
        shaded = fg,
        onShaded = surface,
        given = scheme.surfaceVariant,
        onGiven = fg,
        block = block,
        onBlock = readableOn(block),
        mark = scheme.onSurfaceVariant,
        path = scheme.primary,
        hint = blend(scheme.tertiary, surface, .45f),
        area = scheme.secondaryContainer,
        areaGiven = scheme.tertiaryContainer,
        pieceBlack = Color(0xFF111111),
        pieceWhite = Color.White,
        pieceEdge = if (dark) Color(0xFF9E9E9E) else Color(0xFF111111),
        water = Color(0xFF4F8FD0),
        waterTop = Color(0xFFBFDFFF),
        leaf = Color(0xFF3E8E41),
        trunk = Color(0xFF6B4A2B),
        highlight = if (dark) Color(0xFF4A3F1A) else Color(0xFFFFF0B3),
    )
}

/** E-ink: pure black, white and flat greys only. */
val EinkBoardColors = BoardColors(
    surface = Color.White,
    frame = Color.Black,
    line = grey(0x77),
    faint = grey(0xBB),
    clue = Color.Black,
    clueDone = grey(0x90),
    entry = Color.Black,
    note = grey(0x55),
    selection = grey(0xB0),
    related = grey(0xF0),
    sameValue = grey(0xDA),
    wrongFill = Color.Black,
    onWrongFill = Color.White,
    wrongLine = Color.Black,
    shaded = Color.Black,
    onShaded = Color.White,
    given = grey(0xE6),
    onGiven = Color.Black,
    block = grey(0x3A),
    onBlock = Color.White,
    mark = grey(0x55),
    path = Color.Black,
    hint = grey(0xBB),
    area = grey(0xE4),
    areaGiven = grey(0xCF),
    pieceBlack = Color.Black,
    pieceWhite = Color.White,
    pieceEdge = Color.Black,
    water = grey(0x6E),
    waterTop = grey(0xD0),
    leaf = grey(0x6E),
    trunk = grey(0x33),
    highlight = grey(0xE2),
)

val LocalBoardColors = staticCompositionLocalOf { boardColorsFor(androidx.compose.material3.lightColorScheme(), false) }

/** Line widths shared by all boards; a board keeps a local width only for game-specific shapes. */
data class BoardLines(val thin: Dp, val thick: Dp, val frame: Dp, val selection: Dp, val path: Dp)

private val NormalLines = BoardLines(thin = 1.dp, thick = 2.5.dp, frame = 2.5.dp, selection = 3.5.dp, path = 3.dp)
private val EinkLines = BoardLines(thin = 1.2.dp, thick = 3.dp, frame = 3.dp, selection = 4.dp, path = 3.dp)

@Composable
fun boardLines(): BoardLines = if (LocalEink.current) EinkLines else NormalLines

/** Outer frame of a grid board: a stroke of [width] whose outer edge lies on the board's edge. */
fun DrawScope.drawBoardFrame(color: Color, width: Float, topLeft: Offset = Offset.Zero, size: Size = this.size) {
    drawRect(
        color,
        topLeft = Offset(topLeft.x + width / 2, topLeft.y + width / 2),
        size = Size(size.width - width, size.height - width),
        style = Stroke(width),
    )
}
