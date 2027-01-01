package com.vglstudio.tuthanh.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class AndroidAudioFocusTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val system = shadowOf(context.getSystemService(AudioManager::class.java))
    private val focus = AndroidAudioFocus(context)
    private var losses = 0

    @Test
    fun request_asksForTransientSpeechFocus() {
        assertNotNull(focus.request {})

        val request = system.lastAudioFocusRequest.audioFocusRequest
        assertEquals(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT, request.focusGain)
        assertEquals(AudioAttributes.USAGE_MEDIA, request.audioAttributes.usage)
        assertEquals(AudioAttributes.CONTENT_TYPE_SPEECH, request.audioAttributes.contentType)
        assertFalse(request.willPauseWhenDucked())
        assertFalse(request.acceptsDelayedFocusGain())
    }

    @Test
    fun lossAndTransientLoss_callOnLost() {
        listOf(AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT).forEach { change ->
            losses = 0
            assertNotNull(focus.request { losses++ })
            lastListener().onAudioFocusChange(change)
            assertEquals("focus change $change", 1, losses)
        }
    }

    @Test
    fun canDuck_keepsPlaying() {
        assertNotNull(focus.request { losses++ })
        val listener = lastListener()
        listener.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)
        assertEquals(0, losses)

        listener.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        listener.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS)
        assertEquals(1, losses)
    }

    @Test
    fun gain_doesNotCallOnLost() {
        assertNotNull(focus.request { losses++ })
        val listener = lastListener()
        listener.onAudioFocusChange(AudioManager.AUDIOFOCUS_GAIN)
        assertEquals(0, losses)

        listener.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS)
        assertEquals(1, losses)
    }

    @Test
    fun refused_returnsNull_andNeverCallsOnLost() {
        assertNotNull(focus.request {})
        listOf(AudioManager.AUDIOFOCUS_REQUEST_FAILED, AudioManager.AUDIOFOCUS_REQUEST_DELAYED).forEach { response ->
            system.setNextFocusRequestResponse(response)
            assertNull("response $response", focus.request { losses++ })
            lastListener().onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS)
            assertEquals("response $response", 0, losses)
        }
    }

    @Test
    fun abandon_returnsSameRequest_andForgetsListener() {
        val hold = focus.request { losses++ }
        val asked = system.lastAudioFocusRequest.audioFocusRequest
        val listener = lastListener()
        assertNotNull(hold)
        hold?.abandon()
        listener.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS)

        assertSame(asked, system.lastAbandonedAudioFocusRequest)
        assertEquals(0, losses)
    }

    @Test
    fun lateLossOfOldRequest_doesNotReachNewOne() {
        val first = focus.request { losses += 10 }
        val oldListener = lastListener()
        assertNotNull(focus.request { losses++ })
        first?.abandon()
        oldListener.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        assertEquals(0, losses)

        lastListener().onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS)
        assertEquals(1, losses)
    }

    private fun lastListener(): AudioManager.OnAudioFocusChangeListener = system.lastAudioFocusRequest.listener
}
