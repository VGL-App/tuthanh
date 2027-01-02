package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import kotlin.math.ceil

/**
 * Tile that stands for a word: the pitch lines of its [tones] on the color of the first one. Without [tones] the
 * reading is not known, and the tile is plain. Screen readers skip it: the word next to it has the pinyin.
 */
@Composable
fun ToneMarker(
    tones: List<Tone>,
    modifier: Modifier = Modifier,
    containerColor: Color = tones.firstOrNull()?.containerColor() ?: MaterialTheme.colorScheme.surfaceVariant,
    color: Color = AppTheme.colors.onToneContainer,
    border: BorderStroke? = null,
) {
    Surface(
        modifier = modifier.size(width = Sizes.markerWidth, height = Sizes.marker),
        shape = RoundedCornerShape(Radius.md),
        color = containerColor,
        border = border,
    ) {
        if (tones.isNotEmpty()) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(Sizes.markerWidth * GLYPH_WIDTH, Sizes.markerGlyph)) {
                    drawTones(tones, color)
                }
            }
        }
    }
}

@Composable
@ReadOnlyComposable
internal fun Tone.containerColor(): Color {
    val colors = AppTheme.colors
    return when (this) {
        Tone.First -> colors.tone1Container
        Tone.Second -> colors.tone2Container
        Tone.Third -> colors.tone3Container
        Tone.Fourth -> colors.tone4Container
        Tone.Neutral -> colors.tone5Container
    }
}

/** Up to three tones are in one row and four are two by two, as large as the space allows, in its middle. */
private fun DrawScope.drawTones(tones: List<Tone>, color: Color) {
    val columns = if (tones.size == 4) 2 else minOf(tones.size, 3)
    val rows = ceil(tones.size / columns.toFloat())
    val factor = minOf(size.width / (columns * CELL_WIDTH), size.height / (rows * CELL_HEIGHT))
    val left = (size.width - columns * CELL_WIDTH * factor) / 2
    val top = (size.height - rows * CELL_HEIGHT * factor) / 2
    val lineWidth = if (tones.size == 1) SINGLE_LINE_WIDTH else LINE_WIDTH
    translate(left, top) {
        scale(factor, pivot = Offset.Zero) {
            tones.forEachIndexed { index, tone ->
                translate(index % columns * CELL_WIDTH, index / columns * CELL_HEIGHT) {
                    drawTone(tone, color, lineWidth)
                }
            }
        }
    }
}

private fun DrawScope.drawTone(tone: Tone, color: Color, lineWidth: Float) {
    fun line(start: Offset, end: Offset) = drawLine(color, start, end, lineWidth, StrokeCap.Round)
    when (tone) {
        Tone.First -> line(Offset(7f, 7f), Offset(33f, 7f))

        Tone.Second -> line(Offset(8f, 23f), Offset(32f, 6f))

        Tone.Third -> {
            val path = Path().apply {
                moveTo(6f, 9f)
                cubicTo(11f, 29f, 24f, 29f, 34f, 5f)
            }
            drawPath(path, color, style = Stroke(width = lineWidth, cap = StrokeCap.Round))
        }

        Tone.Fourth -> line(Offset(8f, 6f), Offset(32f, 23f))

        Tone.Neutral -> drawCircle(color, radius = DOT_RADIUS, center = Offset(20f, 16f))
    }
}

/** Widest the lines get, as a part of the tile. */
private const val GLYPH_WIDTH = 0.8f

/** The frame that the design draws one tone in. */
private const val CELL_WIDTH = 40f
private const val CELL_HEIGHT = 30f
private const val SINGLE_LINE_WIDTH = 6f
private const val LINE_WIDTH = 7f
private const val DOT_RADIUS = 5f
