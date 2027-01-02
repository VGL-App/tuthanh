package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.exercise.question.QuestionAudio
import com.vglstudio.tuthanh.core.exercise.question.Sound
import com.vglstudio.tuthanh.core.exercise.question.rememberQuestionAudio
import com.vglstudio.tuthanh.core.exercise.run.FileState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

/** The sound of a question can only be started from a screen, so these tests draw one without looks. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class LessonSilenceTest {
    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var audio: QuestionAudio

    /** Draws whatever question [host] is at. */
    private fun show(host: LessonHost) = composeRule.setContent {
        val state by host.viewModel.uiState.collectAsState()
        (state as? LessonUiState.Learning)?.let {
            audio = rememberQuestionAudio(it.sounds, it.question.exercise, it.files)
        }
    }

    /** At question e2, its sound playing. */
    private fun playingHost(passCard: Boolean): LessonHost {
        lateinit var host: LessonHost
        composeRule.runOnUiThread {
            host = LessonHost(folder.root)
            host.server.give(lessonOf(card("e1"), choose("e2")))
        }
        composeRule.waitForIdle()
        composeRule.runOnUiThread { if (passCard) host.next() }
        show(host)
        composeRule.runOnIdle { audio.onTap(Sound(SHU)) }
        assertTrue("${host.player.state.value}", host.player.state.value is AudioState.Playing)
        return host
    }

    @Test
    fun askingToExit_letsTheSoundGoOn_confirmingStopsIt() {
        val host = playingHost(passCard = true)
        composeRule.runOnUiThread { host.viewModel.onExitClick() }
        assertTrue(host.player.state.value is AudioState.Playing)

        composeRule.runOnUiThread {
            host.viewModel.onExitConfirmed()
            assertEquals("before the route can leave", AudioState.Idle, host.player.state.value)
        }
        assertEquals("the player may already play for the next screen", 0, host.player.stopCalls)
    }

    @Test
    fun exitWithoutAsking_stopsTheSound_andNoneStartsLater() {
        val host = playingHost(passCard = false)
        composeRule.runOnUiThread {
            host.viewModel.onExitClick()
            assertEquals(AudioState.Idle, host.player.state.value)
            audio.onTap(Sound(SHU))
            assertEquals(1, host.player.plays.size)
        }
    }

    /** Coroutines that were cancelled clean up when they run next. The sound must not wait for that. */
    @Test
    fun exit_stopsTheSound_beforeAnyCoroutineRuns() {
        val main = StandardTestDispatcher()
        Dispatchers.setMain(main)
        try {
            lateinit var host: LessonHost
            composeRule.runOnUiThread {
                host = LessonHost(folder.root)
                main.scheduler.runCurrent()
                host.server.give(lessonOf(card("e1"), choose("e2")))
                main.scheduler.runCurrent()
            }
            show(host)
            composeRule.runOnIdle {
                audio.onTap(Sound(SHU))
                assertTrue("${host.player.state.value}", host.player.state.value is AudioState.Playing)
                host.viewModel.onExitClick()
                assertEquals(AudioState.Idle, host.player.state.value)
                main.scheduler.runCurrent()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    /** What the first go remembers about files and sounds must not reach the second. */
    @Test
    fun learnAgain_startsWithNewFilesAndSounds() {
        lateinit var host: LessonHost
        composeRule.runOnUiThread {
            host = LessonHost(folder.root)
            host.bundled.fail(DONGXI, AssetFailureReason.NOT_FOUND)
            host.server.give(lessonOf(choose("e1", sound = SHU), choose("e2", sound = DONGXI)))
        }
        show(host)
        val firstSounds = composeRule.runOnIdle {
            assertEquals("e1 plays by itself", 1, host.player.plays.size)
            host.answerAndNext("a")
            host.learning.sounds
        }
        fun canSkip() = host.learning.files.canSkip(host.learning.question.exercise)
        composeRule.runOnIdle {
            assertEquals("e2", host.askedId)
            assertFalse(canSkip())
            audio.onTap(Sound(DONGXI))
        }
        composeRule.runOnIdle {
            assertTrue("retried once", canSkip())
            host.skip()
            host.viewModel.onLearnAgain()
        }
        composeRule.runOnIdle {
            assertEquals("e1", host.askedId)
            assertNotSame(firstSounds, host.learning.sounds)
            assertEquals("e1 plays by itself again", 2, host.player.plays.size)
            host.answerAndNext("a")
        }
        composeRule.runOnIdle {
            assertEquals("the missing question is asked again", "e2", host.askedId)
            assertFalse("nobody retried in this go", canSkip())
            assertTrue("its file was asked for again", host.learning.files.of(DONGXI) is FileState.Missing)
        }
    }
}
