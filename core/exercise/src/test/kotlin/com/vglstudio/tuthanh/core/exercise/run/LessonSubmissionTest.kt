package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptOutcome.CORRECT
import com.vglstudio.tuthanh.core.api.AttemptOutcome.WRONG
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Instant
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Test

class LessonSubmissionTest {
    /**
     * The sample of the contract, section 5, without `e13`: no speaking question exists in the app before slice 7.
     * `e12` is a listening question here, for the same reason; only its dropped file matters.
     */
    @Test
    fun contractSample_isBuilt() {
        val ids = listOf(SESSION, E06_FIRST, E06_SECOND, E09, E15, E16, E17).iterator()
        val clock = SettableClock()
        val lesson = lessonOf(
            card("e01"),
            card("e03"),
            choose("e06"),
            trueFalse("e09", answer = false),
            listen("e12"),
            choose("e15"),
            choose("e16"),
            trueFalse("e17", answer = true),
        )
        val run = runOf(lesson, clock, newId = ids::next)

        fun answerAt(time: String, durationMs: Long, answer: String, open: () -> Unit) {
            val answeredAt = Instant.parse(time)
            clock.now = answeredAt.minusMillis(durationMs)
            open()
            clock.now = answeredAt
            run.answer(listOf(answer))
        }
        run.next()
        answerAt("2027-01-01T08:15:30Z", 4200, "b") { run.next() }
        answerAt("2027-01-01T08:15:41Z", 3100, "a") { run.retry() }
        answerAt("2027-01-01T08:16:20Z", 9800, "false") { run.next() }
        run.next()
        answerAt("2027-01-01T08:16:48Z", 5100, "a") { run.skipForMissingFile() }
        answerAt("2027-01-01T08:17:05Z", 3900, "a") { run.next() }
        answerAt("2027-01-01T08:17:24Z", 6400, "true") { run.next() }

        val expected = LessonSubmission(
            sessionId = SESSION,
            lessonId = "hsk1-u02-l03",
            lessonVersion = 3,
            exerciseCount = 5,
            results = listOf(
                result(E06_FIRST, "e06", 1, WRONG, "b", 4200, "2027-01-01T08:15:30Z"),
                result(E06_SECOND, "e06", 2, CORRECT, "a", 3100, "2027-01-01T08:15:41Z"),
                result(E09, "e09", 1, CORRECT, "false", 9800, "2027-01-01T08:16:20Z"),
                result(E15, "e15", 1, CORRECT, "a", 5100, "2027-01-01T08:16:48Z"),
                result(E16, "e16", 1, CORRECT, "a", 3900, "2027-01-01T08:17:05Z"),
                result(E17, "e17", 1, CORRECT, "true", 6400, "2027-01-01T08:17:24Z"),
            ),
            omitted = listOf(OmittedExercise("e12", OmitReason.ASSET_UNAVAILABLE)),
        )
        assertEquals(SettledLesson(expected, LessonScore(80.0, passed = true)), run.settled)
    }

    @Test
    fun omitted_hasEveryReason_butNoQuestionWithoutId() {
        val run = runOf(
            lessonOf(
                choose("e1"),
                listen("e2"),
                skipped = listOf(
                    skipped("e3", OmitReason.UNSUPPORTED_TYPE, scored = false),
                    skipped("e4", OmitReason.INVALID_CONTENT),
                    skipped(id = null, reason = OmitReason.INVALID_CONTENT),
                ),
            ),
        )

        run.answerAndNext("a")
        run.skipForMissingFile()

        assertEquals(
            listOf(
                OmittedExercise("e3", OmitReason.UNSUPPORTED_TYPE),
                OmittedExercise("e4", OmitReason.INVALID_CONTENT),
                OmittedExercise("e2", OmitReason.ASSET_UNAVAILABLE),
            ),
            run.settled?.submission?.omitted,
        )
    }

    @Test
    fun sendingAgain_usesTheSameSubmission() {
        val run = runOf(lessonOf(choose("e1"), card("e2"), card("e3")))

        run.answer(listOf("a"))
        val first = checkNotNull(run.settled).submission
        run.next()
        run.next()
        run.next()

        assertSame(first, run.settled?.submission)
    }

    @Test
    fun learningAgain_hasNewIds() {
        val lesson = lessonOf(choose("e1"), choose("e2"))
        val ids = List(2) {
            val run = LessonRun(lesson, RecordingAppLogger())
            run.answerAndNext("a")
            run.answer(listOf("a"))
            val submission = checkNotNull(run.settled).submission
            listOf(submission.sessionId) + submission.results.map { it.attemptId }
        }

        assertEquals("every id is new", 6, ids.flatten().distinct().size)
        ids.flatten().forEach { assertEquals(it, UUID.fromString(it).toString()) }
        assertNotEquals(ids[0].first(), ids[1].first())
    }

    @Test
    fun clockSetBack_durationIsNotNegative() {
        val clock = SettableClock()
        val run = runOf(lessonOf(choose("e1")), clock)

        clock.advance(-60_000)
        run.answer(listOf("a"))

        assertEquals(0L, run.settled?.submission?.results?.single()?.durationMs)
    }

    private fun result(
        attemptId: String,
        exerciseId: String,
        tryNumber: Int,
        outcome: AttemptOutcome,
        answer: String,
        durationMs: Long,
        answeredAt: String,
    ) = AttemptResult(
        attemptId,
        exerciseId,
        tryNumber,
        outcome,
        listOf(answer),
        durationMs,
        Instant.parse(answeredAt),
    )

    private companion object {
        const val SESSION = "5b0b7c0e-31c5-4f0b-8f0e-6a2f6f1f8a20"
        const val E06_FIRST = "7f7c1f3a-0b7a-4a0c-8a2e-2f1d7c9b1e44"
        const val E06_SECOND = "b1d2c3e4-5f60-4a7b-8c9d-0e1f2a3b4c5d"
        const val E09 = "c2e3d4f5-6071-4b8c-9dae-1f203b4c5d6e"
        const val E15 = "d3f4e5a6-7182-4c9d-8ebf-203a4c5d6e7f"
        const val E16 = "e4a5f6b7-8293-4dae-9fc0-314b5d6e7f80"
        const val E17 = "f5b6a7c8-93a4-4ebf-a0d1-425c6e7f8091"
    }
}
