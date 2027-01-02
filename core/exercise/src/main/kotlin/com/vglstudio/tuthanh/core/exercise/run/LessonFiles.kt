package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.File
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Files of one lesson (spec lesson, KB-1, KB-11). Downloads run in [scope], the `viewModelScope` of the lesson:
 * they stop when it is cancelled. Call from the main thread only.
 *
 * [RemoteAssets] itself reports a lost connection, which opens the common network dialog. Here the reason is only
 * passed on in [FileState.Missing].
 */
class LessonFiles(
    private val lesson: Lesson,
    private val assets: RemoteAssets,
    private val logger: AppLogger,
    private val scope: CoroutineScope,
) {
    private val downloads = mutableMapOf<AssetPath, Job>()
    private val mutableState = MutableStateFlow(LessonFilesState())
    val state: StateFlow<LessonFilesState> = mutableState.asStateFlow()

    /** Downloads every file. Returns when all have an outcome, after 10 seconds at most; the rest goes on. */
    suspend fun preload() {
        val jobs = lesson.exercises.flatMap { it.files(lesson.words) }.distinct().mapNotNull(::download)
        withTimeoutOrNull(PRELOAD_LIMIT) { jobs.joinAll() }
        val ready = state.value.files.values.count { it is FileState.Ready }
        logger.info(TAG, "Lesson ${lesson.id} opens with $ready of ${state.value.files.size} files")
    }

    /** Call when a question comes on screen: what it still lacks is downloaded, once. */
    fun enter(exercise: Exercise) {
        exercise.files(lesson.words).forEach(::download)
    }

    /** The retry button of a question. Failing again for a file it needs lets the learner skip the question. */
    fun retry(exercise: Exercise) {
        val missing = exercise.files(lesson.words).filter { state.value.of(it) is FileState.Missing }
        if (missing.isEmpty()) return
        logger.info(TAG, "Question ${exercise.id}: retry ${missing.size} files")
        mutableState.update { it.copy(retriedIds = it.retriedIds + exercise.id) }
        missing.forEach(::download)
    }

    /**
     * The file is here but cannot be played. For the learner that is the same as a file that did not come, so from now
     * on it is missing: [retry] asks [RemoteAssets] for it again.
     */
    internal fun reject(path: AssetPath) {
        if (state.value.of(path) !is FileState.Ready) return
        logger.warn(TAG, "Lesson ${lesson.id}: a file cannot be played")
        set(path, FileState.Missing(AssetFailureReason.OTHER))
    }

    /** "Tải lại bài": downloads only what [questions] still need. Returns the ids of those that can be asked now. */
    suspend fun reload(questions: List<Exercise>): Set<String> {
        questions.flatMap { it.requiredFiles }.distinct().mapNotNull(::download).joinAll()
        return questions.filterNot { state.value.isBlocked(it) }.map { it.id }.toSet()
    }

    /** Null when the file is here. A download already running is joined, not started again. */
    private fun download(path: AssetPath): Job? {
        if (state.value.of(path) is FileState.Ready) return null
        downloads[path]?.takeIf { it.isActive }?.let { return it }
        set(path, FileState.Loading)
        val job = scope.launch {
            val outcome = when (val result = assets.load(path)) {
                is AssetResult.Ready -> FileState.Ready(result.file)
                is AssetResult.Unavailable -> FileState.Missing(result.reason)
            }
            set(path, outcome)
        }
        downloads[path] = job
        return job
    }

    private fun set(path: AssetPath, file: FileState) {
        mutableState.update { it.copy(files = it.files + (path to file)) }
    }

    private companion object {
        const val TAG = "lesson-files"
        val PRELOAD_LIMIT = 10.seconds
    }
}

data class LessonFilesState(
    internal val files: Map<AssetPath, FileState> = emptyMap(),
    /** Questions whose retry button was used. */
    internal val retriedIds: Set<String> = emptySet(),
) {
    /** Null when nothing asked for this file yet. */
    fun of(path: AssetPath): FileState? = files[path]

    /** The question cannot be answered yet. Never true for a card, or for a question with its text in view. */
    fun isBlocked(exercise: Exercise): Boolean = exercise.requiredFiles.any { of(it) !is FileState.Ready }

    /** Show "Bỏ qua câu này": a file the question needs is still missing after one retry. */
    fun canSkip(exercise: Exercise): Boolean {
        val files = exercise.requiredFiles.map(::of)
        return exercise.id in retriedIds && files.any { it is FileState.Missing } && FileState.Loading !in files
    }
}

sealed interface FileState {
    data object Loading : FileState

    data class Ready(val file: File) : FileState

    /** Not here, or here but broken. [reason] is `NETWORK` for a lost connection; any other reason opens no dialog. */
    data class Missing(val reason: AssetFailureReason) : FileState
}
