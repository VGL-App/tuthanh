package com.vglstudio.tuthanh.core.audio

import android.media.MediaPlayer
import java.io.File
import javax.inject.Inject

internal class MediaPlayerEngine(private val newPlayer: () -> MediaPlayer) : PlaybackEngine {
    @Inject
    constructor() : this({ MediaPlayer() })

    override fun start(file: File, speed: AudioSpeed, onEnd: (PlaybackEnd) -> Unit): Playback = Playback {}
}
