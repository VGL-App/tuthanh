package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.IOException
import java.time.Instant
import javax.inject.Singleton
import kotlin.coroutines.ContinuationInterceptor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonResultSenderTest {
    private val answers = mutableListOf<CompletableDeferred<ApiResult<SubmissionReceipt>>>()
    private val sent = mutableListOf<LessonSubmission>()
    private val logger = RecordingAppLogger()
    private val recorded = mutableListOf<String>()

    private val repository = object : LessonRepository {
        override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>) = error("not used")

        override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> {
            sent += submission
            return CompletableDeferred<ApiResult<SubmissionReceipt>>().also { answers += it }.await()
        }
    }

    private val submission = LessonSubmission(
        sessionId = "session-1",
        lessonId = "hsk1-u01-l01",
        lessonVersion = 1,
        exerciseCount = 1,
        results = listOf(attempt("first", tryNumber = 1), attempt("second", tryNumber = 2)),
        omitted = emptyList(),
    )

    private val result = LessonResult(
        score = 80.0,
        passed = true,
        nextLesson = null,
        streak = Streak(days = 1, increased = true, studiedDatesThisWeek = emptyList()),
        minutesToday = 5,
        dailyGoalMinutes = 10,
        dueWordCount = 0,
    )

    private fun attempt(id: String, tryNumber: Int) = AttemptResult(
        attemptId = id,
        exerciseId = "e06",
        tryNumber = tryNumber,
        outcome = AttemptOutcome.CORRECT,
        answer = listOf("secret answer"),
        durationMs = 1_000,
        answeredAt = Instant.EPOCH,
    )

    private fun receipt(
        sessionId: String = submission.sessionId,
        result: LessonResult? = this.result,
        attempts: List<AttemptReceipt> = listOf("first", "second").map { AttemptReceipt(it, AttemptStatus.Recorded) },
    ) = ApiResult.Success(SubmissionReceipt(sessionId, attempts, result))

    private fun TestScope.sender(): LessonResultSender {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val sender = LessonResultSender(repository, logger, TestScope(dispatcher))
        backgroundScope.launch(dispatcher) { sender.recorded.collect { recorded += it } }
        return sender
    }

    private val warnings get() = logger.entries.filter { it.level == LogLevel.WARN }.map { it.message }

    @Test
    fun recordedResult_isReturned_andToldOnce() = runTest {
        val answer = sender().send(submission)
        assertEquals(listOf(submission), sent)
        assertEquals(emptyList<String>(), recorded)

        answers.single().complete(receipt())
        assertEquals(result, answer.await())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
        assertEquals(emptyList<String>(), warnings)
    }

    @Test
    fun failedCall_hasNoResult_andTellsNobody() = runTest {
        val kinds = mapOf(
            ApiError.Network to "network",
            ApiError.Server("maintenance") to "server code=maintenance",
            ApiError.Server() to "server code=none",
            ApiError.InvalidResponse to "invalid_response",
            ApiError.NoServer to "no_server",
        )
        val sender = sender()
        kinds.forEach { (error, logged) ->
            val answer = sender.send(submission)
            answers.last().complete(ApiResult.Failure(error))
            assertNull(answer.await())
            assertEquals("Lesson hsk1-u01-l01: result not sent, $logged", warnings.last())
        }
        assertEquals(emptyList<String>(), recorded)
    }

    @Test
    fun answerWithoutLessonResult_isNotRecordedYet() = runTest {
        val sender = sender()
        val first = sender.send(submission)
        answers.last().complete(receipt(result = null))
        assertNull(first.await())
        assertEquals(emptyList<String>(), recorded)
        assertEquals(listOf("Lesson hsk1-u01-l01: result not sent, session incomplete"), warnings)

        val second = sender.send(submission)
        answers.last().complete(receipt())
        assertEquals(result, second.await())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
    }

    @Test
    fun answerToAnotherSession_isNotAResult() = runTest {
        val answer = sender().send(submission)
        answers.single().complete(receipt(sessionId = "session-2"))

        assertNull(answer.await())
        assertEquals(emptyList<String>(), recorded)
        assertEquals(listOf("Lesson hsk1-u01-l01: result not sent, another session answered"), warnings)
    }

    @Test
    fun rejectedAttempts_areLoggedWithCodeAndQuestion_only() = runTest {
        val statuses = listOf(
            AttemptReceipt("first", AttemptStatus.Rejected("unknown_exercise")),
            AttemptReceipt("second", AttemptStatus.Duplicate),
            AttemptReceipt("stranger", AttemptStatus.Rejected(null)),
        )
        val answer = sender().send(submission)
        answers.single().complete(receipt(attempts = statuses))

        assertEquals(result, answer.await())
        assertEquals(
            listOf(
                "Question e06, try 1 rejected: unknown_exercise",
                "Question unknown, try 0 rejected: none",
            ),
            warnings,
        )
        assertTrue(logger.entries.none { "secret" in it.message || "session-1" in it.message })
    }

    /** The code is text from the server: it may be anything, also what the learner typed. */
    @Test
    fun codeThatIsNoCode_isNotLogged() {
        assertEquals("unknown_exercise", logCode("unknown_exercise"))
        assertEquals("E-4.2", logCode("E-4.2"))
        assertEquals("a".repeat(40), logCode("a".repeat(40)))
        assertEquals("none", logCode(null))
        listOf("a".repeat(41), "", "two words", "答案", "line\nbreak", "code\n").forEach {
            assertEquals("unreadable", logCode(it))
        }
        assertEquals("server code=unreadable", ApiError.Server("learner wrote this").logName())
    }

    /** Without an answer the learner would look at "sending" for good, so every way to fail has to end in null. */
    @Test
    fun repositoryThatThrows_countsAsNotSent() = runTest {
        val kinds = listOf(
            IllegalStateException("secret answer"),
            IOException("secret answer"),
            CancellationException("secret answer"),
        )
        val sender = sender()
        kinds.forEach { error ->
            val answer = sender.send(submission)
            answers.last().completeExceptionally(error)
            assertNull(answer.await())
            assertEquals("Lesson hsk1-u01-l01: result not sent, ${error.javaClass.simpleName}", warnings.last())
        }
        assertTrue(logger.entries.none { "secret" in it.message || it.error != null })
        assertEquals(emptyList<String>(), recorded)

        val again = sender.send(submission)
        answers.last().complete(receipt())
        assertEquals("the sender still works", result, again.await())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
    }

    /** It is a CancellationException, yet nobody cancelled the sending. */
    @Test
    fun timeoutInsideTheCall_countsAsNotSent() = runTest {
        val slow = object : LessonRepository {
            override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>) = error("not used")

            override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> =
                withTimeout(5_000) { awaitCancellation() }
        }
        val sender = LessonResultSender(slow, logger, TestScope(UnconfinedTestDispatcher(testScheduler)))

        assertNull(sender.send(submission).await())
        assertEquals(
            listOf("Lesson hsk1-u01-l01: result not sent, TimeoutCancellationException"),
            warnings,
        )
    }

    @Test
    fun scopeThatEnds_cancelsTheSending() = runTest {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val answer = LessonResultSender(repository, logger, scope).send(submission)
        scope.cancel()

        assertTrue(answer.isCancelled)
        assertEquals(emptyList<String>(), warnings)
    }

    /** The one Hilt calls. Real threads: the main thread must not do the work. */
    @Test
    fun senderOfTheApp_worksOffTheMainThread() = runTest {
        var dispatcher: ContinuationInterceptor? = null
        val quick = object : LessonRepository {
            override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>) = error("not used")

            override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> {
                dispatcher = currentCoroutineContext()[ContinuationInterceptor]
                return receipt()
            }
        }
        val sender = LessonResultSender(quick, logger)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { sender.recorded.collect { recorded += it } }

        assertEquals(result, sender.send(submission).await())
        assertEquals(Dispatchers.Default, dispatcher)
        assertEquals("a second one works too", result, sender.send(submission).await())
        runCurrent()
        assertEquals("hsk1-u01-l01", recorded.first())
    }

    /** Hilt gives it under two names. Two objects would mean that the learning path never hears a thing. */
    @Test
    fun sender_isSingleton() {
        assertTrue(LessonResultSender::class.java.isAnnotationPresent(Singleton::class.java))
    }

    @Test
    fun callerThatGoesAway_doesNotStopTheSending() = runTest {
        val sender = sender()
        val caller = launch(UnconfinedTestDispatcher(testScheduler)) { sender.send(submission).await() }
        caller.cancelAndJoin()
        assertEquals(listOf(submission), sent)

        answers.single().complete(receipt())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
    }
}
