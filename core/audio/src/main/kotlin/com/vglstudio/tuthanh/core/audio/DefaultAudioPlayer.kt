package com.vglstudio.tuthanh.core.audio

import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.File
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
    private val mutableState = MutableStateFlow<AudioState>(AudioState.Idle)
    override val state: StateFlow<AudioState> = mutableState.asStateFlow()

    override fun play(file: File, speed: AudioSpeed): AudioHandle = AudioHandle {}

    override fun stop() {}
}
