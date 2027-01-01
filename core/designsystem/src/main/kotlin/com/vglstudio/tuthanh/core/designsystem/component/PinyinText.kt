package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme

@Composable
fun PinyinText(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.pinyinSmall,
    onFocus: Boolean = false,
) {
    Box(modifier)
}
