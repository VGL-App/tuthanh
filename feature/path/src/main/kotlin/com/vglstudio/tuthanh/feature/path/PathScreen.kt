package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.StateMessageStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The Learn tab, without the tabs below it: everything it shows comes from [uiState]. The bar at the top stays, the
 * rest scrolls.
 */
@Composable
internal fun PathScreen(
    uiState: PathUiState,
    onRetry: () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
    onLockNoticeDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize().testTag(PathTestTags.SCREEN),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (uiState) {
            PathUiState.Loading -> PathSkeleton()

            PathUiState.LoadFailed -> Column {
                // No streak and no minutes to show, not even 0 (spec path, KB-7). Their place stays empty.
                Spacer(modifier = Modifier.height(Sizes.topBar))
                LoadFailedMessage(retrying = false, onRetry = onRetry)
            }

            is PathUiState.Ready -> Box {
                if (!uiState.path.isEmpty) {
                    LoadedPath(uiState, onRetry, onFeaturedLessonClick, onLockedLessonClick)
                } else {
                    Column {
                        HomeTopBar(today = uiState.path.today)
                        if (uiState.refreshFailed) {
                            LoadFailedMessage(uiState.refreshing, onRetry)
                        } else {
                            EmptyMessage(uiState.refreshing, onRetry)
                        }
                    }
                }
                LockReason(
                    notice = uiState.lockNotice,
                    onDismissed = onLockNoticeDismissed,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

/** The top bar, the list, and the notice at the place that [NoticeLayout] finds for it. */
@Composable
private fun LoadedPath(
    uiState: PathUiState.Ready,
    onRetry: () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
) {
    val topBar = @Composable { HomeTopBar(today = uiState.path.today) }
    val notice: @Composable (Modifier) -> Unit = { RefreshNotice(uiState.refreshing, onRetry, modifier = it) }
    NoticeLayout(
        topBar = topBar,
        notice = if (uiState.refreshFailed) ({ notice(Modifier) }) else null,
    ) { place ->
        if (place != NoticePlace.InsteadOfTopBar) topBar()
        if (place == NoticePlace.BelowTopBar || place == NoticePlace.InsteadOfTopBar) {
            notice(Modifier.noticeMargin(place))
        }
        PathList(
            path = uiState.path,
            noticePlace = place,
            notice = { notice(Modifier.noticeMargin(NoticePlace.InList)) },
            onFeaturedLessonClick = onFeaturedLessonClick,
            onLockedLessonClick = onLockedLessonClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LoadFailedMessage(retrying: Boolean, onRetry: () -> Unit) = CenteredMessage {
    StateMessage(
        icon = painterResource(DesignSystemR.drawable.ic_cloud_off),
        title = stringResource(R.string.path_error_title),
        message = stringResource(R.string.path_error_message),
        modifier = Modifier.saidWhenItComes(retrying),
        action = { RetryButton(loading = retrying, onClick = onRetry) },
    )
}

/** The server answered, but there is no lesson in its path. */
@Composable
private fun EmptyMessage(retrying: Boolean, onRetry: () -> Unit) = CenteredMessage {
    StateMessage(
        icon = painterResource(DesignSystemR.drawable.ic_school_fill),
        title = stringResource(R.string.path_empty_title),
        message = stringResource(R.string.path_empty_message),
        modifier = Modifier.saidWhenItComes(retrying),
        style = StateMessageStyle.Notice,
        action = { RetryButton(loading = retrying, onClick = onRetry) },
    )
}

/**
 * The texts in it as one, for a screen reader to say without being sent there. A button in it stays on its own. The
 * same failure again has the same text, which is no change to say, so while [retrying] the description is another one.
 */
@Composable
internal fun Modifier.saidWhenItComes(retrying: Boolean): Modifier {
    val loading = stringResource(R.string.path_loading_description)
    return semantics(mergeDescendants = true) {
        liveRegion = LiveRegionMode.Polite
        if (retrying) contentDescription = loading
    }
}

/** In the middle of the space that is left; scrolls when it is higher than that. */
@Composable
private fun CenteredMessage(content: @Composable () -> Unit) = Box(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    contentAlignment = Alignment.Center,
) { content() }

/** The only button of a page without lessons. */
@Composable
private fun RetryButton(loading: Boolean, onClick: () -> Unit) = PrimaryButton(
    text = stringResource(R.string.path_action_retry),
    onClick = onClick,
    loading = loading,
)

/** Says for a few seconds why the lesson that was tapped is locked, then calls [onDismissed]. */
@Composable
private fun LockReason(notice: LockNotice?, onDismissed: () -> Unit, modifier: Modifier = Modifier) {
    val hostState = remember { SnackbarHostState() }
    val currentOnDismissed by rememberUpdatedState(onDismissed)
    val reason = notice?.hint?.text()
    LaunchedEffect(notice, reason) {
        if (reason != null) {
            hostState.showSnackbar(reason)
            currentOnDismissed()
        }
    }
    SnackbarHost(hostState = hostState, modifier = modifier)
}

/** The layout of the page while nothing is loaded yet. */
@Composable
private fun PathSkeleton() {
    val description = stringResource(R.string.path_loading_description)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .semantics(mergeDescendants = true) { contentDescription = description }
            .testTag(PathTestTags.LOADING),
    ) {
        HomeTopBarSkeleton()
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = Spacing.md, top = Spacing.sm, end = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Skeleton(modifier = Modifier.fillMaxWidth(SHORT_LINE))
            Skeleton(modifier = Modifier.fillMaxWidth(STAGE_TITLE).height(Spacing.xl))
            repeat(SKELETON_LESSONS) { LessonSkeleton() }
        }
    }
}

@Composable
private fun LessonSkeleton() = Row(
    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    verticalAlignment = Alignment.CenterVertically,
) {
    Skeleton(modifier = Modifier.size(width = Sizes.markerWidth, height = Sizes.marker), radius = Radius.md)
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Skeleton(modifier = Modifier.fillMaxWidth(SHORT_LINE))
        Skeleton(modifier = Modifier.fillMaxWidth(LONG_LINE))
    }
}

private const val SKELETON_LESSONS = 6

// Widths as parts of the space, so the blocks also fit a narrow screen.
private const val SHORT_LINE = 0.4f
private const val STAGE_TITLE = 0.7f
private const val LONG_LINE = 0.85f

internal object PathTestTags {
    const val SCREEN = "path_screen"
    const val TOP_BAR = "path_top_bar"
    const val LIST = "path_list"
    const val LOADING = "path_loading"
    const val SEGMENT = "path_segment"
    const val STATUS_ICON = "path_status_icon"
    const val REFRESH_NOTICE = "path_refresh_notice"

    fun lesson(id: String) = "path_lesson_$id"
}
