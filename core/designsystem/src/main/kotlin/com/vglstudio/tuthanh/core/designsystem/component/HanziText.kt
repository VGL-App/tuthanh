package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.scaledHanzi

/**
 * Chinese text without pinyin, such as an answer. It wraps when it is wider than its room, but a parent that asks how
 * narrow it can get, such as [AnswerOption], is told the width of all of it.
 */
@Composable
fun HanziText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.hanziMedium,
    color: Color = Color.Unspecified,
    hanziScale: Float = LocalHanziScale.current,
) {
    Text(
        text = spokenHanzi(text),
        modifier = modifier.keptWhole(),
        color = color,
        style = style.scaledHanzi(hanziScale),
    )
}

/**
 * Chinese may break between any two characters, so the narrowest a word can get is one character, and a parent that asks
 * would think that it fits nearly anywhere. With this it answers with the width of the whole word. Nothing else changes.
 */
internal fun Modifier.keptWhole(): Modifier = this then KeptWhole

private object KeptWhole : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int =
        measurable.maxIntrinsicWidth(height)
}

/**
 * [hanzi] for a screen reader, then [reading] when there is one. The language must be in the text itself: the one in a
 * [TextStyle] does not reach the screen reader, and a content description is a plain string without a language.
 */
internal fun spokenHanzi(hanzi: String, reading: String = ""): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(localeList = HanziLocale)) { append(hanzi) }
    if (reading.isNotEmpty()) append(", $reading")
}
