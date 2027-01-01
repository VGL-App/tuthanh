package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes

/** Button with only an icon, so [contentDescription] is the name screen readers say. */
@Composable
fun AppIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onBackground,
) {
    IconButton(onClick = onClick, modifier = modifier.size(Sizes.touch)) {
        Icon(
            painter = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(Sizes.icon),
            tint = tint,
        )
    }
}
