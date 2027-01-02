package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

internal const val LESSON_1 = "hsk1-u01-l01"
internal const val LESSON_2 = "hsk1-u01-l02"

/** Scored questions of lesson 1. Each lesson has five, so four right ones are exactly 80%. */
internal val SCORED_1 = listOf("e02", "e04", "e07", "e08", "e09")

internal val FIRST_SLICE_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

/** A Saturday, so the week has studied days before it. */
internal val SATURDAY: Instant = Instant.parse("2027-01-02T08:00:00Z")

internal class FakeServerFixture(now: Instant = SATURDAY) {
    val logger = RecordingAppLogger()
    val reportedFailures = mutableListOf<String>()
    val conditions = FakeConditions()
    val clock = MovableClock(now)
    val server = FakeServer(ContractReader(logger), { reportedFailures += it }, conditions, clock)
    val pathRepository = FakePathRepository(server)
    val lessonRepository = FakeLessonRepository(server)

    suspend fun path(): LearningPath = pathRepository.loadPath().value()

    suspend fun lesson(id: String): Lesson = lessonRepository.loadLesson(id, FIRST_SLICE_TYPES).value()

    suspend fun lessonOnPath(id: String): PathLesson =
        path().courses.flatMap { it.units }.flatMap { it.lessons }.first { it.id == id }

    suspend fun submit(submission: LessonSubmission) = lessonRepository.submit(submission).value()
}

internal class MovableClock(var now: Instant) : Clock() {
    override fun instant(): Instant = now

    override fun getZone() = ZoneOffset.UTC

    override fun withZone(zone: java.time.ZoneId?): Clock = this
}

internal fun <T> ApiResult<T>.value(): T = when (this) {
    is ApiResult.Success -> value
    is ApiResult.Failure -> throw AssertionError("failed: $error")
}

internal fun attempt(
    exerciseId: String,
    outcome: AttemptOutcome,
    tryNumber: Int = 1,
    session: String = "s1",
): AttemptResult = AttemptResult(
    attemptId = "$session-$exerciseId-$tryNumber",
    exerciseId = exerciseId,
    tryNumber = tryNumber,
    outcome = outcome,
    answer = listOf("a"),
    durationMs = 20_000,
    answeredAt = SATURDAY,
)

/** First tries at the scored questions of lesson 1: [right] right ones, then wrong ones. */
internal fun answers(right: Int, session: String = "s1", ids: List<String> = SCORED_1): List<AttemptResult> =
    ids.mapIndexed { index, id ->
        attempt(id, if (index < right) AttemptOutcome.CORRECT else AttemptOutcome.WRONG, session = session)
    }

internal fun submission(
    results: List<AttemptResult>,
    omitted: Map<String, OmitReason> = emptyMap(),
    exerciseCount: Int = results.distinctBy { it.exerciseId }.size,
    session: String = "s1",
    lessonId: String = LESSON_1,
): LessonSubmission = LessonSubmission(
    sessionId = session,
    lessonId = lessonId,
    lessonVersion = 1,
    exerciseCount = exerciseCount,
    results = results,
    omitted = omitted.map { (id, reason) -> OmittedExercise(id, reason) },
)
