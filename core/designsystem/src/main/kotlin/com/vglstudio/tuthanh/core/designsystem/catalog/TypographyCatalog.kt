package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle

@Composable
fun TypographyCatalog(modifier: Modifier = Modifier) {
    val type = MaterialTheme.typography
    val styles = listOf(
        "headlineLarge" to type.headlineLarge,
        "headlineMedium" to type.headlineMedium,
        "headlineSmall" to type.headlineSmall,
        "titleLarge" to type.titleLarge,
        "titleMedium" to type.titleMedium,
        "titleSmall" to type.titleSmall,
        "bodyLarge" to type.bodyLarge,
        "bodyMedium" to type.bodyMedium,
        "bodySmall" to type.bodySmall,
        "labelLarge" to type.labelLarge,
        "labelMedium" to type.labelMedium,
        "labelSmall" to type.labelSmall,
    )
    CatalogPage(title = "Typography", modifier = modifier) {
        styles.forEach { (name, style) -> TypeSample(name, style) }
    }
}

/** [name] in [style], followed by the font size and line height of the style. */
@Composable
internal fun TypeSample(name: String, style: TextStyle) {
    Text(text = "$name ${style.fontSize.value.toInt()}/${style.lineHeight.value.toInt()}", style = style, maxLines = 1)
}
