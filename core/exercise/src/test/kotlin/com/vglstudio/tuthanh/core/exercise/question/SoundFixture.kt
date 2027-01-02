package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.AudioHandle
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.audio.FakeAudioPlayer
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Every download waits until the test ends it. */
internal class WaitingAssets : RemoteAssets {
    private val waiting = mutableMapOf<AssetPath, CompletableDeferred<AssetResult>>()

    /** Every call, in order. */
    val asked = mutableListOf<AssetPath>()

    override suspend fun load(path: AssetPath): AssetResult {
        asked += path
        return CompletableDeferred<AssetResult>().also { waiting[path] = it }.await()
    }

    fun arrive(name: String) = end(name, AssetResult.Ready(soundFile(name)))

    fun fail(name: String) = end(name, AssetResult.Unavailable(AssetFailureReason.NOT_FOUND))

    private fun end(name: String, result: AssetResult) {
        checkNotNull(waiting.remove(audioOf(name))) { "$name is not being loaded" }.complete(result)
    }
}

internal fun soundFile(name: String) = File("$name.ogg")

/** [FakeAudioPlayer] with the one rule it leaves out: in background the real player stops and refuses to play. */
internal class ForegroundPlayer(val fake: FakeAudioPlayer = FakeAudioPlayer()) : AudioPlayer by fake {
    var refusals = 0
        private set

    var inForeground = true
        set(value) {
            field = value
            if (!value && state.value is AudioState.Playing) fake.interrupt()
        }

    override fun play(file: File, speed: AudioSpeed): AudioHandle {
        if (inForeground) return fake.play(file, speed)
        refusals++
        return AudioHandle {}
    }
}

/** What the ViewModel of the lesson keeps, with real files, run and sounds around a fake player. */
internal class LessonInViewModel(vararg exercises: Exercise) {
    private val lesson = lessonOf(*exercises)
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val assets = WaitingAssets()
    val player = ForegroundPlayer()
    val files = LessonFiles(lesson, assets, RecordingAppLogger(), scope)
    val run = runOf(lesson)
    val sounds = LessonSounds(player, files, run, scope)

    val plays: List<AudioState.Playing> get() = player.fake.plays
    val playing: AudioState get() = player.state.value

    init {
        scope.launch {
            run.state.map { (it.stage as? LessonStage.Asking)?.exercise }.distinctUntilChanged()
                .collect { if (it != null) files.enter(it) }
        }
    }
}

@Composable
internal fun SoundingFrame(lesson: LessonInViewModel, types: ExerciseTypeRegistry = fakeTypes) {
    val files by lesson.files.state.collectAsState()
    RunningFrame(
        run = lesson.run,
        files = files,
        types = types,
        audioOf = { rememberQuestionAudio(lesson.sounds, it, files) },
    )
}
