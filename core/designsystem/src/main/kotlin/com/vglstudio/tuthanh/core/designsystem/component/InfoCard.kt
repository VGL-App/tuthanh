package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** What an [InfoCard] is about: a plain fact, or something that failed. */
enum class InfoCardStyle { Plain, Error }

/** Card with one fact: an [icon], a [title] and a [detail]. A screen reader says it as one and skips the icon. */
@Composable
fun InfoCard(
    icon: Painter,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    style: InfoCardStyle = InfoCardStyle.Plain,
) {
    val scheme = MaterialTheme.colorScheme
    val isError = style == InfoCardStyle.Error
    Surface(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(Radius.md),
        color = if (isError) scheme.errorContainer else scheme.surface,
        contentColor = if (isError) scheme.onErrorContainer else scheme.onBackground,
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.iconLg))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = hanziInText(title), style = MaterialTheme.typography.titleSmall)
                if (detail != null) {
                    Text(
                        text = hanziInText(detail),
                        color = if (isError) scheme.onErrorContainer else scheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
