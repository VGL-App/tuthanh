package com.vglstudio.tuthanh.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.vglstudio.tuthanh.core.analytics.Analytics
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import com.vglstudio.tuthanh.core.exercise.question.ExerciseTypeRegistry
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
@Suppress("UNUSED_PARAMETER")
class LessonViewModel @Inject constructor(
    savedState: SavedStateHandle,
    val exerciseTypes: ExerciseTypeRegistry,
    private val repository: LessonRepository,
    private val sender: LessonResultSender,
    private val assets: RemoteAssets,
    private val player: AudioPlayer,
    private val pinyin: PinyinPreference,
    private val network: NetworkStatus,
    private val analytics: Analytics,
    private val logger: AppLogger,
) : ViewModel() {
    private val _uiState = MutableStateFlow<LessonUiState>(LessonUiState.Loading(title = null))
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    private val _closed = MutableStateFlow(false)
    val closed: StateFlow<Boolean> = _closed.asStateFlow()

    fun onRetry() = Unit

    fun onQuestionAction(action: QuestionAction) = Unit

    fun onPinyinChange(shown: Boolean) = Unit

    fun onSendAgain() = Unit

    fun onLearnAgain() = Unit

    fun onExitClick() = Unit

    fun onExitConfirmed() = Unit

    fun onExitDismissed() = Unit

    internal companion object {
        const val ARG_LESSON_ID = "lessonId"
        const val ARG_TITLE = "title"
        const val LOG_TAG = "Lesson"
        const val EVENT_STARTED = "lesson_started"
        const val EVENT_COMPLETED = "lesson_completed"
        const val EVENT_EXITED = "lesson_exited"
    }
}
