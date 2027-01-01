package com.vglstudio.tuthanh.core.audio

import java.io.File
import kotlinx.coroutines.flow.StateFlow

/**
 * Plays the short sounds of a lesson, one at a time for the whole app. Main thread only.
 *
 * A sound stops for good when another app takes the audio focus (a call, music) or the app goes to background: it
 * never resumes on its own, and [play] always starts from the beginning (spec lesson, KB-2). An app that only asks the
 * others to lower their volume (a notification sound, directions, a screen reader) does not stop it.
 *
 * Inject it from a screen (a ViewModel or an activity), never from Application, a Worker or a Service: it takes the
 * app to be in foreground at the moment it is created.
 */
interface AudioPlayer {
    /**
     * What the player is doing now. A state, not an event: it keeps its last value after the screen that asked for
     * the sound is gone, and two equal values in a row (the same file failing twice) are seen once. Do not show a
     * one-time message because of it.
     */
    val state: StateFlow<AudioState>

    /**
     * Plays [file] from the beginning; a sound already playing stops first. Never throws: a file that cannot be
     * played ends in [AudioState.Failed]. Does nothing but stop the current sound while the app is in background.
     *
     * The returned handle stops this sound only. It is safe to use in every case, a refused or failed call included.
     */
    fun play(file: File, speed: AudioSpeed = AudioSpeed.NORMAL): AudioHandle

    /**
     * Stops the sound, whoever started it, and returns to [AudioState.Idle]. It also gives the audio focus back, so
     * the music of another app may resume: what needs silence, such as a recording, takes and keeps the focus itself
     * before calling this. A screen that leaves uses its own [AudioHandle] instead.
     */
    fun stop()
}

/** One call to [AudioPlayer.play]. */
fun interface AudioHandle {
    /**
     * Stops the sound of that call and returns to [AudioState.Idle]. Does nothing when that sound has ended, failed,
     * was refused or was replaced by a newer one, so a screen that is leaving cannot cut the sound of the next one.
     */
    fun stop()
}

/** [rate] is relative to the recording. The pitch never changes. */
enum class AudioSpeed(val rate: Float) {
    NORMAL(1f),
    SLOW(0.7f),
}

sealed interface AudioState {
    /** Nothing played yet, or the last sound was stopped before its end. */
    data object Idle : AudioState

    /** From the call to [AudioPlayer.play], the short time needed to open the file included. */
    data class Playing(val file: File, val speed: AudioSpeed) : AudioState

    /** [file] was heard to its end. */
    data class Completed(val file: File) : AudioState

    data class Failed(val file: File, val reason: AudioFailure) : AudioState
}

enum class AudioFailure {
    /** The file is missing, damaged or in a format the device cannot read. */
    UNPLAYABLE_FILE,

    /** Another app keeps the audio focus, for example during a call. Trying again later may work. */
    AUDIO_BUSY,
}
