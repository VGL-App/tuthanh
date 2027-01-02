package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.UnitState

internal fun lesson(
    id: String,
    state: LessonState = LessonState.AVAILABLE,
    lockReason: LockReason? = if (state == LessonState.LOCKED) LockReason.PREVIOUS_LESSON else null,
    bestScore: Double? = null,
    passScore: Double = 80.0,
    minutes: Int = 6,
    tones: List<Int> = listOf(1, 5),
) = PathLesson(
    id = id,
    title = "Title of $id",
    state = state,
    access = Access.FREE,
    lockReason = lockReason,
    bestScore = bestScore,
    passScore = passScore,
    estimatedMinutes = minutes,
    mainHanzi = "东西",
    mainPinyin = "dōngxi",
    mainTones = tones,
)

internal fun stage(id: String, vararg lessons: PathLesson, state: UnitState = UnitState.CURRENT) =
    PathUnit(id = id, title = "Title of $id", state = state, lessons = lessons.toList())

internal fun course(vararg units: PathUnit, currentLessonId: String?, id: String = "hsk1") = Course(
    id = id,
    title = "Title of $id",
    hskLevel = 1,
    currentUnitId = units.firstOrNull { it.state == UnitState.CURRENT }?.id,
    currentLessonId = currentLessonId,
    units = units.toList(),
)

internal fun path(
    vararg courses: Course,
    lastStudied: String = "hsk1",
    streakDays: Int = 5,
    minutes: Int = 6,
    goalMinutes: Int = 10,
) = LearningPath(
    streakDays = streakDays,
    minutesToday = minutes,
    dailyGoalMinutes = goalMinutes,
    dueWordCount = 12,
    lastStudiedCourseId = lastStudied,
    courses = courses.toList(),
)

/** Lesson l1 is next, l2 and l3 are locked behind it. */
internal fun pathBeforeLesson1(): LearningPath = path(
    course(
        stage("u1", lesson("l1"), lesson("l2", LessonState.LOCKED), lesson("l3", LessonState.LOCKED)),
        currentLessonId = "l1",
    ),
)

/** The same path once l1 is passed: l2 is next, l3 still locked. */
internal fun pathAfterLesson1(): LearningPath = path(
    course(
        stage("u1", lesson("l1", LessonState.PASSED), lesson("l2"), lesson("l3", LessonState.LOCKED)),
        currentLessonId = "l2",
    ),
    streakDays = 6,
    minutes = 12,
)
