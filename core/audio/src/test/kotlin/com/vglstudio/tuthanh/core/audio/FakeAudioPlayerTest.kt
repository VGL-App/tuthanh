package com.vglstudio.tuthanh.core.audio

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FakeAudioPlayerTest {
    private val player = FakeAudioPlayer()
    private val a = File("/x/a.mp3")
    private val b = File("/x/b.mp3")
    private val playingA = AudioState.Playing(a, AudioSpeed.NORMAL)
    private val playingB = AudioState.Playing(b, AudioSpeed.SLOW)

    @Test
    fun play_recordsCallsAndReportsPlaying() {
        player.play(a)
        player.play(b, AudioSpeed.SLOW)

        assertEquals(listOf(playingA, playingB), player.plays)
        assertEquals(playingB, player.state.value)
    }

    @Test
    fun failure_failsPlay() {
        player.failure = AudioFailure.AUDIO_BUSY
        val handle = player.play(a)
        handle.stop()

        assertEquals(AudioState.Failed(a, AudioFailure.AUDIO_BUSY), player.state.value)
        assertEquals(listOf(playingA), player.plays)
    }

    @Test
    fun completeAndInterrupt_changeState() {
        player.play(a)
        player.complete()
        assertEquals(AudioState.Completed(a), player.state.value)

        player.play(a)
        assertEquals(playingA, player.state.value)
        player.interrupt()
        assertEquals(AudioState.Idle, player.state.value)
    }

    @Test
    fun fail_failsTheSoundBeingPlayed() {
        val handle = player.play(a)
        assertEquals(playingA, player.state.value)
        player.fail(AudioFailure.UNPLAYABLE_FILE)
        handle.stop()
        assertEquals(AudioState.Failed(a, AudioFailure.UNPLAYABLE_FILE), player.state.value)

        player.play(b, AudioSpeed.SLOW)
        assertEquals(playingB, player.state.value)
    }

    @Test
    fun completeWithoutSound_throws() {
        assertThrows(IllegalStateException::class.java) { player.complete() }
        assertThrows(IllegalStateException::class.java) { player.interrupt() }
        assertThrows(IllegalStateException::class.java) { player.fail(AudioFailure.UNPLAYABLE_FILE) }
    }

    @Test
    fun handle_stopsItsOwnSoundOnly() {
        val first = player.play(a)
        val second = player.play(b, AudioSpeed.SLOW)
        first.stop()
        assertEquals(playingB, player.state.value)

        second.stop()
        assertEquals(AudioState.Idle, player.state.value)
        assertEquals(0, player.stopCalls)
    }

    @Test
    fun stop_isCounted() {
        player.play(a)
        assertEquals(playingA, player.state.value)
        player.stop()

        assertEquals(AudioState.Idle, player.state.value)
        assertEquals(1, player.stopCalls)
    }
}
