package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Constraints
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth
import kotlin.math.roundToInt

object ScoreGaugeTestTags {
    const val BAR = "score_gauge_bar"
    const val REQUIRED_LINE = "score_gauge_required_line"
}

/**
 * How far [score] is from [required], both in whole percents: a bar with a line at the score that is needed. The
 * caller rounds [score] down and [required] up, so a score that is not enough never looks like one that is.
 * The bar has one color on both sides of the line; the words say both numbers, and a screen reader says them at once.
 */
@Composable
fun ScoreGauge(score: Int, required: Int, modifier: Modifier = Modifier) {
    val shownScore = score.coerceIn(0, 100)
    val shownRequired = required.coerceIn(0, 100)
    val description = stringResource(R.string.result_gauge_description, shownScore, shownRequired)
    Layout(
        content = {
            GaugeLabel(stringResource(R.string.result_gauge_yours, shownScore))
            GaugeLabel(stringResource(R.string.result_gauge_required, shownRequired))
            ProgressBar(
                progress = { shownScore / 100f },
                modifier = Modifier.testTag(ScoreGaugeTestTags.BAR),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                height = Spacing.smd,
            )
            Box(
                modifier = Modifier
                    .testTag(ScoreGaugeTestTags.REQUIRED_LINE)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(Radius.full)),
            )
        },
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        measurePolicy = gaugeMeasurePolicy(shownRequired / 100f),
    )
}

@Composable
private fun GaugeLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.exactLineHeight(MaterialTheme.typography.labelMedium),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.labelMedium,
    )
}

/**
 * The label of the needed score ends just before the line, or starts just after it when there is no room before it.
 * When the other label would touch it or the line, that label gets a row of its own, above the line.
 */
private fun gaugeMeasurePolicy(required: Float) = MeasurePolicy { (yours, needed, bar, line), constraints ->
    val width = constraints.maxWidth
    val gap = Spacing.sm.roundToPx()
    val lineWidth = StrokeWidth.thick.roundToPx()
    val overhang = Spacing.xs.roundToPx()

    val threshold = (width * required).roundToInt()
    val lineX = (threshold - lineWidth / 2).coerceIn(0, width - lineWidth)
    val roomBefore = (threshold - gap).coerceAtLeast(0)
    val roomAfter = (width - threshold - gap).coerceAtLeast(0)
    val isBefore = roomBefore >= roomAfter || needed.naturalWidth() <= roomBefore

    val yoursPlaceable = yours.measure(Constraints(maxWidth = width))
    val neededPlaceable = needed.measure(Constraints(maxWidth = if (isBefore) roomBefore else roomAfter))
    val neededX = if (isBefore) threshold - gap - neededPlaceable.width else threshold + gap
    val sharesRow = yoursPlaceable.width + gap <= minOf(neededX, lineX)
    val neededY = if (sharesRow) 0 else yoursPlaceable.height + overhang

    val barPlaceable = bar.measure(Constraints.fixedWidth(width))
    val barY = maxOf(yoursPlaceable.height, neededY + neededPlaceable.height) + gap
    val bottom = barY + barPlaceable.height + overhang
    val linePlaceable = line.measure(Constraints.fixed(lineWidth, bottom - neededY))

    layout(width, bottom) {
        yoursPlaceable.placeRelative(0, 0)
        neededPlaceable.placeRelative(neededX, neededY)
        barPlaceable.placeRelative(0, barY)
        linePlaceable.placeRelative(lineX, neededY)
    }
}

private fun Measurable.naturalWidth(): Int = maxIntrinsicWidth(Constraints.Infinity)
