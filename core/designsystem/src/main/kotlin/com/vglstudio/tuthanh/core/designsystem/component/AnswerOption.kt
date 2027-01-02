package com.vglstudio.tuthanh.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/** What an [AnswerOption] shows. The three states with a result also have a word and an icon, never only a color. */
enum class AnswerState {
    Default,

    /** Chosen, not checked yet. */
    Selected,

    /** Chosen, and right. */
    Correct,

    /** Right, but the learner chose another one. */
    Solution,

    /** Chosen, and wrong. */
    Wrong,

    /** Neither chosen nor right, once the question is over. */
    Faded,
}

/** One answer to choose from, as plain text. */
@Composable
fun AnswerOption(
    text: String,
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = state.canBeChosen,
) {
    AnswerOption(state = state, onClick = onClick, modifier = modifier, enabled = enabled) { Text(text = text) }
}

/**
 * One answer to choose from. Text in [content] takes the color and the style of the option unless it sets its own.
 * While feedback is shown an option keeps its state but takes no taps, so the caller sets [enabled] to false for
 * [AnswerState.Default] too. Put `Modifier.selectableGroup()` on the parent of the options of a question.
 *
 * [content] must not hold anything built on `SubcomposeLayout`: [ToneWordHeadline], `BoxWithConstraints`, `LazyRow`.
 * The option asks how narrow its content can get before it measures it, and Compose stops the app when such a layout is
 * asked. [HanziText], [ToneWord] and [SentenceLine] are fine, and keep a Chinese word whole beside the mark; a plain
 * `Text` with Chinese does not.
 */
@Composable
fun AnswerOption(
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = state.canBeChosen,
    content: @Composable () -> Unit,
) {
    val look = state.look()
    val shape = RoundedCornerShape(Radius.md)
    CompositionLocalProvider(LocalContentColor provides look.content) {
        BesideOrAbove(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.answer)
                .clip(shape)
                .background(look.container)
                .border(look.borderWidth, look.border, shape)
                .selectable(
                    selected = state.isChosen,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
                // Compose draws the border inside the option; the design adds it to the padding.
                .padding(horizontal = Spacing.md + look.borderWidth, vertical = Spacing.sm + look.borderWidth),
            content = { ProvideTextStyle(MaterialTheme.typography.titleSmall, content) },
            mark = { state.mark?.let { ResultMark(it) } },
        )
    }
}

/**
 * [mark] at the right of [content]. With large text a mark can leave so little room that a word of the content would
 * break in the middle; then it goes under the content, which gets the whole width.
 */
@Composable
private fun BesideOrAbove(
    content: @Composable () -> Unit,
    mark: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            Box { content() }
            Box { mark() }
        },
        modifier = modifier,
    ) { (contentPart, markPart), constraints ->
        val side = markPart.measure(constraints.copy(minWidth = 0, minHeight = 0))
        val sideWidth = if (side.width > 0) side.width + Spacing.smd.roundToPx() else 0
        val widthBeside = (constraints.maxWidth - sideWidth).coerceAtLeast(0)
        val isBeside = contentPart.minIntrinsicWidth(Constraints.Infinity) <= widthBeside
        val width = if (isBeside) widthBeside else constraints.maxWidth
        val main = contentPart.measure(Constraints(minWidth = width, maxWidth = width))
        val markTop = if (isBeside) 0 else main.height + Spacing.xs.roundToPx()
        val height = maxOf(constraints.minHeight, main.height, markTop + side.height)
        layout(constraints.maxWidth, height) {
            if (isBeside) {
                main.placeRelative(0, Alignment.CenterVertically.align(main.height, height))
                val sideLeft = constraints.maxWidth - side.width
                side.placeRelative(sideLeft, Alignment.CenterVertically.align(side.height, height))
            } else {
                main.placeRelative(0, 0)
                side.placeRelative(0, markTop)
            }
        }
    }
}

@Composable
private fun ResultMark(mark: Mark) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(mark.text), style = MaterialTheme.typography.labelMedium)
        Icon(
            painter = painterResource(if (mark.right) R.drawable.ic_check else R.drawable.ic_close),
            // "Your answer" alone does not say that it is wrong; the words of the other two do say they are right.
            contentDescription = if (mark.right) null else stringResource(R.string.exercise_answer_wrong_description),
            modifier = Modifier.size(Sizes.icon),
        )
    }
}

private class Mark(@param:StringRes val text: Int, val right: Boolean)

private class AnswerLook(val container: Color, val content: Color, val border: Color, val borderWidth: Dp)

private val AnswerState.canBeChosen: Boolean
    get() = this == AnswerState.Default || this == AnswerState.Selected

private val AnswerState.isChosen: Boolean
    get() = this == AnswerState.Selected || this == AnswerState.Correct || this == AnswerState.Wrong

private val AnswerState.mark: Mark?
    get() = when (this) {
        AnswerState.Correct -> Mark(R.string.exercise_feedback_correct, right = true)
        AnswerState.Solution -> Mark(R.string.exercise_answer_correct, right = true)
        AnswerState.Wrong -> Mark(R.string.exercise_answer_yours, right = false)
        AnswerState.Default, AnswerState.Selected, AnswerState.Faded -> null
    }

@Composable
private fun AnswerState.look(): AnswerLook {
    val scheme = MaterialTheme.colorScheme
    val app = AppTheme.colors
    return when (this) {
        AnswerState.Default -> AnswerLook(scheme.surface, scheme.onSurface, scheme.outline, StrokeWidth.hair)

        AnswerState.Selected ->
            AnswerLook(scheme.primaryContainer, scheme.onPrimaryContainer, scheme.primary, StrokeWidth.thin)

        AnswerState.Correct, AnswerState.Solution ->
            AnswerLook(app.successContainer, app.onSuccessContainer, app.success, StrokeWidth.thin)

        AnswerState.Wrong -> AnswerLook(scheme.errorContainer, scheme.onErrorContainer, scheme.error, StrokeWidth.thin)

        AnswerState.Faded ->
            AnswerLook(scheme.surfaceVariant, scheme.onSurfaceVariant, scheme.surfaceVariant, StrokeWidth.hair)
    }
}
