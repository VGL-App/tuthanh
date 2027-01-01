package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptReceipt
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.SubmissionReceipt
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * A server in memory with the sample content of this module, following docs/research/lesson-contract.md. Staging and
 * tests only, never production (ADR-1001, section 2). Share one between the repositories; the progress is lost when
 * the app closes. Safe to call from any thread.
 */
class FakeServer(
    private val reader: ContractReader,
    private val networkFailures: NetworkFailureReporter,
    private val conditions: FakeConditions = FakeConditions(),
    private val clock: Clock = Clock.systemDefaultZone(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    // Everything below is read and written under this lock: a submission changes the path and the sessions together.
    private val lock = Any()
    private var startedProgress: FakeProgress? = null
    private val sessions = mutableMapOf<String, FakeSession>()

    /** Lessons as the server sees them, with every question. */
    private val ownLessons = mutableMapOf<String, Lesson>()

    internal suspend fun loadPath(): ApiResult<LearningPath> = answer(FakeCall.LOAD_PATH) {
        progress().map { it.pathOn(today()) }
    }

    /** A locked lesson is served too: opening it is up to the app. */
    internal suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        answer(FakeCall.LOAD_LESSON) { readLesson(lessonId, supportedTypes) }

    internal suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> = answer(FakeCall.SUBMIT) {
        ownLesson(submission.lessonId).flatMap { lesson ->
            progress().flatMap { progress ->
                val session = sessions.getOrPut(submission.sessionId) { FakeSession(lesson.id) }
                if (session.lessonId == lesson.id) {
                    ApiResult.Success(record(submission, session, lesson, progress))
                } else {
                    ApiResult.Failure(ApiError.Server(SESSION_MISMATCH))
                }
            }
        }
    }

    private fun record(
        submission: LessonSubmission,
        session: FakeSession,
        lesson: Lesson,
        progress: FakeProgress,
    ): SubmissionReceipt {
        // The latest call wins: results sent one by one may leave out more questions each time.
        session.exerciseCount = submission.exerciseCount
        session.omitted = submission.omitted.associate { it.exerciseId to it.reason }
        return SubmissionReceipt(
            sessionId = submission.sessionId,
            attempts = submission.results.map { AttemptReceipt(it.attemptId, receive(it, session, lesson)) },
            lessonResult = if (conditions.takeWithheldResult()) null else resultOf(session, lesson, progress),
        )
    }

    private suspend fun <T> answer(call: FakeCall, work: () -> ApiResult<T>): ApiResult<T> {
        delay(conditions.delay)
        val planned = conditions.failureOf(call)
        if (planned != null && !planned.afterWork) return failed(planned.failure)
        val answer = withContext(dispatcher) { synchronized(lock) { work() } }
        return if (planned == null) answer else failed(planned.failure)
    }

    private fun failed(failure: FakeFailure): ApiResult.Failure = when (failure) {
        FakeFailure.Network -> {
            networkFailures.reportNetworkFailure(SOURCE)
            ApiResult.Failure(ApiError.Network)
        }

        is FakeFailure.Server -> ApiResult.Failure(ApiError.Server(failure.code))
    }

    /** An id is known in every session. One of another session is not added to this one, so this one stays incomplete. */
    private fun receive(result: AttemptResult, session: FakeSession, lesson: Lesson): AttemptStatus {
        val known = sessions.values.firstNotNullOfOrNull { it.attempts[result.attemptId] }
        if (known != null) return known.refusal ?: AttemptStatus.Duplicate
        val errorCode = conditions.refusalOf(result)
            ?: UNKNOWN_EXERCISE.takeIf { result.exerciseId !in lesson.scoredIds + lesson.unscoredIds }
        val refusal = errorCode?.let { AttemptStatus.Rejected(it) }
        session.attempts[result.attemptId] = ReceivedAttempt(result, refusal)
        return refusal ?: AttemptStatus.Recorded
    }

    /** Null until every question of the session has its first try. After that, every answer has a result. */
    private fun resultOf(session: FakeSession, lesson: Lesson, progress: FakeProgress): LessonResult? {
        if (session.streakIncreased == null && session.firstTries().size != session.exerciseCount) return null
        val verdict = judge(lesson, session)
        val streakIncreased = session.streakIncreased ?: progress.study(today(), session.minutes())
        session.streakIncreased = streakIncreased
        if (verdict.changesLesson) progress.record(lesson.id, verdict)
        return progress.resultOf(lesson.id, verdict, streakIncreased, today())
    }

    private fun progress(): ApiResult<FakeProgress> {
        startedProgress?.let { return ApiResult.Success(it) }
        return reader.readPath(sampleText("path")).map { path ->
            FakeProgress(path, today()).also { startedProgress = it }
        }
    }

    private fun ownLesson(lessonId: String): ApiResult<Lesson> {
        ownLessons[lessonId]?.let { return ApiResult.Success(it) }
        return readLesson(lessonId, READABLE_TYPES).map { lesson -> lesson.also { ownLessons[lessonId] = it } }
    }

    private fun readLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        progress().flatMap { progress ->
            if (progress.hasLesson(lessonId)) {
                reader.readLesson(sampleText(lessonId), supportedTypes)
            } else {
                ApiResult.Failure(ApiError.Server(UNKNOWN_LESSON))
            }
        }

    private fun today(): LocalDate = LocalDate.now(clock)

    private companion object {
        const val SOURCE = "api"
        const val UNKNOWN_LESSON = "unknown_lesson"

        /** A rule of this fake server only, the contract has no such code. */
        const val SESSION_MISMATCH = "session_mismatch"
        val READABLE_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

        fun sampleText(name: String): String =
            checkNotNull(FakeServer::class.java.getResource("/fake-api/$name.json")) { "no sample $name" }.readText()
    }
}

private inline fun <T, R> ApiResult<T>.flatMap(next: (T) -> ApiResult<R>): ApiResult<R> = when (this) {
    is ApiResult.Success -> next(value)
    is ApiResult.Failure -> this
}

private inline fun <T, R> ApiResult<T>.map(change: (T) -> R): ApiResult<R> = flatMap { ApiResult.Success(change(it)) }
