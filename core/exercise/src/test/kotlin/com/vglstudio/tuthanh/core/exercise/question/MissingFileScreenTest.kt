package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val question = meaningOfThing().copy(prompt = MeaningPrompt.Listen(audioOf("dongxi"), thing.hanzi))
private val missing = FileState.Missing(AssetFailureReason.NOT_FOUND)

private class StillAudio(private val state: AudioButtonState) : QuestionAudio {
    override fun stateOf(sound: Sound) = state

    override fun onTap(sound: Sound) = Unit
}

@Composable
private fun ListenFrame(
    state: AudioButtonState,
    file: FileState = missing,
    retried: Boolean = false,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
) = StillFrame(
    stage = asking(exercise = question),
    files = LessonFilesState(mapOf(audioOf("dongxi") to file), if (retried) setOf(question.id) else emptySet()),
    audio = StillAudio(state),
    fontScale = fontScale,
    darkTheme = darkTheme,
)

/** The design has no image of these. The spinner never rests, so the clock stands still at a fixed moment. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class MissingFileScreenshotTest {
    private fun ComposeUiTest.draw(content: @Composable () -> Unit) {
        mainClock.autoAdvance = false
        setContent(content)
        mainClock.advanceTimeBy(600)
    }

    @Test
    fun loading_light() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Loading, FileState.Loading) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-loading_light.png")
    }

    @Test
    fun missing_light() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-missing_light.png")
    }

    @Test
    fun skip_light() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed, retried = true) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-skip_light.png")
    }

    @Test
    fun skip_dark() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed, retried = true, darkTheme = true) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-skip_dark.png")
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun skip_smallWithLargeText() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed, retried = true, fontScale = 2f) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-skip_small.png")
    }
}

/** The smallest screen with the largest text of Android (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class MissingFileSmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun assertEverythingCanBeReached() {
        composeRule.setContent { ListenFrame(AudioButtonState.Failed, retried = true, fontScale = 2f) }

        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        val buttons = listOf("Bỏ qua câu này", "Kiểm tra").map { text ->
            val button = composeRule.onNodeWithText(text).assertIsDisplayed().assertHasClickAction()
            val whole = button.getUnclippedBoundsInRoot()
            assertEquals("$text is seen whole", whole, button.getBoundsInRoot())
            assertTrue("$text is ${whole.height} high", whole.height.value >= 52f)
            whole
        }
        assertTrue("one under the other", buttons[0].bottom <= buttons[1].top)
        assertTrue("above the navigation bar", buttons[1].bottom.value <= screen.bottom.value - 24f)
        composeRule.assertNoTextIsCut()
        listOf("Thử lại, Nghe", "Thử lại, Nghe chậm").forEach { name ->
            val button = composeRule.onNodeWithContentDescription(name).performScrollTo().assertIsDisplayed()
            val seen = button.getBoundsInRoot()
            assertEquals("$name is seen whole", button.getUnclippedBoundsInRoot().height.value, seen.height.value, 0.5f)
            assertTrue("$name is ${seen.height} high", seen.height.value >= 52f)
        }
        val notice = composeRule.onNodeWithText("Chưa tải được tiếng").performScrollTo().assertIsDisplayed()
        val words = notice.getUnclippedBoundsInRoot().height.value
        assertEquals("the words are seen whole", words, notice.getBoundsInRoot().height.value, 0.5f)
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun upright_everythingCanBeReached() = assertEverythingCanBeReached()

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun turned_everythingCanBeReached() = assertEverythingCanBeReached()
}
