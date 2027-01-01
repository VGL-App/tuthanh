package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp

/** Frame of the design that the lines are drawn in. */
private const val FRAME_WIDTH = 120f
private const val FRAME_HEIGHT = 46f
private const val LINE_WIDTH = 15f
private const val DOT_RADIUS = 9f

/**
 * The pitch of a tone as a line: level, rising, falling then rising, falling; a dot for the neutral tone. Each tone has
 * its own shape, so its color never stands alone. A screen reader skips it.
 */
@Composable
fun ToneContour(tone: Tone, height: Dp, modifier: Modifier = Modifier, color: Color = tone.lineColor()) {
    Canvas(modifier.size(width = contourWidth(height), height = height)) {
        scale(scale = size.height / FRAME_HEIGHT, pivot = Offset.Zero) {
            when (tone) {
                Tone.First -> drawLine(color, Offset(10f, 12f), Offset(110f, 12f), LINE_WIDTH, StrokeCap.Round)
                Tone.Second -> drawLine(color, Offset(10f, 38f), Offset(110f, 8f), LINE_WIDTH, StrokeCap.Round)
                Tone.Third -> drawDip(color)
                Tone.Fourth -> drawLine(color, Offset(10f, 8f), Offset(110f, 38f), LINE_WIDTH, StrokeCap.Round)
                Tone.Neutral -> drawCircle(color, DOT_RADIUS, center = Offset(60f, 30f))
            }
        }
    }
}

/** Width of a [ToneContour] of this [height]. */
internal fun contourWidth(height: Dp): Dp = height * (FRAME_WIDTH / FRAME_HEIGHT)

private fun DrawScope.drawDip(color: Color) {
    val path = Path().apply {
        moveTo(10f, 14f)
        cubicTo(34f, 45f, 76f, 45f, 110f, 8f)
    }
    drawPath(path, color, style = Stroke(width = LINE_WIDTH, cap = StrokeCap.Round))
}
