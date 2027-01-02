package com.vglstudio.tuthanh.core.exercise.question

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.asking
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The activity is made anew, as Android does when the device turns. The run stays, as it does in a ViewModel. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TurnDeviceTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<ComponentActivity>

    @Before
    fun open() {
        scenario = ActivityScenario.launch(ComponentActivity::class.java)
    }

    @After
    fun close() = scenario.close()

    private fun show(run: LessonRun) {
        scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply { setContent { RunningFrame(run) } })
        }
        composeRule.passTapGuard()
    }

    private fun turn(run: LessonRun) {
        RuntimeEnvironment.setQualifiers("+w891dp-h411dp-land")
        scenario.recreate()
        show(run)
    }

    @Test
    fun choice_staysAndCanBeChecked() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        show(run)
        composeRule.onNodeWithText("đông và tây").performClick()

        turn(run)

        composeRule.onNodeWithText("đông và tây").performScrollTo().assertIsSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertIsDisplayed()
    }

    @Test
    fun openPanel_staysWithTheAnswer() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        show(run)
        composeRule.onNodeWithText("đông và tây").performClick()
        composeRule.onNodeWithText("Kiểm tra").performClick()

        turn(run)

        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertIsDisplayed()
        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Làm lại").performClick()
        composeRule.waitForIdle()
        assertEquals(2, run.asking.tryNumber)
    }

    /** Android closed the app, and the lesson starts again at its first question. */
    @Test
    fun choiceOfAnotherQuestion_isDropped() {
        show(runOf(lessonOf(meaningOfThing("q6"))))
        composeRule.onNodeWithText("đông và tây").performClick()

        turn(runOf(lessonOf(meaningOfThing("q1"))))

        composeRule.onNodeWithText("đông và tây").performScrollTo().assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
    }
}
