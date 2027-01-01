package com.vglstudio.tuthanh.core.audio

import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAudioPlayerTest {
    private val events = mutableListOf<String>()
    private val engine = FakePlaybackEngine(events)
    private val focus = FakeAudioFocus(events)
    private val foreground = FakeAppForeground()
    private val logger = RecordingAppLogger()
    private val player = DefaultAudioPlayer(engine, focus, foreground, logger)

    private val a = File("/x/a.mp3")
    private val b = File("/x/b.mp3")

    @Test
    fun play_startsFileAndReportsPlaying() {
        assertEquals(AudioState.Idle, player.state.value)

        player.play(a)

        assertEquals(AudioState.Playing(a, AudioSpeed.NORMAL), player.state.value)
        assertEquals(listOf(a), engine.starts.map { it.file })
        assertTrue(focus.isHeld)
    }

    @Test
    fun completion_reportsCompletedAndFreesEverything() {
        player.play(a)
        engine.end(0, PlaybackEnd.Completed)

        assertEquals(AudioState.Completed(a), player.state.value)
        assertTrue(engine.starts[0].released)
        assertFalse(focus.isHeld)
    }

    @Test
    fun playSlow_passesSlowSpeedToEngine() {
        player.play(a, AudioSpeed.SLOW)

        assertEquals(listOf(AudioSpeed.SLOW), engine.starts.map { it.speed })
        assertEquals(AudioState.Playing(a, AudioSpeed.SLOW), player.state.value)
        assertEquals(0.7f, AudioSpeed.SLOW.rate, 0f)
    }

    @Test
    fun playAnother_releasesOldBeforeStartingNew() {
        player.play(a)
        player.play(b)

        assertEquals(listOf("focus 0", "start a", "release a", "focus 1", "abandon 0", "start b"), events)
        assertTrue(focus.isHeld)
    }

    @Test
    fun playSameFileAgain_startsFromBeginning() {
        player.play(a)
        player.play(a)

        assertEquals(listOf(a, a), engine.starts.map { it.file })
        assertEquals(listOf(true, false), engine.starts.map { it.released })
    }

    @Test
    fun lateEndOfOldSound_isIgnored() {
        player.play(a)
        player.play(b)
        engine.end(0, PlaybackEnd.Completed)
        engine.end(0, PlaybackEnd.Failed("late"))

        assertEquals(AudioState.Playing(b, AudioSpeed.NORMAL), player.state.value)
        assertFalse(engine.starts[1].released)

        engine.end(1, PlaybackEnd.Completed)
        assertEquals(AudioState.Completed(b), player.state.value)
    }

    @Test
    fun lateFocusLossOfOldSound_isIgnored() {
        player.play(a)
        player.play(b)
        focus.lose(0)

        assertEquals(AudioState.Playing(b, AudioSpeed.NORMAL), player.state.value)
        assertFalse(engine.starts[1].released)

        focus.lose(1)
        assertEquals(AudioState.Idle, player.state.value)
    }

    @Test
    fun handleOfOldSound_doesNotStopNewOne() {
        val first = player.play(a)
        val second = player.play(b)
        first.stop()

        assertEquals(AudioState.Playing(b, AudioSpeed.NORMAL), player.state.value)
        assertFalse(engine.starts[1].released)
        assertTrue(focus.isHeld)

        second.stop()
        assertEquals(AudioState.Idle, player.state.value)
        assertTrue(engine.starts[1].released)
        assertFalse(focus.isHeld)
    }

    @Test
    fun handleOfEndedSound_keepsCompleted() {
        val handle = player.play(a)
        engine.end(0, PlaybackEnd.Completed)
        handle.stop()

        assertEquals(AudioState.Completed(a), player.state.value)
    }

    @Test
    fun handleOfUnplayedSound_isHarmless() {
        focus.granted = false
        val refused = player.play(a)
        refused.stop()
        assertEquals(AudioState.Failed(a, AudioFailure.AUDIO_BUSY), player.state.value)

        focus.granted = true
        engine.error = IOException()
        val failed = player.play(a)
        failed.stop()
        assertEquals(AudioState.Failed(a, AudioFailure.UNPLAYABLE_FILE), player.state.value)

        engine.error = null
        foreground.goToBackground()
        val inBackground = player.play(a)
        foreground.comeBack()
        player.play(b)
        listOf(refused, failed, inBackground).forEach { it.stop() }
        assertEquals(AudioState.Playing(b, AudioSpeed.NORMAL), player.state.value)
    }

    @Test
    fun focusLost_stops() {
        player.play(a)
        focus.lose()

        assertTrue(engine.starts[0].released)
        assertEquals(AudioState.Idle, player.state.value)
        assertFalse(focus.isHeld)
    }

    @Test
    fun appToBackground_stops() {
        player.play(a)
        foreground.goToBackground()

        assertTrue(engine.starts[0].released)
        assertEquals(AudioState.Idle, player.state.value)
        assertFalse(focus.isHeld)
    }

    @Test
    fun afterInterruption_nothingResumes() {
        player.play(a)
        focus.lose()
        foreground.goToBackground()
        foreground.comeBack()

        assertEquals(1, engine.starts.size)
        assertEquals(AudioState.Idle, player.state.value)

        player.play(a)
        assertEquals(2, engine.starts.size)
    }

    @Test
    fun playInBackground_isRefused() {
        foreground.goToBackground()
        player.play(a)

        assertEquals(0, engine.starts.size)
        assertEquals(AudioState.Idle, player.state.value)
        assertFalse(focus.isHeld)

        foreground.comeBack()
        player.play(a)
        assertEquals(AudioState.Playing(a, AudioSpeed.NORMAL), player.state.value)
    }

    @Test
    fun focusRefused_failsAsBusy() {
        focus.granted = false
        player.play(a)

        assertEquals(AudioState.Failed(a, AudioFailure.AUDIO_BUSY), player.state.value)
        assertEquals(0, engine.starts.size)

        focus.granted = true
        player.play(a)
        assertEquals(AudioState.Playing(a, AudioSpeed.NORMAL), player.state.value)
    }

    @Test
    fun engineThrows_failsAndNextFilePlays() {
        engine.error = IOException()
        player.play(a)

        assertEquals(AudioState.Failed(a, AudioFailure.UNPLAYABLE_FILE), player.state.value)
        assertFalse(focus.isHeld)

        engine.error = null
        player.play(b)
        assertEquals(AudioState.Playing(b, AudioSpeed.NORMAL), player.state.value)
    }

    @Test
    fun replacementRefused_freesOldSound() {
        player.play(a)
        assertTrue(focus.isHeld)
        focus.granted = false
        player.play(b)

        assertTrue(engine.starts[0].released)
        assertFalse(focus.isHeld)
        assertEquals(AudioState.Failed(b, AudioFailure.AUDIO_BUSY), player.state.value)
    }

    @Test
    fun replacementCannotOpen_freesOldSound() {
        player.play(a)
        assertTrue(focus.isHeld)
        engine.error = IOException()
        player.play(b)

        assertTrue(engine.starts[0].released)
        assertFalse(focus.isHeld)
        assertEquals(AudioState.Failed(b, AudioFailure.UNPLAYABLE_FILE), player.state.value)
    }

    @Test
    fun engineReportsFailure_failsAndFrees() {
        player.play(a)
        engine.end(0, PlaybackEnd.Failed("what=1 extra=-1007"))

        assertEquals(AudioState.Failed(a, AudioFailure.UNPLAYABLE_FILE), player.state.value)
        assertTrue(engine.starts[0].released)
        assertFalse(focus.isHeld)
    }

    @Test
    fun stop_freesAndReturnsToIdle() {
        player.play(a)
        player.stop()

        assertTrue(engine.starts[0].released)
        assertEquals(AudioState.Idle, player.state.value)
        assertFalse(focus.isHeld)
    }

    @Test
    fun stopAfterCompletion_returnsToIdle() {
        player.play(a)
        engine.end(0, PlaybackEnd.Completed)
        assertEquals(AudioState.Completed(a), player.state.value)

        player.stop()
        assertEquals(AudioState.Idle, player.state.value)
    }

    @Test
    fun backgroundAfterCompletion_keepsCompleted() {
        player.play(a)
        engine.end(0, PlaybackEnd.Completed)
        foreground.goToBackground()

        assertEquals(AudioState.Completed(a), player.state.value)
    }

    @Test
    fun collectorPlaysNext_whenCompleted() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            player.state.collect { if (it == AudioState.Completed(a)) player.play(b) }
        }
        player.play(a)
        engine.end(0, PlaybackEnd.Completed)

        assertEquals(AudioState.Playing(b, AudioSpeed.NORMAL), player.state.value)
        assertFalse(engine.starts[1].released)
        assertTrue(focus.isHeld)
    }

    @Test
    fun collectorStops_whenPlaying() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            player.state.collect { if (it is AudioState.Playing) player.stop() }
        }
        player.play(a)

        assertTrue(engine.starts[0].released)
        assertEquals(AudioState.Idle, player.state.value)
        assertFalse(focus.isHeld)
    }

    @Test
    fun openFailure_logsOnlyTheErrorType() {
        engine.error = FileNotFoundException("/x/w_nihao.mp3: open failed")
        player.play(a)
        engine.error = IOException("/x/w_nihao.mp3", IllegalArgumentException("/x/w_nihao.mp3"))
        player.play(a)

        val warnings = logger.entries.filter { it.level == LogLevel.WARN }
        assertEquals(
            listOf(
                "Could not open the file: FileNotFoundException",
                "Could not open the file: IllegalArgumentException",
            ),
            warnings.map { it.message },
        )
        warnings.forEach { assertNull(it.error) }
    }

    @Test
    fun logs_haveNoFileName() {
        val word = File("/x/w_nihao.mp3")
        player.play(word)
        engine.end(0, PlaybackEnd.Completed)
        player.play(word)
        engine.end(1, PlaybackEnd.Failed("what=1 extra=-1007"))
        player.play(word)
        focus.lose()
        player.play(word).stop()
        focus.granted = false
        player.play(word)
        focus.granted = true
        engine.error = FileNotFoundException("/x/w_nihao.mp3: open failed")
        player.play(word)

        val entries = logger.entries
        assertEquals(setOf(LogLevel.INFO, LogLevel.WARN), entries.map { it.level }.toSet())
        assertEquals(setOf("Audio"), entries.map { it.tag }.toSet())
        entries.forEach {
            assertFalse(it.message, it.message.contains("nihao"))
            assertNull(it.error)
        }
    }
}
