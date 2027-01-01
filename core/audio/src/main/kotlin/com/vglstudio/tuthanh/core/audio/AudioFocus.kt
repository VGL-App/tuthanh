package com.vglstudio.tuthanh.core.audio

import android.content.Context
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

internal class AndroidAudioFocus @Inject constructor(@ApplicationContext context: Context) : AudioFocus {
    override fun request(onLost: () -> Unit): FocusHold? = null
}
