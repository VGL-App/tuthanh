package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AppChip
import com.vglstudio.tuthanh.core.designsystem.component.AppChipTestTags
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Size, colors and behaviour of [AppChip], measured against the "Bốn thanh" design (ADR-0008). The chip merges the
 * semantics of its content, so its container and its text are found in the unmerged tree.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class AppChipTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun visual_is36_touch_is48() {
        setChips {
            AppChip("Pinyin", true, {}, Modifier.testTag(ON), painterResource(R.drawable.ic_visibility))
            AppChip("1", false, {}, Modifier.testTag(OFF))
        }

        listOf(ON, OFF).forEach { chip ->
            val touch = composeRule.onNodeWithTag(chip).assertHeightIsEqualTo(48.dp).getUnclippedBoundsInRoot()
            val visual = container(chip).assertHeightIsEqualTo(36.dp).getUnclippedBoundsInRoot()
            assertEquals("$chip visual top", 6f, (visual.top - touch.top).value, 0.5f)
        }
        // The design draws this chip 86 wide.
        assertEquals("width", 85.7f, container(ON).getUnclippedBoundsInRoot().width.value, 0.5f)
        composeRule.onNodeWithTag(OFF).assertWidthIsAtLeast(48.dp)
    }

    @Test
    fun touchOutsideTheVisual_toggles() {
        val changes = mutableListOf<Pair<String, Boolean>>()
        setChips {
            AppChip("On", true, { changes += ON to it }, Modifier.testTag(ON))
            AppChip("Off", false, { changes += OFF to it }, Modifier.testTag(OFF))
        }

        listOf(ON, OFF).forEach { chip ->
            composeRule.onNodeWithTag(chip).performTouchInput { click(Offset(centerX, 2.dp.toPx())) }
        }
        composeRule.waitForIdle()
        assertEquals(listOf(ON to false, OFF to true), changes)
    }

    @Test
    fun selected_colors() {
        setChips { AppChip("Pinyin", true, {}, Modifier.testTag(ON)) }

        val window = composeRule.drawWindow()
        assertEquals("#DFE4FF", hexOf(container(ON).pixelAt(window, 8.dp, 18.dp)))
    }

    @Test
    fun unselected_colors() {
        setChips { AppChip("Pinyin", false, {}, Modifier.testTag(OFF)) }

        val window = composeRule.drawWindow()
        val chip = container(OFF)
        val middle = chip.getUnclippedBoundsInRoot().width / 2
        assertEquals("ground", "#F3F5FA", hexOf(chip.pixelAt(window, 8.dp, 18.dp)))
        // The border is 1 dp, 3 pixels here; half a dp down is its second pixel.
        assertEquals("border", "#747A96", hexOf(chip.pixelAt(window, middle, 0.5.dp)))
    }

    @Test
    fun isASwitch() {
        setChips {
            AppChip("Pinyin", true, {}, Modifier.testTag(ON))
            AppChip("Hanzi", false, {}, Modifier.testTag(OFF))
        }

        val isSwitch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)
        composeRule.onNodeWithTag(ON).assert(isSwitch).assertIsOn().assertTextEquals("Pinyin")
        composeRule.onNodeWithTag(OFF).assert(isSwitch).assertIsOff().assertTextEquals("Hanzi")
    }

    @Test
    fun fontScale2_isNotCut() {
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = 2f)) {
                AppTheme(darkTheme = false) {
                    AppChip("Pinyin", true, {}, Modifier.testTag(ON), painterResource(R.drawable.ic_visibility))
                }
            }
        }

        val text = composeRule.onNode(hasText("Pinyin") and hasAnyAncestor(hasTestTag(ON)), useUnmergedTree = true)
        val layout = text.textLayout()
        val visual = container(ON).getUnclippedBoundsInRoot()
        val height = (visual.bottom - visual.top).value
        // The size of the layout is squeezed into the container, the paragraph keeps the height it needs.
        val needed = layout.multiParagraph.height / 3f
        assertTrue("text needs $needed in a container of $height", needed <= height)
        repeat(layout.lineCount) { assertFalse("line $it", layout.isLineEllipsized(it)) }
        container(ON).assertHeightIsEqualTo(36.dp)
        composeRule.onNodeWithTag(ON).assertHeightIsEqualTo(48.dp)
    }

    private fun setChips(content: @Composable () -> Unit) = composeRule.setContent {
        AppTheme(darkTheme = false) {
            Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
        }
    }

    private fun container(chip: String) = composeRule.onNode(
        hasTestTag(AppChipTestTags.CONTAINER) and hasAnyAncestor(hasTestTag(chip)),
        useUnmergedTree = true,
    )

    private companion object {
        const val ON = "on"
        const val OFF = "off"
    }
}
