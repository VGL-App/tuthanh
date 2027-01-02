package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The Learn tab, without the tabs below it: everything it shows comes from [uiState]. The bar at the top stays, the
 * rest scrolls.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun PathScreen(
    uiState: PathUiState,
    onRetry: () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
    onLockNoticeDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) = Unit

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
