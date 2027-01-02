package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage

/**
 * The screen around every question: the bar on top and the main button stay in place, the question scrolls between
 * them, and the panel with the feedback takes the place of the button once an answer is checked.
 *
 * [stage] and [progress] come from `LessonRun`, [words] from the lesson. Only what is chosen and not checked yet is
 * kept here. Give each [QuestionAction] to the function of `LessonRun` with its name. [pinyinShown] is null when the
 * question must not offer the switch. [files] is the state of `LessonFiles`, collected: give the new one on each change.
 * While a file the question needs is not here, its answer cannot be checked. [audio] comes from [rememberQuestionAudio].
 * [windowInsets] is the part of the window this screen must not draw content in.
 */
@Composable
fun QuestionFrame(
    stage: LessonStage.Asking,
    progress: LessonProgress,
    words: Map<String, Word>,
    types: ExerciseTypeRegistry,
    onAction: (QuestionAction) -> Unit,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    files: LessonFilesState,
    audio: QuestionAudio,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) {
    val exercise = stage.exercise
    val type = types.of(exercise)
    var choice by rememberChoice(exercise.id, stage.tryNumber)
    val question = Question(
        exercise = exercise,
        words = words,
        optionIds = stage.optionIds,
        chosen = if (stage.feedback == null) choice else stage.answer,
        feedback = stage.feedback,
        showPinyin = pinyinShown ?: true,
        audio = audio,
        files = files,
        onChoose = { choice = it },
    )
    val sides = windowInsets.only(WindowInsetsSides.Horizontal)
    val top = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val bottom = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            LessonTopBar(
                current = progress.current,
                total = progress.total,
                onExit = onExit,
                pinyinShown = pinyinShown,
                onPinyinShownChange = onPinyinShownChange,
                modifier = Modifier.windowInsetsPadding(top),
            )
            Column(modifier = Modifier.weight(1f)) {
                // A new question starts at its top, and its look starts with nothing remembered from the one before.
                key(exercise.id) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(sides)
                            .padding(start = Spacing.md, end = Spacing.md, bottom = Spacing.md),
                        verticalArrangement = type.centeredPart?.takeIf { stage.feedback == null }
                            ?.let { CenteredPart(it) }
                            ?: Arrangement.spacedBy(Spacing.md),
                    ) {
                        type.Content(question)
                    }
                }
                if (stage.feedback == null) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(bottom)
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        if (files.canSkip(exercise)) {
                            AppButton(
                                text = stringResource(R.string.exercise_action_skip_question),
                                onClick = guardedTap(exercise.id) { onAction(QuestionAction.Skip(exercise.id)) },
                                style = AppButtonStyle.Secondary,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        MainButton(question, stage.tryNumber, onAction)
                    }
                }
                // Always here, also while empty: a screen reader only reads what is added to a live region it already
                // knows. It then reads the panel from its title on, in the order on screen.
                Box(
                    modifier = Modifier
                        .then(PanelHeight)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                ) {
                    stage.feedback?.let { feedback ->
                        FeedbackPanel(
                            question = question,
                            feedback = feedback,
                            type = type,
                            action = { MainButton(question, stage.tryNumber, onAction) },
                            windowInsets = bottom,
                        )
                    }
                }
            }
        }
    }
}

/** [Spacing.md] between parts, and half of the height left over on each side of the part at [index]. */
private class CenteredPart(private val index: Int) : Arrangement.Vertical {
    override val spacing = Spacing.md

    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        val gap = spacing.roundToPx()
        val spare = (totalSize - sizes.sum() - gap * (sizes.size - 1)).coerceAtLeast(0)
        var top = 0
        sizes.forEachIndexed { part, size ->
            if (part == index) top += spare / 2
            if (part == index + 1) top += spare - spare / 2
            outPositions[part] = top
            top += size + gap
        }
    }
}

/** The next step of the question. Until an answer is checked that is "Kiểm tra", or "Tiếp tục" on a card. */
@Composable
private fun MainButton(question: Question<*>, tryNumber: Int, onAction: (QuestionAction) -> Unit) {
    val exerciseId = question.exercise.id
    val (text, action) = when {
        question.optionIds.isEmpty() || question.isOver ->
            R.string.exercise_action_continue to QuestionAction.Next(exerciseId)

        question.feedback == AnswerFeedback.WRONG_FIRST ->
            R.string.exercise_action_retry to QuestionAction.Retry(exerciseId)

        else -> R.string.exercise_action_check to QuestionAction.Check(exerciseId, question.chosen)
    }
    PrimaryButton(
        text = stringResource(text),
        onClick = guardedTap(exerciseId, tryNumber, question.feedback) { onAction(action) },
        modifier = Modifier.fillMaxWidth(),
        // Without the sound it asks about, an answer would be a guess and would count as wrong.
        enabled = action !is QuestionAction.Check ||
            (action.answer.isNotEmpty() && !question.files.isBlocked(question.exercise)),
    )
}

/**
 * At most [PANEL_MAX_SHARE] of the height there is, so the question never disappears behind a long explanation. An empty
 * panel takes no height either, but it keeps one pixel that lies over the margin of the button: Android does not know a
 * node without a size.
 */
private val PanelHeight = Modifier.layout { measurable, constraints ->
    val maxHeight = (constraints.maxHeight * PANEL_MAX_SHARE).toInt().coerceAtLeast(1)
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.maxWidth, minHeight = 1, maxHeight = maxHeight),
    )
    val height = if (placeable.height > 1) placeable.height else 0
    layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
}

/** The panels of the design take less than half. Large text on a low screen needs the limit. */
private const val PANEL_MAX_SHARE = 2f / 3
