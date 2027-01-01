package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale

/** The word a question asks about: picks its size from the window and the width left beside [trailing]. */
@Composable
fun ToneWordHeadline(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    showPinyin: Boolean = true,
    feedbackOpen: Boolean = false,
    hanziScale: Float = LocalHanziScale.current,
    trailing: @Composable () -> Unit = {},
) {
    Box(modifier)
}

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
): HeadlineLayout = HeadlineLayout.Below

/** The width in px that a [ToneWord] on one line needs. */
internal fun Density.toneWordWidth(
    measurer: TextMeasurer,
    syllables: List<ToneSyllable>,
    metrics: ToneWordMetrics,
    showPinyin: Boolean,
): Int = -1
