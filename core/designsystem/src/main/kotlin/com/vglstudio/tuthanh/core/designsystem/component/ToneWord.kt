package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import com.vglstudio.tuthanh.core.designsystem.theme.AppTypography
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.scaledHanzi

enum class ToneWordSize { Display, DisplayCompact, Large, Medium, Small }

/** A word in one fixed size. Breaks between syllables when it is wider than its parent. */
@Composable
fun ToneWord(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
) {
    Box(modifier)
}

/** Styles and distances of a [ToneWordSize]. */
internal data class ToneWordMetrics(
    val hanzi: TextStyle,
    val pinyin: TextStyle,
    /** Height of the pitch line, null for a size without one. */
    val contour: Dp?,
    /** Between two syllables while pinyin shows. */
    val gap: Dp,
    /** Between two syllables while pinyin is hidden. */
    val bareGap: Dp = 0.dp,
    val minWidth: Dp = 0.dp,
)

internal fun ToneWordSize.metrics(hanziScale: Float): ToneWordMetrics {
    val styles = AppTextStyles
    val metrics = when (this) {
        ToneWordSize.Display -> ToneWordMetrics(
            hanzi = styles.hanziDisplay,
            pinyin = styles.pinyinLarge,
            contour = Sizes.contourDisplay,
            gap = Spacing.md,
            bareGap = Spacing.md,
        )

        ToneWordSize.DisplayCompact -> ToneWordMetrics(
            hanzi = styles.hanziDisplayCompact,
            pinyin = styles.pinyinMedium,
            contour = Sizes.contourDisplayCompact,
            gap = Spacing.md,
            bareGap = Spacing.md,
        )

        ToneWordSize.Large -> ToneWordMetrics(
            hanzi = styles.hanziLarge,
            pinyin = styles.pinyinMedium,
            contour = Sizes.contourLarge,
            gap = Spacing.sm,
            minWidth = Sizes.syllableLarge,
        )

        ToneWordSize.Medium -> ToneWordMetrics(
            hanzi = styles.hanziMedium,
            pinyin = styles.pinyinSmall,
            contour = null,
            gap = Spacing.xs,
        )

        ToneWordSize.Small -> ToneWordMetrics(
            hanzi = styles.hanziSmall,
            pinyin = AppTypography.labelSmall,
            contour = null,
            gap = Spacing.xs,
            minWidth = SmallSyllableWidth,
        )
    }
    return metrics.copy(hanzi = metrics.hanzi.scaledHanzi(hanziScale))
}

private val SmallSyllableWidth = 32.dp

/** One syllable with the punctuation that stays on its line: [before] opens, [after] closes. */
internal data class SyllableGroup(val syllable: ToneSyllable, val before: String = "", val after: String = "")
