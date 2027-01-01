package com.vglstudio.tuthanh.core.audio

import java.io.File
import java.io.IOException

/** Plays one file once. Main thread only. */
internal fun interface PlaybackEngine {
    /**
     * Starts [file] and returns the running playback. [onEnd] is never called before this function returns, nor
     * after [Playback.release]. Throws [IOException] when the file cannot be opened; nothing is left to release.
     */
    @Throws(IOException::class)
    fun start(file: File, speed: AudioSpeed, onEnd: (PlaybackEnd) -> Unit): Playback
}

internal fun interface Playback {
    /** Stops the sound and frees the decoder. */
    fun release()
}

internal sealed interface PlaybackEnd {
    data object Completed : PlaybackEnd

    /** [detail] goes to the log: error codes or an error type, never a path. */
    data class Failed(val detail: String) : PlaybackEnd
}
