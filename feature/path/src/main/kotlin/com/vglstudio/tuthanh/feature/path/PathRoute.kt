package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

/** Stateful entry point used by navigation. [onOpenLesson] navigates to a lesson. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun PathRoute(
    onOpenLesson: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PathViewModel = hiltViewModel(),
) = Unit
