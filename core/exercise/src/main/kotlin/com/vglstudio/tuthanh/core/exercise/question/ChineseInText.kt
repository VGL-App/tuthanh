package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.TextUnit
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme

/**
 * Lesson text in which every run of Chinese has the Chinese font and language, so a screen reader changes its voice
 * for it. The language has to be on the characters themselves. [inlineSize] draws the characters at the size the
 * design has for a line of body text; without it they are as large as the text around them, as in a title.
 */
@Composable
@ReadOnlyComposable
internal fun withChinese(text: String, inlineSize: Boolean = false): AnnotatedString {
    val style = AppTheme.textStyles.hanziInline.toSpanStyle()
    return markChinese(text, if (inlineSize) style else style.copy(fontSize = TextUnit.Unspecified))
}

/** Puts [style] on each run of Chinese characters, with the Chinese punctuation that follows them. */
internal fun markChinese(text: String, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(text)
    var start = -1
    var index = 0
    while (index < text.length) {
        val code = text.codePointAt(index)
        val belongs = Character.isIdeographic(code) || (start >= 0 && isChineseMark(code))
        if (belongs && start < 0) start = index
        if (!belongs && start >= 0) {
            addStyle(style, start, index)
            start = -1
        }
        index += Character.charCount(code)
    }
    if (start >= 0) addStyle(style, start, text.length)
}

/** 。、《》 and the wide forms ，！？： */
private fun isChineseMark(code: Int): Boolean = code in 0x3001..0x303F || code in 0xFF01..0xFF65
