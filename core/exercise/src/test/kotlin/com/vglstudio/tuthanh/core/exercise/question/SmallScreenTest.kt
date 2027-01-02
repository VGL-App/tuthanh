package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The smallest screen with the largest text of Android (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class SmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val panel = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    private fun show(stage: LessonStage.Asking) = composeRule.setContent { StillFrame(stage, fontScale = 2f) }

    /** All of the button is on screen, above the navigation bar, and not pressed flat. */
    private fun assertButtonIsInSight(text: String) {
        val button = composeRule.onNodeWithText(text).assertIsDisplayed().assertHasClickAction()
        val whole = button.getUnclippedBoundsInRoot()
        assertEquals("seen", whole, button.getBoundsInRoot())
        assertTrue("height ${whole.height}", whole.height.value >= 52f)
        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        assertTrue("ends at ${whole.bottom}", whole.bottom.value <= screen.bottom.value - NAVIGATION_BAR)
    }

    /** At least a third of the room between the bar and the bottom is left to scroll the question in. */
    private fun assertQuestionHasRoom() {
        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        val panelTop = composeRule.onNode(panel).getUnclippedBoundsInRoot().top.value
        val room = panelTop - BARS_ON_TOP
        assertTrue("room is $room", room >= (screen.bottom.value - BARS_ON_TOP) / 3 - 1)
    }

    @Test
    fun choosing_everythingCanBeReached() {
        show(asking())

        assertButtonIsInSight("Kiểm tra")
        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed().performClick().assertIsSelected()
        assertButtonIsInSight("Kiểm tra")
    }

    @Test
    fun wrongFirst_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG))

        assertPanelCanBeRead("Làm lại", last = WHY_WRONG)
    }

    @Test
    fun wrongFinal_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    @Test
    fun correct_everythingCanBeReached() {
        show(asking(AnswerFeedback.CORRECT, answer = RIGHT))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun turned_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    /** The question before was scrolled to its end. */
    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun nextQuestion_startsAtItsTop() {
        val run = runOf(lessonOf(meaningOfThing("q1"), meaningOfThing("q2")))
        composeRule.setContent { RunningFrame(run, fontScale = 2f) }
        val title = composeRule.onNodeWithText("Từ này nghĩa là gì?")
        val top = title.getUnclippedBoundsInRoot().top.value

        composeRule.onNodeWithText("đồ vật").performScrollTo().performClick()
        composeRule.passTapGuard()
        composeRule.onNodeWithText("Kiểm tra").performClick()
        composeRule.onNodeWithText("phía đông").performScrollTo()
        composeRule.passTapGuard()
        assertTrue("scrolled", title.getUnclippedBoundsInRoot().top.value < top - 50)
        composeRule.onNodeWithText("Tiếp tục").performClick()

        composeRule.onNodeWithContentDescription("Câu 2 trên 2").assertExists()
        assertEquals(top, title.getUnclippedBoundsInRoot().top.value, 0.5f)
    }

    private fun assertPanelCanBeRead(button: String, last: String) {
        assertButtonIsInSight(button)
        assertQuestionHasRoom()
        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithText(last).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed()
        assertButtonIsInSight(button)
    }

    private companion object {
        const val NAVIGATION_BAR = 24f

        /** Status bar and `LessonTopBar`. */
        const val BARS_ON_TOP = 80f
    }
}
