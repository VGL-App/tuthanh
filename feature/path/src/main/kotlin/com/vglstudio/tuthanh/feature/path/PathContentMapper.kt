package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.UnitState
import kotlin.math.ceil
import kotlin.math.floor

/**
 * The course with the lesson to learn next, as the server says: the course studied last, or the other one when that
 * course has no lesson left. Nothing is unlocked or chosen here. Null when the path has no course at all.
 */
internal fun LearningPath.toContent(): PathContent? {
    val lastStudiedFirst = courses.sortedByDescending { it.id == lastStudiedCourseId }
    val course = lastStudiedFirst.firstOrNull { it.currentLessonId != null } ?: lastStudiedFirst.firstOrNull()
    if (course == null) return null
    return PathContent(
        today = TodayProgress(streakDays = streakDays, minutes = minutesToday, goalMinutes = dailyGoalMinutes),
        courseTitle = course.title,
        stages = course.units.mapIndexed { index, unit -> unit.toStage(index) },
        featured = course.featuredLesson(),
    )
}

/** Null unless the lesson is locked. */
internal fun PathContent.lockNoticeOf(lessonId: String): LockNotice? {
    val lesson = stages.flatMap { it.lessons }.firstOrNull { it.id == lessonId }
    val status = lesson?.status as? LessonStatus.Locked ?: return null
    return LockNotice(lessonId, status.hint)
}

/** A locked lesson is never featured, even if the server names it: its button would open a locked lesson. */
private fun Course.featuredLesson(): FeaturedLesson? {
    val lesson = units.flatMap { it.lessons }.firstOrNull { it.id == currentLessonId }
    if (lesson == null || lesson.state == LessonState.LOCKED) return null
    val action = if (lesson.state == LessonState.FAILED) LessonAction.RETAKE else LessonAction.START
    return FeaturedLesson(lesson.id, action)
}

private fun PathUnit.toStage(stageIndex: Int): PathStage = PathStage(
    id = id,
    number = stageIndex + 1,
    title = title,
    state = state,
    lessons = lessons.mapIndexed { index, lesson ->
        PathLessonItem(
            id = lesson.id,
            number = index + 1,
            title = lesson.title,
            hanzi = lesson.mainHanzi,
            pinyin = lesson.mainPinyin,
            tones = lesson.mainTones,
            status = statusOf(lesson, index, stageIndex),
        )
    },
)

private fun PathUnit.statusOf(lesson: PathLesson, index: Int, stageIndex: Int): LessonStatus = when (lesson.state) {
    LessonState.PASSED -> LessonStatus.Done
    LessonState.AVAILABLE, LessonState.SKIPPED -> LessonStatus.Open(lesson.estimatedMinutes)
    LessonState.FAILED -> lesson.failedStatus()
    LessonState.LOCKED -> LessonStatus.Locked(lockHintOf(lesson, index, stageIndex))
}

/** A failed lesson may have no score, when the server refused every scored question: then only its length is shown. */
private fun PathLesson.failedStatus(): LessonStatus {
    val score = bestScore ?: return LessonStatus.Open(estimatedMinutes)
    return LessonStatus.NotPassed(scorePercent = floor(score).toInt(), neededPercent = neededPercent)
}

private val PathLesson.neededPercent: Int get() = ceil(passScore).toInt()

/** The needed score is the one of the lesson before, not of the locked lesson. */
private fun PathUnit.lockHintOf(lesson: PathLesson, index: Int, stageIndex: Int): LockHint {
    val previous = lessons.getOrNull(index - 1)
    val opensWithStage = stageIndex > 0 && (previous == null || state == UnitState.LOCKED)
    return when {
        lesson.lockReason == LockReason.PREMIUM -> LockHint.PaidPlan
        lesson.lockReason == null || lesson.lockReason == LockReason.OTHER -> LockHint.Unknown
        opensWithStage -> LockHint.FinishStage(stageIndex)
        previous == null -> LockHint.Unknown
        lesson.lockReason == LockReason.SCORE_TOO_LOW -> LockHint.ScoreNeeded(index, previous.neededPercent)
        else -> LockHint.FinishLesson(index)
    }
}
