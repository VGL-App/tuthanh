package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
    private val mutableState = MutableStateFlow(LessonFilesState())
    val state: StateFlow<LessonFilesState> = mutableState.asStateFlow()

    suspend fun preload() = Unit

    fun enter(exercise: Exercise) = Unit

    fun retry(exercise: Exercise) = Unit

    suspend fun reload(questions: List<Exercise>): Set<String> = emptySet()
}

data class LessonFilesState(
    internal val files: Map<AssetPath, FileState> = emptyMap(),
    /** Questions whose retry button was used. */
    internal val retriedIds: Set<String> = emptySet(),
) {
    /** Null when nothing asked for this file yet. */
    fun of(path: AssetPath): FileState? = files[path]

    /** The question cannot be answered yet. Never true for a card, or for a question with its text in view. */
    fun isBlocked(exercise: Exercise): Boolean = false

    /** Show "Bỏ qua câu này": a file the question needs is still missing after one retry. */
    fun canSkip(exercise: Exercise): Boolean = false
}

sealed interface FileState {
    data object Loading : FileState

    data class Ready(val file: File) : FileState

    /** [reason] is `NETWORK` for a lost connection; any other reason opens no dialog. */
    data class Missing(val reason: AssetFailureReason) : FileState
}
