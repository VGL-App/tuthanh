package com.vglstudio.tuthanh.core.exercise.question

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Before
import org.junit.Rule

/** A question on screen in an activity of its own, which can turn, leave and come back. */
abstract class SoundTestBase {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    protected lateinit var scenario: ActivityScenario<ComponentActivity>
    internal lateinit var lesson: LessonInViewModel

    internal open val types: ExerciseTypeRegistry = fakeTypes

    @Before
    fun openActivity() {
        scenario = ActivityScenario.launch(ComponentActivity::class.java)
    }

    @After
    fun closeActivity() {
        if (::lesson.isInitialized) lesson.scope.cancel()
        scenario.close()
    }

    internal fun open(vararg exercises: Exercise) {
        lesson = LessonInViewModel(*exercises)
        show()
    }

    protected fun show() {
        scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply { setContent { SoundingFrame(lesson, types) } })
        }
        composeRule.waitForIdle()
    }

    protected fun arrive(name: String) {
        lesson.assets.arrive(name)
        composeRule.waitForIdle()
    }

    protected fun fail(name: String) {
        lesson.assets.fail(name)
        composeRule.waitForIdle()
    }

    protected fun tap(button: String) {
        composeRule.onNodeWithContentDescription(button).assertIsEnabled().performClick()
        composeRule.waitForIdle()
    }

    /** Presses a button at the bottom the way a learner who has looked at it does. */
    protected fun press(text: String) {
        composeRule.passTapGuard()
        composeRule.onNodeWithText(text).assertIsEnabled().performClick()
        composeRule.waitForIdle()
    }

    protected fun choose(text: String) {
        composeRule.onNodeWithText(text).performClick()
    }

    /** What a screen reader says after the name of the button. */
    protected fun spokenState(button: String): String? =
        composeRule.onNodeWithContentDescription(button).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.StateDescription)

    protected fun normal(name: String) = AudioState.Playing(soundFile(name), AudioSpeed.NORMAL)

    protected fun slow(name: String) = AudioState.Playing(soundFile(name), AudioSpeed.SLOW)
}
