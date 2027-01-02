package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.audio.AudioFailure
import com.vglstudio.tuthanh.core.audio.AudioHandle
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonRunState
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.openingSound
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Plays the sounds of one [run]. Keep it next to the run, in the ViewModel, and make a new one with each new run: it
 * remembers which questions have played their sound by themselves. Turning the device then neither cuts a sound nor
 * starts it again. Main thread only.
 *
 * A sound stops when its question leaves the screen. Call [stop] as soon as the learner confirms leaving the lesson:
 * [scope], the `viewModelScope` of the lesson, is only cancelled once the next screen has come in, and that end is no
 * more than a safety net. The player itself stops the sound when the app goes to background.
 *
 * A file that cannot be played becomes a missing file in [files], so that the question offers the same ways out.
 */
@Stable
class LessonSounds(
    private val player: AudioPlayer,
    private val files: LessonFiles,
    private val run: LessonRun,
    private val scope: CoroutineScope,
) {
    private class Turn(val exerciseId: String, val path: AssetPath, val file: File, val handle: AudioHandle)

    private var turn: Turn? = null
    private val opened = mutableSetOf<String>()

    internal val state: StateFlow<AudioState> get() = player.state

    init {
        scope.launch {
            try {
                run.state.collect { if (it.asking?.exercise?.id != turn?.exerciseId) silence() }
            } finally {
                silence()
            }
        }
        scope.launch { player.state.collect { rejectBrokenFile() } }
    }

    /** The sound a question starts with. Does nothing the second time, unless the file turned out to be broken. */
    internal fun open(exercise: Exercise, path: AssetPath) {
        if (opened.add(exercise.id)) play(exercise, Sound(path))
    }

    /** A screen or a question that is on its way out must not start a sound that nobody would stop. */
    internal fun play(exercise: Exercise, sound: Sound) {
        if (!scope.isActive || run.state.value.asking?.exercise?.id != exercise.id) return
        val file = (files.state.value.of(sound.file) as? FileState.Ready)?.file ?: return
        turn = Turn(exercise.id, sound.file, file, player.play(file, sound.speed))
        // The same file failing twice in a row is one state of the player, so the second time has to be asked for.
        rejectBrokenFile()
    }

    /** Another app holding the sound, as in a call, is no fault of the file. */
    private fun rejectBrokenFile() {
        val broken = turn?.takeIf { player.state.value == AudioState.Failed(it.file, AudioFailure.UNPLAYABLE_FILE) }
            ?: return
        turn = null
        // It has not been heard: once it is back it plays by itself, like a file that came late.
        opened -= broken.exerciseId
        files.reject(broken.path)
    }

    /**
     * Silences the lesson at once. The question on screen does not start by itself any more, also when its file is
     * still on the way. A tap still plays, for a learner who stays after all. Only for leaving the lesson.
     */
    fun stop() {
        run.state.value.asking?.let { opened += it.exercise.id }
        silence()
    }

    /** Only ends the sound. No question loses its turn: the run may already be at the next one when a tap comes. */
    internal fun silence() {
        turn?.handle?.stop()
        turn = null
    }

    internal fun loadAgain(exercise: Exercise) = files.retry(exercise)
}

private val LessonRunState.asking: LessonStage.Asking? get() = stage as? LessonStage.Asking

/**
 * The sounds of [exercise], the question on screen, for [QuestionFrame]. [files] is the same state the frame gets.
 *
 * A question that has to be heard plays its sound once, as soon as the file is here and the screen is in front: while
 * the app is in background the player refuses, and the learner would come back to a question that stays silent.
 */
@Composable
fun rememberQuestionAudio(sounds: LessonSounds, exercise: Exercise, files: LessonFilesState): QuestionAudio {
    val playing by sounds.state.collectAsState()
    val opening = exercise.openingSound?.takeIf { files.of(it) is FileState.Ready }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(sounds, exercise.id, opening, lifecycle) {
        if (opening != null) lifecycle.withResumed { sounds.open(exercise, opening) }
    }
    return remember(sounds, exercise, files, playing) { DrawnAudio(sounds, exercise, files, playing) }
}

/** One moment of the sounds. A tap does what the button showed, also when the sound has ended since. */
private class DrawnAudio(
    private val sounds: LessonSounds,
    private val exercise: Exercise,
    private val files: LessonFilesState,
    private val playing: AudioState,
) : QuestionAudio {
    /** A file nobody asked for yet is about to be: `LessonFiles.enter` comes with the question. */
    override fun stateOf(sound: Sound): AudioButtonState = when (val file = files.of(sound.file)) {
        null, FileState.Loading -> AudioButtonState.Loading
        is FileState.Missing -> AudioButtonState.Failed
        is FileState.Ready -> when (playing) {
            AudioState.Playing(file.file, sound.speed) -> AudioButtonState.Playing
            else -> AudioButtonState.Idle
        }
    }

    override fun onTap(sound: Sound) {
        when (stateOf(sound)) {
            AudioButtonState.Loading -> Unit
            AudioButtonState.Idle -> sounds.play(exercise, sound)
            AudioButtonState.Playing -> sounds.silence()
            AudioButtonState.Failed -> sounds.loadAgain(exercise)
        }
    }
}

private val Sound.speed: AudioSpeed get() = if (slow) AudioSpeed.SLOW else AudioSpeed.NORMAL
