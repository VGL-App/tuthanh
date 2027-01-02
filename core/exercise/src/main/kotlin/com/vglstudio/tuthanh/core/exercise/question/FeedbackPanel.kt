package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.BottomSheetPanel
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.exercise.R
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback

/** Right or wrong, and why. After a first wrong try it keeps back everything that would tell the right answer. */
@Composable
internal fun FeedbackPanel(
    question: Question<Exercise>,
    feedback: AnswerFeedback,
    type: ExerciseType<Exercise>,
    action: @Composable () -> Unit,
    windowInsets: WindowInsets,
    modifier: Modifier = Modifier,
) {
    val exercise = question.exercise
    val whyWrong = type.whyWrong(exercise, question.chosen)
    val explanation = when (feedback) {
        AnswerFeedback.CORRECT -> exercise.explanation
        AnswerFeedback.WRONG_FIRST -> whyWrong
        AnswerFeedback.WRONG_FINAL -> exercise.explanation?.takeIf { it.isNotBlank() } ?: whyWrong
    }?.takeIf { it.isNotBlank() }
    val readings = if (question.isOver) {
        exercise.wordIds.distinct().mapNotNull { question.words[it]?.withReading() }
    } else {
        emptyList()
    }
    BottomSheetPanel(
        title = withChinese(feedbackTitle(feedback, type.rightAnswer(exercise))),
        correct = feedback == AnswerFeedback.CORRECT,
        action = action,
        modifier = modifier,
        windowInsets = windowInsets,
        body = if (explanation == null && readings.isEmpty()) {
            null
        } else {
            {
                readings.forEach { (word, reading) ->
                    HanVietNote(
                        reading = reading.reading,
                        misleadingMeaning = word.meaning.takeUnless { reading.sameMeaning },
                        note = reading.note?.let { withChinese(it, inlineSize = true) },
                        word = word.hanzi.takeIf { readings.size > 1 },
                    )
                }
                if (explanation != null) Text(withChinese(explanation, inlineSize = true))
            }
        },
    )
}

@Composable
private fun feedbackTitle(feedback: AnswerFeedback, rightAnswer: String?): String = when {
    feedback == AnswerFeedback.CORRECT -> stringResource(DesignR.string.exercise_feedback_correct)
    feedback == AnswerFeedback.WRONG_FIRST -> stringResource(R.string.exercise_feedback_wrong_first)
    rightAnswer == null -> stringResource(DesignR.string.exercise_answer_wrong_description)
    else -> stringResource(R.string.exercise_feedback_wrong_final, rightAnswer)
}

private fun Word.withReading(): Pair<Word, SinoVietnamese>? = sinoVietnamese?.let { this to it }
