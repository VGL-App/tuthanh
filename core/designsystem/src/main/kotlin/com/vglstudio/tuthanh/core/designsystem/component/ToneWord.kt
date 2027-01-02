package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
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

/**
 * A word in one fixed size. Breaks between syllables when it is wider than its parent. For several words in a row give
 * [wordLengths], the number of syllables of each: then it breaks between words first.
 *
 * Without [showPinyin] the pitch lines go too, because they also tell the reading. The same happens to one syllable
 * whose reading is not known.
 *
 * A screen reader gets the word as one text: the characters, in Chinese, then the pinyin while it shows. Find it in a
 * test with `hasText("东西", substring = true)`. Hiding pinyin does not hide the characters from a screen reader: a
 * question about the reading must wrap the word in a `Box` with its own `clearAndSetSemantics`.
 */
@Composable
fun ToneWord(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
    wordLengths: List<Int> = listOf(syllables.size),
) {
    val spoken = spokenHanzi(
        hanzi = syllables.joinToString("") { it.hanzi },
        reading = if (showPinyin) pinyinOf(syllables) else "",
    )
    SyllableFlow(
        groups = syllables.map { SyllableGroup(it) },
        wordLengths = wordLengths,
        metrics = size.metrics(hanziScale),
        showPinyin = showPinyin,
        color = color,
        modifier = modifier.clearAndSetSemantics { text = spoken },
    )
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

/** These metrics without the room that only pinyin needs, when it is hidden: characters then stand as in plain text. */
internal fun ToneWordMetrics.spacedFor(showPinyin: Boolean): ToneWordMetrics =
    if (showPinyin) this else copy(gap = bareGap, minWidth = 0.dp)

/** One syllable with the punctuation that stays on its line: [before] opens, [after] closes. */
internal data class SyllableGroup(val syllable: ToneSyllable, val before: String = "", val after: String = "")

/**
 * Syllables side by side, with their characters on one line. The first of [wordLengths] is the number of [groups] in the
 * first word, and so on. Breaks between two words, and between two groups of a word that is wider than the line.
 */
@Composable
internal fun SyllableFlow(
    groups: List<SyllableGroup>,
    wordLengths: List<Int>,
    metrics: ToneWordMetrics,
    showPinyin: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val spaced = metrics.spacedFor(showPinyin)
    Lines(spaced.gap, modifier) {
        groups.inWords(wordLengths).forEach { word ->
            Lines(spaced.gap, Modifier.keptWhole()) {
                word.forEach { SyllableCell(it, spaced, showPinyin, color) }
            }
        }
    }
}

@Composable
private fun Lines(gap: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        itemVerticalAlignment = Alignment.Bottom,
    ) { content() }
}

/** What [lengths] do not cover stands alone. */
private fun List<SyllableGroup>.inWords(lengths: List<Int>): List<List<SyllableGroup>> {
    var rest = this
    val words = lengths.map { length -> rest.take(length).also { rest = rest.drop(length) } }
    return words.filter { it.isNotEmpty() } + rest.map { listOf(it) }
}

/** Punctuation stands beside the column of the syllable, so the pinyin stays above its own character. */
@Composable
private fun SyllableCell(group: SyllableGroup, metrics: ToneWordMetrics, showPinyin: Boolean, color: Color) {
    if (group.before.isEmpty() && group.after.isEmpty()) {
        SyllableColumn(group.syllable, metrics, showPinyin, color)
        return
    }
    // Not a Row, which would squeeze the last mark of a cell that is wider than the line.
    FlowRow(itemVerticalAlignment = Alignment.Bottom) {
        if (group.before.isNotEmpty()) CellText(group.before, metrics.hanzi, color)
        SyllableColumn(group.syllable, metrics, showPinyin, color)
        if (group.after.isNotEmpty()) CellText(group.after, metrics.hanzi, color)
    }
}

@Composable
private fun SyllableColumn(syllable: ToneSyllable, metrics: ToneWordMetrics, showPinyin: Boolean, color: Color) {
    Column(
        modifier = Modifier.widthIn(min = metrics.minWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val tone = syllable.knownTone
        if (showPinyin && tone != null) {
            metrics.contour?.let { ToneContour(tone = tone, height = it) }
            CellText(syllable.pinyin, metrics.pinyin, tone.textColor(onFocus = false))
        }
        CellText(syllable.hanzi, metrics.hanzi, color)
    }
}

@Composable
private fun CellText(text: String, style: TextStyle, color: Color) {
    Text(text = text, color = color, softWrap = false, maxLines = 1, style = style)
}
