package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.LessonSubmission

data class LessonRunState(
    val stage: LessonStage,
    val progress: LessonProgress,
    /**
     * At least one question was answered or one card passed, so leaving now would lose something. Skipping a question
     * for a missing file does not count.
     */
    val hasStarted: Boolean,
    /** Set once, as soon as the score cannot change any more; cards may still follow. Send it right away. */
    val settled: SettledLesson?,
)

/** "6/14": [current] is the question on screen, [total] leaves out every question that was dropped. */
data class LessonProgress(val current: Int, val total: Int)

/** Sending again uses this same [submission], so the server sees the same ids. */
data class SettledLesson(val submission: LessonSubmission, val score: LessonScore)

sealed interface LessonStage {
    data class Asking(
        val exercise: Exercise,
        /** 1, or 2 after "Làm lại". */
        val tryNumber: Int,
        /** In the order to show. `true` and `false` for a true or false question, empty for a card. */
        val optionIds: List<String>,
        /** What was checked in this try, empty until then. */
        val answer: List<String> = emptyList(),
        /** Null until an answer is checked. */
        val feedback: AnswerFeedback? = null,
    ) : LessonStage

    /** Every scored question was dropped, or nothing is left to show. Nothing is sent (spec lesson, KB-11). */
    data class NoScore(val reason: NoScoreReason) : LessonStage

    /** The end of the lesson. [LessonRunState.settled] is set. */
    data object Finished : LessonStage
}

enum class AnswerFeedback {
    CORRECT,

    /** Wrong with a second try left: do not show the right answer. */
    WRONG_FIRST,

    WRONG_FINAL,
}

/** In order of priority (spec lesson, KB-11). */
enum class NoScoreReason {
    /** Offer "Tải lại bài". */
    MISSING_FILES,

    /** Ask to update the app. */
    UPDATE_NEEDED,

    /** The lesson could not be loaded. */
    BROKEN_CONTENT,
}
