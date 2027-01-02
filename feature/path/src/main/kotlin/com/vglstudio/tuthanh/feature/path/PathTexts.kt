package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

/** The short reason why a lesson is locked. */
@Composable
internal fun LockHint.text(): String = when (this) {
    is LockHint.FinishLesson -> stringResource(R.string.path_lesson_unlock_previous, lessonNumber)
    is LockHint.FinishStage -> stringResource(R.string.path_stage_unlock, stageNumber)
    is LockHint.ScoreNeeded -> stringResource(R.string.path_lesson_unlock_score, neededPercent, lessonNumber)
    LockHint.PaidPlan -> stringResource(R.string.path_lesson_premium)
    LockHint.Unknown -> stringResource(R.string.path_lesson_locked)
}

/** The line under the title of a lesson. */
@Composable
internal fun LessonStatus.text(): String = when (this) {
    LessonStatus.Done -> stringResource(R.string.path_lesson_done)
    is LessonStatus.Open -> pluralStringResource(R.plurals.path_lesson_minutes, minutes, minutes)
    is LessonStatus.NotPassed -> stringResource(R.string.path_lesson_score, scorePercent, neededPercent)
    is LessonStatus.Locked -> hint.text()
}

@Composable
internal fun LessonAction.text(): String = when (this) {
    LessonAction.START -> stringResource(R.string.path_action_start)
    LessonAction.RETAKE -> stringResource(R.string.path_action_retake)
}
