package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.AppIconButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.TopBar
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

@Composable
fun TopBarCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Top bars, audio button", modifier = modifier) {
        listOf(true, false, null).forEach { pinyinShown ->
            LessonTopBar(
                current = CURRENT,
                total = TOTAL,
                onExit = {},
                pinyinShown = pinyinShown,
                onPinyinShownChange = {},
            )
        }
        TopBar(title = "Đây là cái gì?", onNavigate = {})
        TopBar(title = "Kiểu đề HSK", onNavigate = {}) {
            AppButton(text = "Nộp bài", onClick = {}, style = AppButtonStyle.Text)
        }
        TopBar(title = "Một tên bài dài, phải xuống dòng thứ hai", onNavigate = {}) {
            AppIconButton(icon = painterResource(R.drawable.ic_speed), contentDescription = "Slow", onClick = {})
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AudioButtonState.entries.forEach { AudioButton(state = it, onClick = {}) }
        }
    }
}

private const val CURRENT = 6
private const val TOTAL = 14
