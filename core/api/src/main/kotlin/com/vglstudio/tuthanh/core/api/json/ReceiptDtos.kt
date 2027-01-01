package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.API_LOG_TAG
import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.AttemptReceipt
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.Streak
import com.vglstudio.tuthanh.core.api.SubmissionReceipt
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Nullable fields have no default: null has a meaning in the contract, a missing field is an error. */
@Serializable
internal data class ReceiptDto(
    val sessionId: String,
    val attempts: List<JsonElement>,
    val lessonResult: LessonResultDto?,
)

@Serializable
internal data class LessonResultDto(
    val score: Double?,
    val passed: Boolean,
    val nextLesson: NextLessonDto?,
    val streak: StreakDto,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
)

@Serializable
internal data class NextLessonDto(val lessonId: String, val title: String, val access: String, val lockReason: String?)

@Serializable
internal data class StreakDto(val days: Int, val increased: Boolean, val studiedDatesThisWeek: List<String>)

internal fun ReceiptDto.toModel(logger: AppLogger): SubmissionReceipt = SubmissionReceipt(
    sessionId = sessionId,
    attempts = attempts.mapNotNull { attemptReceipt(it, logger) },
    lessonResult = lessonResult?.toModel(),
)

/** An attempt without a known status is left out, so the caller keeps it and sends it again (ADR-1001, section 8). */
private fun attemptReceipt(element: JsonElement, logger: AppLogger): AttemptReceipt? {
    val id = element.text("attemptId")
    val status = when (element.text("status")) {
        "recorded" -> AttemptStatus.Recorded
        "duplicate" -> AttemptStatus.Duplicate
        "rejected" -> AttemptStatus.Rejected(element.text("errorCode"))
        else -> null
    }
    if (id == null || status == null) {
        logger.warn(API_LOG_TAG, "attempt without a known status")
        return null
    }
    return AttemptReceipt(id, status)
}

private fun LessonResultDto.toModel(): LessonResult = LessonResult(
    score = score,
    passed = passed,
    nextLesson = nextLesson?.let { next ->
        NextLesson(
            lessonId = next.lessonId,
            title = next.title,
            access = Access.entries.withCode(next.access) { it.code },
            lockReason = lockReason(next.lockReason),
        )
    },
    streak = Streak(streak.days, streak.increased, streak.studiedDatesThisWeek.map { date(it) }),
    minutesToday = minutesToday,
    dailyGoalMinutes = dailyGoalMinutes,
    dueWordCount = dueWordCount,
)
