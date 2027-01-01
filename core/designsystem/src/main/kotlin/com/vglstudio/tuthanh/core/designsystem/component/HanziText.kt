package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.scaledHanzi

/** Chinese text without pinyin, such as an answer. */
@Composable
fun HanziText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.hanziMedium,
    color: Color = Color.Unspecified,
    hanziScale: Float = LocalHanziScale.current,
) {
    Text(text = spokenHanzi(text), modifier = modifier, color = color, style = style.scaledHanzi(hanziScale))
}

/**
 * [hanzi] for a screen reader, then [reading] when there is one. The language must be in the text itself: the one in a
 * [TextStyle] does not reach the screen reader, and a content description is a plain string without a language.
 */
internal fun spokenHanzi(hanzi: String, reading: String = ""): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(localeList = HanziLocale)) { append(hanzi) }
    if (reading.isNotEmpty()) append(", $reading")
}
