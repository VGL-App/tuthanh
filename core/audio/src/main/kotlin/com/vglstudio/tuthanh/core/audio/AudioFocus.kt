package com.vglstudio.tuthanh.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal interface AudioFocus {
    /**
     * Asks for the focus for one sound; null when refused. [onLost] runs on the main thread when another app takes
     * the focus: at most once, and never after [FocusHold.abandon] or a refusal. An app that only asks the others to
     * lower their volume is not a loss.
     */
    fun request(onLost: () -> Unit): FocusHold?
}

/** The focus granted to one sound. */
internal fun interface FocusHold {
    fun abandon()
}

/** Shared by the player and the focus request. The system lowers the volume of speech only for a screen reader. */
internal val SPEECH_ATTRIBUTES: AudioAttributes by lazy {
    AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
}

internal class AndroidAudioFocus @Inject constructor(@ApplicationContext context: Context) : AudioFocus {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun request(onLost: () -> Unit): FocusHold? {
        val hold = Hold(onLost)
        return if (hold.ask()) hold else null
    }

    /** One request and one listener per sound, so that a late loss of an older sound cannot reach the new one. */
    private inner class Hold(private var onLost: (() -> Unit)?) :
        FocusHold,
        AudioManager.OnAudioFocusChangeListener {
        private val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(SPEECH_ATTRIBUTES)
            .setOnAudioFocusChangeListener(this, mainHandler)
            .build()

        fun ask(): Boolean {
            val granted = audioManager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            if (!granted) abandon()
            return granted
        }

        override fun onAudioFocusChange(focusChange: Int) {
            val lost = focusChange == AudioManager.AUDIOFOCUS_LOSS ||
                focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
            if (!lost) return
            val callback = onLost
            onLost = null
            callback?.invoke()
        }

        override fun abandon() {
            onLost = null
            audioManager.abandonAudioFocusRequest(request)
        }
    }
}
