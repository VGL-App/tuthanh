package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/**
 * Chip that turns one thing on or off, such as showing pinyin. The visible chip is lower than a touch target, so the
 * part that reacts to a touch is a larger box around it.
 */
@Composable
fun AppChip(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface
    val shape = RoundedCornerShape(Radius.full)
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .toggleable(
                value = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onValueChange = onSelectedChange,
            )
            .heightIn(min = Sizes.touch)
            .widthIn(min = Sizes.touch),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .testTag(AppChipTestTags.CONTAINER)
                .heightIn(min = Sizes.chip)
                .clip(shape)
                .background(if (selected) colors.primaryContainer else Color.Transparent)
                .border(StrokeWidth.hair, if (selected) colors.primaryContainer else colors.outline, shape)
                .indication(interactionSource, ripple())
                // Compose draws the border inside the chip; the design adds it to the width.
                .padding(horizontal = Spacing.smd + StrokeWidth.hair),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconSm),
                    tint = contentColor,
                )
            }
            Text(text = text, style = MaterialTheme.typography.labelMedium, color = contentColor)
        }
    }
}

/** Tags for UI tests of screens that use [AppChip]. */
object AppChipTestTags {
    const val CONTAINER = "app_chip_container"
}
