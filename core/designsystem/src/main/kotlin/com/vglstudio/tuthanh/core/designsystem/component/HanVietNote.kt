package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString

/**
 * The Sino-Vietnamese [reading] of a word. When it does not mean what the word means, [misleadingMeaning] is the real
 * meaning and the block warns about it; otherwise it is null and the block only shows the reading. [note] is an extra
 * sentence of the lesson; Chinese in it needs its font and language on the characters themselves. [word] is the word in
 * Chinese characters, for a question with the reading of more than one. A screen reader reads the block as one.
 */
@Composable
fun HanVietNote(
    reading: String,
    modifier: Modifier = Modifier,
    misleadingMeaning: String? = null,
    note: AnnotatedString? = null,
    word: String? = null,
) {
}

/** A block whose [note] has no Chinese. */
@Composable
fun HanVietNote(
    reading: String,
    note: String,
    modifier: Modifier = Modifier,
    misleadingMeaning: String? = null,
    word: String? = null,
) {
}

/**
 * Fills `%1$s`, `%2$s`... of an unformatted string resource, each argument in its color together with the quotes
 * around it. The order of the arguments may differ between languages.
 */
internal fun coloredArguments(template: String, arguments: List<Pair<String, Color>>): AnnotatedString =
    AnnotatedString("")
