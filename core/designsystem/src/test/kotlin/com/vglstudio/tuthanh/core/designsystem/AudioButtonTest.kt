package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Colors are those of the design, `components.md`, section AudioButton; the design does not draw a failed load. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AudioButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<AudioButtonState>()

    @Before
    fun setButtons() = composeRule.setOnGround {
        AudioButtonState.entries.forEach { AudioButton(it, { clicks += it }, Modifier.testTag(it.name)) }
        AudioButton(AudioButtonState.Idle, {}, Modifier.testTag(SAMPLE), contentDescription = "Nghe giọng mẫu")
        AudioButton(AudioButtonState.Failed, {}, Modifier.testTag(SLOW), contentDescription = "Nghe chậm")
        AudioButton(AudioButtonState.Failed, {}, Modifier.testTag(EXPLAINED), failureInView = true)
        AudioButton(AudioButtonState.Idle, {}, Modifier.testTag(LARGE), large = true)
    }

    @Test
    fun everyState_hasItsSizeColorsAndIcon() {
        val window = composeRule.drawWindow()
        val expected = mapOf(
            AudioButtonState.Loading to "#DFE4FF",
            AudioButtonState.Idle to "#DFE4FF",
            AudioButtonState.Playing to "#2338DB",
            AudioButtonState.Failed to "#FFFFFF",
        )
        val shapes = expected.map { (state, ground) ->
            val button = composeRule.onNodeWithTag(state.name)
            button.assertSize(width = 56f, height = 56f)
            assertEquals("$state ground", ground, hexOf(button.pixelAt(window, 8.dp, 28.dp)))
            // Where the icon, 24 dp in the middle, differs from the ground.
            (16..39).flatMap { y -> (16..39).map { x -> hexOf(button.pixelAt(window, x.dp, y.dp)) != ground } }
        }
        assertEquals("four different icons", 4, shapes.toSet().size)
        // The stop icon is a filled square.
        assertEquals("#FFFFFF", hexOf(composeRule.onNodeWithTag("Playing").pixelAt(window, 28.dp, 28.dp)))
    }

    /** Numbers of `ListenPrompt` in the design: 140 wide, an icon of 48, corners of 24. */
    @Test
    fun large_isForAQuestionThatIsOnlyHeard() {
        val window = composeRule.drawWindow()
        val button = composeRule.onNodeWithTag(LARGE)

        button.assertSize(width = 140f, height = 140f)
        val ground = "#DFE4FF"
        fun isInk(x: Int, y: Int) = hexOf(button.pixelAt(window, x.dp, y.dp)) != ground
        val ink = (30..110).flatMap { y -> (30..110).filter { isInk(it, y) } }
        assertTrue("icon from ${ink.min()} to ${ink.max()}", ink.min() in 46..55 && ink.max() in 85..93)
        assertTrue("the corner is round", isInk(5, 5))
        assertEquals("not rounder than 24", ground, hexOf(button.pixelAt(window, 9.dp, 9.dp)))
    }

    @Test
    fun everyState_isAButtonWithANameAndAState() {
        fun check(tag: String, name: String, state: String?) {
            val button = composeRule.onNodeWithTag(tag)
            button.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            button.assertContentDescriptionEquals(name)
            assertEquals("$tag state", state, button.spokenState())
        }
        check("Loading", "Nghe", "Đang tải")
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertDoesNotExist()
        check("Idle", "Nghe", null)
        check("Playing", "Nghe", "Đang phát")
        check("Failed", "Thử lại, Nghe", "Chưa tải được tiếng")
        check(SLOW, "Thử lại, Nghe chậm", "Chưa tải được tiếng")
        check(EXPLAINED, "Thử lại, Nghe", null)
        check(SAMPLE, "Nghe giọng mẫu", null)
    }

    @Test
    fun everyState_takesTaps_exceptLoading() {
        AudioButtonState.entries.forEach { composeRule.onNodeWithTag(it.name).performClick() }
        assertEquals(listOf(AudioButtonState.Idle, AudioButtonState.Playing, AudioButtonState.Failed), clicks)
        composeRule.onNodeWithTag("Loading").assertIsNotEnabled()
    }

    private companion object {
        const val SAMPLE = "sample"
        const val SLOW = "slow"
        const val EXPLAINED = "explained"
        const val LARGE = "large"
    }
}
