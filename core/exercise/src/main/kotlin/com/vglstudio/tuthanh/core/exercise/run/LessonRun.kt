package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.time.Clock
import java.time.Duration
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * One go at a lesson, from the first question to the result to send (spec lesson, KB-2, KB-4, KB-11, KB-36).
 * Learning the lesson again is a new [LessonRun], with new ids.
 *
 * Kept by a ViewModel and called from the main thread only. A call that does not fit the current stage does nothing.
 * Calls that can leave a question, or answer it, name the question the button was drawn for: a second tap that comes
 * in after the run has moved on must not touch the next one. Create it when the first question shows: answer times
 * count from then.
 */
class LessonRun(
    private val lesson: Lesson,
    private val logger: AppLogger,
    private val clock: Clock = Clock.systemUTC(),
    private val random: Random = Random.Default,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private val sessionId = newId()
    private val exercises = lesson.exercises

    /** Questions with their last answer given, and cards already passed. */
    private val done = mutableSetOf<String>()
    private val missingFiles = mutableSetOf<String>()
    private val results = mutableListOf<AttemptResult>()
    private var settled: SettledLesson? = null
    private var askedAt = clock.instant()

    private val mutableState = MutableStateFlow(
        stateOf(lesson.noScoreAtOpening()?.let(::noScore) ?: nextStage()),
    )
    val state: StateFlow<LessonRunState> = mutableState.asStateFlow()

    /** "Kiểm tra". [answer] holds option ids, as sent to the server. */
    fun answer(exerciseId: String, answer: List<String>) {
        val asking = asking(exerciseId) ?: return
        val exercise = asking.exercise
        if (asking.feedback != null || exercise.optionIds.isEmpty() || answer.isEmpty()) return
        val right = exercise.isRight(answer)
        val now = clock.instant()
        results += AttemptResult(
            attemptId = newId(),
            exerciseId = exercise.id,
            tryNumber = asking.tryNumber,
            outcome = if (right) AttemptOutcome.CORRECT else AttemptOutcome.WRONG,
            answer = answer,
            // The device clock may be set back while a question is open.
            durationMs = Duration.between(askedAt, now).toMillis().coerceAtLeast(0),
            answeredAt = now,
        )
        val feedback = when {
            right -> AnswerFeedback.CORRECT
            asking.tryNumber == 1 && exercise.hasSecondTry -> AnswerFeedback.WRONG_FIRST
            else -> AnswerFeedback.WRONG_FINAL
        }
        logger.info(TAG, "Question ${exercise.id}, try ${asking.tryNumber}: $feedback")
        if (feedback != AnswerFeedback.WRONG_FIRST) finish(exercise)
        show(asking.copy(answer = answer, feedback = feedback))
    }

    /** "Làm lại", after a first wrong answer. It stays on the question, so a second tap finds nothing to do. */
    fun retry() {
        val asking = asking()?.takeIf { it.feedback == AnswerFeedback.WRONG_FIRST } ?: return
        askedAt = clock.instant()
        show(LessonStage.Asking(asking.exercise, tryNumber = 2, optionIds = asking.optionIds.reordered(random)))
    }

    /** "Tiếp tục", after the last answer to a question, or on a card. */
    fun next(exerciseId: String) {
        val exercise = asking(exerciseId)?.exercise ?: return
        if (exercise.optionIds.isEmpty()) finish(exercise)
        if (exercise.id in done) show(nextStage())
    }

    /**
     * "Bỏ qua câu này", when [LessonFilesState.canSkip]. A question already answered once stays wrong: it is in the
     * results, so it cannot be dropped too.
     */
    fun skipForMissingFile(exerciseId: String) {
        val asking = asking(exerciseId)?.takeIf { it.feedback == null } ?: return
        val exercise = asking.exercise
        if (exercise.requiredFiles.isEmpty()) return
        if (asking.tryNumber == 1) {
            missingFiles += exercise.id
            logger.info(TAG, "Question ${exercise.id} dropped: ${OmitReason.ASSET_UNAVAILABLE.code}")
            settleWhenScoreIsFinal()
        } else {
            finish(exercise)
        }
        show(nextStage())
    }

    /** The questions "Tải lại bài" has to find files for: give them to [LessonFiles.reload], then call [reopen]. */
    fun questionsMissingFiles(): List<Exercise> = exercises.filter { it.id in missingFiles }

    /** Goes on with the questions in [exerciseIds], whose files are here now. None of them: the screen stays. */
    fun reopen(exerciseIds: Set<String>) {
        val stage = state.value.stage
        if (stage !is LessonStage.NoScore) return
        val back = missingFiles.intersect(exerciseIds)
        logger.info(TAG, "Reload: ${back.size} of ${missingFiles.size} questions are back")
        if (back.isEmpty()) return
        missingFiles -= back
        show(nextStage())
    }

    private fun asking() = state.value.stage as? LessonStage.Asking

    private fun asking(exerciseId: String) = asking()?.takeIf { it.exercise.id == exerciseId }

    private fun finish(exercise: Exercise) {
        done += exercise.id
        settleWhenScoreIsFinal()
    }

    private fun settleWhenScoreIsFinal() {
        val scored = exercises.filter { it.isScored && it.id !in missingFiles }
        if (scored.isNotEmpty() && scored.all { it.id in done }) settle()
    }

    private fun nextStage(): LessonStage {
        val next = exercises.firstOrNull { it.id !in done && it.id !in missingFiles }
        if (next != null) {
            askedAt = clock.instant()
            return LessonStage.Asking(next, tryNumber = 1, optionIds = next.optionIds)
        }
        val dropped = lesson.droppedWhileReading +
            questionsMissingFiles().map { Dropped(OmitReason.ASSET_UNAVAILABLE, it.isScored) }
        noScoreReason(exercises.filter { it.id in done }, dropped)?.let { return noScore(it) }
        // Only a lesson of cards gets here unsettled: its end is what settles it.
        settle()
        return LessonStage.Finished
    }

    private fun noScore(reason: NoScoreReason): LessonStage {
        logger.info(TAG, "Lesson ${lesson.id} has no score: $reason")
        return LessonStage.NoScore(reason)
    }

    private fun settle() {
        if (settled != null) return
        val firstTries = results.filter { it.tryNumber == 1 }
        val correct = firstTries.count { it.outcome == AttemptOutcome.CORRECT }
        val score = lessonScore(correct, firstTries.size, lesson.passScore)
        val submission = LessonSubmission(
            sessionId = sessionId,
            lessonId = lesson.id,
            lessonVersion = lesson.version,
            exerciseCount = firstTries.size,
            results = results.toList(),
            omitted = omitted(),
        )
        settled = SettledLesson(submission, score)
        logger.info(TAG, "Lesson ${lesson.id} settled: $correct of ${firstTries.size}, passed=${score.passed}")
    }

    /** A question without a usable id cannot be named to the server (see `SkippedExercise`). */
    private fun omitted(): List<OmittedExercise> =
        lesson.skipped.mapNotNull { skipped -> skipped.id?.let { OmittedExercise(it, skipped.reason) } } +
            questionsMissingFiles().map { OmittedExercise(it.id, OmitReason.ASSET_UNAVAILABLE) }

    private fun show(stage: LessonStage) {
        mutableState.value = stateOf(stage)
    }

    private fun stateOf(stage: LessonStage): LessonRunState {
        val total = exercises.size - missingFiles.size
        val current = if (stage is LessonStage.Asking) (done - stage.exercise.id).size + 1 else total
        return LessonRunState(
            stage = stage,
            progress = LessonProgress(current, total),
            hasStarted = done.isNotEmpty() || results.isNotEmpty(),
            settled = settled,
        )
    }

    private companion object {
        const val TAG = "lesson-run"
    }
}
