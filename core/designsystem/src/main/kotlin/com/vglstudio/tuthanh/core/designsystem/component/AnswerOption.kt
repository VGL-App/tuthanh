package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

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
    enabled: Boolean = true,
) {
}

/**
 * One answer to choose from. Text in [content] takes the color and the style of the option unless it sets its own.
 * While feedback is shown an option keeps its state but takes no taps, so the caller sets [enabled] to false for
 * [AnswerState.Default] too. Put `Modifier.selectableGroup()` on the parent of the options of a question.
 */
@Composable
fun AnswerOption(
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
}
