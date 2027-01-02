package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes

/**
 * Horizontal progress bar of the brand: the filled part lies on a track that is whole, and ends exactly at
 * [progress], between 0 and 1. `LinearProgressIndicator` cannot draw this: its round ends go past the progress, and
 * its track starts after the filled part, which leaves a notch.
 */
@Composable
fun ProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
    height: Dp = Sizes.progress,
) {
    Spacer(
        modifier = modifier
            .progressSemantics(progress)
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(Radius.full))
            .background(trackColor)
            .drawBehind {
                val filled = size.width * shownPart(progress)
                val start = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - filled
                drawRoundRect(
                    color = color,
                    topLeft = Offset(start, 0f),
                    size = Size(filled, size.height),
                    cornerRadius = CornerRadius(minOf(filled, size.height) / 2),
                )
            },
    )
}

/** [progress] between 0 and 1. A part of nothing, 0 / 0, is NaN: it counts as 0, where the range info would throw. */
private fun shownPart(progress: () -> Float): Float = progress().let { if (it.isNaN()) 0f else it.coerceIn(0f, 1f) }

/** Says how far the progress is. The bar is too thin for a screen reader to focus, so its focus area is higher. */
private fun Modifier.progressSemantics(progress: () -> Float): Modifier = this
    .layout { measurable, constraints ->
        val extra = FocusPadding.roundToPx()
        val placeable = measurable.measure(constraints.offset(vertical = 2 * extra))
        layout(placeable.width, placeable.height - 2 * extra) { placeable.place(0, -extra) }
    }
    .semantics(mergeDescendants = true) {
        progressBarRangeInfo = ProgressBarRangeInfo(shownPart(progress), 0f..1f)
    }
    .padding(vertical = FocusPadding)

/** The same as the indicators of Material 3. */
private val FocusPadding = 10.dp
