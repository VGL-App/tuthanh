package com.vglstudio.tuthanh.core.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Looper
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource

/** The sound lasts 1000 ms and takes 50 ms to prepare. */
@RunWith(AndroidJUnit4::class)
class MediaPlayerEngineTest {
    private val calls = mutableListOf<String>()
    private val ends = mutableListOf<PlaybackEnd>()
    private val players = mutableListOf<MediaPlayer>()
    private var paramsError: RuntimeException? = null
    private val file = File("/x/w_nihao.mp3")
    private val engine = MediaPlayerEngine { RecordingMediaPlayer().also { players += it } }

    /** ShadowMediaPlayer has no setPlaybackParams, so the calls are recorded here. */
    private inner class RecordingMediaPlayer : MediaPlayer() {
        override fun setPlaybackParams(params: PlaybackParams) {
            paramsError?.let { throw it }
            // getPitch throws when the pitch was never set.
            calls += "params ${params.speed} ${params.pitch}"
        }

        override fun start() {
            calls += "start"
            super.start()
        }
    }

    @Before
    fun setUp() {
        ShadowMediaPlayer.addMediaInfo(source(file), ShadowMediaPlayer.MediaInfo(1000, 50))
    }

    @Test
    fun slow_setsSpeedAndKeepsPitch_beforeStart() {
        start(AudioSpeed.SLOW)
        idleFor(40)
        assertEquals(emptyList<String>(), calls)

        idleFor(10)
        assertEquals(listOf("params 0.7 1.0", "start"), calls)
    }

    @Test
    fun normal_startsWithoutPlaybackParams() {
        start()
        idleFor(50)

        assertEquals(listOf("start"), calls)
    }

    @Test
    fun completion_isReportedOnceAfterDuration() {
        start()
        idleFor(40)
        assertEquals(emptyList<String>(), calls)

        idleFor(910)
        assertEquals(listOf("start"), calls)
        assertEquals(emptyList<PlaybackEnd>(), ends)

        idleFor(1000)
        assertEquals(listOf(PlaybackEnd.Completed), ends)
    }

    @Test
    fun releasedBeforePrepared_neverStarts() {
        val playback = start()
        val player = players.single()
        val preparedListener = shadowOf(player).onPreparedListener
        playback.release()
        preparedListener.onPrepared(player)
        idleFor(2000)

        assertEquals(emptyList<String>(), calls)
        assertEquals(emptyList<PlaybackEnd>(), ends)

        start()
        idleFor(50)
        assertEquals(listOf("start"), calls)
    }

    @Test
    fun error_reportsFailureOnce() {
        start()
        idleFor(50)
        shadowOf(players.single()).invokeErrorListener(1, -1007)
        idleFor(2000)

        assertEquals(listOf(PlaybackEnd.Failed("what=1 extra=-1007")), ends)
    }

    @Test
    fun paramsRefused_reportsFailure() {
        paramsError = IllegalStateException("refused")
        start(AudioSpeed.SLOW)
        idleFor(50)

        assertEquals(listOf(PlaybackEnd.Failed("IllegalStateException")), ends)
        assertEquals(emptyList<String>(), calls)
    }

    @Test
    fun unknownFile_throwsIOExceptionAndReleases() {
        val error = assertThrows(IOException::class.java) { start(file = File("/x/unknown.mp3")) }

        assertTrue(error.cause is IllegalArgumentException)
        assertEquals(ShadowMediaPlayer.State.END, shadowOf(players.single()).state)
    }

    @Test
    fun missingFile_throwsIOExceptionAndReleases() {
        val missing = File("/x/missing.mp3")
        ShadowMediaPlayer.addException(source(missing), FileNotFoundException("/x/missing.mp3: open failed"))

        val error = assertThrows(IOException::class.java) { start(file = missing) }

        assertTrue(error is FileNotFoundException)
        assertEquals(ShadowMediaPlayer.State.END, shadowOf(players.single()).state)
    }

    @Test
    fun playerCannotBeCreated_throwsIOException() {
        val broken = MediaPlayerEngine { throw IllegalStateException("no decoder") }

        val error = assertThrows(IOException::class.java) { broken.start(file, AudioSpeed.NORMAL) { ends += it } }

        assertTrue(error.cause is IllegalStateException)
    }

    @Test
    fun player_usesSpeechAttributes() {
        start()

        val attributes = shadowOf(players.single()).audioAttributes
        assertEquals(AudioAttributes.USAGE_MEDIA, attributes.usage)
        assertEquals(AudioAttributes.CONTENT_TYPE_SPEECH, attributes.contentType)
    }

    private fun start(speed: AudioSpeed = AudioSpeed.NORMAL, file: File = this.file): Playback =
        engine.start(file, speed) { ends += it }

    private fun source(file: File): DataSource = DataSource.toDataSource(file.path)

    private fun idleFor(millis: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis))
}
