package com.vglstudio.tuthanh.core.audio.di

import com.vglstudio.tuthanh.core.audio.AndroidAppForeground
import com.vglstudio.tuthanh.core.audio.AndroidAudioFocus
import com.vglstudio.tuthanh.core.audio.AppForeground
import com.vglstudio.tuthanh.core.audio.AudioFocus
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.audio.DefaultAudioPlayer
import com.vglstudio.tuthanh.core.audio.MediaPlayerEngine
import com.vglstudio.tuthanh.core.audio.PlaybackEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Only the player is a singleton: the other three serve it alone. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AudioModule {
    @Binds
    abstract fun audioPlayer(player: DefaultAudioPlayer): AudioPlayer

    @Binds
    abstract fun playbackEngine(engine: MediaPlayerEngine): PlaybackEngine

    @Binds
    abstract fun audioFocus(focus: AndroidAudioFocus): AudioFocus

    @Binds
    abstract fun appForeground(foreground: AndroidAppForeground): AppForeground
}
