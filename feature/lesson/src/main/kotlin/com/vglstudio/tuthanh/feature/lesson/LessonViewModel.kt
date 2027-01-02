package com.vglstudio.tuthanh.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vglstudio.tuthanh.core.analytics.Analytics
import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.logName
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import com.vglstudio.tuthanh.core.exercise.question.ExerciseTypeRegistry
import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.noScoreAtOpening
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus

/**
 * One lesson, from loading it to the answer of the server to its result (spec lesson, KB-1, KB-2, KB-11, KB-36,
 * KB-37). The rules of the questions are in [LessonRun]; this class ties it to files, sounds, the server and events.
 *
 * Only this class moves the run on, so it looks at the run right after doing so, in [follow], and never collects its
 * state. The result is sent by [LessonResultSender], which goes on when this screen is gone.
 */
@HiltViewModel
class LessonViewModel @Inject constructor(
    savedState: SavedStateHandle,
    /** For the question frame. */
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
    private val lessonId: String = checkNotNull(savedState[ARG_LESSON_ID]) { "No lesson to open" }
    private val title: String? = savedState[ARG_TITLE]

    private val _uiState = MutableStateFlow<LessonUiState>(LessonUiState.Loading(title))
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    private val _closed = MutableStateFlow(false)

    /** True once the learner has left the lesson: the route goes back. Every other call does nothing from then on. */
    val closed: StateFlow<Boolean> = _closed.asStateFlow()

    private var loadJob: Job? = null

    /** Of the go at the lesson that is on screen, or whose files are loading. */
    private var attemptScope: CoroutineScope? = null
    private var attempt: LessonAttempt? = null

    /** The last load failed for the connection, and was not itself the automatic one. */
    private var loadsAgainOnRecovery = false
    private var pinyinShown = true

    init {
        viewModelScope.launch { network.recovered.collect { onNetworkBack() } }
        viewModelScope.launch {
            pinyin.shown.collect {
                pinyinShown = it
                render()
            }
        }
        load(automatic = false)
    }

    /** "Thử lại" and "Tải lại bài", on the error screen and on those of KB-11. */
    fun onRetry() {
        val state = _uiState.value
        val current = attempt
        when {
            closed.value -> Unit
            state is LessonUiState.LoadFailed -> load(automatic = false)
            state !is LessonUiState.NoScore || state.reloading -> Unit
            // There was nothing to learn in the lesson as it came: ask for the lesson again.
            current == null -> load(automatic = false)
            else -> reloadFiles(current)
        }
    }

    /** A button at the bottom of the question frame. A tap that slips in while the learner is asked does nothing. */
    fun onQuestionAction(action: QuestionAction) {
        val current = attempt?.takeUnless { it.askingToExit } ?: return
        when (action) {
            is QuestionAction.Check -> current.run.answer(action.exerciseId, action.answer)
            is QuestionAction.Retry -> current.run.retry()
            is QuestionAction.Next -> current.run.next(action.exerciseId)
            is QuestionAction.Skip -> current.run.skipForMissingFile(action.exerciseId)
        }
        follow(current)
    }

    fun onPinyinChange(shown: Boolean) {
        viewModelScope.launch { pinyin.setShown(shown) }
    }

    /** "Gửi lại": the same submission with the same ids, so the server counts it once. */
    fun onSendAgain() {
        val current = attempt ?: return
        val settled = current.settled ?: return
        if (!current.isFinished || current.sending != LessonAttempt.Sending.FAILED) return
        logger.info(LOG_TAG, "Lesson $lessonId: sending the result again")
        send(current, settled.submission)
        render()
    }

    /** "Học lại", on the result screen: from the first question, as a new go. */
    fun onLearnAgain() {
        val current = attempt?.takeIf { it.isFinished } ?: return
        logger.info(LOG_TAG, "Lesson $lessonId: learning it again")
        // Its answer may still be on the way, and nobody will wait for it any more.
        logCompleted(current)
        endAttempt()
        _uiState.value = LessonUiState.Loading(current.lesson.title)
        loadJob = viewModelScope.launch { begin(current.lesson) }
    }

    /** The exit button, system back, and "Về lộ trình". Asks first if something would be lost (spec lesson, KB-5). */
    fun onExitClick() {
        if (closed.value) return
        val current = attempt
        val run = current?.run?.state?.value
        if (run != null && run.stage is LessonStage.Asking && run.hasStarted && run.settled == null) {
            current.askingToExit = true
            render()
        } else {
            close()
        }
    }

    fun onExitDismissed() {
        attempt?.askingToExit = false
        render()
    }

    fun onExitConfirmed() {
        val current = attempt?.takeIf { it.askingToExit } ?: return
        val run = current.run.state.value
        close()
        // A go whose score is final was recorded as completed, never as both.
        if (run.settled != null) return
        val index = run.progress.current
        analytics.log(
            AnalyticsEvent(EVENT_EXITED, mapOf(PARAM_LESSON_ID to lessonId, "exercise_index" to index.toString())),
        )
    }

    /** The safety net for a way out that did not go through [onExitClick]. */
    override fun onCleared() {
        attempt?.let(::logCompleted)
    }

    private fun onNetworkBack() {
        if (loadsAgainOnRecovery) load(automatic = true)
    }

    /** [automatic] is the one load that follows a lost connection by itself (spec lesson, KB-1). */
    private fun load(automatic: Boolean) {
        loadsAgainOnRecovery = false
        // It may be a failed one that waits for the network dialog to close.
        loadJob?.cancel()
        _uiState.value = LessonUiState.Loading(title)
        loadJob = viewModelScope.launch {
            when (val answer = repository.loadLesson(lessonId, exerciseTypes.supportedTypes)) {
                is ApiResult.Success -> open(answer.value)
                is ApiResult.Failure -> showLoadFailure(answer.error, automatic)
            }
        }
    }

    private suspend fun showLoadFailure(error: ApiError, automatic: Boolean) {
        logger.warn(LOG_TAG, "Lesson $lessonId did not load: ${error.logName()}")
        loadsAgainOnRecovery = error == ApiError.Network && !automatic
        // The network dialog covers the screen and says why it is still loading. The dialog can also go without the
        // network being back; then only the error and its button are left.
        if (loadsAgainOnRecovery) network.dialogShown.first { !it }
        _uiState.value = LessonUiState.LoadFailed(title)
    }

    private suspend fun open(lesson: Lesson) {
        val reason = lesson.noScoreAtOpening()
        if (reason == null) {
            begin(lesson)
        } else {
            logger.warn(LOG_TAG, "Lesson $lessonId has nothing to learn: $reason")
            _uiState.value = LessonUiState.NoScore(reason, reloading = false)
        }
    }

    private suspend fun begin(lesson: Lesson) {
        val scope = viewModelScope + SupervisorJob(viewModelScope.coroutineContext.job)
        attemptScope = scope
        val files = LessonFiles(lesson, assets, logger, scope)
        files.preload()
        pinyinShown = pinyin.shown.first()
        // Answer times count from here on, so nothing may come between the run and its first question.
        val run = LessonRun(lesson, logger)
        val next = LessonAttempt(lesson, files, run, LessonSounds(player, files, run, scope), scope)
        attempt = next
        logger.info(LOG_TAG, "Lesson $lessonId started")
        analytics.log(AnalyticsEvent(EVENT_STARTED, mapOf(PARAM_LESSON_ID to lessonId)))
        follow(next)
        scope.launch { files.state.collect { render() } }
    }

    /** Call after everything that can move the run on. */
    private fun follow(current: LessonAttempt) {
        val run = current.run.state.value
        val question = (run.stage as? LessonStage.Asking)?.exercise
        if (question?.id != current.enteredId) {
            current.enteredId = question?.id
            // It was asked about a question that is gone.
            current.askingToExit = false
            question?.let(current.files::enter)
        }
        val settled = run.settled
        if (settled != null && current.sending == null) send(current, settled.submission)
        if (current.isFinished && current.sending != LessonAttempt.Sending.RUNNING) logCompleted(current)
        render()
    }

    private fun send(current: LessonAttempt, submission: LessonSubmission) {
        current.sending = LessonAttempt.Sending.RUNNING
        val answer = sender.send(submission)
        current.scope.launch {
            val result = answer.await()
            current.result = result
            current.sending = if (result == null) LessonAttempt.Sending.FAILED else LessonAttempt.Sending.DONE
            follow(current)
        }
    }

    private fun reloadFiles(current: LessonAttempt) {
        current.reloading = true
        render()
        current.scope.launch {
            val found = current.files.reload(current.run.questionsMissingFiles())
            current.reloading = false
            current.run.reopen(found)
            follow(current)
        }
    }

    /**
     * Once for each go at the lesson whose score is final. It waits for the first answer of the server, which alone
     * can tell that there is no score after all; a learner who leaves before it is recorded with the score of the app.
     */
    private fun logCompleted(current: LessonAttempt) {
        val settled = current.settled ?: return
        if (current.completedLogged) return
        current.completedLogged = true
        analytics.log(current.completedEvent(lessonId, settled))
    }

    private fun close() {
        logger.info(LOG_TAG, "Lesson $lessonId left")
        attempt?.let {
            // Now, not in onCleared: that comes only when the next screen is already there.
            it.sounds.stop()
            logCompleted(it)
        }
        loadsAgainOnRecovery = false
        endAttempt()
        _closed.value = true
    }

    /** The screen keeps its last state. */
    private fun endAttempt() {
        loadJob?.cancel()
        attemptScope?.cancel()
        attempt = null
    }

    private fun render() {
        val current = attempt ?: return
        val run = current.run.state.value
        when (val stage = run.stage) {
            is LessonStage.Asking -> _uiState.value = LessonUiState.Learning(
                question = stage,
                progress = run.progress,
                words = current.lesson.words,
                files = current.files.state.value,
                sounds = current.sounds,
                pinyinShown = pinyinShown,
                askingToExit = current.askingToExit,
            )
            is LessonStage.NoScore ->
                _uiState.value = LessonUiState.NoScore(stage.reason, reloading = current.reloading)
            LessonStage.Finished -> run.settled?.let { _uiState.value = current.finished(it) }
        }
    }

    internal companion object {
        /** Names of the arguments of the destination that opens a lesson. */
        const val ARG_LESSON_ID = "lessonId"
        const val ARG_TITLE = "title"
        const val LOG_TAG = "Lesson"
        const val EVENT_STARTED = "lesson_started"
        const val EVENT_COMPLETED = "lesson_completed"
        const val EVENT_EXITED = "lesson_exited"
        const val PARAM_LESSON_ID = "lesson_id"
    }
}
