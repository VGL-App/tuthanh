package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The one big number of a [ResultBand], in its color, such as "92%", with what it is ([label]) and a [detail]. With a
 * large font the words go below the number. A screen reader says all of it at once.
 */
@Composable
fun ScoreLine(value: String, modifier: Modifier = Modifier, label: String? = null, detail: String? = null) {
    FlowRow(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = value,
            modifier = Modifier.exactLineHeight(MaterialTheme.typography.displayMedium),
            style = MaterialTheme.typography.displayMedium,
        )
        if (label != null || detail != null) {
            Column {
                if (label != null) Text(text = hanziInText(label), style = MaterialTheme.typography.titleSmall)
                if (detail != null) Text(text = hanziInText(detail), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
