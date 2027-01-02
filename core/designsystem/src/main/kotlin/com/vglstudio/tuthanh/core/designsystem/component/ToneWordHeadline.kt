package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import kotlin.math.ceil

/** A window from this height on has room for the largest word. */
private val TallWindow = 700.dp

/**
 * The word a question asks about: picks its size from the window and the width left beside [trailing], which is at the
 * right, or on its own line when no size leaves room for it. A lower window gives the word less height while
 * [feedbackOpen] says the answer is being shown. [wordLengths] is that of [ToneWord].
 *
 * Semantics are those of [ToneWord]. Do not put it in a parent that uses `IntrinsicSize`: it cannot be measured ahead.
 */
@Composable
fun ToneWordHeadline(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    showPinyin: Boolean = true,
    feedbackOpen: Boolean = false,
    hanziScale: Float = LocalHanziScale.current,
    wordLengths: List<Int> = listOf(syllables.size),
    trailing: @Composable () -> Unit = {},
) {
    val measurer = rememberTextMeasurer()
    val windowHeight = LocalWindowInfo.current.containerSize.height
    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gap = Spacing.sm.roundToPx()
        val side = subcompose(HeadlineSlot.Trailing) { Box { trailing() } }.single().measure(loose)
        val sideWidth = if (side.width > 0) side.width + gap else 0
        val sideHeight = if (side.width > 0) side.height + gap else 0
        val layout = chooseHeadline(
            windowHeight = windowHeight.toDp(),
            feedbackOpen = feedbackOpen,
            available = constraints.maxWidth,
            sideWidth = sideWidth,
            wordWidth = { toneWordWidth(measurer, syllables, it.metrics(hanziScale), showPinyin) },
        )
        val beside = layout is HeadlineLayout.Beside
        val size = when (layout) {
            is HeadlineLayout.Beside -> layout.size
            HeadlineLayout.Below -> ToneWordSize.Large
        }
        val room = if (beside && constraints.hasBoundedWidth) {
            loose.copy(maxWidth = constraints.maxWidth - sideWidth)
        } else {
            loose
        }
        val word = subcompose(HeadlineSlot.Word) {
            ToneWord(
                syllables = syllables,
                size = size,
                showPinyin = showPinyin,
                hanziScale = hanziScale,
                wordLengths = wordLengths,
            )
        }.single().measure(room)

        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else word.width + sideWidth
        val height = if (beside) maxOf(word.height, side.height) else word.height + sideHeight
        layout(constraints.constrainWidth(width), constraints.constrainHeight(height)) {
            if (beside) {
                word.placeRelative(0, (height - word.height) / 2)
                side.placeRelative(width - side.width, (height - side.height) / 2)
            } else {
                word.placeRelative(0, 0)
                side.placeRelative(0, word.height + gap)
            }
        }
    }
}

private enum class HeadlineSlot { Trailing, Word }

internal sealed interface HeadlineLayout {
    data class Beside(val size: ToneWordSize) : HeadlineLayout

    /** [ToneWordSize.Large] with the trailing part on its own line. */
    data object Below : HeadlineLayout
}

/** Widths are in px. [sideWidth] is the trailing part with the gap before it, 0 without a trailing part. */
internal fun chooseHeadline(
    windowHeight: Dp,
    feedbackOpen: Boolean,
    available: Int,
    sideWidth: Int,
    wordWidth: (ToneWordSize) -> Int,
): HeadlineLayout {
    val largest = when {
        windowHeight >= TallWindow -> ToneWordSize.Display
        feedbackOpen -> ToneWordSize.Large
        else -> ToneWordSize.DisplayCompact
    }
    return listOf(ToneWordSize.Display, ToneWordSize.DisplayCompact, ToneWordSize.Large)
        .filter { it >= largest }
        .firstOrNull { wordWidth(it) + sideWidth <= available }
        ?.let { HeadlineLayout.Beside(it) }
        ?: HeadlineLayout.Below
}

/**
 * The width in px that a [ToneWord] on one line needs. Every part is rounded as the layout rounds it: one px less moves
 * the last syllable to a second line.
 */
internal fun Density.toneWordWidth(
    measurer: TextMeasurer,
    syllables: List<ToneSyllable>,
    metrics: ToneWordMetrics,
    showPinyin: Boolean,
): Int {
    val spaced = metrics.spacedFor(showPinyin)
    val minWidth = spaced.minWidth.roundToPx()
    val widths = syllables.map { syllable ->
        val hanzi = textWidth(measurer, syllable.hanzi, spaced.hanzi)
        val reading = if (showPinyin && syllable.knownTone != null) {
            val contour = spaced.contour?.let { contourWidth(it).roundToPx() } ?: 0
            maxOf(contour, textWidth(measurer, syllable.pinyin, spaced.pinyin))
        } else {
            0
        }
        maxOf(minWidth, hanzi, reading)
    }
    // FlowRow rounds the gap up when it decides where a line breaks, and to the nearest px when it draws.
    val gap = ceil(spaced.gap.toPx()).toInt()
    return widths.sum() + gap * (syllables.size - 1).coerceAtLeast(0)
}

private fun Density.textWidth(measurer: TextMeasurer, text: String, style: TextStyle): Int =
    measurer.measure(text = text, style = style, softWrap = false, maxLines = 1, density = this).size.width
