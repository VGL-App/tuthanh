package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.Streak
import com.vglstudio.tuthanh.core.api.UnitState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Progress of the one learner. Starts from the sample path: its streak ends yesterday, today is not studied yet. */
internal class FakeProgress(private var path: LearningPath, startDate: LocalDate) {
    private val studiedDates = (1L..path.streakDays).map { startDate.minusDays(it) }.toMutableSet()
    private val minutesByDate = mutableMapOf(startDate to path.minutesToday)

    private val lessons: List<PathLesson> get() = path.courses.flatMap { it.units }.flatMap { it.lessons }

    fun hasLesson(lessonId: String): Boolean = lessons.any { it.id == lessonId }

    fun pathOn(today: LocalDate): LearningPath =
        path.copy(streakDays = streakDays(today), minutesToday = minutesOn(today))

    /** Counts a finished session, passed or not. True when it makes the streak longer. */
    fun study(today: LocalDate, minutes: Int): Boolean {
        minutesByDate[today] = minutesOn(today) + minutes
        return studiedDates.add(today)
    }

    /** Same outcome when called again with the same verdict. */
    fun record(lessonId: String, verdict: Verdict) {
        val studied = lessons.first { it.id == lessonId }.studiedWith(verdict)
        val nextId = lessonAfter(lessonId)?.id
        val courses = path.courses.map { course ->
            val units = course.units.map { unit ->
                val changed = unit.lessons.map { lesson ->
                    when (lesson.id) {
                        lessonId -> studied
                        nextId -> lesson.after(studied)
                        else -> lesson
                    }
                }
                unit.copy(lessons = changed).completedWhenDone()
            }
            course.copy(units = units).withCurrent()
        }
        path = path.copy(courses = courses)
    }

    fun resultOf(lessonId: String, verdict: Verdict, streakIncreased: Boolean, today: LocalDate): LessonResult {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return LessonResult(
            score = verdict.score,
            passed = verdict.passed,
            nextLesson = lessonAfter(lessonId)?.let { NextLesson(it.id, it.title, it.access, it.lockReason) },
            streak = Streak(streakDays(today), streakIncreased, studiedDates.filter { it in monday..today }.sorted()),
            minutesToday = minutesOn(today),
            dailyGoalMinutes = path.dailyGoalMinutes,
            dueWordCount = path.dueWordCount,
        )
    }

    private fun lessonAfter(lessonId: String): PathLesson? =
        lessons.getOrNull(lessons.indexOfFirst { it.id == lessonId } + 1)

    private fun minutesOn(date: LocalDate): Int = minutesByDate[date] ?: 0

    /** A streak is still alive on a day not studied yet. */
    private fun streakDays(today: LocalDate): Int {
        val last = if (today in studiedDates) today else today.minusDays(1)
        return generateSequence(last) { it.minusDays(1) }.takeWhile { it in studiedDates }.count()
    }
}

private val PathLesson.isDone: Boolean get() = state == LessonState.PASSED || state == LessonState.SKIPPED

/** A passed lesson stays passed, and the best score never goes down (spec lesson, KB-36). */
private fun PathLesson.studiedWith(verdict: Verdict): PathLesson = copy(
    state = if (verdict.passed || state == LessonState.PASSED) LessonState.PASSED else LessonState.FAILED,
    lockReason = null,
    bestScore = listOfNotNull(bestScore, verdict.score).maxOrNull(),
)

private fun PathLesson.after(previous: PathLesson): PathLesson = when {
    state != LessonState.LOCKED || lockReason == LockReason.PREMIUM -> this
    previous.isDone -> copy(state = LessonState.AVAILABLE, lockReason = null)
    else -> copy(lockReason = LockReason.SCORE_TOO_LOW)
}

private fun PathUnit.completedWhenDone(): PathUnit =
    if (lessons.all { it.isDone }) copy(state = UnitState.COMPLETED) else this

private fun Course.withCurrent(): Course {
    val open = setOf(LessonState.AVAILABLE, LessonState.FAILED)
    return copy(
        currentUnitId = units.firstOrNull { it.state == UnitState.CURRENT }?.id,
        currentLessonId = units.flatMap { it.lessons }.firstOrNull { it.state in open }?.id,
    )
}
