package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag

@Composable
fun AppChip(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
) {
    Box(modifier) { Box(Modifier.testTag(AppChipTestTags.CONTAINER)) }
}

/** Tags for UI tests of screens that use [AppChip]. */
object AppChipTestTags {
    const val CONTAINER = "app_chip_container"
}
