package com.vglstudio.tuthanh.core.exercise.question

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.isRight
import java.io.File

/** One question as it is on screen now, for the look of its type. */
data class Question<out E : Exercise>(
    val exercise: E,
    /** Every word of the lesson by id. */
    val words: Map<String, Word>,
    /** In the order to show. */
    val optionIds: List<String>,
    /** What the learner has chosen. Once there is [feedback] it is what was checked. */
    val chosen: List<String>,
    /** Null while the learner can still choose. */
    val feedback: AnswerFeedback?,
    /**
     * What the learner chose with the switch. Also true when the question has no switch because its pinyin is the
     * answer: a type that asks for the reading must keep the pinyin back itself until the question [isOver].
     */
    val showPinyin: Boolean,
    val audio: QuestionAudio,
    /** The files of the lesson as they are now. */
    val files: LessonFilesState,
    /** Replaces [chosen]. Choosing is not answering: that is the main button. */
    val onChoose: (List<String>) -> Unit,
) {
    /** No try is left, so the question may show everything it kept back. */
    val isOver: Boolean
        get() = feedback == AnswerFeedback.CORRECT || feedback == AnswerFeedback.WRONG_FINAL

    /** Null until the picture is here. The question is drawn again when that changes. */
    fun imageOf(path: AssetPath): File? = (files.of(path) as? FileState.Ready)?.file
}

/** How to draw one option. After a first wrong try the right one looks like any other. */
internal fun Question<*>.stateOf(optionId: String): AnswerState {
    val isChosen = optionId in chosen
    return when {
        feedback == null -> if (isChosen) AnswerState.Selected else AnswerState.Default
        isChosen -> if (feedback == AnswerFeedback.CORRECT) AnswerState.Correct else AnswerState.Wrong
        !isOver -> AnswerState.Default
        exercise.isRight(listOf(optionId)) -> AnswerState.Solution
        else -> AnswerState.Faded
    }
}

/** What a button at the bottom asks for. Each names the question the button was drawn for, see `LessonRun`. */
sealed interface QuestionAction {
    val exerciseId: String

    data class Check(override val exerciseId: String, val answer: List<String>) : QuestionAction

    data class Retry(override val exerciseId: String) : QuestionAction

    data class Next(override val exerciseId: String) : QuestionAction

    /** "Bỏ qua câu này": give it to `LessonRun.skipForMissingFile`. */
    data class Skip(override val exerciseId: String) : QuestionAction
}
