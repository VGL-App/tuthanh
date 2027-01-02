package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.SettledLesson
import com.vglstudio.tuthanh.core.exercise.run.shownPercent
import kotlinx.coroutines.CoroutineScope

/** One go at [lesson] and what the ViewModel remembers about it. Learning it again is a new one. */
internal class LessonAttempt(
    val lesson: Lesson,
    val files: LessonFiles,
    val run: LessonRun,
    val sounds: LessonSounds,
    /** Ends with this go at the lesson, so nothing of it reaches the next one. */
    val scope: CoroutineScope,
) {
    /** The question whose files were asked for last. */
    var enteredId: String? = null
    var askingToExit = false
    var reloading = false

    /** Null until the score is final. */
    var sending: Sending? = null

    /** What the server said. Null until then. */
    var result: LessonResult? = null
    var completedLogged = false

    enum class Sending { RUNNING, FAILED, DONE }

    val settled: SettledLesson? get() = run.state.value.settled
    val isFinished: Boolean get() = run.state.value.stage is LessonStage.Finished

    /** The server decides as soon as it has answered. */
    private fun outcome(settled: SettledLesson): LessonOutcome {
        val answer = result
        val percent = if (answer == null) settled.score.percent else answer.score
        val passed = answer?.passed ?: settled.score.passed
        return when {
            percent != null -> LessonOutcome.Scored(percent, passed)
            passed -> LessonOutcome.Studied
            else -> LessonOutcome.NotScored
        }
    }

    private fun delivery(): ResultDelivery = when (sending) {
        Sending.FAILED -> ResultDelivery.NotSent
        Sending.DONE -> ResultDelivery.Sent(
            openLesson = result?.takeIf { it.passed }?.nextLesson?.takeIf { it.lockReason == null },
        )
        else -> ResultDelivery.Sending
    }

    fun finished(settled: SettledLesson): LessonUiState.Finished {
        val wrong = settled.submission.results
            .filter { it.tryNumber == 1 && it.outcome == AttemptOutcome.WRONG }
            .map { it.exerciseId }
            .toSet()
        return LessonUiState.Finished(
            title = lesson.title,
            passScore = lesson.passScore,
            outcome = outcome(settled),
            delivery = delivery(),
            wrongQuestions = lesson.exercises.filter { it.id in wrong },
            newWords = lesson.newWordIds.mapNotNull { lesson.words[it] },
        )
    }

    /**
     * Spec lesson, section 6. A lesson without a percentage leaves `score` out. [lessonId] is the one of the
     * destination, as in the other events.
     */
    fun completedEvent(lessonId: String, settled: SettledLesson): AnalyticsEvent {
        val outcome = outcome(settled)
        val scored = outcome as? LessonOutcome.Scored
        val skipped = settled.submission.results.count { it.outcome == AttemptOutcome.SKIPPED }
        return AnalyticsEvent(
            LessonViewModel.EVENT_COMPLETED,
            buildMap {
                put(LessonViewModel.PARAM_LESSON_ID, lessonId)
                put("passed", (scored?.passed ?: (outcome == LessonOutcome.Studied)).toString())
                if (scored != null) put("score", shownPercent(scored.percent).toString())
                put("speaking_skipped", skipped.toString())
            },
        )
    }
}
