package com.vglstudio.tuthanh.feature.path

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The Learn tab (spec path, KB-1, KB-3, KB-7). The path always comes from the server and is never stored: each time
 * the screen comes back, it is loaded again behind the one on screen. One load at a time; a new one replaces the one
 * still running, so an answer asked for before a lesson was finished never covers a newer one.
 *
 * Being offline is shown by the dialog of :app (ADR-0024). This class only loads again once the network is back.
 */
@HiltViewModel
class PathViewModel @Inject constructor(
    private val repository: PathRepository,
    networkStatus: NetworkStatus,
    private val logger: AppLogger,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PathUiState>(PathUiState.Loading)
    val uiState: StateFlow<PathUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private val isLoading: Boolean get() = loadJob?.isActive == true

    init {
        viewModelScope.launch { networkStatus.recovered.collect { onNetworkBack() } }
    }

    /** Call each time the screen starts, the first time too: nothing is loaded before. */
    fun onScreenStarted() {
        // A request the route did not get to must not open a lesson on a later visit.
        updateReady { it.copy(openLessonId = null) }
        // The first load is still running: nothing on screen could have changed it since.
        if (_uiState.value is PathUiState.Loading && isLoading) return
        load()
    }

    fun onRetry() {
        if (!isLoading) load()
    }

    fun onFeaturedLessonClick() {
        updateReady { ready ->
            val featured = ready.path.featured ?: return@updateReady ready
            logger.info(LOG_TAG, "Opening the featured lesson: ${featured.action}")
            // The learner leaves for the lesson: the reason must not be there again on the way back.
            ready.copy(openLessonId = featured.lessonId, lockNotice = null)
        }
    }

    /** The route has navigated to [PathUiState.Ready.openLessonId]. */
    fun onLessonOpened() = updateReady { it.copy(openLessonId = null) }

    /** Only explains why the lesson is locked. Does nothing for a lesson that is not locked. */
    fun onLockedLessonClick(lessonId: String) {
        updateReady { ready ->
            val notice = ready.path.lockNoticeOf(lessonId) ?: return@updateReady ready
            logger.info(LOG_TAG, "Locked lesson tapped")
            ready.copy(lockNotice = notice)
        }
    }

    fun onLockNoticeDismissed() = updateReady { it.copy(lockNotice = null) }

    /** Loads again only if something is missing: a failed load, or one that may be stuck on the lost connection. */
    private fun onNetworkBack() {
        val state = _uiState.value
        val failed = state is PathUiState.LoadFailed || (state is PathUiState.Ready && state.refreshFailed)
        if (failed || isLoading) load()
    }

    private fun load() {
        loadJob?.cancel()
        _uiState.update { state ->
            if (state is PathUiState.Ready) state.copy(refreshing = true) else PathUiState.Loading
        }
        loadJob = viewModelScope.launch {
            when (val result = repository.loadPath()) {
                is ApiResult.Success -> showPath(result.value)
                is ApiResult.Failure -> showFailure(result.error)
            }
        }
    }

    private fun showPath(path: LearningPath) {
        val content = path.toContent()
        if (content == null) {
            showFailure(ApiError.InvalidResponse)
            return
        }
        logger.info(LOG_TAG, "Path loaded: stages=${content.stages.size} next=${content.featured?.action ?: "none"}")
        val previous = _uiState.value as? PathUiState.Ready
        _uiState.value = PathUiState.Ready(
            path = content,
            // Same lesson, reason of the new path; gone if the lesson is open now.
            lockNotice = previous?.lockNotice?.let { content.lockNoticeOf(it.lessonId) },
            openLessonId = previous?.openLessonId,
        )
    }

    private fun showFailure(error: ApiError) {
        val state = _uiState.value
        logger.warn(LOG_TAG, "Path load failed: ${error.logName()} keepsOldPath=${state is PathUiState.Ready}")
        _uiState.value = when (state) {
            is PathUiState.Ready -> state.copy(refreshing = false, refreshFailed = true)
            else -> PathUiState.LoadFailed
        }
    }

    private fun updateReady(change: (PathUiState.Ready) -> PathUiState.Ready) {
        val state = _uiState.value
        if (state is PathUiState.Ready) _uiState.value = change(state)
    }

    internal companion object {
        const val LOG_TAG = "Path"
    }
}

/** Written out because R8 renames the classes in release builds. */
private fun ApiError.logName(): String = when (this) {
    ApiError.Network -> "network"
    is ApiError.Server -> "server code=$code"
    ApiError.InvalidResponse -> "invalid_response"
    ApiError.NoServer -> "no_server"
}
