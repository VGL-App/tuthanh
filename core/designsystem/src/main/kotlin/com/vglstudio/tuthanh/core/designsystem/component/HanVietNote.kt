package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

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
    val colors = MaterialTheme.colorScheme
    val warns = misleadingMeaning != null
    val labelColor = if (warns) colors.onPrimaryContainer else colors.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelMedium
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .background(if (warns) colors.primaryContainer else colors.surfaceVariant, RoundedCornerShape(Radius.md))
            .padding(horizontal = Spacing.md, vertical = Spacing.smd),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (warns) {
                Icon(
                    painter = painterResource(R.drawable.ic_error),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconSm),
                    tint = labelColor,
                )
            }
            Text(
                text = labelOf(
                    word = word,
                    label = stringResource(
                        if (warns) R.string.exercise_hanviet_mismatch_label else R.string.exercise_hanviet_label,
                    ),
                ),
                color = labelColor,
                // The Chinese characters are larger than the label; in its own line height two lines would touch.
                style = if (word == null) {
                    labelStyle
                } else {
                    labelStyle.copy(lineHeight = AppTheme.textStyles.hanziInline.lineHeight)
                },
            )
        }
        Text(
            text = if (misleadingMeaning == null) {
                AnnotatedString(reading)
            } else {
                coloredArguments(
                    template = stringResource(R.string.exercise_hanviet_mismatch),
                    arguments = listOf(
                        reading to colors.onErrorContainer,
                        misleadingMeaning to AppTheme.colors.onSuccessContainer,
                    ),
                )
            },
            color = colors.onSurface,
            style = MaterialTheme.typography.titleLarge,
        )
        if (note != null) {
            Text(text = note, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
        }
    }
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
    HanVietNote(
        reading = reading,
        modifier = modifier,
        misleadingMeaning = misleadingMeaning,
        note = AnnotatedString(note),
        word = word,
    )
}

@Composable
private fun labelOf(word: String?, label: String): AnnotatedString {
    if (word == null) return AnnotatedString(label)
    val text = stringResource(R.string.exercise_hanviet_of_word, label, word)
    val start = text.lastIndexOf(word)
    val hanzi = AppTheme.textStyles.hanziInline.toSpanStyle()
    return AnnotatedString(text, spanStyles = listOf(AnnotatedString.Range(hanzi, start, start + word.length)))
}

/**
 * Fills `%1$s`, `%2$s`... of an unformatted string resource, each argument in its color together with the quotes
 * around it. The order of the arguments may differ between languages.
 */
internal fun coloredArguments(template: String, arguments: List<Pair<String, Color>>): AnnotatedString =
    buildAnnotatedString {
        var end = 0
        QuotedArgument.findAll(template).forEach { match ->
            append(template.substring(end, match.range.first))
            val (open, number, close) = match.destructured
            val (argument, color) = arguments[number.toInt() - 1]
            withStyle(SpanStyle(color = color)) { append(open + argument + close) }
            end = match.range.last + 1
        }
        append(template.substring(end))
    }

private val QuotedArgument = Regex("""(“?)%(\d)\${'$'}s(”?)""")
