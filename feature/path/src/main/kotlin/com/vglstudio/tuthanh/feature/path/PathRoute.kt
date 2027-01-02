package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed

/** Stateful entry point used by navigation. [onOpenLesson] navigates to a lesson. */
@Composable
internal fun PathRoute(
    onOpenLesson: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PathViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnOpenLesson by rememberUpdatedState(onOpenLesson)
    val openLessonId = (uiState as? PathUiState.Ready)?.openLessonId
    // Opens the id this composition was made with. The phone may be turned right after the tap: the new screen starts,
    // and onScreenStarted() clears the request before this effect runs. So it must not read the state again.
    LaunchedEffect(openLessonId) {
        if (openLessonId != null) {
            currentOnOpenLesson(openLessonId)
            viewModel.onLessonOpened()
        }
    }
    // Each start, not only the first composition: back from a lesson or from another app, the path may have changed.
    LifecycleStartEffect(viewModel) {
        viewModel.onScreenStarted()
        onStopOrDispose {}
    }
    PathScreen(
        uiState = uiState,
        onRetry = viewModel::onRetry,
        onFeaturedLessonClick = dropUnlessResumed { viewModel.onFeaturedLessonClick() },
        onLockedLessonClick = viewModel::onLockedLessonClick,
        onLockNoticeDismissed = viewModel::onLockNoticeDismissed,
        modifier = modifier,
    )
}
