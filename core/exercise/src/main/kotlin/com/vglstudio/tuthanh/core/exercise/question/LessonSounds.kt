package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import kotlinx.coroutines.CoroutineScope

/** Plays the sounds of one lesson run. */
@Suppress("UNUSED_PARAMETER")
class LessonSounds(player: AudioPlayer, files: LessonFiles, run: LessonRun, scope: CoroutineScope) {
    fun stop() = Unit

    internal fun play(exercise: Exercise, sound: Sound) = Unit
}

/** The sounds of [exercise], the question on screen, for [QuestionFrame]. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun rememberQuestionAudio(sounds: LessonSounds, exercise: Exercise, files: LessonFilesState): QuestionAudio =
    QuestionAudio.None
