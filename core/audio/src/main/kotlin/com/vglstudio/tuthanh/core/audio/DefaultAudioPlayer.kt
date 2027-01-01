package com.vglstudio.tuthanh.core.audio

import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The rules of [AudioPlayer], without Android so that plain unit tests cover them. */
@Singleton
internal class DefaultAudioPlayer @Inject constructor(
    private val engine: PlaybackEngine,
    private val focus: AudioFocus,
    private val foreground: AppForeground,
    private val logger: AppLogger,
) : AudioPlayer {
    /** One call to [play]. An event of an older turn is recognised because it is no longer [current]. */
    private inner class Turn(val file: File) : AudioHandle {
        var playback: Playback? = null
        var hold: FocusHold? = null

        override fun stop() = interrupt(this, "by its screen")

        fun free() {
            playback?.release()
            hold?.abandon()
        }
    }

    private var current: Turn? = null
    private val mutableState = MutableStateFlow<AudioState>(AudioState.Idle)
    override val state: StateFlow<AudioState> = mutableState.asStateFlow()

    init {
        foreground.setOnBackground { current?.let { interrupt(it, "app in background") } }
    }

    // The state is always written last: a collector may call play() or stop() right away.
    override fun play(file: File, speed: AudioSpeed): AudioHandle {
        val turn = Turn(file)
        val previous = current
        current = null
        previous?.playback?.release()
        if (!foreground.isForeground) {
            previous?.hold?.abandon()
            logger.info(TAG, "Not played: app in background")
            mutableState.value = AudioState.Idle
            return turn
        }
        val hold = focus.request { interrupt(turn, "audio focus lost") }
        // Only after the new request, so that the music of another app does not come back between two sounds.
        previous?.hold?.abandon()
        if (hold == null) {
            logger.warn(TAG, "Not played: audio focus refused")
            mutableState.value = AudioState.Failed(file, AudioFailure.AUDIO_BUSY)
            return turn
        }
        turn.hold = hold
        current = turn
        try {
            turn.playback = engine.start(file, speed) { end -> onEnd(turn, end) }
        } catch (error: IOException) {
            current = null
            turn.free()
            // Only the type: the message of the error holds the path, and the file name tells the word being learnt.
            logger.warn(TAG, "Could not open the file: ${(error.cause ?: error).javaClass.simpleName}")
            mutableState.value = AudioState.Failed(file, AudioFailure.UNPLAYABLE_FILE)
            return turn
        }
        logger.info(TAG, "Playing, speed $speed")
        mutableState.value = AudioState.Playing(file, speed)
        return turn
    }

    override fun stop() {
        val turn = current
        if (turn == null) mutableState.value = AudioState.Idle else interrupt(turn, "asked")
    }

    private fun interrupt(turn: Turn, reason: String) {
        if (current !== turn) return
        current = null
        turn.free()
        logger.info(TAG, "Stopped: $reason")
        mutableState.value = AudioState.Idle
    }

    private fun onEnd(turn: Turn, end: PlaybackEnd) {
        if (current !== turn) return
        current = null
        turn.free()
        mutableState.value = when (end) {
            PlaybackEnd.Completed -> {
                logger.info(TAG, "Completed")
                AudioState.Completed(turn.file)
            }

            is PlaybackEnd.Failed -> {
                logger.warn(TAG, "Playback failed: ${end.detail}")
                AudioState.Failed(turn.file, AudioFailure.UNPLAYABLE_FILE)
            }
        }
    }

    private companion object {
        const val TAG = "Audio"
    }
}
