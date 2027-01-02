package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.audio.AudioFailure
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.listen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A question whose sound is late or does not come, or cannot be played (spec lesson, KB-1). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class MissingFileTest : SoundTestBase() {
    private fun assertCheckIsLocked() {
        composeRule.onNodeWithText("Kiểm tra").assertIsDisplayed().assertIsNotEnabled()
    }

    private fun assertNoSkip() = composeRule.onNodeWithText("Bỏ qua câu này").assertDoesNotExist()

    /** Words say it once, under all [buttons]. The buttons themselves do not say it again. */
    private fun assertSaysWhy(vararg buttons: String) {
        val words = composeRule.onNodeWithText(FAILED).assertIsDisplayed().getUnclippedBoundsInRoot()
        buttons.forEach {
            val name = "Thử lại, $it"
            assertNull("$name leaves it to the words", spokenState(name))
            val button = composeRule.onNodeWithContentDescription(name).getUnclippedBoundsInRoot()
            assertTrue("the words are under $name", button.bottom <= words.top)
        }
    }

    private fun assertNothingIsWrong() = composeRule.onNodeWithText(FAILED).assertDoesNotExist()

    @Test
    fun loading_isShownAndLocksCheck() {
        open(listen("q1"))
        choose("nghĩa a")

        listOf("Nghe", "Nghe chậm").forEach {
            assertEquals("Đang tải", spokenState(it))
            composeRule.onNodeWithContentDescription(it).assertIsNotEnabled()
        }
        assertCheckIsLocked()
        assertNoSkip()
        assertNothingIsWrong()

        arrive("q1")
        assertNothingIsWrong()
        composeRule.onNodeWithText("nghĩa a").assertIsSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
    }

    @Test
    fun missing_canBeLoadedAgain() {
        open(listen("q1"))
        choose("nghĩa a")
        fail("q1")

        assertSaysWhy("Nghe", "Nghe chậm")
        assertCheckIsLocked()
        assertNoSkip()

        tap("Thử lại, Nghe")
        assertEquals("Đang tải", spokenState("Nghe"))
        assertNothingIsWrong()
        assertEquals(listOf(audioOf("q1"), audioOf("q1")), lesson.assets.asked.filter { it == audioOf("q1") })

        arrive("q1")
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
        assertNoSkip()
        assertEquals("plays by itself, late", listOf(normal("q1")), lesson.plays)
    }

    /** The region has to be there before its words: a screen reader says nothing about one that is new itself. */
    @Test
    fun words_areReadOutWhenTheyAppear() {
        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        open(listen("q1"))
        composeRule.onAllNodes(polite).assertCountEquals(2)

        fail("q1")
        composeRule.onAllNodes(polite).assertCountEquals(2)
        composeRule.onNode(hasText(FAILED) and hasAnyAncestor(polite)).assertIsDisplayed()
    }

    @Test
    fun missingAgain_canBeSkipped() {
        open(listen("q1"), card("c2"))
        choose("nghĩa a")
        fail("q1")
        tap("Thử lại, Nghe")
        fail("q1")

        assertCheckIsLocked()
        press("Bỏ qua câu này")

        assertEquals("c2", lesson.run.askedId)
        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        assertNoSkip()
    }

    /** It moves the buttons, so a tap meant for what was there before must not skip the question. */
    @Test
    fun skip_ignoresATapTheMomentItAppears() {
        open(listen("q1"), card("c2"))
        fail("q1")
        tap("Thử lại, Nghe")
        composeRule.mainClock.autoAdvance = false
        lesson.assets.fail("q1")
        composeRule.mainClock.advanceTimeBy(50)

        composeRule.onNodeWithText("Bỏ qua câu này").performClick()
        composeRule.mainClock.advanceTimeBy(50)

        assertEquals("q1", lesson.run.askedId)
    }

    @Test
    fun questionThatCanDoWithoutItsSound_isNotHeldUp() {
        open(meaningOfThing("q1"))
        choose("đồ vật")
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()

        fail("dongxi")
        tap("Thử lại, Nghe")
        fail("dongxi")

        assertSaysWhy("Nghe")
        assertNoSkip()
        press("Kiểm tra")
        composeRule.onNodeWithText("Tiếp tục").assertIsDisplayed()
    }

    /** The file is here but damaged, or in a format the device cannot play. */
    @Test
    fun brokenFile_isLikeAMissingOne() {
        open(listen("q1"))
        choose("nghĩa a")
        lesson.player.fake.failure = AudioFailure.UNPLAYABLE_FILE
        arrive("q1")

        assertSaysWhy("Nghe", "Nghe chậm")
        assertCheckIsLocked()
        assertNoSkip()

        lesson.player.fake.failure = null
        tap("Thử lại, Nghe")
        arrive("q1")
        assertEquals("plays by itself, as it was not heard yet", normal("q1"), lesson.playing)
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
        assertNoSkip()
    }

    @Test
    fun brokenAgain_canBeSkipped() {
        open(listen("q1"), card("c2"))
        choose("nghĩa a")
        lesson.player.fake.failure = AudioFailure.UNPLAYABLE_FILE
        arrive("q1")
        tap("Thử lại, Nghe")
        arrive("q1")

        assertSaysWhy("Nghe")
        assertCheckIsLocked()
        press("Bỏ qua câu này")

        assertEquals("c2", lesson.run.askedId)
    }

    /** The real player mostly finds out only after it has started. */
    @Test
    fun fileThatBreaksWhilePlaying_isLikeAMissingOne() {
        open(listen("q1"))
        choose("nghĩa a")
        arrive("q1")
        assertEquals(normal("q1"), lesson.playing)

        lesson.player.fake.fail(AudioFailure.UNPLAYABLE_FILE)
        composeRule.waitForIdle()

        assertSaysWhy("Nghe")
        assertCheckIsLocked()
    }

    @Test
    fun fileThatBreaksAfterTheAnswer_doesNotHoldUpTheLesson() {
        open(listen("q1"), card("c2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        lesson.player.fake.fail(AudioFailure.UNPLAYABLE_FILE)
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Tiếp tục").assertIsEnabled()
        assertNoSkip()
        tap("Thử lại, Nghe")
        arrive("q1")
        assertEquals(normal("q1"), lesson.playing)

        press("Tiếp tục")
        assertEquals("c2", lesson.run.askedId)
    }

    @Test
    fun questionThatCanDoWithoutItsSound_isNotHeldUpByABrokenFile() {
        open(meaningOfThing("q1"))
        choose("đồ vật")
        lesson.player.fake.failure = AudioFailure.UNPLAYABLE_FILE
        arrive("dongxi")
        repeat(2) {
            tap("Nghe")
            assertSaysWhy("Nghe")
            composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
            assertNoSkip()
            tap("Thử lại, Nghe")
            arrive("dongxi")
            assertNull("ready for another tap", spokenState("Nghe"))
        }

        press("Kiểm tra")
        composeRule.onNodeWithText("Tiếp tục").assertIsDisplayed()
    }

    private companion object {
        const val FAILED = "Chưa tải được tiếng"
    }
}
