package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * A word in a list: its [ToneMarker], its characters with pinyin, a [title] such as its meaning, and a [detail]. When
 * the reading of any of [syllables] is not known, the row shows neither pinyin nor tones, because half a reading
 * would be a wrong one. A screen reader says the row as one.
 */
@Composable
fun WordRow(syllables: List<ToneSyllable>, title: String, modifier: Modifier = Modifier, detail: String? = null) {
    val tones = syllables.mapNotNull { it.knownTone }.takeIf { it.size == syllables.size }.orEmpty()
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToneMarker(tones = tones)
        Column(modifier = Modifier.weight(1f)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                HanziText(
                    text = syllables.joinToString("") { it.hanzi },
                    style = AppTheme.textStyles.hanziInline,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                PinyinText(syllables = syllables)
            }
            Text(
                text = hanziInText(title),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
            if (detail != null) {
                Text(
                    text = hanziInText(detail),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
