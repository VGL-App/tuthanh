package com.vglstudio.tuthanh.core.audio

import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** An [AudioPlayer] without sound, for the tests of other modules. The test decides how a sound ends. */
class FakeAudioPlayer : AudioPlayer {
    private inner class Handle : AudioHandle {
        override fun stop() {
            if (current === this) end(AudioState.Idle)
        }
    }

    /** The handle of the sound playing now; null when nothing plays. */
    private var current: AudioHandle? = null
    private val mutableState = MutableStateFlow<AudioState>(AudioState.Idle)
    override val state: StateFlow<AudioState> = mutableState.asStateFlow()

    private val recorded = mutableListOf<AudioState.Playing>()

    /** Every call to [play], in order, failed ones included. */
    val plays: List<AudioState.Playing> get() = recorded.toList()

    /** Calls to [AudioPlayer.stop] only. A stop through a handle shows in [state]. */
    var stopCalls = 0
        private set

    /** When set, the next calls to [play] fail with it. */
    var failure: AudioFailure? = null

    override fun play(file: File, speed: AudioSpeed): AudioHandle {
        val playing = AudioState.Playing(file, speed)
        val failed = failure?.let { AudioState.Failed(file, it) }
        val handle = Handle()
        recorded += playing
        current = if (failed == null) handle else null
        mutableState.value = failed ?: playing
        return handle
    }

    override fun stop() {
        stopCalls++
        end(AudioState.Idle)
    }

    /** The current sound reaches its end. */
    fun complete() = end(AudioState.Completed(playing().file))

    /** The current sound fails while playing, for example on a damaged file. For a refused call, set [failure]. */
    fun fail(reason: AudioFailure) = end(AudioState.Failed(playing().file, reason))

    /** A call, another app or the background stops the current sound. */
    fun interrupt() {
        playing()
        end(AudioState.Idle)
    }

    private fun end(state: AudioState) {
        current = null
        mutableState.value = state
    }

    private fun playing() = checkNotNull(mutableState.value as? AudioState.Playing) { "Nothing is playing" }
}
