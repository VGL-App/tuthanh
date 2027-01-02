package com.vglstudio.tuthanh.core.api

data class LearningPath(
    val streakDays: Int,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
    val lastStudiedCourseId: String,
    val courses: List<Course>,
)

/** [currentUnitId] and [currentLessonId] are null as described in the contract, section 8.1. */
data class Course(
    val id: String,
    val title: String,
    val hskLevel: Int,
    val currentUnitId: String?,
    val currentLessonId: String?,
    val units: List<PathUnit>,
)

data class PathUnit(val id: String, val title: String, val state: UnitState, val lessons: List<PathLesson>)

/**
 * [bestScore] is the exact score, not rounded; null when there is no score yet. [mainTones] has the tone, 1 to 5, of
 * each syllable of [mainHanzi]; empty when the server sent none that can be used, and then no tone is drawn.
 */
data class PathLesson(
    val id: String,
    val title: String,
    val state: LessonState,
    val access: Access,
    val lockReason: LockReason?,
    val bestScore: Double?,
    val passScore: Double,
    val estimatedMinutes: Int,
    val mainHanzi: String,
    val mainPinyin: String,
    val mainTones: List<Int>,
)

enum class UnitState(internal val code: String) {
    LOCKED("locked"),
    CURRENT("current"),
    COMPLETED("completed"),
    SKIPPED("skipped"),
}

enum class LessonState(internal val code: String) {
    LOCKED("locked"),
    AVAILABLE("available"),
    FAILED("failed"),
    PASSED("passed"),
    SKIPPED("skipped"),
}

enum class Access(internal val code: String) {
    FREE("free"),
    PREMIUM("premium"),
}

enum class LockReason(internal val code: String) {
    PREVIOUS_LESSON("previous_lesson"),
    SCORE_TOO_LOW("score_too_low"),
    PREMIUM("premium"),

    /** A reason this app version does not know. The lesson is still locked. */
    OTHER(""),
}
