package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale

/** Chinese text without pinyin, such as an answer. */
@Composable
fun HanziText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.hanziMedium,
    color: Color = Color.Unspecified,
    hanziScale: Float = LocalHanziScale.current,
) {
    Box(modifier)
}
