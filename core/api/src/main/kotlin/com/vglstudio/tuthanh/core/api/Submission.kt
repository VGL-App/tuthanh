package com.vglstudio.tuthanh.core.api

import java.time.Instant
import java.time.LocalDate

/** One learning session, as sent (contract, section 5). Sending again uses the same ids. */
data class LessonSubmission(
    val sessionId: String,
    val lessonId: String,
    val lessonVersion: Int,
    /** Number of different questions in the results of the whole session, not the number of results. */
    val exerciseCount: Int,
    val results: List<AttemptResult>,
    val omitted: List<OmittedExercise>,
)

data class AttemptResult(
    val attemptId: String,
    val exerciseId: String,
    val tryNumber: Int,
    val outcome: AttemptOutcome,
    val answer: List<String>,
    val durationMs: Long,
    val answeredAt: Instant,
    val hintUsed: Boolean = false,
    val selfOverride: Boolean = false,
)

enum class AttemptOutcome(val code: String) {
    CORRECT("correct"),
    WRONG("wrong"),
    SKIPPED("skipped"),
    SELF_CHECKED("self_checked"),
}

data class OmittedExercise(val exerciseId: String, val reason: OmitReason)

enum class OmitReason(val code: String) {
    UNSUPPORTED_TYPE("unsupported_type"),
    INVALID_CONTENT("invalid_content"),
    ASSET_UNAVAILABLE("asset_unavailable"),
    SCREEN_READER("screen_reader"),
    REJECTED("rejected"),
}

/** [lessonResult] is null while the server has not received the whole session. */
data class SubmissionReceipt(
    val sessionId: String,
    val attempts: List<AttemptReceipt>,
    val lessonResult: LessonResult?,
)

data class AttemptReceipt(val attemptId: String, val status: AttemptStatus)

sealed interface AttemptStatus {
    data object Recorded : AttemptStatus

    data object Duplicate : AttemptStatus

    /** Refused for good. [errorCode] is logged by the caller with the id of the question. */
    data class Rejected(val errorCode: String?) : AttemptStatus
}

/**
 * [score] is exact, not rounded. Null with [passed] true: a lesson without scored questions. Null with [passed]
 * false: the server refused every scored question, so there is no score.
 */
data class LessonResult(
    val score: Double?,
    val passed: Boolean,
    val nextLesson: NextLesson?,
    val streak: Streak,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
)

data class NextLesson(val lessonId: String, val title: String, val access: Access, val lockReason: LockReason?)

data class Streak(val days: Int, val increased: Boolean, val studiedDatesThisWeek: List<LocalDate>)
