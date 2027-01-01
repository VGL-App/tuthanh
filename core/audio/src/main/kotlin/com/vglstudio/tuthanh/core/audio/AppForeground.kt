package com.vglstudio.tuthanh.core.audio

import android.app.Activity
import android.app.Application
import android.os.Bundle
import javax.inject.Inject

internal interface AppForeground {
    val isForeground: Boolean

    /** One listener, called on the main thread each time the last visible activity goes away. */
    fun setOnBackground(listener: () -> Unit)
}

/**
 * Follows the visible activities, for the whole life of the app. It must be created while an activity is visible:
 * that activity started before the registration, so the app is taken to be in foreground at first.
 */
internal class AndroidAppForeground @Inject constructor(application: Application) :
    AppForeground,
    Application.ActivityLifecycleCallbacks {
    private val visible = mutableSetOf<Activity>()
    private var onBackground: () -> Unit = {}

    override var isForeground = true
        private set

    init {
        application.registerActivityLifecycleCallbacks(this)
    }

    override fun setOnBackground(listener: () -> Unit) {
        onBackground = listener
    }

    override fun onActivityStarted(activity: Activity) = show(activity)

    // An activity visible before the registration is only seen here, when one that covered it closes.
    override fun onActivityResumed(activity: Activity) = show(activity)

    override fun onActivityStopped(activity: Activity) {
        visible -= activity
        if (visible.isNotEmpty() || activity.isChangingConfigurations) return
        isForeground = false
        onBackground()
    }

    private fun show(activity: Activity) {
        visible += activity
        isForeground = true
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

    override fun onActivityPaused(activity: Activity) {}

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {}
}
