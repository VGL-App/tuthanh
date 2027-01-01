package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme

@Composable
fun PinyinAndHanziCatalog(modifier: Modifier = Modifier) {
    val styles = AppTheme.textStyles
    CatalogPage(title = "Pinyin and hanzi", modifier = modifier) {
        Text(text = "ā á ǎ à ē é ě è ī í ǐ ì", style = styles.pinyinLarge, maxLines = 1)
        Text(text = "ō ó ǒ ò ū ú ǔ ù ǖ ǘ ǚ ǜ", style = styles.pinyinLarge, maxLines = 1)
        TypeSample("pinyinMedium Lǜ nǚ", styles.pinyinMedium)
        TypeSample("pinyinSmall Lǜ nǚ", styles.pinyinSmall)
        Text(text = "中国", style = styles.hanziDisplay, maxLines = 1)
        Text(text = "中国", style = styles.hanziDisplayCompact, maxLines = 1)
        TypeSample("中国人", styles.hanziLarge)
        TypeSample("中国人", styles.hanziMedium)
        TypeSample("中国人", styles.hanziSmall)
        TypeSample("中国人", styles.hanziInline)
    }
}
