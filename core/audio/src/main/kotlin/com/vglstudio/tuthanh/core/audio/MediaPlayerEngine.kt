package com.vglstudio.tuthanh.core.audio

import android.media.MediaPlayer
import android.media.PlaybackParams
import java.io.File
import java.io.IOException
import javax.inject.Inject

internal class MediaPlayerEngine(private val newPlayer: () -> MediaPlayer) : PlaybackEngine {
    @Inject
    constructor() : this({ MediaPlayer() })

    override fun start(file: File, speed: AudioSpeed, onEnd: (PlaybackEnd) -> Unit): Playback {
        var playback: MediaPlayerPlayback? = null
        try {
            playback = MediaPlayerPlayback(newPlayer(), speed, onEnd)
            playback.prepare(file)
            return playback
        } catch (error: IOException) {
            playback?.release()
            throw error
        } catch (error: RuntimeException) {
            // Creating a player, setDataSource and prepareAsync also fail with unchecked exceptions.
            playback?.release()
            throw IOException("MediaPlayer refused the file", error)
        }
    }
}

private class MediaPlayerPlayback(
    private val player: MediaPlayer,
    private val speed: AudioSpeed,
    private val onEnd: (PlaybackEnd) -> Unit,
) : Playback {
    private var released = false

    fun prepare(file: File) {
        player.setAudioAttributes(SPEECH_ATTRIBUTES)
        player.setOnPreparedListener { if (!released) begin() }
        player.setOnCompletionListener { if (!released) onEnd(PlaybackEnd.Completed) }
        player.setOnErrorListener { _, what, extra ->
            if (!released) onEnd(PlaybackEnd.Failed("what=$what extra=$extra"))
            // Handled: otherwise MediaPlayer also reports a completion.
            true
        }
        player.setDataSource(file.path)
        player.prepareAsync()
    }

    private fun begin() {
        try {
            if (speed != AudioSpeed.NORMAL) {
                // Only once prepared: setPlaybackParams starts a prepared player. An explicit pitch keeps the voice.
                player.playbackParams = PlaybackParams().setSpeed(speed.rate).setPitch(1f)
            }
            player.start()
        } catch (error: RuntimeException) {
            onEnd(PlaybackEnd.Failed(error.javaClass.simpleName))
        }
    }

    override fun release() {
        if (released) return
        released = true
        player.release()
    }
}
