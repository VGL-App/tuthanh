package com.vglstudio.tuthanh.core.audio

import android.app.Activity
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.android.controller.ActivityController

@RunWith(AndroidJUnit4::class)
class AndroidAppForegroundTest {
    private var backgrounds = 0

    @Test
    fun lastActivityStopped_isBackground() {
        val foreground = follow()
        val first = show()
        val second = show()
        first.pause().stop()
        assertEquals(0, backgrounds)
        assertTrue(foreground.isForeground)

        second.pause().stop()
        assertEquals(1, backgrounds)
        assertFalse(foreground.isForeground)
    }

    @Test
    fun activityShownBeforeRegistration_isFollowed() {
        val activity = show()
        val foreground = follow()
        assertTrue(foreground.isForeground)

        activity.pause().stop()
        assertEquals(1, backgrounds)
        assertFalse(foreground.isForeground)
    }

    @Test
    fun recreate_isNotBackground() {
        val activity = show()
        val foreground = follow()
        activity.recreate()
        assertEquals(0, backgrounds)
        assertTrue(foreground.isForeground)

        activity.pause().stop()
        assertEquals(1, backgrounds)
    }

    @Test
    fun secondActivityClosed_isNotBackground() {
        val root = show()
        val foreground = follow()
        root.pause()
        val second = show()
        second.pause()
        root.resume()
        second.stop()
        assertEquals(0, backgrounds)
        assertTrue(foreground.isForeground)

        root.pause().stop()
        assertEquals(1, backgrounds)
    }

    @Test
    fun comesBack_isForegroundAgain() {
        val foreground = follow()
        show().pause().stop()
        assertFalse(foreground.isForeground)

        val next = show()
        assertTrue(foreground.isForeground)

        next.pause().stop()
        assertEquals(2, backgrounds)
    }

    private fun follow() = AndroidAppForeground(ApplicationProvider.getApplicationContext<Application>())
        .apply { setOnBackground { backgrounds++ } }

    private fun show(): ActivityController<Activity> = Robolectric.buildActivity(Activity::class.java).setup()
}
