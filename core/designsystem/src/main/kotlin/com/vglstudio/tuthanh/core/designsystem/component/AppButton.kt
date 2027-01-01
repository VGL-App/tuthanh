package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

/** The look of an [AppButton]. The main action of a screen is a [PrimaryButton]. */
enum class AppButtonStyle { Secondary, Text, Focus }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    style: AppButtonStyle,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Painter? = null,
) {
    Box(modifier)
}
