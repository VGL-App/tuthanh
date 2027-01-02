package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes

/**
 * Round mark for right or wrong. [contentDescription] is null next to a text that says the same, as in
 * [BottomSheetPanel].
 */
@Composable
fun StatusBadge(correct: Boolean, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val scheme = MaterialTheme.colorScheme
    val app = AppTheme.colors
    Box(
        modifier = modifier
            .size(Sizes.badge)
            .background(if (correct) app.success else scheme.error, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (correct) R.drawable.ic_check else R.drawable.ic_close),
            contentDescription = contentDescription,
            modifier = Modifier.size(BadgeIconSize),
            tint = if (correct) app.onSuccess else scheme.onError,
        )
    }
}

/** Size of the icon in the design, which has no token. */
private val BadgeIconSize = 20.dp
