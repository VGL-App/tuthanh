package com.vglstudio.tuthanh.core.audio

import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** An [AudioPlayer] without sound, for the tests of other modules. The test decides how a sound ends. */
class FakeAudioPlayer : AudioPlayer {
    private val mutableState = MutableStateFlow<AudioState>(AudioState.Idle)
    override val state: StateFlow<AudioState> = mutableState.asStateFlow()

    /** Every call to [play], in order, failed ones included. */
    val plays: List<AudioState.Playing> get() = emptyList()

    /** Calls to [AudioPlayer.stop] only. A stop through a handle shows in [state]. */
    var stopCalls = 0
        private set

    /** When set, the next calls to [play] fail with it. */
    var failure: AudioFailure? = null

    override fun play(file: File, speed: AudioSpeed): AudioHandle = AudioHandle {}

    override fun stop() {}

    /** The current sound reaches its end. */
    fun complete() {}

    /** The current sound fails while playing, for example on a damaged file. For a refused call, set [failure]. */
    fun fail(reason: AudioFailure) {}

    /** A call, another app or the background stops the current sound. */
    fun interrupt() {}
}
