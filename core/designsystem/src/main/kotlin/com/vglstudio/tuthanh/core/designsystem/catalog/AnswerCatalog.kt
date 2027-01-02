package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

@Composable
fun AnswerCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Answer options", modifier = modifier) {
        AnswerState.entries.forEach { AnswerOption(text = it.name, state = it, onClick = {}) }
        AnswerOption(
            text = "một câu trả lời dài, phải xuống dòng thứ hai",
            state = AnswerState.Wrong,
            onClick = {},
        )
        listOf(AnswerState.Default, AnswerState.Solution).forEach { state ->
            AnswerOption(state = state, onClick = {}) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    HanziText(text = "老师")
                    Text(
                        text = "lǎoshī",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = AppTheme.textStyles.pinyinSmall,
                    )
                }
            }
        }
    }
}
