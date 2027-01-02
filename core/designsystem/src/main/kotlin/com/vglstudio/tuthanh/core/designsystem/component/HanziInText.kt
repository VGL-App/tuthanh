package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import com.vglstudio.tuthanh.core.designsystem.theme.HanziFamily
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale

/**
 * [text] with the font and the language of Chinese on its Chinese characters, so a screen reader says them in Chinese
 * also inside a Vietnamese sentence. A component that takes a plain String does this itself: no caller can forget it.
 * In a `Text` of a feature: `Text(text = hanziInText(lessonName))`.
 */
fun hanziInText(text: String): AnnotatedString {
    val style = SpanStyle(fontFamily = HanziFamily, localeList = HanziLocale)
    val parts = Hanzi.findAll(text).map { AnnotatedString.Range(style, it.range.first, it.range.last + 1) }
    return AnnotatedString(text = text, spanStyles = parts.toList())
}

private val Hanzi = Regex("""\p{IsHan}+""")
