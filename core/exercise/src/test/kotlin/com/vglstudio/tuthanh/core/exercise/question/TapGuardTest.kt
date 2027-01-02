package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Time is that of the test clock: nothing passes until a test lets it. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TapGuardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<QuestionAction>()

    private fun show(lesson: Lesson) {
        val run = runOf(lesson)
        composeRule.setContent { RunningFrame(run, actions = actions) }
        composeRule.passTapGuard()
    }

    private fun tap(text: String) = composeRule.onNodeWithText(text).performClick()

    /** The longest time between the two taps of a double tap, and the second tap itself. */
    private fun waitAsInADoubleTap() = composeRule.mainClock.advanceTimeBy(400)

    @Test
    fun doubleTapOnCheck_doesNotCloseThePanel() {
        show(lessonOf(meaningOfThing("q1"), card("c2")))
        tap("đồ vật")

        tap("Kiểm tra")
        tap("Tiếp tục")
        waitAsInADoubleTap()
        tap("Tiếp tục")

        composeRule.onNodeWithText("Tiếp tục").assertIsDisplayed()
        assertEquals(listOf(QuestionAction.Check("q1", listOf(RIGHT))), actions)

        composeRule.passTapGuard()
        tap("Tiếp tục")
        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
    }

    @Test
    fun doubleTapOnCheck_afterAWrongAnswer_keepsTheReason() {
        show(lessonOf(meaningOfThing("q1")))
        tap("đông và tây")

        tap("Kiểm tra")
        waitAsInADoubleTap()
        tap("Làm lại")

        composeRule.onNodeWithText(WHY_WRONG).assertIsDisplayed()
    }

    @Test
    fun doubleTapOnContinue_doesNotPassTheNextCard() {
        show(lessonOf(card("c1"), card("c2"), card("c3")))

        tap("Tiếp tục")
        tap("Tiếp tục")
        waitAsInADoubleTap()
        tap("Tiếp tục")

        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        assertEquals(listOf(QuestionAction.Next("c1")), actions)

        composeRule.passTapGuard()
        tap("Tiếp tục")
        composeRule.onNodeWithText("Thẻ c3").assertIsDisplayed()
    }

    @Test
    fun newQuestion_isGuardedFromTheStart() {
        val run = runOf(lessonOf(card("c1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        tap("Tiếp tục")

        assertEquals(emptyList<QuestionAction>(), actions)
    }

    /** A new try is a new start for the guard too: the same question and no feedback, as before the first one. */
    @Test
    fun retry_guardsCheckAgain() {
        show(lessonOf(meaningOfThing("q1")))
        tap("đông và tây")
        tap("Kiểm tra")
        composeRule.passTapGuard()
        tap("Làm lại")
        actions.clear()

        tap("đồ vật")
        tap("Kiểm tra")
        assertEquals(emptyList<QuestionAction>(), actions)

        composeRule.passTapGuard()
        tap("Kiểm tra")
        assertEquals(listOf(QuestionAction.Check("q1", listOf(RIGHT))), actions)
    }
}
