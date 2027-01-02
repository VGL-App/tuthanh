package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import kotlin.math.roundToInt

/**
 * Gives a text of [style] the height of its lines in the design. Compose never makes the first and the last line lower
 * than the font, which is 1.28 times its size: the 52 of `displayMedium` would be 57. The text itself stays whole and
 * goes over both ends by the same amount, so there has to be a little space above and below it.
 * Use it with the style of the text: `Text(text, Modifier.exactLineHeight(style), style = style)`.
 */
fun Modifier.exactLineHeight(style: TextStyle): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    // As Compose does it: with a large font scale a size grows less the larger it is, and the line keeps its ratio to
    // the size of the font.
    val lineHeight = style.fontSize.toPx() * (style.lineHeight.value / style.fontSize.value)
    val height = ((placeable.height / lineHeight).roundToInt() * lineHeight).roundToInt()
    layout(placeable.width, height) { placeable.place(0, (height - placeable.height) / 2) }
}
