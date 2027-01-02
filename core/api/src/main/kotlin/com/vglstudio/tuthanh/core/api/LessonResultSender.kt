package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.logging.AppLogger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Sends the results of lessons. It works in [scope], which lives as long as the app: a learner who leaves the lesson
 * does not stop a result on its way. Nothing is stored, so a result that was not sent when the app closes is lost.
 */
@Singleton
class LessonResultSender(
    private val repository: LessonRepository,
    private val logger: AppLogger,
    private val scope: CoroutineScope,
) : LessonResults {
    @Inject
    constructor(repository: LessonRepository, logger: AppLogger) :
        this(repository, logger, CoroutineScope(SupervisorJob() + Dispatchers.Default))

    private val _recorded = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override val recorded: Flow<String> = _recorded.asSharedFlow()

    /**
     * Starts sending at once. Ends with the result of the server, or with null while the server does not have the
     * whole go at the lesson: then send the same [submission] again. Cancelling the wait does not stop the sending.
     */
    fun send(submission: LessonSubmission): Deferred<LessonResult?> = scope.async {
        val answer = try {
            repository.submit(submission)
        } catch (error: Exception) {
            // Also a CancellationException, such as a timeout inside the call: only the end of [scope] is ours to pass
            // on. Anything else would leave the learner looking at "sending" for good.
            ensureActive()
            // No message: it may hold what the learner answered.
            return@async notSent(submission, error.javaClass.simpleName)
        }
        when (answer) {
            is ApiResult.Success -> accept(submission, answer.value)
            is ApiResult.Failure -> notSent(submission, answer.error.logName())
        }
    }

    private fun accept(submission: LessonSubmission, receipt: SubmissionReceipt): LessonResult? {
        if (receipt.sessionId != submission.sessionId) return notSent(submission, "another session answered")
        logRejected(submission, receipt)
        val result = receipt.lessonResult ?: return notSent(submission, "session incomplete")
        logger.info(TAG, "Lesson ${submission.lessonId}: result recorded, passed=${result.passed}")
        _recorded.tryEmit(submission.lessonId)
        return result
    }

    /** The learner is not told (contract, section 5), so the log is the only trace. */
    private fun logRejected(submission: LessonSubmission, receipt: SubmissionReceipt) {
        val sent = submission.results.associateBy { it.attemptId }
        receipt.attempts.forEach { attempt ->
            val status = attempt.status as? AttemptStatus.Rejected ?: return@forEach
            val result = sent[attempt.attemptId]
            val question = if (result == null) "unknown, try 0" else "${result.exerciseId}, try ${result.tryNumber}"
            logger.warn(TAG, "Question $question rejected: ${logCode(status.errorCode)}")
        }
    }

    private fun notSent(submission: LessonSubmission, reason: String): LessonResult? {
        logger.warn(TAG, "Lesson ${submission.lessonId}: result not sent, $reason")
        return null
    }

    private companion object {
        const val TAG = "lesson-result"
    }
}
