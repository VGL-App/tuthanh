package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.UnitState

/** Everything the Learn tab needs to draw itself. */
sealed interface PathUiState {
    /** No path yet and a load is running, or about to run. */
    data object Loading : PathUiState

    /** No path could be loaded so far. It carries no number, so the screen cannot show a streak (spec path, KB-7). */
    data object LoadFailed : PathUiState

    /**
     * [refreshing] is true while the path is loaded again behind [path]. [refreshFailed] is true from a failed refresh
     * until a successful one, also while retrying. [lockNotice] answers a tap on a locked lesson until
     * [PathViewModel.onLockNoticeDismissed]. [openLessonId] is a lesson to open now: the route navigates, then calls
     * [PathViewModel.onLessonOpened].
     */
    data class Ready(
        val path: PathContent,
        val refreshing: Boolean = false,
        val refreshFailed: Boolean = false,
        val lockNotice: LockNotice? = null,
        val openLessonId: String? = null,
    ) : PathUiState
}

/** One course. [featured] is null when the server names no lesson to learn next, for example when all are passed. */
data class PathContent(
    val today: TodayProgress,
    val courseTitle: String,
    val stages: List<PathStage>,
    val featured: FeaturedLesson?,
)

data class TodayProgress(val streakDays: Int, val minutes: Int, val goalMinutes: Int) {
    /** 0 to 1. Stays full past the goal, while [minutes] keeps growing. */
    val goalProgress: Float
        get() = if (goalMinutes > 0) (minutes.toFloat() / goalMinutes).coerceIn(0f, 1f) else 0f
}

/** [number] counts from 1 in the course. */
data class PathStage(
    val id: String,
    val number: Int,
    val title: String,
    val state: UnitState,
    val lessons: List<PathLessonItem>,
) {
    /** Lessons passed. A lesson that was failed, or skipped with its stage, does not count. */
    val doneCount: Int get() = lessons.count { it.status == LessonStatus.Done }
}

data class PathLessonItem(
    val id: String,
    /** Counts from 1 in the stage. */
    val number: Int,
    val title: String,
    val hanzi: String,
    val pinyin: String,
    /** Tone, 1 to 5, of each syllable of [hanzi]. Empty when the server sent none: then no tone is drawn. */
    val tones: List<Int>,
    val status: LessonStatus,
)

sealed interface LessonStatus {
    data object Done : LessonStatus

    data class Open(val minutes: Int) : LessonStatus

    /** Percents as shown: the score is rounded down and the needed score up, so a failed lesson never looks passed. */
    data class NotPassed(val scorePercent: Int, val neededPercent: Int) : LessonStatus

    data class Locked(val hint: LockHint) : LessonStatus
}

/** What opens a locked lesson. Numbers are those of [PathLessonItem.number] and [PathStage.number]. */
sealed interface LockHint {
    data class FinishLesson(val lessonNumber: Int) : LockHint

    data class FinishStage(val stageNumber: Int) : LockHint

    data class ScoreNeeded(val lessonNumber: Int, val neededPercent: Int) : LockHint

    data object PaidPlan : LockHint

    /** Locked, but the server gave no reason this app version can explain. */
    data object Unknown : LockHint
}

/** The only lesson with a button. Its row is the [PathLessonItem] with the same id. */
data class FeaturedLesson(val lessonId: String, val action: LessonAction)

enum class LessonAction { START, RETAKE }

data class LockNotice(val lessonId: String, val hint: LockHint)
