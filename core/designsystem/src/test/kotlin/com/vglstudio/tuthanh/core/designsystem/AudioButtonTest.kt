package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import org.junit.Assert.assertEquals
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
    }

    @Test
    fun everyState_hasItsSizeColorsAndIcon() {
        val window = composeRule.drawWindow()
        val expected = mapOf(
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
        assertEquals("three different icons", 3, shapes.toSet().size)
        // The stop icon is a filled square.
        assertEquals("#FFFFFF", hexOf(composeRule.onNodeWithTag("Playing").pixelAt(window, 28.dp, 28.dp)))
    }

    @Test
    fun everyState_isAButtonWithANameAndAState() {
        fun check(tag: String, name: String, state: String?) {
            val button = composeRule.onNodeWithTag(tag)
            button.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            button.assertContentDescriptionEquals(name)
            assertEquals("$tag state", state, button.spokenState())
        }
        check("Idle", "Nghe", null)
        check("Playing", "Nghe", "Đang phát")
        check("Failed", "Thử lại, Nghe", "Chưa tải được tiếng")
        check(SLOW, "Thử lại, Nghe chậm", "Chưa tải được tiếng")
        check(SAMPLE, "Nghe giọng mẫu", null)
    }

    @Test
    fun everyState_takesTaps() {
        AudioButtonState.entries.forEach { composeRule.onNodeWithTag(it.name).performClick() }
        assertEquals(AudioButtonState.entries.toList(), clicks)
    }

    private companion object {
        const val SAMPLE = "sample"
        const val SLOW = "slow"
    }
}
