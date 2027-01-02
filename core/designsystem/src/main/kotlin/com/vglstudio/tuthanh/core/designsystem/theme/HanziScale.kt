package com.vglstudio.tuthanh.core.designsystem.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.TextStyle

const val MAX_HANZI_SCALE = 1.3f

/** Size of Chinese characters against the design, 1 to [MAX_HANZI_SCALE]. A later setting of the app provides it. */
val LocalHanziScale = compositionLocalOf { 1f }

/** This style at [scale], which is kept between 1 and [MAX_HANZI_SCALE]. */
internal fun TextStyle.scaledHanzi(scale: Float): TextStyle {
    val used = scale.coerceIn(1f, MAX_HANZI_SCALE)
    return copy(fontSize = fontSize * used, lineHeight = lineHeight * used)
}
