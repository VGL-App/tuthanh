package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.audio.AudioFailure
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.listen
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** When a question makes a sound, and when it must not (spec lesson, KB-2). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class QuestionSoundTest : SoundTestBase() {
    private fun turn() {
        RuntimeEnvironment.setQualifiers("+w891dp-h411dp-land")
        scenario.recreate()
        show()
    }

    /** In the order of the real player: it knows first that the app is visible again. */
    private fun leave() {
        scenario.moveToState(Lifecycle.State.CREATED)
        lesson.player.inForeground = false
    }

    private fun comeBack() {
        lesson.player.inForeground = true
        scenario.moveToState(Lifecycle.State.RESUMED)
        composeRule.waitForIdle()
    }

    @Test
    fun listeningQuestion_playsOnceByItself() {
        open(listen("q1"))
        assertEquals(emptyList<AudioState>(), lesson.plays)

        arrive("q1")
        assertEquals(listOf(normal("q1")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe"))
        assertNull("the slow button is another sound", spokenState("Nghe chậm"))

        lesson.player.fake.complete()
        composeRule.waitForIdle()
        assertNull(spokenState("Nghe"))
        assertEquals(listOf(normal("q1")), lesson.plays)
    }

    @Test
    fun questionWithItsTextInView_onlyPlaysOnATap() {
        open(meaningOfThing("q1"))
        arrive("dongxi")
        assertEquals(emptyList<AudioState>(), lesson.plays)

        tap("Nghe")
        assertEquals(listOf(normal("dongxi")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe"))

        tap("Nghe")
        assertEquals("a second tap stops it", AudioState.Idle, lesson.playing)
        assertEquals(1, lesson.plays.size)
    }

    @Test
    fun slowButton_playsTheSameFileSlowly() {
        open(listen("q1"))
        arrive("q1")

        tap("Nghe chậm")

        assertEquals(listOf(normal("q1"), slow("q1")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe chậm"))
        assertNull(spokenState("Nghe"))
    }

    @Test
    fun turning_neitherCutsNorRepeatsTheSound() {
        open(listen("q1"))
        arrive("q1")

        turn()
        assertEquals("still playing", normal("q1"), lesson.playing)
        assertEquals("Đang phát", spokenState("Nghe"))

        lesson.player.fake.complete()
        turn()
        assertEquals(listOf(normal("q1")), lesson.plays)
    }

    @Test
    fun comingBack_doesNotRepeatTheSound() {
        open(listen("q1"))
        arrive("q1")

        leave()
        comeBack()

        assertEquals(AudioState.Idle, lesson.playing)
        assertEquals(listOf(normal("q1")), lesson.plays)
        tap("Nghe")
        assertEquals("from the beginning", listOf(normal("q1"), normal("q1")), lesson.plays)
    }

    /** The player would refuse, and the one time the sound plays by itself would be lost. */
    @Test
    fun fileThatComesInBackground_playsOnReturn() {
        open(listen("q1"))
        leave()
        arrive("q1")
        assertEquals(0, lesson.plays.size + lesson.player.refusals)

        comeBack()

        assertEquals(listOf(normal("q1")), lesson.plays)
        assertEquals(0, lesson.player.refusals)
    }

    @Test
    fun nextQuestion_stopsTheSoundBefore() {
        open(listen("q1"), card("c2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        assertEquals("checking does not stop it", normal("q1"), lesson.playing)

        press("Tiếp tục")

        assertEquals(AudioState.Idle, lesson.playing)
        assertEquals(1, lesson.plays.size)
    }

    @Test
    fun nextListeningQuestion_playsItsOwnSound() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        press("Tiếp tục")

        arrive("q2")

        assertEquals(listOf(normal("q1"), normal("q2")), lesson.plays)
        assertEquals(normal("q2"), lesson.playing)
    }

    /** The run is already at the next question, but the screen still shows the button of the one before. */
    @Test
    fun tapThatStopsTheQuestionBefore_leavesTheNextOneItsTurn() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        composeRule.passTapGuard()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Tiếp tục").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals("q2", lesson.run.askedId)
        assertEquals("the old button is still there", "Đang phát", spokenState("Nghe"))
        composeRule.onNodeWithContentDescription("Nghe").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.autoAdvance = true
        arrive("q2")

        assertEquals(listOf(normal("q1"), normal("q2")), lesson.plays)
    }

    /** A question can stay in view for a moment after the next one has come. */
    @Test
    fun questionThatIsGone_staysSilent() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        press("Tiếp tục")

        lesson.sounds.play(listen("q1"), Sound(audioOf("q1")))

        assertEquals(AudioState.Idle, lesson.playing)
        assertEquals(1, lesson.plays.size)
    }

    /** The lesson ends, and no question comes to replace the sound. */
    @Test
    fun endOfTheLesson_stopsTheSound() {
        open(listen("q1"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        assertEquals(normal("q1"), lesson.playing)

        press("Tiếp tục")

        assertEquals(AudioState.Idle, lesson.playing)
    }

    @Test
    fun secondTry_staysSilent() {
        open(listen("q1"))
        arrive("q1")
        lesson.player.fake.complete()
        choose("nghĩa b")
        press("Kiểm tra")

        press("Làm lại")

        assertEquals(listOf(normal("q1")), lesson.plays)
    }

    /** The screen can stay in view for a moment after its ViewModel is gone. */
    @Test
    fun leavingTheLesson_stopsTheSoundForGood() {
        open(listen("q1"))
        arrive("q1")

        lesson.scope.cancel()
        composeRule.waitForIdle()
        assertEquals(AudioState.Idle, lesson.playing)

        tap("Nghe")
        assertEquals(1, lesson.plays.size)
    }

    /** The ViewModel lives on until the screen has slid away, so the sound cannot wait for its end. */
    @Test
    fun exitConfirmed_stopsTheSoundAtOnce() {
        open(listen("q1"))
        arrive("q1")
        assertEquals(normal("q1"), lesson.playing)

        lesson.sounds.stop()

        assertEquals(AudioState.Idle, lesson.playing)
        turn()
        assertEquals("nor does it start again", listOf(normal("q1")), lesson.plays)
    }

    @Test
    fun exitConfirmed_beforeTheFileIsHere_staysSilent() {
        open(listen("q1"))

        lesson.sounds.stop()
        arrive("q1")

        assertEquals(emptyList<AudioState>(), lesson.plays)
        assertNull("ready for a tap", spokenState("Nghe"))
    }

    /** The app goes to background while the next screen comes in, and the lesson is still there on return. */
    @Test
    fun exitConfirmed_thenFileComesInBackground_staysSilentOnReturn() {
        open(listen("q1"))
        lesson.sounds.stop()
        leave()
        arrive("q1")

        comeBack()

        assertEquals(emptyList<AudioState>(), lesson.plays)
        assertEquals(0, lesson.player.refusals)
        assertNull("ready for a tap", spokenState("Nghe"))
    }

    /** The learner may stay after all: only the question on screen has lost its turn to play by itself. */
    @Test
    fun stayingAfterAll_canStillBeHeard() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        lesson.sounds.stop()

        tap("Nghe")
        assertEquals(listOf(normal("q1"), normal("q1")), lesson.plays)
        assertEquals(normal("q1"), lesson.playing)

        choose("nghĩa a")
        press("Kiểm tra")
        press("Tiếp tục")
        arrive("q2")
        assertEquals(normal("q2"), lesson.playing)
    }

    @Test
    fun soundThatIsRefused_isNotAMissingFile() {
        open(listen("q1"))
        lesson.player.fake.failure = AudioFailure.AUDIO_BUSY
        arrive("q1")
        assertNull("a call is on: the learner taps later", spokenState("Nghe"))
        choose("nghĩa a")
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()

        lesson.player.fake.failure = null
        tap("Nghe")
        assertEquals(normal("q1"), lesson.playing)
    }
}
