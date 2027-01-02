package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.NoScoreReason

/** Everything the lesson screen needs to draw itself, from opening a lesson to its result. */
sealed interface LessonUiState {
    /** Also while the network dialog covers a first load that failed. [title] is null if the caller gave none. */
    data class Loading(val title: String?) : LessonUiState

    data class LoadFailed(val title: String?) : LessonUiState

    /** Give [files] to both the question frame and `rememberQuestionAudio`: they have to see the same moment. */
    data class Learning(
        val question: LessonStage.Asking,
        val progress: LessonProgress,
        /** Every word of the lesson by id. */
        val words: Map<String, Word>,
        val files: LessonFilesState,
        val sounds: LessonSounds,
        val pinyinShown: Boolean,
        /** Ask the learner whether to leave: the part already done would be lost. */
        val askingToExit: Boolean,
    ) : LessonUiState

    /**
     * No question is left that could give a score (spec lesson, KB-11). Nothing was sent. [reloading] is true while
     * "Tải lại bài" looks for the missing files: the exit button still works, the reload button does not.
     */
    data class NoScore(val reason: NoScoreReason, val reloading: Boolean) : LessonUiState

    /** The result screen. */
    data class Finished(
        val title: String,
        /** What the lesson asks for, in percent, exact. */
        val passScore: Double,
        val outcome: LessonOutcome,
        val delivery: ResultDelivery,
        /** Questions whose first answer was wrong, in the order of the lesson. */
        val wrongQuestions: List<Exercise>,
        val newWords: List<Word>,
    ) : LessonUiState
}

/** Worked out by the app until the server has answered, then always what the server said. */
sealed interface LessonOutcome {
    /** [percent] is exact. Show it with `shownPercent`. */
    data class Scored(val percent: Double, val passed: Boolean) : LessonOutcome

    /** A lesson without scored questions: done is passed, and there is no percentage. */
    data object Studied : LessonOutcome

    /** The server refused every question that counted. Neither passed nor failed: offer the lesson again. */
    data object NotScored : LessonOutcome
}

sealed interface ResultDelivery {
    data object Sending : ResultDelivery

    /** Offer "Gửi lại", and do not say that the next lesson is open. */
    data object NotSent : ResultDelivery

    /** [openLesson] is the next lesson if this one was passed and the learner may open it now. */
    data class Sent(val openLesson: NextLesson?) : ResultDelivery
}
