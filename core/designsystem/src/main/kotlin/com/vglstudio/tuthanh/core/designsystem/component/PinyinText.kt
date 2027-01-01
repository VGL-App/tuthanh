package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme

/**
 * Pinyin of a word, each syllable in the color of its tone; set [onFocus] on the focus color. Breaks between syllables
 * when it is wider than its parent. Shows nothing when the reading of any syllable is not known.
 */
@Composable
fun PinyinText(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.pinyinSmall,
    onFocus: Boolean = false,
) {
    val word = pinyinOf(syllables)
    if (word.isEmpty()) return
    FlowRow(modifier.clearAndSetSemantics { text = AnnotatedString(word) }) {
        syllables.forEachIndexed { index, syllable ->
            syllable.knownTone?.let { tone ->
                Text(
                    text = pinyinPart(syllables, index),
                    color = tone.textColor(onFocus),
                    softWrap = false,
                    maxLines = 1,
                    style = style,
                )
            }
        }
    }
}
