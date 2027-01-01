package com.vglstudio.tuthanh.core.audio

import java.io.File
import java.io.IOException

/** Records every start. [end] works on a released playback too, to replay an event that arrives late. */
internal class FakePlaybackEngine(private val events: MutableList<String> = mutableListOf()) : PlaybackEngine {
    class Start(val file: File, val speed: AudioSpeed, val onEnd: (PlaybackEnd) -> Unit) {
        var released = false
    }

    val starts = mutableListOf<Start>()
    var error: IOException? = null

    override fun start(file: File, speed: AudioSpeed, onEnd: (PlaybackEnd) -> Unit): Playback {
        error?.let { throw it }
        val start = Start(file, speed, onEnd)
        starts += start
        events += "start ${file.nameWithoutExtension}"
        return Playback {
            start.released = true
            events += "release ${file.nameWithoutExtension}"
        }
    }

    fun end(index: Int, end: PlaybackEnd) = starts[index].onEnd(end)
}

/** Numbers the requests from 0. [lose] works on an abandoned request too, to replay a loss that arrives late. */
internal class FakeAudioFocus(private val events: MutableList<String> = mutableListOf()) : AudioFocus {
    private val listeners = mutableListOf<() -> Unit>()
    private val held = mutableSetOf<Int>()
    var granted = true

    val isHeld: Boolean get() = held.isNotEmpty()

    override fun request(onLost: () -> Unit): FocusHold? {
        val index = listeners.size
        listeners += onLost
        events += "focus $index"
        if (!granted) return null
        held += index
        return FocusHold {
            held -= index
            events += "abandon $index"
        }
    }

    fun lose(index: Int = listeners.lastIndex) = listeners[index]()
}

internal class FakeAppForeground : AppForeground {
    private var onBackground: () -> Unit = {}

    override var isForeground = true
        private set

    override fun setOnBackground(listener: () -> Unit) {
        onBackground = listener
    }

    fun goToBackground() {
        isForeground = false
        onBackground()
    }

    fun comeBack() {
        isForeground = true
    }
}
