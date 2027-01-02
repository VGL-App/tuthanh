package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.UnitState
import java.time.Duration
import java.time.LocalDate
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rules of docs/research/lesson-contract.md, section 5. */
class FakeServerTest {
    private val fixture = FakeServerFixture()
    private val refused = AttemptStatus.Rejected("unknown_exercise")

    @Test
    fun exactlyEightyPercent_passes() = runTest {
        val receipt = fixture.submit(submission(answers(right = 4)))
        assertEquals("s1", receipt.sessionId)
        assertEquals(SCORED_1.map { "s1-$it-1" }, receipt.attempts.map { it.attemptId })
        assertEquals(setOf(AttemptStatus.Recorded), receipt.attempts.map { it.status }.toSet())
        val result = requireNotNull(receipt.lessonResult)
        assertEquals(80.0, result.score)
        assertTrue(result.passed)
        assertEquals(6, result.streak.days)
        assertTrue(result.streak.increased)
        assertEquals(
            listOf("2026-12-28", "2026-12-29", "2026-12-30", "2026-12-31", "2027-01-01", "2027-01-02"),
            result.streak.studiedDatesThisWeek.map { it.toString() },
        )
        // Five answers of 20 seconds.
        assertEquals(2, result.minutesToday)
        assertEquals(10, result.dailyGoalMinutes)
        assertEquals(12, result.dueWordCount)
    }

    @Test
    fun belowEightyPercent_fails() = runTest {
        val result = requireNotNull(fixture.submit(submission(answers(right = 3))).lessonResult)
        assertEquals(60.0, result.score)
        assertFalse(result.passed)
        assertTrue(result.streak.increased)
    }

    @Test
    fun firstTryOnly_countsForTheScore() = runTest {
        val results = answers(right = 3) + attempt("e08", AttemptOutcome.CORRECT, tryNumber = 2)
        assertEquals(60.0, fixture.submit(submission(results)).lessonResult?.score)
    }

    @Test
    fun retryReceivedFirst_isNotTheFirstTry() = runTest {
        val all = answers(right = 3)
        val retry = attempt("e09", AttemptOutcome.CORRECT, tryNumber = 2)
        assertNull(fixture.submit(submission(all.take(4) + retry, exerciseCount = 5)).lessonResult)
        assertEquals(60.0, fixture.submit(submission(all)).lessonResult?.score)
    }

    @Test
    fun omittedQuestion_isNotScored() = runTest {
        val results = answers(right = 3, ids = SCORED_1.take(4))
        val omitted = mapOf("e09" to OmitReason.ASSET_UNAVAILABLE)
        assertEquals(75.0, fixture.submit(submission(results, omitted)).lessonResult?.score)
    }

    @Test
    fun questionNeitherSentNorOmitted_countsAsWrong() = runTest {
        // Lesson 2 has a sixth scored question, of a type the app does not know.
        val results = answers(right = 5, ids = listOf("e02", "e04", "e06", "e08", "e09"))
        val omitted = mapOf("e07" to OmitReason.UNSUPPORTED_TYPE)
        val forgotten = fixture.submit(submission(results, lessonId = LESSON_2))
        assertEquals(500.0 / 6, requireNotNull(forgotten.lessonResult?.score), 0.0)
        val told = fixture.submit(submission(results, omitted, lessonId = LESSON_2))
        assertEquals(100.0, told.lessonResult?.score)
    }

    @Test
    fun passing_opensTheNextLesson() = runTest {
        assertEquals(LessonState.LOCKED, fixture.lessonOnPath(LESSON_2).state)
        val result = fixture.submit(submission(answers(right = 4))).lessonResult
        val next = fixture.lessonOnPath(LESSON_2)
        assertEquals(LessonState.AVAILABLE, next.state)
        assertNull(next.lockReason)
        assertEquals(NextLesson(LESSON_2, next.title, next.access, lockReason = null), result?.nextLesson)
        val passed = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.PASSED to 80.0, passed.state to passed.bestScore)
        val path = fixture.path()
        assertEquals(LESSON_2, path.courses.single().currentLessonId)
        assertEquals(6 to 2, path.streakDays to path.minutesToday)
    }

    @Test
    fun failing_keepsTheNextLessonLocked() = runTest {
        val result = fixture.submit(submission(answers(right = 3))).lessonResult
        val next = fixture.lessonOnPath(LESSON_2)
        assertEquals(LessonState.LOCKED to LockReason.SCORE_TOO_LOW, next.state to next.lockReason)
        assertEquals(LockReason.SCORE_TOO_LOW, result?.nextLesson?.lockReason)
        val failed = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.FAILED to 60.0, failed.state to failed.bestScore)
        assertEquals(LESSON_1, fixture.path().courses.single().currentLessonId)
    }

    @Test
    fun lowerScoreLater_keepsPassedAndBestScore() = runTest {
        fixture.submit(submission(answers(right = 5)))
        val again = fixture.submit(submission(answers(right = 2, session = "s2"), session = "s2"))
        assertEquals(40.0 to false, again.lessonResult?.score to again.lessonResult?.passed)
        val lesson = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.PASSED to 100.0, lesson.state to lesson.bestScore)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_2).state)
    }

    @Test
    fun passingEveryLesson_completesTheUnit() = runTest {
        fixture.submit(submission(answers(right = 5)))
        val ids = listOf("e02", "e04", "e06", "e08", "e09")
        val last = fixture.submit(
            submission(
                answers(right = 5, session = "s2", ids = ids),
                mapOf("e07" to OmitReason.UNSUPPORTED_TYPE),
                session = "s2",
                lessonId = LESSON_2,
            ),
        )
        assertNotNull(last.lessonResult)
        assertNull(last.lessonResult?.nextLesson)
        val course = fixture.path().courses.single()
        assertEquals(UnitState.COMPLETED, course.units.single().state)
        assertNull(course.currentUnitId)
        assertNull(course.currentLessonId)
    }

    @Test
    fun sendingAgain_isDuplicateWithTheSameResult() = runTest {
        val first = fixture.submit(submission(answers(right = 4)))
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(setOf(AttemptStatus.Duplicate), again.attempts.map { it.status }.toSet())
        // Also the streak still counts as increased, and the minutes are not added twice.
        assertNotNull(again.lessonResult)
        assertEquals(first.lessonResult, again.lessonResult)
    }

    @Test
    fun secondFirstTry_doesNotReplaceTheFirst() = runTest {
        // The app made a new id for an answer it had already sent, or used the session again to learn once more.
        val again = attempt("e09", AttemptOutcome.CORRECT).copy(attemptId = "new-id")
        val receipt = fixture.submit(submission(answers(right = 3) + again))
        assertEquals(AttemptStatus.Recorded, receipt.attempts.last().status)
        assertEquals(60.0, receipt.lessonResult?.score)
    }

    @Test
    fun sameAttemptWithOtherContent_keepsTheFirst() = runTest {
        fixture.submit(submission(answers(right = 3)))
        val again = fixture.submit(submission(answers(right = 5)))
        assertEquals(setOf(AttemptStatus.Duplicate), again.attempts.map { it.status }.toSet())
        assertEquals(60.0, again.lessonResult?.score)
    }

    @Test
    fun attemptOfAnotherSession_isDuplicateAndNotCounted() = runTest {
        // An app with fixed ids, for example the ids of the questions, would lose every session after the first.
        val results = answers(right = 4)
        fixture.submit(submission(results))
        val second = fixture.submit(submission(results, session = "s2"))
        assertEquals(List(5) { AttemptStatus.Duplicate }, second.attempts.map { it.status })
        assertNull(second.lessonResult)
        assertEquals(2, fixture.path().minutesToday)
    }

    @Test
    fun sessionOfAnotherLesson_isRefused() = runTest {
        val first = fixture.submit(submission(answers(right = 4)))
        val wrongLesson = submission(listOf(attempt("e06", AttemptOutcome.CORRECT)), lessonId = LESSON_2)
        val failed = ApiResult.Failure(ApiError.Server("session_mismatch"))
        assertEquals(failed, fixture.lessonRepository.submit(wrongLesson))
        assertEquals(emptyList<String>(), fixture.reportedFailures)
        // Nothing of it was kept.
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_2).state)
        assertEquals(first.lessonResult, fixture.submit(submission(answers(right = 4))).lessonResult)
    }

    @Test
    fun lostAnswer_isRecordedAnyway() = runTest {
        fixture.conditions.fail(FakeCall.SUBMIT, FakeFailure.Network, afterWork = true)
        val lost = fixture.lessonRepository.submit(submission(answers(right = 4)))
        assertEquals(ApiResult.Failure(ApiError.Network), lost)
        assertEquals(listOf("api"), fixture.reportedFailures)
        assertEquals(LessonState.PASSED, fixture.lessonOnPath(LESSON_1).state)
        fixture.conditions.recover(FakeCall.SUBMIT)
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(List(5) { AttemptStatus.Duplicate }, again.attempts.map { it.status })
        val result = requireNotNull(again.lessonResult)
        assertEquals(80.0, result.score)
        assertEquals(6 to true, result.streak.days to result.streak.increased)
        assertEquals(2, result.minutesToday)
    }

    @Test
    fun withheldResult_comesWithTheNextSubmission() = runTest {
        fixture.conditions.withholdNextResult()
        val first = fixture.submit(submission(answers(right = 4)))
        assertEquals(List(5) { AttemptStatus.Recorded }, first.attempts.map { it.status })
        assertNull(first.lessonResult)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_1).state)
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(List(5) { AttemptStatus.Duplicate }, again.attempts.map { it.status })
        assertEquals(80.0 to true, again.lessonResult?.score to again.lessonResult?.streak?.increased)
    }

    @Test
    fun smallerCallAfterTheWhole_stillHasTheResult() = runTest {
        val whole = fixture.submit(submission(answers(right = 4)))
        // One result of the session, and a count that does not match what was received.
        val later = fixture.submit(submission(answers(right = 4).take(1)))
        assertNotNull(later.lessonResult)
        assertEquals(whole.lessonResult, later.lessonResult)
    }

    @Test
    fun secondSessionOfTheDay_doesNotIncreaseTheStreak() = runTest {
        fixture.submit(submission(answers(right = 4)))
        val second = fixture.submit(submission(answers(right = 4, session = "s2"), session = "s2")).lessonResult
        assertEquals(6 to false, second?.streak?.days to second?.streak?.increased)
        assertEquals(4, second?.minutesToday)
    }

    @Test
    fun nextDay_startsWithNoMinutes() = runTest {
        fixture.submit(submission(answers(right = 4)))
        // Monday: Sunday was not studied, so the streak is over and the week starts again.
        fixture.clock.now = SATURDAY.plus(Duration.ofDays(1))
        assertEquals(6 to 0, fixture.path().let { it.streakDays to it.minutesToday })
        fixture.clock.now = SATURDAY.plus(Duration.ofDays(2))
        assertEquals(0, fixture.path().streakDays)
        val result = fixture.submit(submission(answers(right = 4, session = "s2"), session = "s2")).lessonResult
        assertEquals(1, result?.streak?.days)
        assertEquals(listOf(LocalDate.of(2027, 1, 4)), result?.streak?.studiedDatesThisWeek)
    }

    @Test
    fun oneRejected_leavesTheScore() = runTest {
        fixture.conditions.reject("e02")
        val results = answers(right = 4) + attempt("e02", AttemptOutcome.CORRECT, tryNumber = 2)
        val receipt = fixture.submit(submission(results))
        assertEquals(refused, receipt.attempts.first().status)
        // The second try is recorded, but does not bring the question back into the score.
        assertEquals(AttemptStatus.Recorded, receipt.attempts.last().status)
        assertEquals(75.0 to false, receipt.lessonResult?.score to receipt.lessonResult?.passed)
    }

    @Test
    fun rejectedRetry_doesNotChangeTheScore() = runTest {
        fixture.conditions.reject("e09", tryNumber = 2, errorCode = "too_late")
        val results = answers(right = 4) + attempt("e09", AttemptOutcome.CORRECT, tryNumber = 2)
        val receipt = fixture.submit(submission(results))
        assertEquals(AttemptStatus.Rejected("too_late"), receipt.attempts.last().status)
        assertEquals(80.0, receipt.lessonResult?.score)
    }

    @Test
    fun everyQuestionRejected_hasNoScore() = runTest {
        SCORED_1.forEach { fixture.conditions.reject(it) }
        val receipt = fixture.submit(submission(answers(right = 5)))
        assertEquals(List(5) { refused }, receipt.attempts.map { it.status })
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun omittedAndTheRestRejected_hasNoScore() = runTest {
        fixture.conditions.reject("e02")
        fixture.conditions.reject("e04")
        val omitted = SCORED_1.drop(2).associateWith { OmitReason.ASSET_UNAVAILABLE }
        val receipt = fixture.submit(submission(answers(right = 2, ids = listOf("e02", "e04")), omitted))
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun rejectedInOmitted_hasNoScore() = runTest {
        // Every whole call was refused, so the app reports the questions as rejected (ADR-1001, section 8).
        val omitted = SCORED_1.associateWith { OmitReason.REJECTED }
        val receipt = fixture.submit(submission(emptyList(), omitted))
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun sessionWithNothingRecorded_countsAsStudied() = runTest {
        // A choice of this fake server, the contract says nothing about it.
        val omitted = SCORED_1.associateWith { OmitReason.REJECTED }
        val result = requireNotNull(fixture.submit(submission(emptyList(), omitted)).lessonResult)
        assertEquals(6 to true, result.streak.days to result.streak.increased)
        assertEquals(1, result.minutesToday)
    }

    /** No score, not passed, and nothing changed on the path. */
    private suspend fun assertNoScore(result: Pair<Double?, Boolean>) {
        assertEquals(null to false, result)
        val lesson = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.AVAILABLE to null, lesson.state to lesson.bestScore)
        val next = fixture.lessonOnPath(LESSON_2)
        assertEquals(LessonState.LOCKED to LockReason.PREVIOUS_LESSON, next.state to next.lockReason)
    }

    @Test
    fun rejectedAgain_staysRejected() = runTest {
        fixture.conditions.reject("e02")
        fixture.submit(submission(answers(right = 4)))
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(listOf(refused) + List(4) { AttemptStatus.Duplicate }, again.attempts.map { it.status })
        assertEquals(75.0, again.lessonResult?.score)
    }

    @Test
    fun unknownQuestion_isRejected() = runTest {
        val receipt = fixture.submit(submission(answers(right = 5) + attempt("e99", AttemptOutcome.CORRECT)))
        assertEquals(refused, receipt.attempts.last().status)
        assertEquals(100.0, receipt.lessonResult?.score)
    }

    @Test
    fun everyQuestionOmittedForScreenReader_passesWithoutScore() = runTest {
        val omitted = SCORED_1.associateWith { OmitReason.SCREEN_READER }
        val result = requireNotNull(fixture.submit(submission(emptyList(), omitted)).lessonResult)
        assertEquals(null to true, result.score to result.passed)
        val lesson = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.PASSED to null, lesson.state to lesson.bestScore)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_2).state)
    }

    @Test
    fun everyQuestionOmittedForMissingFiles_doesNotPass() = runTest {
        val omitted = SCORED_1.associateWith { OmitReason.SCREEN_READER } + ("e02" to OmitReason.ASSET_UNAVAILABLE)
        val receipt = fixture.submit(submission(emptyList(), omitted))
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun incompleteSession_hasNoResult_untilTheRestArrives() = runTest {
        val all = answers(right = 4)
        val part = fixture.submit(submission(all.take(2), exerciseCount = 5))
        assertEquals(List(2) { AttemptStatus.Recorded }, part.attempts.map { it.status })
        assertNull(part.lessonResult)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_1).state)
        assertEquals(5, fixture.path().streakDays)
        val whole = fixture.submit(submission(all))
        assertEquals(80.0, whole.lessonResult?.score)
        assertEquals(
            List(2) { AttemptStatus.Duplicate } + List(3) { AttemptStatus.Recorded },
            whole.attempts.map { it.status },
        )
    }

    @Test
    fun sentOneByOne_followsTheLatestCount() = runTest {
        val all = answers(right = 4)
        all.take(4).forEach { assertNull(fixture.submit(submission(listOf(it), exerciseCount = 5)).lessonResult) }
        // The call with the last answer was refused as a whole, so the app sends only the new count.
        val closing = submission(emptyList(), mapOf("e09" to OmitReason.REJECTED), exerciseCount = 4)
        assertEquals(100.0, fixture.submit(closing).lessonResult?.score)
    }

    @Test
    fun concurrentCopies_areRecordedOnce() {
        repeat(20) { round ->
            val session = "round$round"
            val copies = runBlocking {
                List(32) {
                    async(Dispatchers.Default) {
                        fixture.submit(submission(answers(right = 4, session = session), session = session))
                    }
                }.awaitAll()
            }
            val recorded = copies.flatMap { it.attempts }.count { it.status == AttemptStatus.Recorded }
            assertEquals(5, recorded)
            assertEquals(setOf(80.0), copies.map { it.lessonResult?.score }.toSet())
        }
        // Two minutes for each of the sessions, and one day.
        val path = runBlocking { fixture.path() }
        assertEquals(6 to 40, path.streakDays to path.minutesToday)
    }

    @Test
    fun networkFailure_isReported() = runTest {
        FakeCall.entries.forEach { fixture.conditions.fail(it, FakeFailure.Network) }
        val failed = ApiResult.Failure(ApiError.Network)
        assertEquals(failed, fixture.pathRepository.loadPath())
        assertEquals(failed, fixture.lessonRepository.loadLesson(LESSON_1, FIRST_SLICE_TYPES))
        assertEquals(failed, fixture.lessonRepository.submit(submission(answers(right = 4))))
        assertEquals(List(3) { "api" }, fixture.reportedFailures)
        // The failed call reached nothing: after recovery the answers are new.
        fixture.conditions.recover(FakeCall.SUBMIT)
        val receipt = fixture.submit(submission(answers(right = 4)))
        assertEquals(setOf(AttemptStatus.Recorded), receipt.attempts.map { it.status }.toSet())
    }

    @Test
    fun serverFailure_isNotReported() = runTest {
        FakeCall.entries.forEach { fixture.conditions.fail(it, FakeFailure.Server("busy")) }
        val failed = ApiResult.Failure(ApiError.Server("busy"))
        assertEquals(failed, fixture.pathRepository.loadPath())
        assertEquals(failed, fixture.lessonRepository.loadLesson(LESSON_1, FIRST_SLICE_TYPES))
        assertEquals(failed, fixture.lessonRepository.submit(submission(answers(right = 4))))
        assertEquals(emptyList<String>(), fixture.reportedFailures)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun delay_isBeforeTheAnswer() = runTest {
        fixture.conditions.delay = 3.seconds
        fixture.path()
        assertEquals(3_000, currentTime)
        fixture.conditions.fail(FakeCall.LOAD_PATH, FakeFailure.Network)
        fixture.pathRepository.loadPath()
        assertEquals(6_000, currentTime)
    }

    @Test
    fun unknownLesson_isAServerError() = runTest {
        val failed = ApiResult.Failure(ApiError.Server("unknown_lesson"))
        assertEquals(failed, fixture.lessonRepository.loadLesson("nope", FIRST_SLICE_TYPES))
        assertEquals(failed, fixture.lessonRepository.submit(submission(emptyList(), lessonId = "nope")))
    }
}
