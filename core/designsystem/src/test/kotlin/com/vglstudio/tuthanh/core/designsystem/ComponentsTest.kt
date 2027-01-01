package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.BrandLogo
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * UI behaviour of the shared components, run on the JVM with Robolectric (no emulator needed).
 * Native graphics give real text sizes, so sizes measured here are the ones drawn on a device.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun primaryButton_withIcon_showsIconAndText_andClicks() {
        var clicks = 0
        composeRule.setContent {
            AppTheme {
                Column {
                    PrimaryButton(
                        text = "With icon",
                        onClick = { clicks++ },
                        modifier = Modifier.testTag(WITH_ICON),
                        icon = painterResource(R.drawable.brand_mark),
                    )
                    PrimaryButton(text = "No icon", onClick = {}, modifier = Modifier.testTag(NO_ICON))
                }
            }
        }

        // The icon (24 dp) and its gap (8 dp) sit before the text, so the text starts 32 dp further in.
        val withIconOffset = textOffset(WITH_ICON, "With icon")
        val noIconOffset = textOffset(NO_ICON, "No icon")
        assertEquals(32f, (withIconOffset - noIconOffset).value, 0.5f)

        composeRule.onNodeWithText("With icon").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun primaryButton_height_isAtLeast52dp() {
        composeRule.setContent {
            AppTheme { PrimaryButton(text = "Button", onClick = {}, modifier = Modifier.testTag(NO_ICON)) }
        }
        composeRule.onNodeWithTag(NO_ICON).assertHeightIsAtLeast(52.dp)
    }

    @Test
    @Config(qualifiers = FRAME)
    fun primaryButton_width_isTextPlus32() {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                PrimaryButton(text = "Thử lại", onClick = {}, modifier = Modifier.testTag(NO_ICON))
            }
        }

        val button = composeRule.onNodeWithTag(NO_ICON).getUnclippedBoundsInRoot()
        val text = composeRule.onNodeWithText("Thử lại", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("width", (text.right - text.left).value + 32f, (button.right - button.left).value, 0.5f)
        assertEquals("text offset", 16f, (text.left - button.left).value, 0.5f)
        assertEquals("height", 52f, (button.bottom - button.top).value, 0.5f)
    }

    @Test
    @Config(qualifiers = FRAME)
    fun primaryButton_longText_isCentered() {
        val label = "Native full screen"
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                PrimaryButton(text = label, onClick = {}, modifier = Modifier.width(158.dp))
            }
        }

        val layout = composeRule.onNodeWithText(label, useUnmergedTree = true).textLayout()
        // One line would look centered whatever the alignment is, because the text is as wide as its line.
        assertEquals("lines", 2, layout.lineCount)
        repeat(layout.lineCount) { line ->
            val middle = (layout.getLineLeft(line) + layout.getLineRight(line)) / 2
            assertEquals("middle of line $line", layout.size.width / 2f, middle, 1f)
        }
    }

    @Test
    @Config(qualifiers = FRAME)
    fun primaryButton_disabled_colors() {
        var clicks = 0
        setBothThemes { theme ->
            PrimaryButton(
                text = "Disabled",
                onClick = { clicks++ },
                modifier = Modifier.testTag(theme),
                enabled = false,
                icon = painterResource(R.drawable.ic_stop_fill),
            )
        }

        val window = composeRule.drawWindow()
        val expected = mapOf(LIGHT to ("#DDE1EE" to "#505672"), DARK to ("#30364F" to "#B1B7D0"))
        expected.forEach { (theme, colors) ->
            val button = composeRule.onNodeWithTag(theme)
            // The icon starts at the 16 dp padding and is 24 dp wide, so its center is 28 dp in.
            assertEquals("$theme ground", colors.first, hexOf(button.pixelAt(window, 8.dp, 26.dp)))
            assertEquals("$theme icon", colors.second, hexOf(button.pixelAt(window, 28.dp, 26.dp)))
            button.assertIsNotEnabled().performClick()
        }
        assertEquals(0, clicks)
    }

    @Test
    @Config(qualifiers = FRAME)
    fun progressBar_track_isOutlineVariant() {
        setBothThemes { theme -> Box(modifier = Modifier.testTag(theme)) { ProgressBar(progress = { 0.5f }) } }

        val window = composeRule.drawWindow()
        mapOf(LIGHT to "#D0D5E4", DARK to "#363C57").forEach { (theme, color) ->
            val bar = composeRule.onNodeWithTag(theme)
            val bounds = bar.getUnclippedBoundsInRoot()
            assertEquals(theme, color, hexOf(bar.pixelAt(window, bounds.right - bounds.left - 8.dp, 4.dp)))
        }
    }

    @Test
    fun progressBar_height_isConfigurable() {
        composeRule.setContent {
            AppTheme {
                Box(modifier = Modifier.testTag(PROGRESS)) { ProgressBar(progress = { 0.68f }, height = 12.dp) }
            }
        }
        composeRule.onNodeWithTag(PROGRESS).assertHeightIsEqualTo(12.dp)
    }

    @Test
    fun progressBar_reportsProgress() {
        composeRule.setContent {
            AppTheme { ProgressBar(progress = { 0.68f }, modifier = Modifier.testTag(PROGRESS)) }
        }
        composeRule.onNodeWithTag(PROGRESS).assertRangeInfoEquals(ProgressBarRangeInfo(0.68f, 0f..1f))
    }

    @Test
    fun progressBar_height_is8dp() {
        // The indicator widens its own semantics bounds for accessibility, so measure the laid-out size through a
        // wrapping box instead.
        composeRule.setContent {
            AppTheme { Box(modifier = Modifier.testTag(PROGRESS)) { ProgressBar(progress = { 0.68f }) } }
        }
        composeRule.onNodeWithTag(PROGRESS).assertHeightIsEqualTo(8.dp)
    }

    @Test
    fun brandLogo_is132dpSquare() {
        composeRule.setContent {
            AppTheme { BrandLogo(modifier = Modifier.testTag(LOGO)) }
        }
        composeRule.onNodeWithTag(LOGO).assertWidthIsEqualTo(132.dp).assertHeightIsEqualTo(132.dp)
    }

    private fun textOffset(buttonTag: String, text: String) =
        composeRule.onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot().left -
            composeRule.onNodeWithTag(buttonTag).getUnclippedBoundsInRoot().left

    /** [content] gets the name of its theme, to use as a tag. */
    private fun setBothThemes(content: @Composable (theme: String) -> Unit) = composeRule.setContent {
        Column {
            listOf(LIGHT, DARK).forEach { theme ->
                AppTheme(darkTheme = theme == DARK) {
                    Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) { content(theme) }
                }
            }
        }
    }

    private companion object {
        const val FRAME = "w411dp-h891dp-xxhdpi"
        const val LIGHT = "light"
        const val DARK = "dark"
        const val WITH_ICON = "withIcon"
        const val NO_ICON = "noIcon"
        const val PROGRESS = "progress"
        const val LOGO = "logo"
    }
}
