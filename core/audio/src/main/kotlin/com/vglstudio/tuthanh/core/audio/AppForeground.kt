package com.vglstudio.tuthanh.core.audio

import android.app.Application
import javax.inject.Inject

internal interface AppForeground {
    val isForeground: Boolean

    /** One listener, called on the main thread each time the last visible activity goes away. */
    fun setOnBackground(listener: () -> Unit)
}

internal class AndroidAppForeground @Inject constructor(application: Application) : AppForeground {
    override val isForeground = true

    override fun setOnBackground(listener: () -> Unit) {}
}
