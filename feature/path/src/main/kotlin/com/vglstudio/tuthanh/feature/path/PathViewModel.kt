package com.vglstudio.tuthanh.feature.path

import androidx.lifecycle.ViewModel
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class PathViewModel @Inject constructor(
    private val repository: PathRepository,
    networkStatus: NetworkStatus,
    private val logger: AppLogger,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PathUiState>(PathUiState.Loading)
    val uiState: StateFlow<PathUiState> = _uiState.asStateFlow()

    fun onScreenStarted() {}

    fun onRetry() {}

    fun onFeaturedLessonClick() {}

    fun onLessonOpened() {}

    fun onLockedLessonClick(lessonId: String) {}

    fun onLockNoticeDismissed() {}

    internal companion object {
        const val LOG_TAG = "Path"
    }
}
