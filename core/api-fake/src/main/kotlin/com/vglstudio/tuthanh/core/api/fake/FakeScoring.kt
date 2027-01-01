package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.OmitReason

/** One learning session as received so far, over one or more calls. */
internal class FakeSession(val lessonId: String) {
    val attempts = linkedMapOf<String, ReceivedAttempt>()
    var exerciseCount = 0
    var omitted: Map<String, OmitReason> = emptyMap()

    /** Set once, when the session is complete; sending it again must not change it (contract, section 5). */
    var streakIncreased: Boolean? = null

    /** By question, refused ones too. A second first try with a new id changes nothing: the one received first counts. */
    fun firstTries(): Map<String, ReceivedAttempt> = attempts.values.filter { it.result.tryNumber == 1 }
        .groupBy { it.result.exerciseId }
        .mapValues { (_, sameQuestion) -> sameQuestion.first() }

    /** Time of the whole session, rounded up: a finished lesson is never 0 minutes. */
    fun minutes(): Int {
        val millis = attempts.values.sumOf { it.result.durationMs }
        return ((millis + MILLIS_PER_MINUTE - 1) / MILLIS_PER_MINUTE).toInt().coerceAtLeast(1)
    }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}

/** [refusal] is null when the attempt was recorded. */
internal data class ReceivedAttempt(val result: AttemptResult, val refusal: AttemptStatus.Rejected?)

/** [changesLesson] is false when nothing can be concluded: the state and best score of the lesson stay. */
internal data class Verdict(val score: Double?, val passed: Boolean, val changesLesson: Boolean)

internal val Lesson.scoredIds: Set<String>
    get() = (exercises.filter { it.isScored }.map { it.id } + skipped.filter { it.scored }.mapNotNull { it.id }).toSet()

internal val Lesson.unscoredIds: Set<String>
    get() = (exercises.filter { !it.isScored }.map { it.id } + skipped.filter { !it.scored }.mapNotNull { it.id })
        .toSet()

/** The scoring rules of the contract, section 5. A scored question that was not sent at all counts as wrong. */
internal fun judge(lesson: Lesson, session: FakeSession): Verdict {
    val firstTries = session.firstTries()
    val refused = firstTries.filterValues { it.refusal != null }.keys +
        session.omitted.filterValues { it == OmitReason.REJECTED }.keys
    val counted = lesson.scoredIds - session.omitted.keys - refused
    if (counted.isEmpty()) {
        // Nothing to score is a pass only when no question was lost (rule 6).
        val passed = (refused - lesson.unscoredIds).isEmpty() &&
            lesson.scoredIds.all { session.omitted[it] == OmitReason.SCREEN_READER }
        return Verdict(score = null, passed = passed, changesLesson = passed)
    }
    val right = counted.count { firstTries[it]?.result?.outcome == AttemptOutcome.CORRECT }
    val score = right * 100.0 / counted.size
    return Verdict(score, passed = score >= lesson.passScore, changesLesson = true)
}
